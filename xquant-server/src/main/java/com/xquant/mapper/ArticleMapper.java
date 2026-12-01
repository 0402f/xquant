package com.xquant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xquant.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    @Select("SELECT IFNULL(SUM(view_count), 0) FROM article WHERE deleted = 0")
    Long sumViews();

    @Select("SELECT DATE(created_at) AS d, COUNT(*) AS c FROM article " +
            "WHERE deleted = 0 AND status = 1 AND created_at >= #{start} " +
            "GROUP BY DATE(created_at)")
    List<Map<String, Object>> countPublishedByDay(@Param("start") LocalDateTime start);
}
