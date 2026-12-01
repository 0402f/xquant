package com.xquant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xquant.common.exception.BizException;
import com.xquant.common.result.PageResult;
import com.xquant.dto.CommentAddDTO;
import com.xquant.entity.Article;
import com.xquant.entity.Comment;
import com.xquant.entity.SysUser;
import com.xquant.mapper.ArticleMapper;
import com.xquant.mapper.CommentMapper;
import com.xquant.mapper.SysUserMapper;
import com.xquant.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final SysUserMapper userMapper;
    private final ArticleMapper articleMapper;

    @Override
    public List<Comment> publicTree(Long articleId) {
        List<Comment> comments = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getArticleId, articleId)
                .eq(Comment::getStatus, 1)
                .orderByAsc(Comment::getCreatedAt));
        enrichUsers(comments);
        return buildTree(comments);
    }

    @Override
    public void add(Long articleId, Long userId, CommentAddDTO dto) {
        Article article = articleMapper.selectById(articleId);
        if (article == null || !Integer.valueOf(1).equals(article.getStatus())) {
            throw new BizException(404, "文章不存在或未发布");
        }
        if (dto.parentId() != null && dto.parentId() != 0) {
            Comment parent = commentMapper.selectById(dto.parentId());
            if (parent == null || !parent.getArticleId().equals(articleId)) {
                throw new BizException(400, "回复的评论不存在");
            }
        }
        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setUserId(userId);
        comment.setParentId(dto.parentId() == null ? 0L : dto.parentId());
        comment.setContent(dto.content());
        comment.setStatus(0);
        commentMapper.insert(comment);
    }

    @Override
    public PageResult<Comment> adminPage(long page, long size, Integer status, Long articleId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Comment::getStatus, status);
        }
        if (articleId != null) {
            wrapper.eq(Comment::getArticleId, articleId);
        }
        wrapper.orderByDesc(Comment::getCreatedAt);
        Page<Comment> result = commentMapper.selectPage(new Page<>(page, size), wrapper);
        enrichUsers(result.getRecords());
        enrichArticleTitles(result.getRecords());
        return PageResult.of(result);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Comment update = new Comment();
        update.setId(id);
        update.setStatus(status);
        commentMapper.updateById(update);
    }

    @Override
    public void delete(Long id) {
        commentMapper.deleteById(id);
    }

    private List<Comment> buildTree(List<Comment> comments) {
        Map<Long, Comment> map = comments.stream()
                .collect(Collectors.toMap(Comment::getId, c -> c));
        List<Comment> roots = new ArrayList<>();
        for (Comment comment : comments) {
            if (comment.getParentId() == null || comment.getParentId() == 0) {
                roots.add(comment);
            } else {
                Comment parent = map.get(comment.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(comment);
                } else {
                    roots.add(comment);
                }
            }
        }
        return roots;
    }

    private void enrichUsers(List<Comment> comments) {
        Set<Long> userIds = comments.stream()
                .map(Comment::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return;
        }
        Map<Long, SysUser> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));
        for (Comment comment : comments) {
            SysUser user = userMap.get(comment.getUserId());
            if (user != null) {
                comment.setNickname(user.getNickname());
                comment.setAvatar(user.getAvatar());
            }
        }
    }

    private void enrichArticleTitles(List<Comment> comments) {
        Set<Long> articleIds = comments.stream()
                .map(Comment::getArticleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (articleIds.isEmpty()) {
            return;
        }
        Map<Long, String> titleMap = articleMapper.selectBatchIds(articleIds).stream()
                .collect(Collectors.toMap(Article::getId, Article::getTitle));
        for (Comment comment : comments) {
            comment.setArticleTitle(titleMap.get(comment.getArticleId()));
        }
    }
}
