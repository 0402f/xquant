package com.xquant.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("friend_link_apply")
public class FriendLinkApply {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String url;

    private String logoUrl;

    private String description;

    /** 联系方式，仅后台可见 */
    private String contact;

    /** 0 待审核, 1 已通过, 2 已拒绝 */
    private Integer status;

    private LocalDateTime reviewedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
