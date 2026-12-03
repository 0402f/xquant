package com.xquant.service;

import com.xquant.common.result.PageResult;
import com.xquant.dto.MomentSaveDTO;
import com.xquant.vo.MomentVO;

public interface MomentService {

    PageResult<MomentVO> pagePublic(long page, long size);

    void add(Long userId, MomentSaveDTO dto);

    void update(Long id, MomentSaveDTO dto);

    void delete(Long id);
}
