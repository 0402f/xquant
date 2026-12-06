package com.xquant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xquant.common.exception.BizException;
import com.xquant.dto.FriendLinkSaveDTO;
import com.xquant.entity.FriendLink;
import com.xquant.mapper.FriendLinkMapper;
import com.xquant.service.FriendLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FriendLinkServiceImpl implements FriendLinkService {

    private final FriendLinkMapper friendLinkMapper;

    @Override
    public List<FriendLink> listPublic() {
        return friendLinkMapper.selectList(new LambdaQueryWrapper<FriendLink>()
                .eq(FriendLink::getStatus, 1)
                .orderByAsc(FriendLink::getSort)
                .orderByAsc(FriendLink::getId));
    }

    @Override
    public List<FriendLink> listAdmin() {
        return friendLinkMapper.selectList(new LambdaQueryWrapper<FriendLink>()
                .orderByAsc(FriendLink::getSort)
                .orderByAsc(FriendLink::getId));
    }

    @Override
    public FriendLink add(FriendLinkSaveDTO dto) {
        FriendLink link = new FriendLink();
        apply(link, dto);
        friendLinkMapper.insert(link);
        return link;
    }

    @Override
    public void update(Long id, FriendLinkSaveDTO dto) {
        FriendLink link = friendLinkMapper.selectById(id);
        if (link == null) {
            throw new BizException(404, "友链不存在");
        }
        apply(link, dto);
        friendLinkMapper.updateById(link);
    }

    @Override
    public void delete(Long id) {
        if (friendLinkMapper.selectById(id) == null) {
            throw new BizException(404, "友链不存在");
        }
        friendLinkMapper.deleteById(id);
    }

    private void apply(FriendLink link, FriendLinkSaveDTO dto) {
        String name = trimToEmpty(dto.name());
        if (name.isEmpty()) {
            throw new BizException(400, "站点名称不能为空");
        }
        if (name.length() > 50) {
            throw new BizException(400, "站点名称最多 50 个字符");
        }
        link.setName(name);

        String url = trimToEmpty(dto.url());
        if (!isHttpUrl(url)) {
            throw new BizException(400, "站点地址必须以 http(s):// 开头且不超过 500 字符");
        }
        link.setUrl(url);

        String logoUrl = trimToEmpty(dto.logoUrl());
        if (!logoUrl.isEmpty() && !isHttpUrl(logoUrl)) {
            throw new BizException(400, "图标地址不合法");
        }
        link.setLogoUrl(logoUrl);

        String description = trimToEmpty(dto.description());
        if (description.length() > 200) {
            throw new BizException(400, "介绍最多 200 个字符");
        }
        link.setDescription(description);

        int sort = dto.sort() == null ? 0 : dto.sort();
        link.setSort(Math.max(0, Math.min(sort, 9999)));
        link.setStatus(dto.status() == null || dto.status() != 0 ? 1 : 0);
    }

    private boolean isHttpUrl(String value) {
        return StringUtils.hasText(value)
                && value.length() <= 500
                && (value.startsWith("http://") || value.startsWith("https://"));
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
