package com.xquant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xquant.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    @Select("SELECT c.name AS name, COUNT(a.id) AS cnt FROM category c " +
            "LEFT JOIN article a ON a.category_id = c.id AND a.deleted = 0 AND a.status = 1 " +
            "WHERE c.deleted = 0 GROUP BY c.id, c.name ORDER BY cnt DESC")
    List<Map<String, Object>> distribution();
}
