package com.xquant.vo;

import com.xquant.entity.Article;
import com.xquant.entity.Tag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDetailVO {

    private Article article;

    private List<Tag> tags;

    private Article prev;

    private Article next;
}
