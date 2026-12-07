package com.xquant.controller;

import com.xquant.common.result.R;
import com.xquant.service.MusicService;
import com.xquant.vo.MusicLikedSongVO;
import com.xquant.vo.MusicLyricVO;
import com.xquant.vo.MusicSongUrlVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/music")
@RequiredArgsConstructor
public class PublicMusicController {

    private final MusicService musicService;

    @GetMapping("/front")
    public R<MusicLikedSongVO> frontSong() {
        return R.ok(musicService.frontSong());
    }

    @GetMapping("/songs")
    public R<List<MusicLikedSongVO>> songs() {
        return R.ok(musicService.likedSongs());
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
}
