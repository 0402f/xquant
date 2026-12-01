package com.xquant.service;

import com.xquant.dto.TagDTO;
import com.xquant.entity.Tag;

import java.util.List;

public interface TagService {

    List<Tag> list();

    void save(TagDTO dto);

    void delete(Long id);
}
