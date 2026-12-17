package com.xquant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xquant.common.exception.BizException;
import com.xquant.dto.CategoryDTO;
import com.xquant.entity.Article;
import com.xquant.entity.Category;
import com.xquant.mapper.ArticleMapper;
import com.xquant.mapper.CategoryMapper;
import com.xquant.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final ArticleMapper articleMapper;

    @Override
    public List<Category> list() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSort));
    }

    @Override
    public void save(CategoryDTO dto) {
        checkNameUnique(dto.name(), null);
        Category category = new Category();
        category.setName(dto.name());
        category.setIconUrl(checkIconUrl(dto.iconUrl()));
        category.setSort(dto.sort() == null ? 0 : dto.sort());
        categoryMapper.insert(category);
    }

    @Override
    public void update(Long id, CategoryDTO dto) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BizException(404, "分类不存在");
        }
        checkNameUnique(dto.name(), id);
        category.setName(dto.name());
        category.setIconUrl(checkIconUrl(dto.iconUrl()));
        category.setSort(dto.sort() == null ? 0 : dto.sort());
        categoryMapper.updateById(category);
    }

    @Override
    public void delete(Long id) {
        Long count = articleMapper.selectCount(new LambdaQueryWrapper<Article>()
                .eq(Article::getCategoryId, id));
        if (count != null && count > 0) {
            throw new BizException(400, "该分类下存在文章，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    private void checkNameUnique(String name, Long excludeId) {
        if (!StringUtils.hasText(name)) {
            throw new BizException(400, "分类名称不能为空");
        }
        Long count = categoryMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name)
                .ne(excludeId != null, Category::getId, excludeId));
        if (count != null && count > 0) {
            throw new BizException(400, "分类名称已存在");
        }
    }

    private String checkIconUrl(String value) {
        String url = value == null ? "" : value.trim();
        if (!url.isEmpty() && !(url.startsWith("http://") || url.startsWith("https://"))) {
            throw new BizException(400, "图标地址必须以 http(s):// 开头");
        }
        return url;
    }
}
