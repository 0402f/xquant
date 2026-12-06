package com.xquant.service;

import com.xquant.dto.FriendLinkApplyDTO;
import com.xquant.dto.FriendLinkSaveDTO;
import com.xquant.entity.FriendLink;
import com.xquant.entity.FriendLinkApply;

import java.util.List;

public interface FriendLinkService {

    List<FriendLink> listPublic();

    List<FriendLink> listAdmin();

    FriendLink add(FriendLinkSaveDTO dto);

    void update(Long id, FriendLinkSaveDTO dto);

    void delete(Long id);

    FriendLinkApply applyLink(FriendLinkApplyDTO dto);

    List<FriendLinkApply> listApplies();

    FriendLink approveApply(Long id);

    void rejectApply(Long id);

    void deleteApply(Long id);
}
