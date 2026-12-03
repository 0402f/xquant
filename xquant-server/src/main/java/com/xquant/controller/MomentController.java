package com.xquant.controller;

import com.xquant.common.result.PageResult;
import com.xquant.common.result.R;
import com.xquant.service.MomentService;
import com.xquant.vo.MomentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/moments")
@RequiredArgsConstructor
public class MomentController {

    private final MomentService momentService;

    @GetMapping
    public R<PageResult<MomentVO>> page(@RequestParam(defaultValue = "1") long page,
                                        @RequestParam(defaultValue = "8") long size) {
        return R.ok(momentService.pagePublic(page, size));
    }
}
