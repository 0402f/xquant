package com.xquant.vo;

/**
 * 一行歌词：time 为起始毫秒，translation 为中文翻译（可能为空）。
 */
public record MusicLyricLineVO(
        long time,
        String text,
        String translation
) {
}
