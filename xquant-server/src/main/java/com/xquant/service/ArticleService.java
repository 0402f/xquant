package com.xquant.service;

import com.xquant.common.result.PageResult;
import com.xquant.dto.ArticleSaveDTO;
import com.xquant.entity.Article;
import com.xquant.vo.ArticleDetailVO;
import com.xquant.vo.ArticleEditVO;

public interface ArticleService {

    PageResult<Article> pagePublic(long page, long size, Long categoryId, Long tagId, String keyword);

    ArticleDetailVO detail(Long id);

    PageResult<Article> pageAdmin(long page, long size, Integer status, String keyword);

    ArticleEditVO adminDetail(Long id);

    Long save(Long id, ArticleSaveDTO dto, Long authorId);

    void updateStatus(Long id, Integer status, Integer isTop);

    void delete(Long id);
}
