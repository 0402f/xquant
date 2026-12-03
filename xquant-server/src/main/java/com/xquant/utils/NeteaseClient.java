package com.xquant.utils;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xquant.common.exception.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 网易云音乐客户端：同时支持 weapi（登录/歌单，AES-CBC 双次 + RSA 无填充，music.163.com）
 * 与 eapi（播放地址/歌词，AES-ECB + MD5 摘要，interface.music.163.com）。
 * 接口路径沿用 NeteaseCloudMusicApi 的 `/api/xxx` 写法。
 */
@Component
public class NeteaseClient {

    private static final String WEB_BASE = "https://music.163.com";
    private static final String API_BASE = "https://interface.music.163.com";
    private static final String IV = "0102030405060708";
    private static final String PRESET_KEY = "0CoJUm6Qyw8W8jud";
    private static final String EAPI_KEY = "e82ckenh8dichen8";
    private static final String BASE62 = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String WEB_UA = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 "
            + "(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36 Edg/124.0.0.0";
    private static final String API_UA = "NeteaseMusic 9.0.90/5038 (iPhone; iOS 16.2; zh_CN)";
    private static final String NET_EASE_PUBLIC_KEY = """
            MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDgtQn2JZ34ZC28NWYpAUd98iZ37BUrX/aKzmFbt7clFSs6\
            sXqHauqKWqdtLkF2KexO40H1YTX8z2lSgBBOAxLsvaklV8k4cBFK9snQXE9/DDaFt6Rr7iVZMldczhC0JNg\
            Tz+SHXT6CBHuX3e9SdB1Ua44oncaTWz7OBGLbCiK45wIDAQAB""";
    private static final String DEVICE_ID = UUID.randomUUID().toString().replace("-", "").toUpperCase();
    private static final String WNMCID =
            RandomUtil.randomString("abcdefghijklmnopqrstuvwxyz", 6) + "." + System.currentTimeMillis() + ".01.0";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final PublicKey rsaKey;

    @Value("${xquant.music.real-ip:}")
    private String realIp = "";

    public NeteaseClient() {
        try {
            byte[] der = Base64.decode(NET_EASE_PUBLIC_KEY);
            rsaKey = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
        } catch (Exception e) {
            throw new IllegalStateException("网易云公钥初始化失败", e);
        }
    }

    public record Response(JSONObject body, List<String> cookies) {

        public String cookieString() {
            return String.join("; ", cookies);
        }
    }

    public Response post(String apiPath, Map<String, Object> data, String rawCookie) {
        Map<String, String> cookie = parseCookie(rawCookie);
        cookie.putIfAbsent("os", "pc");
        cookie.putIfAbsent("appver", "3.1.17.204416");
        cookie.putIfAbsent("osver", "Microsoft-Windows-10-Professional-build-19045-64bit");
        cookie.putIfAbsent("channel", "netease");
        cookie.putIfAbsent("deviceId", DEVICE_ID);
        cookie.putIfAbsent("WNMCID", WNMCID);
        cookie.putIfAbsent("WEVNSM", "1.0.0");
        cookie.putIfAbsent("__remember_me", "true");
        cookie.putIfAbsent("ntes_kaola_ad", "1");
        if (!apiPath.contains("login")) {
            cookie.putIfAbsent("NMTID", RandomUtil.randomString("0123456789abcdef", 32));
        }

        Map<String, Object> payload = new LinkedHashMap<>(data);
        payload.put("csrf_token", cookie.getOrDefault("__csrf", ""));

        String secretKey = randomBase62(16);
        String params = aesCbcBase64(aesCbcBase64(JSONUtil.toJsonStr(payload), PRESET_KEY), secretKey);
        String encSecKey = rsaEncryptNoPadding(new StringBuilder(secretKey).reverse().toString());
        String form = "params=" + URLEncoder.encode(params, StandardCharsets.UTF_8)
                + "&encSecKey=" + URLEncoder.encode(encSecKey, StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder(URI.create(WEB_BASE + "/weapi/" + apiPath.substring(5)))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("User-Agent", WEB_UA)
                .header("Referer", WEB_BASE)
                .header("X-Real-IP", realIp)
                .header("X-Forwarded-For", realIp)
                .header("Cookie", cookieHeader(cookie))
                .POST(HttpRequest.BodyPublishers.ofString(form, StandardCharsets.UTF_8))
                .build();
        return send(request);
    }

    public Response eapiPost(String apiPath, Map<String, Object> data, String rawCookie) {
        Map<String, String> stored = parseCookie(rawCookie);
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("osver", "Microsoft-Windows-10-Professional-build-19045-64bit");
        header.put("deviceId", DEVICE_ID);
        header.put("os", "pc");
        header.put("appver", "3.1.17.204416");
        header.put("versioncode", "140");
        header.put("mobilename", "");
        header.put("buildver", String.valueOf(System.currentTimeMillis() / 1000));
        header.put("resolution", "1920x1080");
        header.put("__csrf", stored.getOrDefault("__csrf", ""));
        header.put("channel", "netease");
        header.put("requestId", System.currentTimeMillis() + "_" + String.format("%04d", RandomUtil.randomInt(10000)));
        if (stored.containsKey("MUSIC_U")) {
            header.put("MUSIC_U", stored.get("MUSIC_U"));
        }
        if (stored.containsKey("MUSIC_A")) {
            header.put("MUSIC_A", stored.get("MUSIC_A"));
        }

        Map<String, Object> payload = new LinkedHashMap<>(data);
        payload.put("header", header);
        String text = JSONUtil.toJsonStr(payload);
        String digest = DigestUtil.md5Hex("nobody" + apiPath + "use" + text + "md5forencrypt");
        String message = apiPath + "-36cd479b6b5-" + text + "-36cd479b6b5-" + digest;
        String form = "params=" + URLEncoder.encode(aesEcbHex(message), StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder(URI.create(API_BASE + "/eapi/" + apiPath.substring(5)))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("User-Agent", API_UA)
                .header("X-Real-IP", realIp)
                .header("X-Forwarded-For", realIp)
                .header("Cookie", encodeCookieHeader(header))
                .POST(HttpRequest.BodyPublishers.ofString(form, StandardCharsets.UTF_8))
                .build();
        return send(request);
    }

    private Response send(HttpRequest request) {
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JSONObject body = JSONUtil.parseObj(response.body());
            List<String> cookies = response.headers().allValues("set-cookie").stream()
                    .map(value -> value.split(";", 2)[0].trim())
                    .filter(value -> value.contains("="))
                    .toList();
            return new Response(body, cookies);
        } catch (BizException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException(502, "网易云服务请求被中断，请稍后重试");
        } catch (Exception e) {
            throw new BizException(502, "网易云服务暂不可用，请稍后重试");
        }
    }

    public static String mergeCookies(String... cookieStrings) {
        Map<String, String> merged = new LinkedHashMap<>();
        for (String raw : cookieStrings) {
            merged.putAll(parseCookie(raw));
        }
        StringBuilder sb = new StringBuilder();
        merged.forEach((key, value) -> {
            if (!sb.isEmpty()) {
                sb.append("; ");
            }
            sb.append(key).append('=').append(value);
        });
        return sb.toString();
    }

    private static Map<String, String> parseCookie(String raw) {
        Map<String, String> map = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return map;
        }
        for (String part : raw.split(";")) {
            int idx = part.indexOf('=');
            if (idx > 0) {
                map.put(part.substring(0, idx).trim(), part.substring(idx + 1).trim());
            }
        }
        return map;
    }

    private static String cookieHeader(Map<String, String> cookie) {
        StringBuilder sb = new StringBuilder();
        cookie.forEach((key, value) -> {
            if (!sb.isEmpty()) {
                sb.append("; ");
            }
            sb.append(key).append('=').append(value);
        });
        return sb.toString();
    }

    /** eapi 的 Cookie 头按 encodeURIComponent 语义编码取值 */
    private static String encodeCookieHeader(Map<String, Object> cookie) {
        StringBuilder sb = new StringBuilder();
        cookie.forEach((key, value) -> {
            if (!sb.isEmpty()) {
                sb.append("; ");
            }
            sb.append(key).append('=')
                    .append(URLEncoder.encode(String.valueOf(value), StandardCharsets.UTF_8).replace("+", "%20"));
        });
        return sb.toString();
    }

    private static String randomBase62(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(BASE62.charAt(RandomUtil.randomInt(BASE62.length())));
        }
        return sb.toString();
    }

    private static String aesCbcBase64(String text, String key) {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES"),
                    new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8)));
            return Base64.encode(cipher.doFinal(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("weapi AES 加密失败", e);
        }
    }

    private static String aesEcbHex(String text) {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(EAPI_KEY.getBytes(StandardCharsets.UTF_8), "AES"));
            return HexUtil.encodeHexStr(cipher.doFinal(text.getBytes(StandardCharsets.UTF_8))).toUpperCase();
        } catch (Exception e) {
            throw new IllegalStateException("eapi AES 加密失败", e);
        }
    }

    private String rsaEncryptNoPadding(String text) {
        try {
            byte[] raw = text.getBytes(StandardCharsets.UTF_8);
            byte[] padded = new byte[128];
            System.arraycopy(raw, 0, padded, 128 - raw.length, raw.length);
            Cipher cipher = Cipher.getInstance("RSA/ECB/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, rsaKey);
            return HexUtil.encodeHexStr(cipher.doFinal(padded));
        } catch (Exception e) {
            throw new IllegalStateException("weapi RSA 加密失败", e);
        }
    }
}
