package com.xquant.service;

import com.xquant.dto.CategoryDTO;
import com.xquant.entity.Category;

import java.util.List;

public interface CategoryService {

    List<Category> list();

    void save(CategoryDTO dto);

    void update(Long id, CategoryDTO dto);

    void delete(Long id);
}
