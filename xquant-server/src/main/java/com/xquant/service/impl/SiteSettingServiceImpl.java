package com.xquant.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xquant.common.exception.BizException;
import com.xquant.entity.SiteSetting;
import com.xquant.mapper.SiteSettingMapper;
import com.xquant.service.SiteSettingService;
import com.xquant.vo.AuthorSettingVO;
import com.xquant.vo.CarouselSettingVO;
import com.xquant.vo.HeroSettingVO;
import com.xquant.vo.ThemeSettingVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class SiteSettingServiceImpl implements SiteSettingService {

    private static final String HERO_KEY = "hero";
    private static final String THEME_KEY = "theme";
    private static final String AUTHOR_KEY = "author";
    private static final String CAROUSEL_KEY = "carousel";
    private static final Set<String> HERO_TYPES = Set.of("default", "color", "image", "video");
    private static final Set<String> NAV_STYLES = Set.of("paper", "glass", "custom");
    private static final Set<String> NAV_TABS = Set.of(
            "landing", "blog", "works", "gallery", "music", "moments", "friends");
    private static final Set<String> SLIDE_TYPES = Set.of("article", "link", "image");
    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");

    private final SiteSettingMapper siteSettingMapper;

    @Override
    public HeroSettingVO getHero() {
        SiteSetting setting = selectByKey(HERO_KEY);
        if (setting == null || !StringUtils.hasText(setting.getSettingValue())) {
            return new HeroSettingVO();
        }
        try {
            return JSONUtil.toBean(setting.getSettingValue(), HeroSettingVO.class);
        } catch (RuntimeException e) {
            return new HeroSettingVO();
        }
    }

    @Override
    public HeroSettingVO saveHero(HeroSettingVO vo) {
        validate(vo);
        upsert(HERO_KEY, JSONUtil.toJsonStr(vo));
        return vo;
    }

    @Override
    public ThemeSettingVO getTheme() {
        SiteSetting setting = selectByKey(THEME_KEY);
        if (setting == null || !StringUtils.hasText(setting.getSettingValue())) {
            return new ThemeSettingVO();
        }
        try {
            return JSONUtil.toBean(setting.getSettingValue(), ThemeSettingVO.class);
        } catch (RuntimeException e) {
            return new ThemeSettingVO();
        }
    }

    @Override
    public ThemeSettingVO saveTheme(ThemeSettingVO vo) {
        if (vo.getNavStyle() == null || !NAV_STYLES.contains(vo.getNavStyle())) {
            throw new BizException(400, "不支持的导航栏样式");
        }
        if ("custom".equals(vo.getNavStyle())
                && (!StringUtils.hasText(vo.getNavColor()) || !HEX_COLOR.matcher(vo.getNavColor()).matches())) {
            throw new BizException(400, "导航颜色格式应为 #RRGGBB");
        }
        List<String> hiddenTabs = vo.getHiddenTabs() == null ? List.of() : vo.getHiddenTabs();
        if (hiddenTabs.stream().anyMatch(tab -> tab == null || !NAV_TABS.contains(tab))) {
            throw new BizException(400, "不支持的前台导航项");
        }
        vo.setHiddenTabs(hiddenTabs.stream().distinct().toList());
        upsert(THEME_KEY, JSONUtil.toJsonStr(vo));
        return vo;
    }

    @Override
    public AuthorSettingVO getAuthor() {
        SiteSetting setting = selectByKey(AUTHOR_KEY);
        if (setting == null || !StringUtils.hasText(setting.getSettingValue())) {
            return new AuthorSettingVO();
        }
        try {
            return JSONUtil.toBean(setting.getSettingValue(), AuthorSettingVO.class);
        } catch (RuntimeException e) {
            return new AuthorSettingVO();
        }
    }

    @Override
    public AuthorSettingVO saveAuthor(AuthorSettingVO vo) {
        if (!StringUtils.hasText(vo.getName())) {
            throw new BizException(400, "请填写作者昵称");
        }
        vo.setName(vo.getName().trim());
        vo.setRole(vo.getRole() == null ? "" : vo.getRole().trim());
        vo.setLocation(vo.getLocation() == null ? "" : vo.getLocation().trim());
        vo.setBio(vo.getBio() == null ? "" : vo.getBio().trim());
        vo.setProfileKicker(normalizeText(vo.getProfileKicker(), 40, "档案眉标"));
        vo.setProfileTitle(normalizeText(vo.getProfileTitle(), 60, "档案标题"));
        if (StringUtils.hasText(vo.getAvatarUrl())) {
            requireHttpUrl(vo.getAvatarUrl().trim(), "头像地址");
            vo.setAvatarUrl(vo.getAvatarUrl().trim());
        } else {
            vo.setAvatarUrl("");
        }
        List<String> tags = vo.getTags() == null ? List.of() : vo.getTags().stream()
                .filter(StringUtils::hasText).map(String::trim).distinct().limit(8).toList();
        vo.setTags(tags);
        upsert(AUTHOR_KEY, JSONUtil.toJsonStr(vo));
        return vo;
    }

    @Override
    public CarouselSettingVO getCarousel() {
        SiteSetting setting = selectByKey(CAROUSEL_KEY);
        if (setting == null || !StringUtils.hasText(setting.getSettingValue())) {
            return new CarouselSettingVO();
        }
        try {
            return JSONUtil.toBean(setting.getSettingValue(), CarouselSettingVO.class);
        } catch (RuntimeException e) {
            return new CarouselSettingVO();
        }
    }

    @Override
    public CarouselSettingVO saveCarousel(CarouselSettingVO vo) {
        List<CarouselSettingVO.Slide> slides = vo.getSlides() == null ? List.of() : vo.getSlides();
        if (slides.size() > 8) {
            throw new BizException(400, "轮播图最多 8 张");
        }
        for (CarouselSettingVO.Slide slide : slides) {
            if (slide.getType() == null || !SLIDE_TYPES.contains(slide.getType())) {
                throw new BizException(400, "不支持的轮播类型");
            }
            String imageUrl = slide.getImageUrl() == null ? "" : slide.getImageUrl().trim();
            requireHttpUrl(imageUrl, "请填写轮播图片地址");
            slide.setImageUrl(imageUrl);
            slide.setTitle(slide.getTitle() == null ? "" : slide.getTitle().trim());
            switch (slide.getType()) {
                case "article" -> {
                    if (slide.getArticleId() == null) {
                        throw new BizException(400, "请选择轮播关联的文章");
                    }
                    if (!StringUtils.hasText(slide.getTitle())) {
                        throw new BizException(400, "请填写轮播标题");
                    }
                    slide.setLinkUrl("");
                }
                case "link" -> {
                    String linkUrl = slide.getLinkUrl() == null ? "" : slide.getLinkUrl().trim();
                    requireHttpUrl(linkUrl, "请填写外链地址");
                    slide.setLinkUrl(linkUrl);
                    if (!StringUtils.hasText(slide.getTitle())) {
                        throw new BizException(400, "请填写轮播标题");
                    }
                    slide.setArticleId(null);
                }
                default -> {
                    slide.setArticleId(null);
                    slide.setLinkUrl("");
                }
            }
        }
        CarouselSettingVO saved = new CarouselSettingVO();
        saved.setSlides(slides);
        upsert(CAROUSEL_KEY, JSONUtil.toJsonStr(saved));
        return saved;
    }

    private SiteSetting selectByKey(String key) {        return siteSettingMapper.selectOne(new LambdaQueryWrapper<SiteSetting>()
                .eq(SiteSetting::getSettingKey, key));
    }

    private void upsert(String key, String json) {
        SiteSetting setting = selectByKey(key);
        if (setting == null) {
            setting = new SiteSetting();
            setting.setSettingKey(key);
            setting.setSettingValue(json);
            siteSettingMapper.insert(setting);
        } else {
            setting.setSettingValue(json);
            siteSettingMapper.updateById(setting);
        }
    }

    private void validate(HeroSettingVO vo) {
        if (vo.getType() == null || !HERO_TYPES.contains(vo.getType())) {
            throw new BizException(400, "不支持的背景类型");
        }
        vo.setEyebrow(normalizeText(vo.getEyebrow(), 40, "眉标文案"));
        vo.setTitle(normalizeText(vo.getTitle(), 60, "主标题"));
        vo.setSlogan(normalizeText(vo.getSlogan(), 80, "副标语"));
        switch (vo.getType()) {
            case "color" -> {
                if (!StringUtils.hasText(vo.getColor()) || !HEX_COLOR.matcher(vo.getColor()).matches()) {
                    throw new BizException(400, "背景颜色格式应为 #RRGGBB");
                }
            }
            case "image" -> requireHttpUrl(vo.getImageUrl(), "请填写图片地址");
            case "video" -> requireHttpUrl(vo.getVideoUrl(), "请填写视频地址");
            default -> { }
        }
    }

    private String normalizeText(String text, int maxLength, String label) {
        String value = text == null ? "" : text.trim();
        if (value.length() > maxLength) {
            throw new BizException(400, label + "最多 " + maxLength + " 个字符");
        }
        return value;
    }

    private void requireHttpUrl(String url, String message) {
        if (!StringUtils.hasText(url)
                || !(url.startsWith("http://") || url.startsWith("https://"))) {
            throw new BizException(400, message + "（需以 http:// 或 https:// 开头）");
        }
    }
}
