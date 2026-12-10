package com.xquant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectSaveDTO(
        @NotBlank(message = "作品名称不能为空")
        @Size(max = 100, message = "作品名称最多 100 个字符")
        String title,

        @Size(max = 300, message = "简介最多 300 个字符")
        String summary,

        @Size(max = 20000, message = "作品档案过长")
        String description,

        @Size(max = 500, message = "封面地址过长")
        String coverUrl,

        @Size(max = 500, message = "在线地址过长")
        String projectUrl,

        @Size(max = 500, message = "源码地址过长")
        String repoUrl,

        @Size(max = 200, message = "技术栈最多 200 个字符")
        String techStack,

        @Size(max = 30, message = "分类最多 30 个字符")
        String category,

        Integer year,

        Integer featured,

        Integer sort,

        Integer status
) {
}
