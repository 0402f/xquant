package com.xquant.vo;

import java.time.LocalDateTime;

public record MusicSyncVO(int total, LocalDateTime syncedAt) {
}
