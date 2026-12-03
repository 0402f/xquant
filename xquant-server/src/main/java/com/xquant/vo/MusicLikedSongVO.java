package com.xquant.vo;

import com.xquant.entity.MusicLikedSong;

public record MusicLikedSongVO(
        Long songId,
        String name,
        String artists,
        String album,
        String coverUrl,
        Integer duration,
        Integer fee
) {

    public static MusicLikedSongVO of(MusicLikedSong song) {
        return new MusicLikedSongVO(song.getSongId(), song.getName(), song.getArtists(), song.getAlbum(),
                song.getCoverUrl(), song.getDuration(), song.getFee());
    }
}
