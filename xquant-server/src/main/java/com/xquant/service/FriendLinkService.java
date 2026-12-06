package com.xquant.service;

import com.xquant.dto.FriendLinkSaveDTO;
import com.xquant.entity.FriendLink;

import java.util.List;

public interface FriendLinkService {

    List<FriendLink> listPublic();

    List<FriendLink> listAdmin();

    FriendLink add(FriendLinkSaveDTO dto);

    void update(Long id, FriendLinkSaveDTO dto);

    void delete(Long id);
}
