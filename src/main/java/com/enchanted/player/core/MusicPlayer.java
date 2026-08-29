package com.enchanted.player.core;

import com.enchanted.player.model.Song;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

public class MusicPlayer {
    private final ReadOnlyObjectWrapper<Duration> currentTime = new ReadOnlyObjectWrapper<>(Duration.ZERO);
    private final ReadOnlyObjectWrapper<Duration> totalDuration = new ReadOnlyObjectWrapper<>(Duration.UNKNOWN);

    private MediaPlayer mediaPlayer;
    private Song currentSong;
    private Runnable endHandler;
    private Duration pendingSeek;

    public void play(Song song) {
        if (song == null) {
            return;
        }

        stop();
        currentSong = song;

        Media media = new Media(song.getSourceLocation());
        mediaPlayer = new MediaPlayer(media);
        currentTime.set(Duration.ZERO);
        totalDuration.set(Duration.UNKNOWN);

        mediaPlayer.currentTimeProperty().addListener((observable, oldValue, newValue) -> currentTime.set(newValue));
        mediaPlayer.totalDurationProperty().addListener((observable, oldValue, newValue) -> totalDuration.set(newValue));
        mediaPlayer.setOnReady(() -> {
            totalDuration.set(mediaPlayer.getTotalDuration());
            if (pendingSeek != null) {
                Duration target = pendingSeek;
                pendingSeek = null;
                seek(target);
            }
        });
        mediaPlayer.setOnEndOfMedia(() -> {
            if (endHandler != null) {
                endHandler.run();
            }
        });
        mediaPlayer.play();
    }

    public void resume() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
        }
    }

    public void pause() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }

    public void seek(Duration position) {
        if (mediaPlayer == null || position == null || !isUsableDuration(position)) {
            return;
        }

        if (mediaPlayer.getStatus() == MediaPlayer.Status.UNKNOWN) {
            pendingSeek = position;
            currentTime.set(position);
            return;
        }

        Duration target = position;
        Duration total = getTotalDuration();
        if (isUsableDuration(total) && target.greaterThan(total)) {
            target = total;
        }
        if (target.lessThan(Duration.ZERO)) {
            target = Duration.ZERO;
        }

        mediaPlayer.seek(target);
        currentTime.set(target);
    }

    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        currentSong = null;
        pendingSeek = null;
        currentTime.set(Duration.ZERO);
        totalDuration.set(Duration.UNKNOWN);
    }

    public boolean isPlaying() {
        return mediaPlayer != null
                && mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING;
    }

    public Song getCurrentSong() {
        return currentSong;
    }

    public Duration getCurrentTime() {
        return currentTime.get();
    }

    public Duration getTotalDuration() {
        return totalDuration.get();
    }

    public ReadOnlyObjectProperty<Duration> currentTimeProperty() {
        return currentTime.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<Duration> totalDurationProperty() {
        return totalDuration.getReadOnlyProperty();
    }

    private boolean isUsableDuration(Duration duration) {
        return duration != null && !duration.isUnknown() && !duration.isIndefinite();
    }

    public void setEndHandler(Runnable endHandler) {
        this.endHandler = endHandler;
    }
}