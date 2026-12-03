package com.xquant.service;

import com.xquant.common.result.PageResult;
import com.xquant.vo.MusicAccountVO;
import com.xquant.vo.MusicLikedSongVO;
import com.xquant.vo.MusicQrStatusVO;
import com.xquant.vo.MusicQrVO;
import com.xquant.vo.MusicSyncVO;

public interface MusicService {

    MusicQrVO startQrLogin();

    MusicQrStatusVO pollQrLogin(String key);

    MusicAccountVO account();

    void logout();

    MusicSyncVO syncLiked();

    PageResult<MusicLikedSongVO> pageLiked(long page, long size, String keyword);
}
