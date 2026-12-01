package com.xquant.controller;

import com.xquant.common.context.UserContext;
import com.xquant.common.result.PageResult;
import com.xquant.common.result.R;
import com.xquant.dto.CommentAddDTO;
import com.xquant.entity.Article;
import com.xquant.entity.Comment;
import com.xquant.service.ArticleService;
import com.xquant.service.CommentService;
import com.xquant.vo.ArticleDetailVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;
    private final CommentService commentService;

    @GetMapping
    public R<PageResult<Article>> page(@RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "8") long size,
                                       @RequestParam(required = false) Long categoryId,
                                       @RequestParam(required = false) Long tagId,
                                       @RequestParam(required = false) String keyword) {
        return R.ok(articleService.pagePublic(page, size, categoryId, tagId, keyword));
    }

    @GetMapping("/{id}")
    public R<ArticleDetailVO> detail(@PathVariable Long id) {
        return R.ok(articleService.detail(id));
    }

    @GetMapping("/{id}/comments")
    public R<List<Comment>> comments(@PathVariable Long id) {
        return R.ok(commentService.publicTree(id));
    }

    @PostMapping("/{id}/comments")
    public R<Void> addComment(@PathVariable Long id, @Valid @RequestBody CommentAddDTO dto) {
        commentService.add(id, UserContext.require().id(), dto);
        return R.ok();
    }
}
