package com.xquant.service;

import com.xquant.common.result.PageResult;
import com.xquant.dto.LoginDTO;
import com.xquant.dto.RegisterDTO;
import com.xquant.dto.UpdatePasswordDTO;
import com.xquant.dto.UpdateProfileDTO;
import com.xquant.entity.SysUser;
import com.xquant.vo.LoginVO;

public interface UserService {

    void register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    SysUser me(Long id);

    void updateProfile(Long id, UpdateProfileDTO dto);

    void updatePassword(Long id, UpdatePasswordDTO dto);

    PageResult<SysUser> adminPage(long page, long size, String keyword);

    void updateStatus(Long operatorId, Long id, Integer status);
}
