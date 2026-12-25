package com.xquant.service.impl;

import com.xquant.common.exception.BizException;
import com.xquant.entity.SiteSetting;
import com.xquant.mapper.SiteSettingMapper;
import com.xquant.vo.ThemeSettingVO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SiteSettingServiceImplTest {
    private final SiteSettingMapper mapper = mock(SiteSettingMapper.class);
    private final SiteSettingServiceImpl service = new SiteSettingServiceImpl(mapper);

    @Test
    void legacyThemeShowsAllTabsAndKeepsColorsWhenVisibilityChanges() {
        SiteSetting row = new SiteSetting();
        row.setSettingKey("theme");
        row.setSettingValue("{\"navStyle\":\"custom\",\"navColor\":\"#123456\"}");
        when(mapper.selectOne(any())).thenReturn(row);

        ThemeSettingVO theme = service.getTheme();
        assertTrue(theme.getHiddenTabs().isEmpty());
        theme.setHiddenTabs(List.of("works", "music", "works"));
        service.saveTheme(theme);
        verify(mapper).updateById(row);

        ThemeSettingVO saved = service.getTheme();
        assertEquals("custom", saved.getNavStyle());
        assertEquals("#123456", saved.getNavColor());
        assertEquals(List.of("works", "music"), saved.getHiddenTabs());
        saved.setHiddenTabs(List.of());
        service.saveTheme(saved);
        assertTrue(service.getTheme().getHiddenTabs().isEmpty());
    }

    @Test
    void unknownTabCannotBeSaved() {
        ThemeSettingVO theme = new ThemeSettingVO();
        theme.setHiddenTabs(List.of("admin"));
        assertThrows(BizException.class, () -> service.saveTheme(theme));
        verifyNoInteractions(mapper);
    }
}
