package com.enchanted.player.core;

import com.enchanted.player.model.Song;

import javafx.util.Duration;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LyricsRepository {
    private static final Pattern TIMESTAMP = Pattern.compile("\\[(\\d{2}):(\\d{2})(?:[.:](\\d{1,3}))?\\]");

    public List<LyricLine> loadLyrics(Song song) {
        if (song == null) {
            return Collections.emptyList();
        }

        List<LyricLine> lyrics = loadFromResource(song);
        if (lyrics.isEmpty()) {
            lyrics = loadFromLocalFile(song);
        }
        if (lyrics.isEmpty()) {
            lyrics = createFallbackLyrics(song);
        }
        lyrics.sort(Comparator.comparing(LyricLine::getTime));
        return lyrics;
    }

    private List<LyricLine> loadFromResource(Song song) {
        URL resource = Song.class.getResource("/" + song.getTitle() + ".lrc");
        if (resource == null) {
            return Collections.emptyList();
        }

        try (InputStream inputStream = resource.openStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            return parse(reader);
        } catch (IOException ex) {
            return Collections.emptyList();
        }
    }

    private List<LyricLine> loadFromLocalFile(Song song) {
        try {
            URI uri = URI.create(song.getSourceLocation());
            if (!"file".equalsIgnoreCase(uri.getScheme())) {
                return Collections.emptyList();
            }
            Path audioPath = Paths.get(uri);
            String fileName = audioPath.getFileName().toString();
            int dotIndex = fileName.lastIndexOf('.');
            String lyricName = dotIndex >= 0 ? fileName.substring(0, dotIndex) + ".lrc" : fileName + ".lrc";
            Path lyricPath = audioPath.resolveSibling(lyricName);
            if (!Files.exists(lyricPath)) {
                return Collections.emptyList();
            }
            return parse(Files.readAllLines(lyricPath, StandardCharsets.UTF_8));
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    private List<LyricLine> parse(List<String> lines) {
        List<LyricLine> result = new ArrayList<>();
        for (String line : lines) {
            result.addAll(parseLine(line));
        }
        return result;
    }

    private List<LyricLine> parse(BufferedReader reader) throws IOException {
        List<LyricLine> result = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            result.addAll(parseLine(line));
        }
        return result;
    }

    private List<LyricLine> parseLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return Collections.emptyList();
        }

        Matcher matcher = TIMESTAMP.matcher(line);
        List<Duration> times = new ArrayList<>();
        int lastEnd = 0;
        while (matcher.find()) {
            times.add(toDuration(matcher.group(1), matcher.group(2), matcher.group(3)));
            lastEnd = matcher.end();
        }

        String text = line.substring(lastEnd).trim();
        if (times.isEmpty() || text.isEmpty()) {
            return Collections.emptyList();
        }

        List<LyricLine> result = new ArrayList<>();
        for (Duration time : times) {
            result.add(new LyricLine(time, text));
        }
        return result;
    }

    private Duration toDuration(String minutePart, String secondPart, String fractionPart) {
        double minutes = Double.parseDouble(minutePart);
        double seconds = Double.parseDouble(secondPart);
        double fraction = 0.0;
        if (fractionPart != null && !fractionPart.isEmpty()) {
            double raw = Double.parseDouble(fractionPart);
            if (fractionPart.length() == 1) {
                fraction = raw / 10.0;
            } else if (fractionPart.length() == 2) {
                fraction = raw / 100.0;
            } else {
                fraction = raw / 1000.0;
            }
        }
        return Duration.seconds(minutes * 60 + seconds + fraction);
    }

    private List<LyricLine> createFallbackLyrics(Song song) {
        List<LyricLine> result = new ArrayList<>();
        result.add(new LyricLine(Duration.ZERO, song.getTitle() + " - 示例歌词"));
        result.add(new LyricLine(Duration.seconds(12), "拖动进度条可以快进或回退"));
        result.add(new LyricLine(Duration.seconds(24), "如果同名 .lrc 存在，就会自动加载"));
        result.add(new LyricLine(Duration.seconds(36), "点击歌词行也可以跳转播放位置"));
        result.add(new LyricLine(Duration.seconds(48), "本地音乐只要把歌词放在同目录即可"));
        result.add(new LyricLine(Duration.seconds(60), "这是没有歌词文件时的示例内容"));
        return result;
    }
}