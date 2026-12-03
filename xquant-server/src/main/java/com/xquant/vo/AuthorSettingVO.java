package com.xquant.vo;

import lombok.Data;

import java.util.List;

@Data
public class AuthorSettingVO {

    /** 作者昵称 */
    private String name = "山脊主人";

    /** 身份签名，如「后端工程师 · 独立开发」 */
    private String role = "记录技术与思考的人";

    /** 坐标，可留空 */
    private String location = "";

    /** 头像地址，留空时以昵称首字印章代替 */
    private String avatarUrl = "";

    /** 简介，支持换行分段 */
    private String bio = "这里记录技术实践与日常思考。\n\n写作是把散落的想法钉在山脊上的过程——每一篇文章，都是一段向上的路。";

    /** 兴趣 / 技能标签 */
    private List<String> tags = List.of("技术", "思考", "记录");

    /** 山脊档案章节眉标，留空时前台使用默认文案 */
    private String profileKicker = "山脊档案 · PROFILE";

    /** 山脊档案章节主标题，留空时前台使用默认文案 */
    private String profileTitle = "在山脊上写作的人";
}
