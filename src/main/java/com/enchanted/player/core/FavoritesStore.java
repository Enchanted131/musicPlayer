package com.enchanted.player.core;

import com.enchanted.player.model.Song;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FavoritesStore {
    private static final String SEPARATOR = "\t";
    private final Path storePath;

    public FavoritesStore() {
        this.storePath = Paths.get(System.getProperty("user.home"), ".music-player", "favorites.tsv");
    }

    public List<Song> load() {
        List<Song> songs = new ArrayList<>();
        if (!Files.exists(storePath)) {
            return songs;
        }

        try {
            List<String> lines = Files.readAllLines(storePath, StandardCharsets.UTF_8);
            for (String line : lines) {
                String[] parts = line.split(SEPARATOR, 3);
                if (parts.length == 3) {
                    Song song = new Song(parts[0], parts[1], parts[2]);
                    song.setFavorite(true);
                    songs.add(song);
                }
            }
        } catch (IOException ignored) {
            return songs;
        }
        return songs;
    }

    public void save(List<Song> songs) {
        List<String> lines = new ArrayList<>();
        for (Song song : songs) {
            if (song.isFavorite()) {
                lines.add(song.getTitle() + SEPARATOR + song.getArtist() + SEPARATOR + song.getSourceLocation());
            }
        }

        try {
            Files.createDirectories(storePath.getParent());
            Files.write(storePath, lines, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // 收藏失败不影响播放，界面状态仍然保留到本次运行结束。
        }
    }

    public Path getStorePath() {
        return storePath;
    }
}
