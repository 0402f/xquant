package com.xquant.vo;

import lombok.Data;

import java.util.List;

@Data
public class ThemeSettingVO {

    /** 导航栏样式: paper 自适应玻璃 / glass 深色玻璃 / custom 自定义颜色 */
    private String navStyle = "paper";

    /** 自定义导航颜色，格式 #RRGGBB */
    private String navColor = "#14532d";

    /** 隐藏的前台导航项，使用路由名。旧配置默认全部显示。 */
    private List<String> hiddenTabs = List.of();
}
