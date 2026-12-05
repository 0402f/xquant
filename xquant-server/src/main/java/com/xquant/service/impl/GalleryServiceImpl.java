package com.xquant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xquant.common.exception.BizException;
import com.xquant.dto.GalleryPhotoSaveDTO;
import com.xquant.entity.GalleryPhoto;
import com.xquant.mapper.GalleryPhotoMapper;
import com.xquant.service.GalleryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GalleryServiceImpl implements GalleryService {

    private final GalleryPhotoMapper galleryPhotoMapper;

    @Override
    public List<GalleryPhoto> listPublic() {
        return galleryPhotoMapper.selectList(new LambdaQueryWrapper<GalleryPhoto>()
                .eq(GalleryPhoto::getStatus, 1)
                .orderByDesc(GalleryPhoto::getShotDate)
                .orderByDesc(GalleryPhoto::getId));
    }

    @Override
    public List<GalleryPhoto> listAdmin() {
        return galleryPhotoMapper.selectList(new LambdaQueryWrapper<GalleryPhoto>()
                .orderByDesc(GalleryPhoto::getShotDate)
                .orderByDesc(GalleryPhoto::getId));
    }

    @Override
    public GalleryPhoto add(GalleryPhotoSaveDTO dto) {
        GalleryPhoto photo = new GalleryPhoto();
        apply(photo, dto);
        galleryPhotoMapper.insert(photo);
        return photo;
    }

    @Override
    public void update(Long id, GalleryPhotoSaveDTO dto) {
        GalleryPhoto photo = galleryPhotoMapper.selectById(id);
        if (photo == null) {
            throw new BizException(404, "照片不存在");
        }
        apply(photo, dto);
        galleryPhotoMapper.updateById(photo);
    }

    @Override
    public void delete(Long id) {
        if (galleryPhotoMapper.selectById(id) == null) {
            throw new BizException(404, "照片不存在");
        }
        galleryPhotoMapper.deleteById(id);
    }

    private void apply(GalleryPhoto photo, GalleryPhotoSaveDTO dto) {
        String imageUrl = dto.imageUrl() == null ? "" : dto.imageUrl().trim();
        if (!StringUtils.hasText(imageUrl)
                || !(imageUrl.startsWith("http://") || imageUrl.startsWith("https://"))) {
            throw new BizException(400, "图片地址不合法");
        }
        photo.setImageUrl(imageUrl);
        String videoUrl = dto.videoUrl() == null ? "" : dto.videoUrl().trim();
        if (StringUtils.hasText(videoUrl)
                && !(videoUrl.startsWith("http://") || videoUrl.startsWith("https://"))) {
            throw new BizException(400, "视频地址不合法");
        }
        photo.setVideoUrl(videoUrl);
        photo.setTitle(trimToEmpty(dto.title()));
        photo.setDescription(trimToEmpty(dto.description()));
        photo.setLocation(trimToEmpty(dto.location()));
        photo.setShotDate(dto.shotDate());
        photo.setStatus(dto.status() == null || dto.status() == 0 ? 0 : 1);
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
