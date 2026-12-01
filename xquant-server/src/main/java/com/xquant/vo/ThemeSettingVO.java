package com.xquant.vo;

import lombok.Data;

@Data
public class ThemeSettingVO {

    /** 导航栏样式: paper 米纸 / glass 深色玻璃 / custom 自定义颜色 */
    private String navStyle = "paper";

    /** 自定义导航颜色，格式 #RRGGBB */
    private String navColor = "#14532d";
}
