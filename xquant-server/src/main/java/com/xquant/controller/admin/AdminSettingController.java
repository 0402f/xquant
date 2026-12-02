package com.xquant.controller.admin;

import com.xquant.common.result.R;
import com.xquant.service.SiteSettingService;
import com.xquant.vo.AuthorSettingVO;
import com.xquant.vo.CarouselSettingVO;
import com.xquant.vo.HeroSettingVO;
import com.xquant.vo.ThemeSettingVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/settings")
@RequiredArgsConstructor
public class AdminSettingController {

    private final SiteSettingService siteSettingService;

    @GetMapping("/hero")
    public R<HeroSettingVO> getHero() {
        return R.ok(siteSettingService.getHero());
    }

    @PutMapping("/hero")
    public R<HeroSettingVO> saveHero(@RequestBody HeroSettingVO vo) {
        return R.ok(siteSettingService.saveHero(vo));
    }

    @GetMapping("/theme")
    public R<ThemeSettingVO> getTheme() {
        return R.ok(siteSettingService.getTheme());
    }

    @PutMapping("/theme")
    public R<ThemeSettingVO> saveTheme(@RequestBody ThemeSettingVO vo) {
        return R.ok(siteSettingService.saveTheme(vo));
    }

    @GetMapping("/author")
    public R<AuthorSettingVO> getAuthor() {
        return R.ok(siteSettingService.getAuthor());
    }

    @PutMapping("/author")
    public R<AuthorSettingVO> saveAuthor(@RequestBody AuthorSettingVO vo) {
        return R.ok(siteSettingService.saveAuthor(vo));
    }

    @GetMapping("/carousel")
    public R<CarouselSettingVO> getCarousel() {
        return R.ok(siteSettingService.getCarousel());
    }

    @PutMapping("/carousel")
    public R<CarouselSettingVO> saveCarousel(@RequestBody CarouselSettingVO vo) {
        return R.ok(siteSettingService.saveCarousel(vo));
    }
}
