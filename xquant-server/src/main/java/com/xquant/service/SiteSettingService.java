package com.xquant.service;

import com.xquant.vo.HeroSettingVO;

public interface SiteSettingService {

    HeroSettingVO getHero();

    HeroSettingVO saveHero(HeroSettingVO vo);
}
