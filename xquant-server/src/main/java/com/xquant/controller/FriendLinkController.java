package com.xquant.controller;

import com.xquant.common.result.R;
import com.xquant.entity.FriendLink;
import com.xquant.service.FriendLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendLinkController {

    private final FriendLinkService friendLinkService;

    @GetMapping
    public R<List<FriendLink>> list() {
        return R.ok(friendLinkService.listPublic());
    }
}
