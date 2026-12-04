package com.xquant.service;

import com.xquant.dto.GalleryPhotoSaveDTO;
import com.xquant.entity.GalleryPhoto;

import java.util.List;

public interface GalleryService {

    List<GalleryPhoto> listPublic();

    List<GalleryPhoto> listAdmin();

    GalleryPhoto add(GalleryPhotoSaveDTO dto);

    void update(Long id, GalleryPhotoSaveDTO dto);

    void delete(Long id);
}
