package com.xquant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xquant.common.exception.BizException;
import com.xquant.dto.TagDTO;
import com.xquant.entity.ArticleTag;
import com.xquant.entity.Tag;
import com.xquant.mapper.ArticleTagMapper;
import com.xquant.mapper.TagMapper;
import com.xquant.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagMapper tagMapper;
    private final ArticleTagMapper articleTagMapper;

    @Override
    public List<Tag> list() {
        return tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .orderByAsc(Tag::getId));
    }

    @Override
    public void save(TagDTO dto) {
        if (!StringUtils.hasText(dto.name())) {
            throw new BizException(400, "标签名称不能为空");
        }
        Long count = tagMapper.selectCount(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, dto.name()));
        if (count != null && count > 0) {
            throw new BizException(400, "标签名称已存在");
        }
        Tag tag = new Tag();
        tag.setName(dto.name());
        tagMapper.insert(tag);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        tagMapper.deleteById(id);
        articleTagMapper.delete(new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getTagId, id));
    }
}
