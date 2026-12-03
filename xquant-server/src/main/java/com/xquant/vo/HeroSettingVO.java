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

    /** 小字眉标，留空时前台使用默认文案 */
    private String eyebrow = "RIDGE · 知识山脊";

    /** 主标题，留空时前台使用默认文案 */
    private String title = "记录技术与思考";

    /** 副标语，留空时前台使用默认文案 */
    private String slogan = "在知识山脊上，持续前行";
}
