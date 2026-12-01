package com.xquant.vo;

import com.xquant.entity.Article;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleEditVO {

    private Article article;

    private List<Long> tagIds;
}
