package com.enchanted.player.gui;

import com.enchanted.player.core.FavoritesStore;
import com.enchanted.player.core.LyricLine;
import com.enchanted.player.core.LyricsRepository;
import com.enchanted.player.core.MusicPlayer;
import com.enchanted.player.model.PlayList;
import com.enchanted.player.model.Song;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.List;

public class PlayerWindow {
    private final PlayList playList = new PlayList();
    private final MusicPlayer musicPlayer = new MusicPlayer();
    private final FavoritesStore favoritesStore = new FavoritesStore();
    private final LyricsRepository lyricsRepository = new LyricsRepository();
    private final ObservableList<Song> visibleSongs = FXCollections.observableArrayList();
    private final ObservableList<LyricLine> visibleLyrics = FXCollections.observableArrayList();

    private ListView<Song> songListView;
    private ListView<LyricLine> lyricListView;
    private TextField searchField;
    private ToggleButton favoritesOnlyButton;
    private Button playPauseButton;
    private Button favoriteButton;
    private Slider progressSlider;
    private Label currentTimeLabel;
    private Label totalTimeLabel;
    private Label statusLabel;
    private Label locationLabel;
    private boolean draggingProgress;

    public PlayerWindow() {
        loadInitialSongs();
        musicPlayer.setEndHandler(this::playNext);
    }

    public void show(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
        root.setTop(createToolbar(stage));
        root.setCenter(createMainContent());
        root.setBottom(createControlPanel());
        root.setStyle("-fx-background-color: #f7f8fb;");

        bindPlayerProgress();
        refreshSongList();
        updateSelectionDetails(null);

        Scene scene = new Scene(root, 880, 560);
        stage.setTitle("JavaFX 音乐播放器");
        stage.setScene(scene);
        stage.setMinWidth(760);
        stage.setMinHeight(500);
        stage.setOnCloseRequest(event -> musicPlayer.stop());
        stage.show();
    }

    private HBox createToolbar(Stage stage) {
        searchField = new TextField();
        searchField.setPromptText("搜索歌曲名称、歌手或音源位置");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> refreshSongList());
        HBox.setHgrow(searchField, Priority.ALWAYS);

        favoritesOnlyButton = new ToggleButton("只看收藏");
        favoritesOnlyButton.setOnAction(event -> refreshSongList());

        Button addButton = new Button("添加本地音乐");
        addButton.setOnAction(event -> addLocalSongs(stage));

        HBox toolbar = new HBox(10, searchField, favoritesOnlyButton, addButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 12, 0));
        return toolbar;
    }

    private SplitPane createMainContent() {
        songListView = createSongList();
        lyricListView = createLyricList();

        VBox songsPane = new VBox(8, new Label("音乐列表"), songListView);
        VBox lyricsPane = new VBox(8, new Label("歌词"), lyricListView);
        VBox.setVgrow(songListView, Priority.ALWAYS);
        VBox.setVgrow(lyricListView, Priority.ALWAYS);

        SplitPane splitPane = new SplitPane(songsPane, lyricsPane);
        splitPane.setDividerPositions(0.56);
        return splitPane;
    }

    private ListView<Song> createSongList() {
        ListView<Song> listView = new ListView<>(visibleSongs);
        listView.setCellFactory(view -> new ListCell<Song>() {
            @Override
            protected void updateItem(Song song, boolean empty) {
                super.updateItem(song, empty);
                if (empty || song == null) {
                    setText(null);
                } else {
                    String mark = song.isFavorite() ? "★ " : "";
                    setText(mark + song.getTitle() + "    " + song.getArtist() + "\n" + song.getReadableLocation());
                }
            }
        });
        listView.setOnMouseClicked(event -> {
            Song selected = listView.getSelectionModel().getSelectedItem();
            updateSelectionDetails(selected);
            if (selected != null && event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                playSong(selected);
            }
        });
        listView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateSelectionDetails(newValue));
        return listView;
    }

    private ListView<LyricLine> createLyricList() {
        ListView<LyricLine> listView = new ListView<>(visibleLyrics);
        listView.setPlaceholder(new Label("播放歌曲后显示歌词"));
        listView.setCellFactory(view -> new ListCell<LyricLine>() {
            @Override
            protected void updateItem(LyricLine lyric, boolean empty) {
                super.updateItem(lyric, empty);
                if (empty || lyric == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                    setOnMousePressed(null);
                    return;
                }

                Label timeLabel = new Label(lyric.getFormattedTime());
                timeLabel.setMinWidth(54);
                timeLabel.setStyle("-fx-text-fill: #697386;");

                Label textLabel = new Label(lyric.getText());
                textLabel.setWrapText(true);
                HBox.setHgrow(textLabel, Priority.ALWAYS);

                HBox row = new HBox(8, timeLabel, textLabel);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(6, 8, 6, 8));
                row.setStyle("-fx-cursor: hand;");

                setText(null);
                setGraphic(row);
                setStyle(isCurrentLyric(lyric)
                        ? "-fx-font-weight: bold; -fx-text-fill: #1f6feb; -fx-background-color: #eaf2ff;"
                        : "-fx-text-fill: #263445;");
                setOnMousePressed(event -> {
                    if (event.getButton() == MouseButton.PRIMARY) {
                        seekByLyric(lyric);
                        event.consume();
                    }
                });
            }
        });
        return listView;
    }
    private VBox createControlPanel() {
        statusLabel = new Label("请选择歌曲，或添加本地 MP3 文件");
        statusLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        locationLabel = new Label();
        locationLabel.setWrapText(true);
        locationLabel.setStyle("-fx-text-fill: #526070;");

        currentTimeLabel = new Label("00:00");
        totalTimeLabel = new Label("00:00");
        progressSlider = new Slider(0, 1, 0);
        progressSlider.setBlockIncrement(5);
        progressSlider.setDisable(true);
        HBox.setHgrow(progressSlider, Priority.ALWAYS);
        progressSlider.setOnMousePressed(event -> draggingProgress = true);
        progressSlider.setOnMouseReleased(event -> seekFromSlider());
        progressSlider.valueChangingProperty().addListener((observable, wasChanging, isChanging) -> {
            draggingProgress = isChanging;
            if (!isChanging) {
                seekFromSlider();
            }
        });

        HBox progressBox = new HBox(8, currentTimeLabel, progressSlider, totalTimeLabel);
        progressBox.setAlignment(Pos.CENTER_LEFT);

        Button prevButton = new Button("上一首");
        prevButton.setOnAction(event -> playPrevious());

        playPauseButton = new Button("播放");
        playPauseButton.setOnAction(event -> togglePlay());

        Button nextButton = new Button("下一首");
        nextButton.setOnAction(event -> playNext());

        favoriteButton = new Button("收藏");
        favoriteButton.setOnAction(event -> toggleFavorite());

        HBox controls = new HBox(10, prevButton, playPauseButton, nextButton, favoriteButton);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox panel = new VBox(8, statusLabel, locationLabel, progressBox, controls);
        panel.setPadding(new Insets(12, 0, 0, 0));
        return panel;
    }

    private void bindPlayerProgress() {
        musicPlayer.totalDurationProperty().addListener((observable, oldValue, newValue) -> {
            boolean available = isUsableDuration(newValue);
            progressSlider.setDisable(!available);
            if (available) {
                progressSlider.setMax(newValue.toSeconds());
                totalTimeLabel.setText(formatTime(newValue));
            } else {
                progressSlider.setMax(1);
                totalTimeLabel.setText("00:00");
            }
        });

        musicPlayer.currentTimeProperty().addListener((observable, oldValue, newValue) -> {
            if (!draggingProgress && isUsableDuration(newValue)) {
                syncProgressTo(newValue);
            }
            updateCurrentLyric(newValue);
        });
    }

    private void loadInitialSongs() {
        playList.addSong(Song.fromResource("Maroon", "Taylor Swift", "/Maroon.mp3"));
        playList.addSong(Song.fromResource("Opalite", "Taylor Swift", "/Opalite.mp3"));
        playList.addSong(Song.fromResource("Question", "Taylor Swift", "/Question.mp3"));

        List<Song> favorites = favoritesStore.load();
        for (Song favorite : favorites) {
            int index = playList.getAllSongs().indexOf(favorite);
            if (index >= 0) {
                playList.getAllSongs().get(index).setFavorite(true);
            } else {
                playList.addSong(favorite);
            }
        }
    }

    private void addLocalSongs(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("选择音乐文件");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("音频文件", "*.mp3", "*.wav", "*.m4a", "*.aac"));
        List<File> files = chooser.showOpenMultipleDialog(stage);
        if (files == null || files.isEmpty()) {
            return;
        }

        for (File file : files) {
            playList.addSong(Song.fromFile(file));
        }
        refreshSongList();
        statusLabel.setText("已添加 " + files.size() + " 首本地音乐");
    }

    private void refreshSongList() {
        if (visibleSongs == null || searchField == null || favoritesOnlyButton == null) {
            return;
        }

        String keyword = searchField.getText();
        boolean favoritesOnly = favoritesOnlyButton.isSelected();
        visibleSongs.setAll(playList.search(keyword, favoritesOnly));
        Song current = musicPlayer.getCurrentSong();
        if (current != null && visibleSongs.contains(current)) {
            songListView.getSelectionModel().select(current);
        }
    }

    private void playSong(Song song) {
        try {
            playList.setCurrentSong(song);
            musicPlayer.play(song);
            loadLyrics(song);
            songListView.getSelectionModel().select(song);
            playPauseButton.setText("暂停");
            statusLabel.setText("正在播放：" + song.getTitle() + " - " + song.getArtist());
            locationLabel.setText("音源位置：" + song.getReadableLocation());
        } catch (RuntimeException ex) {
            statusLabel.setText("播放失败：" + song.getTitle());
            locationLabel.setText(ex.getMessage());
            playPauseButton.setText("播放");
        }
    }

    private void loadLyrics(Song song) {
        visibleLyrics.setAll(lyricsRepository.loadLyrics(song));
        lyricListView.refresh();
        if (!visibleLyrics.isEmpty()) {
            lyricListView.getSelectionModel().select(0);
            lyricListView.scrollTo(0);
        }
    }

    private void togglePlay() {
        Song selected = songListView.getSelectionModel().getSelectedItem();
        if (musicPlayer.isPlaying()) {
            musicPlayer.pause();
            playPauseButton.setText("继续");
            Song current = musicPlayer.getCurrentSong();
            statusLabel.setText(current == null ? "已暂停" : "已暂停：" + current.getTitle());
            return;
        }

        if (musicPlayer.getCurrentSong() != null && selected == musicPlayer.getCurrentSong()) {
            musicPlayer.resume();
            playPauseButton.setText("暂停");
            statusLabel.setText("正在播放：" + selected.getTitle() + " - " + selected.getArtist());
        } else if (selected != null) {
            playSong(selected);
        } else if (!visibleSongs.isEmpty()) {
            playSong(visibleSongs.get(0));
        }
    }

    private void playNext() {
        Song next = playList.getNextSong();
        if (next != null) {
            playSong(next);
        }
    }

    private void playPrevious() {
        Song previous = playList.getPrevSong();
        if (previous != null) {
            playSong(previous);
        }
    }

    private void toggleFavorite() {
        Song selected = songListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        selected.setFavorite(!selected.isFavorite());
        favoritesStore.save(playList.getAllSongs());
        favoriteButton.setText(selected.isFavorite() ? "取消收藏" : "收藏");
        refreshSongList();
        songListView.getSelectionModel().select(selected);
        statusLabel.setText((selected.isFavorite() ? "已收藏：" : "已取消收藏：") + selected.getTitle());
    }

    private void seekByLyric(LyricLine lyric) {
        if (lyric == null) {
            return;
        }

        Duration target = lyric.getTime();
        musicPlayer.seek(target);
        syncProgressTo(target);

        int index = visibleLyrics.indexOf(lyric);
        if (index >= 0) {
            lyricListView.getSelectionModel().select(index);
            lyricListView.getFocusModel().focus(index);
            lyricListView.scrollTo(Math.max(0, index - 2));
        }
        lyricListView.refresh();
        statusLabel.setText("已跳转到歌词：" + lyric.getFormattedTime() + "  " + lyric.getText());
    }
    private void seekFromSlider() {
        if (progressSlider.isDisabled()) {
            draggingProgress = false;
            return;
        }

        Duration target = Duration.seconds(progressSlider.getValue());
        musicPlayer.seek(target);
        syncProgressTo(target);
        draggingProgress = false;
    }

    private void syncProgressTo(Duration duration) {
        if (!isUsableDuration(duration)) {
            currentTimeLabel.setText("00:00");
            progressSlider.setValue(0);
            return;
        }
        currentTimeLabel.setText(formatTime(duration));
        progressSlider.setValue(duration.toSeconds());
    }

    private void updateCurrentLyric(Duration currentTime) {
        if (!isUsableDuration(currentTime) || visibleLyrics.isEmpty()) {
            return;
        }

        int index = 0;
        for (int i = 0; i < visibleLyrics.size(); i++) {
            if (visibleLyrics.get(i).getTime().lessThanOrEqualTo(currentTime)) {
                index = i;
            } else {
                break;
            }
        }

        if (lyricListView.getSelectionModel().getSelectedIndex() != index) {
            lyricListView.getSelectionModel().select(index);
            lyricListView.scrollTo(Math.max(0, index - 2));
            lyricListView.refresh();
        }
    }

    private boolean isCurrentLyric(LyricLine lyric) {
        if (lyric == null || visibleLyrics.isEmpty()) {
            return false;
        }
        int selected = lyricListView == null ? -1 : lyricListView.getSelectionModel().getSelectedIndex();
        return selected >= 0 && visibleLyrics.get(selected) == lyric;
    }

    private boolean isUsableDuration(Duration duration) {
        return duration != null && !duration.isUnknown() && !duration.isIndefinite() && duration.greaterThanOrEqualTo(Duration.ZERO);
    }

    private String formatTime(Duration duration) {
        if (!isUsableDuration(duration)) {
            return "00:00";
        }
        long totalSeconds = Math.max(0, (long) Math.floor(duration.toSeconds()));
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private void updateSelectionDetails(Song selected) {
        if (favoriteButton == null || locationLabel == null) {
            return;
        }

        if (selected == null) {
            favoriteButton.setDisable(true);
            favoriteButton.setText("收藏");
            locationLabel.setText("收藏文件：" + favoritesStore.getStorePath());
        } else {
            favoriteButton.setDisable(false);
            favoriteButton.setText(selected.isFavorite() ? "取消收藏" : "收藏");
            locationLabel.setText("音源位置：" + selected.getReadableLocation());
        }
    }
}