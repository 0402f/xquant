package com.xquant.service;

import com.xquant.vo.HeroSettingVO;
import com.xquant.vo.ThemeSettingVO;

public interface SiteSettingService {

    HeroSettingVO getHero();

    HeroSettingVO saveHero(HeroSettingVO vo);

    ThemeSettingVO getTheme();

    ThemeSettingVO saveTheme(ThemeSettingVO vo);
}
