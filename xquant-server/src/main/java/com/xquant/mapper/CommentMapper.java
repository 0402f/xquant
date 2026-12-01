package com.xquant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xquant.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT DATE(created_at) AS d, COUNT(*) AS c FROM comment " +
            "WHERE deleted = 0 AND status = 1 AND created_at >= #{start} " +
            "GROUP BY DATE(created_at)")
    List<Map<String, Object>> countByDay(@Param("start") LocalDateTime start);
}
