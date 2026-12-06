package com.xquant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xquant.common.exception.BizException;
import com.xquant.dto.FriendLinkApplyDTO;
import com.xquant.dto.FriendLinkSaveDTO;
import com.xquant.entity.FriendLink;
import com.xquant.entity.FriendLinkApply;
import com.xquant.mapper.FriendLinkApplyMapper;
import com.xquant.mapper.FriendLinkMapper;
import com.xquant.service.FriendLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FriendLinkServiceImpl implements FriendLinkService {

    private final FriendLinkMapper friendLinkMapper;
    private final FriendLinkApplyMapper friendLinkApplyMapper;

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

    @Override
    public FriendLinkApply applyLink(FriendLinkApplyDTO dto) {
        String name = trimToEmpty(dto.name());
        if (name.isEmpty()) {
            throw new BizException(400, "站点名称不能为空");
        }
        String url = trimToEmpty(dto.url());
        if (!isHttpUrl(url)) {
            throw new BizException(400, "站点地址必须以 http(s):// 开头且不超过 500 字符");
        }
        String logoUrl = trimToEmpty(dto.logoUrl());
        if (!logoUrl.isEmpty() && !isHttpUrl(logoUrl)) {
            throw new BizException(400, "图标地址不合法");
        }
        String description = trimToEmpty(dto.description());
        if (description.length() > 200) {
            throw new BizException(400, "介绍最多 200 个字符");
        }
        String contact = trimToEmpty(dto.contact());
        if (contact.length() > 100) {
            throw new BizException(400, "联系方式最多 100 个字符");
        }

        String urlKey = urlKey(url);
        List<FriendLink> existingLinks = friendLinkMapper.selectList(
                new LambdaQueryWrapper<FriendLink>().select(FriendLink::getUrl));
        boolean alreadyLinked = existingLinks.stream()
                .anyMatch(link -> urlKey(link.getUrl()).equals(urlKey));
        if (alreadyLinked) {
            throw new BizException(400, "该站点已在友链中，无需重复申请");
        }
        List<FriendLinkApply> pendingApplies = friendLinkApplyMapper.selectList(
                new LambdaQueryWrapper<FriendLinkApply>()
                        .select(FriendLinkApply::getUrl)
                        .eq(FriendLinkApply::getStatus, 0));
        boolean pending = pendingApplies.stream()
                .anyMatch(item -> urlKey(item.getUrl()).equals(urlKey));
        if (pending) {
            throw new BizException(400, "该站点已提交过申请，驿路正在审核，请耐心等待");
        }

        FriendLinkApply apply = new FriendLinkApply();
        apply.setName(name);
        apply.setUrl(url);
        apply.setLogoUrl(logoUrl);
        apply.setDescription(description);
        apply.setContact(contact);
        apply.setStatus(0);
        friendLinkApplyMapper.insert(apply);
        return apply;
    }

    @Override
    public List<FriendLinkApply> listApplies() {
        return friendLinkApplyMapper.selectList(new LambdaQueryWrapper<FriendLinkApply>()
                .orderByAsc(FriendLinkApply::getStatus)
                .orderByDesc(FriendLinkApply::getCreatedAt)
                .orderByDesc(FriendLinkApply::getId));
    }

    @Override
    public FriendLink approveApply(Long id) {
        FriendLinkApply apply = requirePendingApply(id);
        String urlKey = urlKey(apply.getUrl());
        List<FriendLink> existingLinks = friendLinkMapper.selectList(
                new LambdaQueryWrapper<FriendLink>().select(FriendLink::getUrl));
        if (existingLinks.stream().anyMatch(link -> urlKey(link.getUrl()).equals(urlKey))) {
            throw new BizException(400, "该站点已在友链中，请直接拒绝此申请");
        }

        FriendLink maxSortLink = friendLinkMapper.selectOne(new LambdaQueryWrapper<FriendLink>()
                .orderByDesc(FriendLink::getSort)
                .last("LIMIT 1"));
        FriendLink link = new FriendLink();
        link.setName(apply.getName());
        link.setUrl(apply.getUrl());
        link.setLogoUrl(apply.getLogoUrl());
        link.setDescription(apply.getDescription());
        link.setSort(maxSortLink == null || maxSortLink.getSort() == null ? 0 : maxSortLink.getSort() + 1);
        link.setStatus(1);
        friendLinkMapper.insert(link);

        apply.setStatus(1);
        apply.setReviewedAt(LocalDateTime.now());
        friendLinkApplyMapper.updateById(apply);
        return link;
    }

    @Override
    public void rejectApply(Long id) {
        FriendLinkApply apply = requirePendingApply(id);
        apply.setStatus(2);
        apply.setReviewedAt(LocalDateTime.now());
        friendLinkApplyMapper.updateById(apply);
    }

    @Override
    public void deleteApply(Long id) {
        FriendLinkApply apply = friendLinkApplyMapper.selectById(id);
        if (apply == null) {
            throw new BizException(404, "申请记录不存在");
        }
        if (Integer.valueOf(0).equals(apply.getStatus())) {
            throw new BizException(400, "待审核的申请请先通过或拒绝");
        }
        friendLinkApplyMapper.deleteById(id);
    }

    private FriendLinkApply requirePendingApply(Long id) {
        FriendLinkApply apply = friendLinkApplyMapper.selectById(id);
        if (apply == null) {
            throw new BizException(404, "申请记录不存在");
        }
        if (!Objects.equals(apply.getStatus(), 0)) {
            throw new BizException(400, "该申请已审核过");
        }
        return apply;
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

    private String urlKey(String value) {
        String key = trimToEmpty(value).toLowerCase(Locale.ROOT);
        while (key.endsWith("/")) {
            key = key.substring(0, key.length() - 1);
        }
        return key;
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
