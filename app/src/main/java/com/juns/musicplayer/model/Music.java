package com.juns.musicplayer.model;

import java.io.Serializable;

public class Music implements Serializable {
    private long id;
    private String title;
    private String artist;
    private String album;
    private String path;
    private long duration;
    private String albumArt;
    private long size;

    public Music() {}

    public Music(long id, String title, String artist, String album,
                 String path, long duration, String albumArt, long size) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.path = path;
        this.duration = duration;
        this.albumArt = albumArt;
        this.size = size;
    }

    // Getters
    public long getId() { return id; }
    public String getTitle() {
        return title != null ? title : "未知歌曲";
    }
    public String getArtist() {
        return artist != null ? artist : "未知歌手";
    }
    public String getAlbum() {
        return album != null ? album : "未知专辑";
    }
    public String getPath() { return path; }
    public long getDuration() { return duration; }
    public String getAlbumArt() { return albumArt; }
    public long getSize() { return size; }

    // Setters
    public void setId(long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setArtist(String artist) { this.artist = artist; }
    public void setAlbum(String album) { this.album = album; }
    public void setPath(String path) { this.path = path; }
    public void setDuration(long duration) { this.duration = duration; }
    public void setAlbumArt(String albumArt) { this.albumArt = albumArt; }
    public void setSize(long size) { this.size = size; }

    // 格式化时长
    public String getFormattedDuration() {
        long minutes = (duration / 1000) / 60;
        long seconds = (duration / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}