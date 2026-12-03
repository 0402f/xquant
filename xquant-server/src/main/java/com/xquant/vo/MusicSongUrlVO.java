package com.xquant.vo;

/**
 * 歌曲播放地址：trial 表示仅能试听片段，level 为网易云实际返回的音质档位。
 */
public record MusicSongUrlVO(
        String url,
        int br,
        long size,
        String type,
        String level,
        Integer fee,
        boolean trial
) {
}
