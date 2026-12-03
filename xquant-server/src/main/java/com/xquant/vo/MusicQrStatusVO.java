package com.xquant.vo;

/**
 * 扫码状态：800 已过期 / 801 等待扫码 / 802 已扫码待确认 / 803 登录成功。
 */
public record MusicQrStatusVO(int code, boolean loggedIn, MusicAccountVO account) {
}
