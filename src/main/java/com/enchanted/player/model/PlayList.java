package com.enchanted.player.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PlayList {
    private final List<Song> songs = new ArrayList<>();
    private int currentIndex = -1;

    public void addSong(Song song) {
        if (!songs.contains(song)) {
            songs.add(song);
        }
    }

    public void addSongs(List<Song> newSongs) {
        for (Song song : newSongs) {
            addSong(song);
        }
    }

    public Song getNextSong() {
        if (songs.isEmpty()) {
            return null;
        }
        currentIndex = (currentIndex + 1) % songs.size();
        return songs.get(currentIndex);
    }

    public Song getPrevSong() {
        if (songs.isEmpty()) {
            return null;
        }
        currentIndex = (currentIndex - 1 + songs.size()) % songs.size();
        return songs.get(currentIndex);
    }

    public Song getCurrentSong() {
        if (songs.isEmpty() || currentIndex < 0 || currentIndex >= songs.size()) {
            return null;
        }
        return songs.get(currentIndex);
    }

    public void setCurrentSong(Song song) {
        currentIndex = songs.indexOf(song);
    }

    public List<Song> getAllSongs() {
        return songs;
    }

    public List<Song> search(String keyword, boolean favoritesOnly) {
        return songs.stream()
                .filter(song -> !favoritesOnly || song.isFavorite())
                .filter(song -> song.matches(keyword))
                .collect(Collectors.toList());
    }

    public int getCurrentIndex() {
        return currentIndex;
    }
}
