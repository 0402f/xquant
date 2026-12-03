package com.xquant.vo;

/**
 * 扫码登录二维码：key 用于轮询，qrImage 为 data:image/png;base64 内联图片。
 */
public record MusicQrVO(String key, String qrImage, int expiresIn) {
}
