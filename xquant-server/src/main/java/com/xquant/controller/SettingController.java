package com.xquant.controller;

import com.xquant.common.result.R;
import com.xquant.service.SiteSettingService;
import com.xquant.vo.AuthorSettingVO;
import com.xquant.vo.CarouselSettingVO;
import com.xquant.vo.HeroSettingVO;
import com.xquant.vo.ThemeSettingVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SettingController {

    private final SiteSettingService siteSettingService;

    @GetMapping("/settings/hero")
    public R<HeroSettingVO> getHero() {
        return R.ok(siteSettingService.getHero());
    }

    @GetMapping("/settings/theme")
    public R<ThemeSettingVO> getTheme() {
        return R.ok(siteSettingService.getTheme());
    }

    @GetMapping("/settings/author")
    public R<AuthorSettingVO> getAuthor() {
        return R.ok(siteSettingService.getAuthor());
    }

    @GetMapping("/settings/carousel")
    public R<CarouselSettingVO> getCarousel() {
        return R.ok(siteSettingService.getCarousel());
    }
}
