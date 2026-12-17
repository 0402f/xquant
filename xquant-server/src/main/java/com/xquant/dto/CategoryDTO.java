package com.xquant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryDTO(
        @NotBlank(message = "分类名称不能为空")
        @Size(max = 50, message = "分类名称最长 50 个字符")
        String name,

        @Size(max = 500, message = "图标地址过长")
        String iconUrl,

        Integer sort
) {
}
