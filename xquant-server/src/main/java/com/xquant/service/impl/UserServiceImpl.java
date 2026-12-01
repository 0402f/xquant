package com.xquant.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xquant.common.context.LoginUser;
import com.xquant.common.exception.BizException;
import com.xquant.common.result.PageResult;
import com.xquant.dto.LoginDTO;
import com.xquant.dto.RegisterDTO;
import com.xquant.dto.UpdatePasswordDTO;
import com.xquant.dto.UpdateProfileDTO;
import com.xquant.entity.SysUser;
import com.xquant.mapper.SysUserMapper;
import com.xquant.service.UserService;
import com.xquant.utils.JwtUtil;
import com.xquant.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Override
    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.username()));
        if (count != null && count > 0) {
            throw new BizException(400, "用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.username());
        user.setPassword(BCrypt.hashpw(dto.password()));
        user.setNickname(StringUtils.hasText(dto.nickname()) ? dto.nickname() : dto.username());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.username()));
        if (user == null || !BCrypt.checkpw(dto.password(), user.getPassword())) {
            throw new BizException(400, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被禁用");
        }
        String token = jwtUtil.create(new LoginUser(user.getId(), user.getUsername(), user.getRole()));
        user.setPassword(null);
        return new LoginVO(token, user);
    }

    @Override
    public SysUser me(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    @Override
    public void updateProfile(Long id, UpdateProfileDTO dto) {
        SysUser update = new SysUser();
        update.setId(id);
        update.setNickname(dto.nickname());
        update.setAvatar(dto.avatar());
        update.setEmail(dto.email());
        userMapper.updateById(update);
    }

    @Override
    public void updatePassword(Long id, UpdatePasswordDTO dto) {
        SysUser user = userMapper.selectById(id);
        if (user == null || !BCrypt.checkpw(dto.oldPassword(), user.getPassword())) {
            throw new BizException(400, "原密码错误");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setPassword(BCrypt.hashpw(dto.newPassword()));
        userMapper.updateById(update);
    }

    @Override
    public PageResult<SysUser> adminPage(long page, long size, String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getNickname, keyword));
        }
        wrapper.orderByDesc(SysUser::getCreatedAt);
        Page<SysUser> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.of(result);
    }

    @Override
    public void updateStatus(Long operatorId, Long id, Integer status) {
        if (operatorId.equals(id)) {
            throw new BizException(400, "不能操作自己的账号");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setStatus(status);
        userMapper.updateById(update);
    }
}
