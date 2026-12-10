package com.xquant.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("project")
public class Project {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String summary;

    private String description;

    private String coverUrl;

    private String projectUrl;

    private String repoUrl;

    /** 技术栈，逗号分隔 */
    private String techStack;

    private String category;

    private Integer year;

    /** 1 主推, 0 普通 */
    private Integer featured;

    /** 排序值（升序，越小越靠前） */
    private Integer sort;

    /** 1 展示, 0 隐藏 */
    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
