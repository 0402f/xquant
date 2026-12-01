package com.xquant.vo;

import lombok.Data;

@Data
public class HeroSettingVO {

    /** 背景类型: default 默认渐变 / color 纯色 / image 图片 / video 视频 */
    private String type = "default";

    /** 纯色背景色，格式 #RRGGBB */
    private String color = "";

    private String imageUrl = "";

    private String videoUrl = "";
}
