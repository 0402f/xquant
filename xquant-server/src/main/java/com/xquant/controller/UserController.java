package com.xquant.controller;

import com.xquant.common.context.UserContext;
import com.xquant.common.result.R;
import com.xquant.dto.UpdatePasswordDTO;
import com.xquant.dto.UpdateProfileDTO;
import com.xquant.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PutMapping("/me")
    public R<Void> updateProfile(@Valid @RequestBody UpdateProfileDTO dto) {
        userService.updateProfile(UserContext.require().id(), dto);
        return R.ok();
    }

    @PutMapping("/me/password")
    public R<Void> updatePassword(@Valid @RequestBody UpdatePasswordDTO dto) {
        userService.updatePassword(UserContext.require().id(), dto);
        return R.ok();
    }
}
