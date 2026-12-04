package com.xquant.controller.admin;

import com.xquant.common.result.R;
import com.xquant.dto.GalleryPhotoSaveDTO;
import com.xquant.entity.GalleryPhoto;
import com.xquant.service.GalleryService;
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
@RequestMapping("/api/admin/gallery/photos")
@RequiredArgsConstructor
public class AdminGalleryController {

    private final GalleryService galleryService;

    @GetMapping
    public R<List<GalleryPhoto>> list() {
        return R.ok(galleryService.listAdmin());
    }

    @PostMapping
    public R<GalleryPhoto> add(@Valid @RequestBody GalleryPhotoSaveDTO dto) {
        return R.ok(galleryService.add(dto));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody GalleryPhotoSaveDTO dto) {
        galleryService.update(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        galleryService.delete(id);
        return R.ok();
    }
}
