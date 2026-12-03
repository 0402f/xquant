package com.xquant.vo;

import cn.hutool.json.JSONUtil;
import com.xquant.entity.Moment;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

public record MomentVO(Long id, String content, List<String> images, LocalDateTime createdAt) {

    public static MomentVO of(Moment moment) {
        List<String> images = StringUtils.hasText(moment.getImages())
                ? JSONUtil.toList(moment.getImages(), String.class)
                : List.of();
        return new MomentVO(moment.getId(), moment.getContent(), images, moment.getCreatedAt());
    }
}
