package com.xquant.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xquant.common.exception.BizException;
import com.xquant.common.result.PageResult;
import com.xquant.dto.MomentSaveDTO;
import com.xquant.entity.Moment;
import com.xquant.mapper.MomentMapper;
import com.xquant.service.MomentService;
import com.xquant.vo.MomentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MomentServiceImpl implements MomentService {

    private static final int MAX_IMAGES = 9;

    private final MomentMapper momentMapper;

    @Override
    public PageResult<MomentVO> pagePublic(long page, long size) {
        Page<Moment> result = momentMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Moment>().orderByDesc(Moment::getCreatedAt).orderByDesc(Moment::getId));
        PageResult<MomentVO> vos = new PageResult<>();
        vos.setRecords(result.getRecords().stream().map(MomentVO::of).toList());
        vos.setTotal(result.getTotal());
        vos.setCurrent(result.getCurrent());
        vos.setSize(result.getSize());
        return vos;
    }

    @Override
    public void add(Long userId, MomentSaveDTO dto) {
        Moment moment = new Moment();
        moment.setContent(normalizeContent(dto.content()));
        moment.setImages(normalizeImages(dto.images()));
        moment.setAuthorId(userId);
        momentMapper.insert(moment);
    }

    @Override
    public void update(Long id, MomentSaveDTO dto) {
        Moment moment = momentMapper.selectById(id);
        if (moment == null) {
            throw new BizException(404, "说说不存在");
        }
        moment.setContent(normalizeContent(dto.content()));
        moment.setImages(normalizeImages(dto.images()));
        momentMapper.updateById(moment);
    }

    @Override
    public void delete(Long id) {
        if (momentMapper.selectById(id) == null) {
            throw new BizException(404, "说说不存在");
        }
        momentMapper.deleteById(id);
    }

    private String normalizeContent(String content) {
        String value = content == null ? "" : content.trim();
        if (value.isEmpty()) {
            throw new BizException(400, "内容不能为空");
        }
        return value;
    }

    private String normalizeImages(List<String> images) {
        if (images == null || images.isEmpty()) {
            return null;
        }
        List<String> cleaned = images.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .toList();
        if (cleaned.isEmpty()) {
            return null;
        }
        if (cleaned.size() > MAX_IMAGES) {
            throw new BizException(400, "配图最多 " + MAX_IMAGES + " 张");
        }
        for (String url : cleaned) {
            if (!(url.startsWith("http://") || url.startsWith("https://")) || url.length() > 500) {
                throw new BizException(400, "配图地址不合法");
            }
        }
        return JSONUtil.toJsonStr(cleaned);
    }
}
