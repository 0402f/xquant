package com.xquant.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CarouselSettingVO {

    /** 博客页顶部轮播图，最多 8 张 */
    private List<Slide> slides = new ArrayList<>();

    @Data
    public static class Slide {

        /** article=站内文章 / link=外链 / image=纯图片 */
        private String type = "image";

        /** 轮播图片地址（必填） */
        private String imageUrl = "";

        /** 站内文章 ID（type=article 时必填） */
        private Long articleId;

        /** 图上标题（article / link 必填，image 可留空） */
        private String title = "";

        /** 外链地址（type=link 时必填） */
        private String linkUrl = "";
    }
}
