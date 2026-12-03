package com.xquant.vo;

import java.time.LocalDateTime;

/**
 * 网易云账号资料（不含 cookie 等敏感信息）。
 */
public record MusicAccountVO(
        boolean loggedIn,
        Long userId,
        String nickname,
        String avatarUrl,
        Integer vipType,
        LocalDateTime syncedAt,
        long likedTotal
) {

    public static MusicAccountVO loggedOut() {
        return new MusicAccountVO(false, null, null, null, null, null, 0);
    }
}
