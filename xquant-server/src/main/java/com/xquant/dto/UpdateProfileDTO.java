package com.xquant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateProfileDTO(
        @Size(max = 50, message = "昵称最长 50 个字符")
        String nickname,

        @Size(max = 255, message = "头像地址过长")
        String avatar,

        @Email(message = "邮箱格式不正确")
        @Size(max = 100, message = "邮箱过长")
        String email
) {
}
