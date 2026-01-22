package com.juns.musicplayer.model;

import java.util.ArrayList;
import java.util.List;

public class Playlist {
    private String name;
    private List<Music> musicList;

    public Playlist(String name) {
        this.name = name;
        this.musicList = new ArrayList<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Music> getMusicList() { return musicList; }
    public void setMusicList(List<Music> musicList) { this.musicList = musicList; }

    public void addMusic(Music music) {
        if (!musicList.contains(music)) {
            musicList.add(music);
        }
    }

    public void removeMusic(Music music) {
        musicList.remove(music);
    }
}