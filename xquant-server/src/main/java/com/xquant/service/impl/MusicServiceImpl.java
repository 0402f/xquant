package com.xquant.service.impl;

import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xquant.common.exception.BizException;
import com.xquant.common.result.PageResult;
import com.xquant.entity.MusicLikedSong;
import com.xquant.entity.SiteSetting;
import com.xquant.mapper.MusicLikedSongMapper;
import com.xquant.mapper.SiteSettingMapper;
import com.xquant.service.MusicService;
import com.xquant.utils.WeapiClient;
import com.xquant.vo.MusicAccountVO;
import com.xquant.vo.MusicLikedSongVO;
import com.xquant.vo.MusicQrStatusVO;
import com.xquant.vo.MusicQrVO;
import com.xquant.vo.MusicSyncVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MusicServiceImpl implements MusicService {

    private static final String ACCOUNT_KEY = "music_account";
    private static final String LOGIN_URL = "https://music.163.com/login?codekey=";
    private static final int SESSION_SECONDS = 180;
    private static final int DETAIL_CHUNK = 200;

    private final WeapiClient weapiClient;
    private final SiteSettingMapper siteSettingMapper;
    private final MusicLikedSongMapper musicLikedSongMapper;

    private final Map<String, QrSession> qrSessions = new ConcurrentHashMap<>();

    private record QrSession(String cookie, Instant expiresAt) {
    }

    @Override
    public MusicQrVO startQrLogin() {
        qrSessions.values().removeIf(session -> session.expiresAt().isBefore(Instant.now()));
        WeapiClient.Response response = weapiClient.post("/api/login/qrcode/unikey", Map.of("type", 3), "");
        JSONObject body = response.body();
        if (body.getInt("code", 0) != 200) {
            throw new BizException(502, "网易云二维码生成失败，请稍后重试");
        }
        String unikey = body.getStr("unikey");
        if (!StringUtils.hasText(unikey)) {
            throw new BizException(502, "网易云二维码生成失败，请稍后重试");
        }
        String qrImage = QrCodeUtil.generateAsBase64(LOGIN_URL + unikey,
                QrConfig.create().setWidth(340).setMargin(1), "png");
        qrSessions.put(unikey, new QrSession(response.cookieString(), Instant.now().plusSeconds(SESSION_SECONDS)));
        return new MusicQrVO(unikey, qrImage, SESSION_SECONDS);
    }

    @Override
    public MusicQrStatusVO pollQrLogin(String key) {
        QrSession session = qrSessions.get(key);
        if (session == null || session.expiresAt().isBefore(Instant.now())) {
            qrSessions.remove(key);
            return new MusicQrStatusVO(800, false, null);
        }
        WeapiClient.Response response = weapiClient.post("/api/login/qrcode/client/login",
                Map.of("key", key, "type", 3), session.cookie());
        JSONObject body = response.body();
        int code = body.getInt("code", 800);
        String merged = WeapiClient.mergeCookies(session.cookie(), response.cookieString());
        if (code == 803) {
            qrSessions.remove(key);
            if (StringUtils.hasText(body.getStr("cookie"))) {
                merged = WeapiClient.mergeCookies(merged, body.getStr("cookie"));
            }
            JSONObject profile = fetchLoginStatus(merged);
            saveSession(merged, profile);
            return new MusicQrStatusVO(803, true, account());
        }
        if (code == 800) {
            qrSessions.remove(key);
            return new MusicQrStatusVO(800, false, null);
        }
        qrSessions.put(key, new QrSession(merged, session.expiresAt()));
        return new MusicQrStatusVO(code, false, null);
    }

    @Override
    public MusicAccountVO account() {
        JSONObject session = loadSession();
        if (session == null) {
            return MusicAccountVO.loggedOut();
        }
        long total = musicLikedSongMapper.selectCount(null);
        return new MusicAccountVO(true,
                session.getLong("userId"),
                session.getStr("nickname", ""),
                session.getStr("avatarUrl", ""),
                session.getInt("vipType", 0),
                readTime(session.getStr("syncedAt")),
                total);
    }

    @Override
    public void logout() {
        JSONObject session = loadSession();
        if (session == null) {
            return;
        }
        SiteSetting setting = selectSetting();
        if (setting != null) {
            setting.setSettingValue("");
            siteSettingMapper.updateById(setting);
        }
    }

    @Override
    @Transactional
    public MusicSyncVO syncLiked() {
        JSONObject session = loadSession();
        if (session == null) {
            throw new BizException(400, "请先扫码登录网易云账号");
        }
        String cookie = session.getStr("cookie", "");
        Long uid = session.getLong("userId");
        WeapiClient.Response likeResponse = weapiClient.post("/api/song/like/get", Map.of("uid", uid), cookie);
        JSONObject likeBody = likeResponse.body();
        int likeCode = likeBody.getInt("code", -1);
        if (likeCode == 301 || likeCode == 401) {
            throw new BizException(400, "网易云登录已失效，请重新扫码登录");
        }
        if (likeCode != 200) {
            throw new BizException(502, "拉取喜欢列表失败（" + likeCode + "），请稍后重试");
        }

        Set<Long> idSet = new LinkedHashSet<>();
        JSONArray rawIds = likeBody.getJSONArray("ids");
        if (rawIds != null) {
            rawIds.forEach(item -> {
                try {
                    long id = Long.parseLong(String.valueOf(item));
                    if (id > 0) {
                        idSet.add(id);
                    }
                } catch (NumberFormatException ignored) {
                }
            });
        }
        List<Long> ids = new ArrayList<>(idSet);
        Map<Long, Integer> positions = new LinkedHashMap<>();
        for (int i = 0; i < ids.size(); i++) {
            positions.put(ids.get(i), i);
        }

        List<MusicLikedSong> songs = new ArrayList<>();
        for (int start = 0; start < ids.size(); start += DETAIL_CHUNK) {
            List<Long> chunk = ids.subList(start, Math.min(start + DETAIL_CHUNK, ids.size()));
            String c = chunk.stream().map(id -> "{\"id\":" + id + "}").collect(Collectors.joining(",", "[", "]"));
            WeapiClient.Response detailResponse = weapiClient.post("/api/v3/song/detail", Map.of("c", c), cookie);
            JSONArray detailSongs = detailResponse.body().getJSONArray("songs");
            if (detailSongs == null) {
                continue;
            }
            for (int i = 0; i < detailSongs.size(); i++) {
                JSONObject raw = detailSongs.getJSONObject(i);
                MusicLikedSong song = new MusicLikedSong();
                song.setSongId(raw.getLong("id"));
                song.setName(raw.getStr("name", ""));
                JSONArray artists = raw.getJSONArray("ar");
                song.setArtists(artists == null ? "" : artists.stream()
                        .map(item -> ((JSONObject) item).getStr("name", ""))
                        .collect(Collectors.joining(" / ")));
                JSONObject album = raw.getJSONObject("al");
                song.setAlbum(album == null ? "" : album.getStr("name", ""));
                song.setCoverUrl(album == null ? "" : album.getStr("picUrl", ""));
                song.setDuration(raw.getInt("dt", 0));
                song.setFee(raw.getInt("fee", 0));
                song.setPosition(positions.getOrDefault(song.getSongId(), songs.size()));
                songs.add(song);
            }
        }

        LocalDateTime now = LocalDateTime.now();
        musicLikedSongMapper.delete(null);
        for (MusicLikedSong song : songs) {
            song.setSyncedAt(now);
            musicLikedSongMapper.insert(song);
        }
        session.set("likedTotal", songs.size());
        session.set("syncedAt", now.toString());
        saveSessionJson(session);
        return new MusicSyncVO(songs.size(), now);
    }

    @Override
    public PageResult<MusicLikedSongVO> pageLiked(long page, long size, String keyword) {
        LambdaQueryWrapper<MusicLikedSong> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String text = keyword.trim();
            wrapper.and(w -> w.like(MusicLikedSong::getName, text)
                    .or().like(MusicLikedSong::getArtists, text)
                    .or().like(MusicLikedSong::getAlbum, text));
        }
        wrapper.orderByAsc(MusicLikedSong::getPosition);
        Page<MusicLikedSong> result = musicLikedSongMapper.selectPage(new Page<>(page, size), wrapper);
        PageResult<MusicLikedSongVO> vos = new PageResult<>();
        vos.setRecords(result.getRecords().stream().map(MusicLikedSongVO::of).toList());
        vos.setTotal(result.getTotal());
        vos.setCurrent(result.getCurrent());
        vos.setSize(result.getSize());
        return vos;
    }

    private JSONObject fetchLoginStatus(String cookie) {
        WeapiClient.Response response = weapiClient.post("/api/w/nuser/account/get", Map.of(), cookie);
        JSONObject profile = response.body().getJSONObject("profile");
        if (profile == null || profile.getLong("userId") == null) {
            throw new BizException(502, "获取网易云账号资料失败，请重试");
        }
        return profile;
    }

    private void saveSession(String cookie, JSONObject profile) {
        JSONObject session = new JSONObject();
        session.set("cookie", cookie);
        session.set("userId", profile.getLong("userId"));
        session.set("nickname", profile.getStr("nickname", ""));
        session.set("avatarUrl", profile.getStr("avatarUrl", ""));
        session.set("vipType", profile.getInt("vipType", 0));
        saveSessionJson(session);
    }

    private void saveSessionJson(JSONObject session) {
        SiteSetting setting = selectSetting();
        if (setting == null) {
            setting = new SiteSetting();
            setting.setSettingKey(ACCOUNT_KEY);
            setting.setSettingValue(session.toString());
            siteSettingMapper.insert(setting);
        } else {
            setting.setSettingValue(session.toString());
            siteSettingMapper.updateById(setting);
        }
    }

    private JSONObject loadSession() {
        SiteSetting setting = selectSetting();
        if (setting == null || !StringUtils.hasText(setting.getSettingValue())) {
            return null;
        }
        try {
            JSONObject session = JSONUtil.parseObj(setting.getSettingValue());
            return StringUtils.hasText(session.getStr("cookie")) ? session : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private SiteSetting selectSetting() {
        return siteSettingMapper.selectOne(new LambdaQueryWrapper<SiteSetting>()
                .eq(SiteSetting::getSettingKey, ACCOUNT_KEY));
    }

    private LocalDateTime readTime(String text) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return LocalDateTime.parse(text);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
