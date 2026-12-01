package com.xquant.controller;

import com.xquant.common.result.R;
import com.xquant.entity.Tag;
import com.xquant.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public R<List<Tag>> list() {
        return R.ok(tagService.list());
    }
}
