package com.xquant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record GalleryPhotoSaveDTO(
        @Size(max = 120, message = "标题最长 120 个字符")
        String title,

        @Size(max = 500, message = "描述最长 500 个字符")
        String description,

        @Size(max = 120, message = "地点最长 120 个字符")
        String location,

        LocalDate shotDate,

        @NotBlank(message = "图片地址不能为空")
        @Size(max = 500, message = "图片地址过长")
        String imageUrl,

        @Size(max = 500, message = "视频地址过长")
        String videoUrl,

        Integer status
) {
}
