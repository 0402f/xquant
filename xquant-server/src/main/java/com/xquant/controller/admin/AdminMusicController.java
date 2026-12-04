package com.xquant.controller.admin;

import com.xquant.common.result.PageResult;
import com.xquant.common.result.R;
import com.xquant.service.MusicService;
import com.xquant.vo.MusicAccountVO;
import com.xquant.vo.MusicLikedSongVO;
import com.xquant.vo.MusicLyricVO;
import com.xquant.vo.MusicQrStatusVO;
import com.xquant.vo.MusicQrVO;
import com.xquant.vo.MusicSongUrlVO;
import com.xquant.vo.MusicSyncVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/music")
@RequiredArgsConstructor
public class AdminMusicController {

    private final MusicService musicService;

    @PostMapping("/qr")
    public R<MusicQrVO> startQr() {
        return R.ok(musicService.startQrLogin());
    }

    @GetMapping("/qr/{key}")
    public R<MusicQrStatusVO> pollQr(@PathVariable String key) {
        return R.ok(musicService.pollQrLogin(key));
    }

    @GetMapping("/account")
    public R<MusicAccountVO> account() {
        return R.ok(musicService.account());
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        musicService.logout();
        return R.ok();
    }

    @PostMapping("/sync")
    public R<MusicSyncVO> sync() {
        return R.ok(musicService.syncLiked());
    }

    @GetMapping("/songs")
    public R<PageResult<MusicLikedSongVO>> songs(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "20") long size,
                                                 @RequestParam(required = false) String keyword) {
        return R.ok(musicService.pageLiked(page, size, keyword));
    }

    @GetMapping("/songs/{id}/url")
    public R<MusicSongUrlVO> songUrl(@PathVariable Long id,
                                     @RequestParam(defaultValue = "exhigh") String level) {
        return R.ok(musicService.songUrl(id, level));
    }

    @GetMapping("/songs/{id}/lyric")
    public R<MusicLyricVO> lyric(@PathVariable Long id) {
        return R.ok(musicService.lyric(id));
    }

    @GetMapping("/front")
    public R<MusicLikedSongVO> frontSong() {
        return R.ok(musicService.frontSong());
    }

    @PutMapping("/front")
    public R<MusicLikedSongVO> setFrontSong(@RequestBody FrontSongRequest request) {
        return R.ok(musicService.setFrontSong(request.songId()));
    }

    @DeleteMapping("/front")
    public R<Void> clearFrontSong() {
        musicService.clearFrontSong();
        return R.ok();
    }

    public record FrontSongRequest(Long songId) {
    }
}
