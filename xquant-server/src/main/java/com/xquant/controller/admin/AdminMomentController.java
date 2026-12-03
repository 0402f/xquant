package com.xquant.controller.admin;

import com.xquant.common.context.UserContext;
import com.xquant.common.result.R;
import com.xquant.dto.MomentSaveDTO;
import com.xquant.service.MomentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/moments")
@RequiredArgsConstructor
public class AdminMomentController {

    private final MomentService momentService;

    @PostMapping
    public R<Void> add(@Valid @RequestBody MomentSaveDTO dto) {
        momentService.add(UserContext.require().id(), dto);
        return R.ok();
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody MomentSaveDTO dto) {
        momentService.update(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        momentService.delete(id);
        return R.ok();
    }
}
