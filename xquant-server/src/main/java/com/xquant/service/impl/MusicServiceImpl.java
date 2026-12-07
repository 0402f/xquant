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
import com.xquant.utils.NeteaseClient;
import com.xquant.vo.MusicAccountVO;
import com.xquant.vo.MusicLikedSongVO;
import com.xquant.vo.MusicLyricLineVO;
import com.xquant.vo.MusicLyricVO;
import com.xquant.vo.MusicQrStatusVO;
import com.xquant.vo.MusicQrVO;
import com.xquant.vo.MusicSongUrlVO;
import com.xquant.vo.MusicSyncVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MusicServiceImpl implements MusicService {

    private static final String ACCOUNT_KEY = "music_account";
    private static final String FRONT_SONG_KEY = "music_front_song_id";
    private static final String LOGIN_URL = "https://music.163.com/login?codekey=";
    private static final int SESSION_SECONDS = 180;
    private static final int DETAIL_CHUNK = 200;
    private static final int URL_CACHE_SECONDS = 480;
    private static final Pattern LRC_TAG = Pattern.compile("\\[(\\d{1,2}):(\\d{1,2})(?:[.:](\\d{1,3}))?]");
    private static final Map<String, Integer> LEVEL_BR = Map.of(
            "standard", 128000,
            "higher", 192000,
            "exhigh", 320000,
            "lossless", 999000,
            "hires", 999000);

    private final NeteaseClient neteaseClient;
    private final SiteSettingMapper siteSettingMapper;
    private final MusicLikedSongMapper musicLikedSongMapper;

    private final Map<String, QrSession> qrSessions = new ConcurrentHashMap<>();
    private final Map<String, CachedUrl> urlCache = new ConcurrentHashMap<>();

    private record QrSession(String cookie, Instant expiresAt) {
    }

    private record CachedUrl(MusicSongUrlVO vo, Instant expiresAt) {
    }

    @Override
    public MusicQrVO startQrLogin() {
        qrSessions.values().removeIf(session -> session.expiresAt().isBefore(Instant.now()));
        NeteaseClient.Response response = neteaseClient.post("/api/login/qrcode/unikey", Map.of("type", 3), "");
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
        NeteaseClient.Response response = neteaseClient.post("/api/login/qrcode/client/login",
                Map.of("key", key, "type", 3), session.cookie());
        JSONObject body = response.body();
        int code = body.getInt("code", 800);
        String merged = NeteaseClient.mergeCookies(session.cookie(), response.cookieString());
        if (code == 803) {
            qrSessions.remove(key);
            if (StringUtils.hasText(body.getStr("cookie"))) {
                merged = NeteaseClient.mergeCookies(merged, body.getStr("cookie"));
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
        saveSetting(ACCOUNT_KEY, "");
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
        NeteaseClient.Response likeResponse = neteaseClient.post("/api/song/like/get", Map.of("uid", uid), cookie);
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
            NeteaseClient.Response detailResponse = neteaseClient.post("/api/v3/song/detail", Map.of("c", c), cookie);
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
    public MusicLikedSongVO frontSong() {
        SiteSetting setting = selectSetting(FRONT_SONG_KEY);
        if (setting == null || !StringUtils.hasText(setting.getSettingValue())) {
            return null;
        }
        try {
            MusicLikedSong song = musicLikedSongMapper.selectById(Long.parseLong(setting.getSettingValue().trim()));
            return song == null ? null : MusicLikedSongVO.of(song);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public MusicLikedSongVO setFrontSong(Long songId) {
        if (songId == null) {
            throw new BizException(400, "请选择要展示的歌曲");
        }
        MusicLikedSong song = musicLikedSongMapper.selectById(songId);
        if (song == null) {
            throw new BizException(400, "该歌曲不在喜欢列表中，请先同步喜欢列表");
        }
        saveSetting(FRONT_SONG_KEY, String.valueOf(songId));
        return MusicLikedSongVO.of(song);
    }

    @Override
    public void clearFrontSong() {
        saveSetting(FRONT_SONG_KEY, "");
    }

    @Override
    public List<MusicLikedSongVO> likedSongs() {
        LambdaQueryWrapper<MusicLikedSong> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(MusicLikedSong::getPosition).last("LIMIT 1000");
        return musicLikedSongMapper.selectList(wrapper).stream().map(MusicLikedSongVO::of).toList();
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

    @Override
    public MusicSongUrlVO songUrl(Long id, String level) {
        JSONObject session = loadSession();
        if (session == null) {
            throw new BizException(400, "请先扫码登录网易云账号");
        }
        String requested = normalizeLevel(level);
        String cacheKey = id + ":" + requested;
        CachedUrl cached = urlCache.get(cacheKey);
        if (cached != null && cached.expiresAt().isAfter(Instant.now())) {
            return cached.vo();
        }
        String cookie = session.getStr("cookie", "");
        for (String tryLevel : levelChain(requested)) {
            MusicSongUrlVO vo = fetchSongUrl(id, tryLevel, cookie);
            if (vo != null) {
                urlCache.put(cacheKey, new CachedUrl(vo, Instant.now().plusSeconds(URL_CACHE_SECONDS)));
                return vo;
            }
        }
        throw new BizException(400, "该歌曲暂不可播放（可能为会员专享或无版权）");
    }

    @Override
    public MusicLyricVO lyric(Long id) {
        JSONObject session = loadSession();
        if (session == null) {
            throw new BizException(400, "请先扫码登录网易云账号");
        }
        NeteaseClient.Response response = neteaseClient.eapiPost("/api/song/lyric",
                Map.of("id", id, "tv", -1, "lv", -1, "rv", -1, "kv", -1, "_nmclfl", 1),
                session.getStr("cookie", ""));
        JSONObject body = response.body();
        int code = body.getInt("code", -1);
        if (code != 200) {
            throw new BizException(502, "获取歌词失败（" + code + "），请稍后重试");
        }
        JSONObject lrc = body.getJSONObject("lrc");
        String lyricText = lrc == null ? "" : lrc.getStr("lyric", "");
        if (!StringUtils.hasText(lyricText)) {
            return new MusicLyricVO(false, List.of());
        }
        JSONObject tlyric = body.getJSONObject("tlyric");
        Map<Long, String> translations = parseLrc(tlyric == null ? "" : tlyric.getStr("lyric", "")).stream()
                .filter(line -> StringUtils.hasText(line.text()))
                .collect(Collectors.toMap(MusicLyricLineVO::time, MusicLyricLineVO::text, (first, second) -> first));
        List<MusicLyricLineVO> lines = parseLrc(lyricText).stream()
                .map(line -> new MusicLyricLineVO(line.time(), line.text(), translations.get(line.time())))
                .toList();
        return new MusicLyricVO(!lines.isEmpty(), lines);
    }

    private MusicSongUrlVO fetchSongUrl(Long id, String level, String cookie) {
        // v1（eapi）接口会被网易云风控 -460，这里用旧版 weapi 接口按码率取地址
        int br = LEVEL_BR.getOrDefault(level, 320000);
        NeteaseClient.Response response = neteaseClient.post("/api/song/enhance/player/url",
                Map.of("ids", "[\"" + id + "\"]", "br", br), cookie);
        JSONObject body = response.body();
        int code = body.getInt("code", -1);
        if (code == 301 || code == 401) {
            throw new BizException(400, "网易云登录已失效，请重新扫码登录");
        }
        JSONArray data = body.getJSONArray("data");
        if (data == null || data.isEmpty()) {
            if (code != 200) {
                throw new BizException(502, "获取播放地址失败（" + code + "），请稍后重试");
            }
            return null;
        }
        JSONObject item = data.getJSONObject(0);
        String url = item.getStr("url");
        if (!StringUtils.hasText(url)) {
            if (Integer.valueOf(1).equals(item.getInt("fee"))) {
                throw new BizException(400, "该歌曲为会员专享，当前网易云账号暂时无法播放");
            }
            return null;
        }
        // 站点可能以 https 访问（外网隧道），音频地址强制 https 避免混合内容拦截
        url = url.replaceFirst("^http://", "https://");
        boolean trial = item.get("freeTrialInfo") != null && !item.isNull("freeTrialInfo");
        return new MusicSongUrlVO(url,
                item.getInt("br", br),
                item.getLong("size", 0L),
                item.getStr("type", "mp3"),
                item.getStr("level", level),
                item.getInt("fee", 0),
                trial);
    }

    private static String normalizeLevel(String level) {
        if (!StringUtils.hasText(level)) {
            return "exhigh";
        }
        String value = level.trim().toLowerCase();
        return switch (value) {
            case "standard", "higher", "exhigh", "lossless", "hires" -> value;
            default -> "exhigh";
        };
    }

    private static List<String> levelChain(String level) {
        LinkedHashSet<String> chain = new LinkedHashSet<>();
        chain.add(level);
        chain.add("exhigh");
        chain.add("higher");
        chain.add("standard");
        return new ArrayList<>(chain);
    }

    private static List<MusicLyricLineVO> parseLrc(String text) {
        List<MusicLyricLineVO> lines = new ArrayList<>();
        if (!StringUtils.hasText(text)) {
            return lines;
        }
        for (String raw : text.split("\\R")) {
            String content = LRC_TAG.matcher(raw).replaceAll("").trim();
            Matcher matcher = LRC_TAG.matcher(raw);
            while (matcher.find()) {
                long minute = Long.parseLong(matcher.group(1));
                long second = Long.parseLong(matcher.group(2));
                String fraction = matcher.group(3);
                long millis = fraction == null ? 0 : Long.parseLong((fraction + "00").substring(0, 3));
                lines.add(new MusicLyricLineVO((minute * 60 + second) * 1000 + millis, content, null));
            }
        }
        lines.sort(Comparator.comparingLong(MusicLyricLineVO::time));
        return lines;
    }

    private JSONObject fetchLoginStatus(String cookie) {
        NeteaseClient.Response response = neteaseClient.post("/api/w/nuser/account/get", Map.of(), cookie);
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
        saveSetting(ACCOUNT_KEY, session.toString());
    }

    private void saveSetting(String key, String value) {
        SiteSetting setting = selectSetting(key);
        if (setting == null) {
            setting = new SiteSetting();
            setting.setSettingKey(key);
            setting.setSettingValue(value);
            siteSettingMapper.insert(setting);
        } else {
            setting.setSettingValue(value);
            siteSettingMapper.updateById(setting);
        }
    }

    private JSONObject loadSession() {
        SiteSetting setting = selectSetting(ACCOUNT_KEY);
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

    private SiteSetting selectSetting(String key) {
        return siteSettingMapper.selectOne(new LambdaQueryWrapper<SiteSetting>()
                .eq(SiteSetting::getSettingKey, key));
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
