package com.xquant.controller;

import com.xquant.common.context.UserContext;
import com.xquant.common.result.R;
import com.xquant.dto.LoginDTO;
import com.xquant.dto.RegisterDTO;
import com.xquant.entity.SysUser;
import com.xquant.service.UserService;
import com.xquant.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public R<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return R.ok();
    }

    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return R.ok(userService.login(dto));
    }

    @GetMapping("/me")
    public R<SysUser> me() {
        return R.ok(userService.me(UserContext.require().id()));
    }
}
