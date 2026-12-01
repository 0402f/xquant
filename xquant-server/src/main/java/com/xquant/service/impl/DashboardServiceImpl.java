package com.xquant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xquant.entity.Article;
import com.xquant.entity.Comment;
import com.xquant.entity.SysUser;
import com.xquant.mapper.ArticleMapper;
import com.xquant.mapper.CategoryMapper;
import com.xquant.mapper.CommentMapper;
import com.xquant.mapper.SysUserMapper;
import com.xquant.service.DashboardService;
import com.xquant.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final ArticleMapper articleMapper;
    private final CommentMapper commentMapper;
    private final SysUserMapper userMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public DashboardVO stats() {
        DashboardVO vo = new DashboardVO();
        vo.setArticleCount(articleMapper.selectCount(
                new LambdaQueryWrapper<Article>().eq(Article::getStatus, 1)));
        vo.setDraftCount(articleMapper.selectCount(
                new LambdaQueryWrapper<Article>().eq(Article::getStatus, 0)));
        vo.setCommentCount(commentMapper.selectCount(
                new LambdaQueryWrapper<Comment>().eq(Comment::getStatus, 1)));
        vo.setUserCount(userMapper.selectCount(null));
        vo.setTotalViews(articleMapper.sumViews());

        LocalDate today = LocalDate.now();
        LocalDateTime start = today.minusDays(6).atStartOfDay();
        Map<String, Long> articleTrend = toDailyMap(articleMapper.countPublishedByDay(start));
        Map<String, Long> commentTrend = toDailyMap(commentMapper.countByDay(start));

        List<String> dates = new ArrayList<>();
        List<Long> articles = new ArrayList<>();
        List<Long> comments = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            String date = today.minusDays(i).toString();
            dates.add(date);
            articles.add(articleTrend.getOrDefault(date, 0L));
            comments.add(commentTrend.getOrDefault(date, 0L));
        }
        vo.setTrend(new DashboardVO.Trend(dates, articles, comments));
        vo.setCategoryDist(categoryMapper.distribution().stream()
                .map(row -> new DashboardVO.CategoryDist(
                        String.valueOf(row.get("name")),
                        ((Number) row.get("cnt")).longValue()))
                .toList());
        return vo;
    }

    private Map<String, Long> toDailyMap(List<Map<String, Object>> rows) {
        return rows.stream().collect(Collectors.toMap(
                row -> String.valueOf(row.get("d")),
                row -> ((Number) row.get("c")).longValue(),
                Long::sum));
    }
}
