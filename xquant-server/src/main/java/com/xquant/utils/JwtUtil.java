package com.xquant.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.JWTValidator;
import cn.hutool.jwt.RegisteredPayload;
import com.xquant.common.context.LoginUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${xquant.jwt.secret}")
    private String secret;

    @Value("${xquant.jwt.expire-days:7}")
    private int expireDays;

    public String create(LoginUser user) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("uid", user.id());
        payload.put("username", user.username());
        payload.put("role", user.role());
        Date now = new Date();
        payload.put(RegisteredPayload.ISSUED_AT, now);
        payload.put(RegisteredPayload.EXPIRES_AT, DateUtil.offsetDay(now, expireDays));
        return JWTUtil.createToken(payload, secret.getBytes(StandardCharsets.UTF_8));
    }

    public LoginUser parse(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            JWTValidator.of(jwt).validateDate(DateUtil.date());
            Map<String, Object> payloads = jwt.getPayloads();
            return new LoginUser(
                    ((Number) payloads.get("uid")).longValue(),
                    (String) payloads.get("username"),
                    (String) payloads.get("role"));
        } catch (Exception e) {
            return null;
        }
    }
}
