package com.enchanted.player.core;

import javafx.util.Duration;

public class LyricLine {
    private final Duration time;
    private final String text;

    public LyricLine(Duration time, String text) {
        this.time = time;
        this.text = text;
    }

    public Duration getTime() {
        return time;
    }

    public String getText() {
        return text;
    }

    public String getFormattedTime() {
        long totalSeconds = Math.max(0, (long) Math.floor(time.toSeconds()));
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    public String toString() {
        return getFormattedTime() + "  " + text;
    }
}