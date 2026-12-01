package com.xquant.controller.admin;

import com.xquant.common.context.UserContext;
import com.xquant.common.result.PageResult;
import com.xquant.common.result.R;
import com.xquant.dto.ArticleSaveDTO;
import com.xquant.entity.Article;
import com.xquant.service.ArticleService;
import com.xquant.vo.ArticleEditVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
public class AdminArticleController {

    private final ArticleService articleService;

    @GetMapping
    public R<PageResult<Article>> page(@RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "10") long size,
                                       @RequestParam(required = false) Integer status,
                                       @RequestParam(required = false) String keyword) {
        return R.ok(articleService.pageAdmin(page, size, status, keyword));
    }

    @GetMapping("/{id}")
    public R<ArticleEditVO> detail(@PathVariable Long id) {
        return R.ok(articleService.adminDetail(id));
    }

    @PostMapping
    public R<Long> create(@Valid @RequestBody ArticleSaveDTO dto) {
        return R.ok(articleService.save(null, dto, UserContext.require().id()));
    }

    @PutMapping("/{id}")
    public R<Long> update(@PathVariable Long id, @Valid @RequestBody ArticleSaveDTO dto) {
        return R.ok(articleService.save(id, dto, UserContext.require().id()));
    }

    @PatchMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id,
                                @RequestParam(required = false) Integer status,
                                @RequestParam(required = false) Integer isTop) {
        articleService.updateStatus(id, status, isTop);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        return R.ok();
    }
}
