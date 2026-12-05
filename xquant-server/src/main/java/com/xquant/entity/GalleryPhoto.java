package com.xquant.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("gallery_photo")
public class GalleryPhoto {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String description;

    private String location;

    private LocalDate shotDate;

    private String imageUrl;

    /** Live Photo 动态视频地址（可空） */
    private String videoUrl;

    /** 1 展示, 0 隐藏 */
    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
