package com.xquant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleSaveDTO(
        @NotBlank(message = "标题不能为空")
        @Size(max = 200, message = "标题最长 200 个字符")
        String title,

        @Size(max = 500, message = "摘要最长 500 个字符")
        String summary,

        @NotBlank(message = "正文不能为空")
        String content,

        @Size(max = 255, message = "封面地址过长")
        String coverUrl,

        @NotNull(message = "请选择分类")
        Long categoryId,

        Integer status,

        Integer isTop,

        List<Long> tagIds,

        LocalDateTime publishedAt
) {
}
