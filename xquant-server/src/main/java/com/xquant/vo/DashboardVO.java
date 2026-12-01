package com.xquant.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class DashboardVO {

    private Long articleCount;

    private Long draftCount;

    private Long commentCount;

    private Long userCount;

    private Long totalViews;

    private Trend trend;

    private List<CategoryDist> categoryDist;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Trend {

        private List<String> dates;

        private List<Long> articles;

        private List<Long> comments;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryDist {

        private String name;

        private Long cnt;
    }
}
