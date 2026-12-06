package com.xquant.controller.admin;

import com.xquant.common.result.R;
import com.xquant.dto.FriendLinkSaveDTO;
import com.xquant.entity.FriendLink;
import com.xquant.service.FriendLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/friends")
@RequiredArgsConstructor
public class AdminFriendLinkController {

    private final FriendLinkService friendLinkService;

    @GetMapping
    public R<List<FriendLink>> list() {
        return R.ok(friendLinkService.listAdmin());
    }

    @PostMapping
    public R<FriendLink> add(@Valid @RequestBody FriendLinkSaveDTO dto) {
        return R.ok(friendLinkService.add(dto));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody FriendLinkSaveDTO dto) {
        friendLinkService.update(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        friendLinkService.delete(id);
        return R.ok();
    }
}
