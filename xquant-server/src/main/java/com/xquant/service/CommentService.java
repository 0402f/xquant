package com.xquant.service;

import com.xquant.common.result.PageResult;
import com.xquant.dto.CommentAddDTO;
import com.xquant.entity.Comment;

import java.util.List;

public interface CommentService {

    List<Comment> publicTree(Long articleId);

    void add(Long articleId, Long userId, CommentAddDTO dto);

    PageResult<Comment> adminPage(long page, long size, Integer status, Long articleId);

    void updateStatus(Long id, Integer status);

    void delete(Long id);
}
