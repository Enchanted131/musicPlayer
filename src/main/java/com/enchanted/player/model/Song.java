package com.enchanted.player.model;

public class Song {
    private String title;
    private String singer;
    private String filePath;
    private long duration;

    public Song(String title, String singer, String filePath) {
        this.title = title;
        this.singer = singer;
        this.filePath = filePath;
    }

    public String getSinger() {
        return singer;
    }

    public void setSinger(String singer) {
        this.singer = singer;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public String toString() {
        return title + "-" + singer;
    }
}
