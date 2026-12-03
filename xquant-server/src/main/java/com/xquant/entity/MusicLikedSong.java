package com.xquant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("music_liked_song")
public class MusicLikedSong {

    @TableId(type = IdType.INPUT)
    private Long songId;

    private String name;

    private String artists;

    private String album;

    private String coverUrl;

    private Integer duration;

    private Integer fee;

    private Integer position;

    private LocalDateTime syncedAt;
}
