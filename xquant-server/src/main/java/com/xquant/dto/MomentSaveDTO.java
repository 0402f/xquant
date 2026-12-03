package com.xquant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record MomentSaveDTO(
        @NotBlank(message = "内容不能为空")
        @Size(max = 1000, message = "内容最长 1000 个字符")
        String content,

        List<String> images
) {
}
