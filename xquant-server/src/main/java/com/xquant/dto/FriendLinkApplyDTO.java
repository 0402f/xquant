package com.xquant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FriendLinkApplyDTO(
        @NotBlank(message = "站点名称不能为空")
        @Size(max = 50, message = "站点名称最多 50 个字符")
        String name,

        @NotBlank(message = "站点地址不能为空")
        @Size(max = 500, message = "站点地址过长")
        String url,

        @Size(max = 500, message = "图标地址过长")
        String logoUrl,

        @Size(max = 200, message = "介绍最多 200 个字符")
        String description,

        @Size(max = 100, message = "联系方式最多 100 个字符")
        String contact
) {
}
