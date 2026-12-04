package com.xquant.controller;

import com.xquant.common.result.R;
import com.xquant.entity.GalleryPhoto;
import com.xquant.service.GalleryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/gallery")
@RequiredArgsConstructor
public class GalleryController {

    private final GalleryService galleryService;

    @GetMapping("/photos")
    public R<List<GalleryPhoto>> photos() {
        return R.ok(galleryService.listPublic());
    }
}
