package com.xquant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xquant.common.exception.BizException;
import com.xquant.common.result.PageResult;
import com.xquant.dto.ArticleSaveDTO;
import com.xquant.entity.Article;
import com.xquant.entity.ArticleTag;
import com.xquant.entity.Tag;
import com.xquant.mapper.ArticleMapper;
import com.xquant.mapper.ArticleTagMapper;
import com.xquant.mapper.TagMapper;
import com.xquant.service.ArticleService;
import com.xquant.vo.ArticleDetailVO;
import com.xquant.vo.ArticleEditVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final ArticleTagMapper articleTagMapper;
    private final TagMapper tagMapper;

    @Override
    public PageResult<Article> pagePublic(long page, long size, Long categoryId, Long tagId, String keyword) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Article.class, field -> !"content".equals(field.getProperty()));
        wrapper.eq(Article::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }
        if (tagId != null) {
            wrapper.inSql(Article::getId, "SELECT article_id FROM article_tag WHERE tag_id = " + tagId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                    .or().like(Article::getSummary, keyword));
        }
        wrapper.orderByDesc(Article::getIsTop).orderByDesc(Article::getPublishedAt);
        return PageResult.of(articleMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @Override
    public ArticleDetailVO detail(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null || !Integer.valueOf(1).equals(article.getStatus())) {
            throw new BizException(404, "文章不存在");
        }
        articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                .eq(Article::getId, id)
                .setSql("view_count = view_count + 1"));
        article.setViewCount(article.getViewCount() == null ? 1 : article.getViewCount() + 1);
        LocalDateTime anchor = article.getPublishedAt() != null ? article.getPublishedAt() : article.getCreatedAt();
        Article prev = neighbor(id, anchor, true);
        Article next = neighbor(id, anchor, false);
        return new ArticleDetailVO(article, listTags(id), prev, next);
    }

    private Article neighbor(Long id, LocalDateTime anchor, boolean newer) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Article.class, field -> !"content".equals(field.getProperty()));
        wrapper.eq(Article::getStatus, 1);
        wrapper.apply(newer
                ? "(COALESCE(published_at, created_at), id) > ({0}, {1})"
                : "(COALESCE(published_at, created_at), id) < ({0}, {1})", anchor, id);
        wrapper.last(newer
                ? "ORDER BY COALESCE(published_at, created_at) ASC, id ASC LIMIT 1"
                : "ORDER BY COALESCE(published_at, created_at) DESC, id DESC LIMIT 1");
        return articleMapper.selectOne(wrapper);
    }

    @Override
    public PageResult<Article> pageAdmin(long page, long size, Integer status, String keyword) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Article.class, field -> !"content".equals(field.getProperty()));
        if (status != null) {
            wrapper.eq(Article::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Article::getTitle, keyword);
        }
        wrapper.orderByDesc(Article::getCreatedAt);
        return PageResult.of(articleMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @Override
    public ArticleEditVO adminDetail(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BizException(404, "文章不存在");
        }
        List<Long> tagIds = articleTagMapper.selectList(new LambdaQueryWrapper<ArticleTag>()
                        .eq(ArticleTag::getArticleId, id))
                .stream().map(ArticleTag::getTagId).toList();
        return new ArticleEditVO(article, tagIds);
    }

    @Override
    @Transactional
    public Long save(Long id, ArticleSaveDTO dto, Long authorId) {
        Article article;
        if (id == null) {
            article = new Article();
            article.setAuthorId(authorId);
            article.setViewCount(0);
            fill(article, dto);
            if (article.getStatus() == null) {
                article.setStatus(0);
            }
            if (dto.publishedAt() != null) {
                article.setPublishedAt(dto.publishedAt());
            } else if (Integer.valueOf(1).equals(article.getStatus())) {
                article.setPublishedAt(LocalDateTime.now());
            }
            articleMapper.insert(article);
            id = article.getId();
        } else {
            article = articleMapper.selectById(id);
            if (article == null) {
                throw new BizException(404, "文章不存在");
            }
            fill(article, dto);
            if (dto.publishedAt() != null) {
                article.setPublishedAt(dto.publishedAt());
            } else if (article.getPublishedAt() == null && Integer.valueOf(1).equals(article.getStatus())) {
                article.setPublishedAt(LocalDateTime.now());
            }
            articleMapper.updateById(article);
        }
        articleTagMapper.delete(new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getArticleId, id));
        if (dto.tagIds() != null) {
            for (Long tagId : dto.tagIds()) {
                ArticleTag link = new ArticleTag();
                link.setArticleId(id);
                link.setTagId(tagId);
                articleTagMapper.insert(link);
            }
        }
        return id;
    }

    @Override
    public void updateStatus(Long id, Integer status, Integer isTop) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BizException(404, "文章不存在");
        }
        Article update = new Article();
        update.setId(id);
        update.setStatus(status);
        update.setIsTop(isTop);
        if (Integer.valueOf(1).equals(status) && article.getPublishedAt() == null) {
            update.setPublishedAt(LocalDateTime.now());
        }
        articleMapper.updateById(update);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        articleMapper.deleteById(id);
        articleTagMapper.delete(new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getArticleId, id));
    }

    private void fill(Article article, ArticleSaveDTO dto) {
        article.setTitle(dto.title());
        article.setSummary(dto.summary());
        article.setContent(dto.content());
        article.setCoverUrl(dto.coverUrl());
        article.setCategoryId(dto.categoryId());
        if (dto.status() != null) {
            article.setStatus(dto.status());
        }
        if (dto.isTop() != null) {
            article.setIsTop(dto.isTop());
        } else if (article.getIsTop() == null) {
            article.setIsTop(0);
        }
    }

    private List<Tag> listTags(Long articleId) {
        List<Long> tagIds = articleTagMapper.selectList(new LambdaQueryWrapper<ArticleTag>()
                        .eq(ArticleTag::getArticleId, articleId))
                .stream().map(ArticleTag::getTagId).toList();
        return tagIds.isEmpty() ? List.of() : tagMapper.selectBatchIds(tagIds);
    }
}
