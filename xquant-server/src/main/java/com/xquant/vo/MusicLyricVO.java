package com.xquant.vo;

import java.util.List;

public record MusicLyricVO(
        boolean hasLyric,
        List<MusicLyricLineVO> lines
) {
}
