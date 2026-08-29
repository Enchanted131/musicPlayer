package com.enchanted.player.model;

import java.io.File;
import java.net.URI;
import java.nio.file.Paths;
import java.util.Objects;

public class Song {
    private final String title;
    private final String artist;
    private final String sourceLocation;
    private boolean favorite;

    public Song(String title, String filePath) {
        this.title = title;
        this.artist = "未知歌手";
        this.sourceLocation = new File(filePath).toURI().toString();
    }

    public Song(String title, String artist, String sourceLocation) {
        this.title = title;
        this.artist = artist;
        this.sourceLocation = sourceLocation;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getSourceLocation() {
        return sourceLocation;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public String getReadableLocation() {
        try {
            if (sourceLocation.startsWith("file:")) {
                return Paths.get(URI.create(sourceLocation)).toString();
            }
        } catch (IllegalArgumentException ignored) {
            return sourceLocation;
        }
        return sourceLocation;
    }

    public boolean matches(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }

        String key = keyword.trim().toLowerCase();
        return title.toLowerCase().contains(key)
                || artist.toLowerCase().contains(key)
                || getReadableLocation().toLowerCase().contains(key);
    }

    public static Song fromFile(File file) {
        String fileName = file.getName();
        int dotIndex = fileName.lastIndexOf('.');
        String title = dotIndex > 0 ? fileName.substring(0, dotIndex) : fileName;
        return new Song(title, "本地音乐", file.toURI().toString());
    }

    public static Song fromResource(String title, String artist, String resourceName) {
        java.net.URL resource = Song.class.getResource(resourceName);
        if (resource == null) {
            throw new IllegalArgumentException("找不到内置音频资源：" + resourceName);
        }
        return new Song(title, artist, resource.toExternalForm());
    }

    @Override
    public String toString() {
        return (favorite ? "★ " : "") + title + " - " + artist;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Song)) {
            return false;
        }
        Song song = (Song) o;
        return Objects.equals(sourceLocation, song.sourceLocation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sourceLocation);
    }
}
