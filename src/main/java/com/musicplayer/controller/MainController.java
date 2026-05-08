package com.musicplayer.controller;

import com.musicplayer.model.Playlist;
import com.musicplayer.model.Song;
import com.musicplayer.service.LibraryService;
import com.musicplayer.service.MusicPlayerService;
import com.musicplayer.util.TimeUtil;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.util.Duration;

import java.io.File;

public class MainController {

    @FXML private TextField searchField;
    @FXML private ListView<Playlist> playlistView;
    @FXML private Label currentPlaylistLabel;
    
    @FXML private TableView<Song> songTable;
    @FXML private TableColumn<Song, String> titleColumn;
    @FXML private TableColumn<Song, String> artistColumn;
    @FXML private TableColumn<Song, String> durationColumn;
    @FXML private TableColumn<Song, Void> actionColumn;
    
    @FXML private VBox queuePanel;
    @FXML private ListView<Song> queueView;
    
    @FXML private Label currentSongLabel;
    @FXML private Label currentArtistLabel;
    @FXML private Label currentTimeLabel;
    @FXML private Label totalTimeLabel;
    
    @FXML private Slider progressSlider;
    @FXML private Slider volumeSlider;
    
    @FXML private Button playPauseBtn;
    @FXML private ToggleButton shuffleBtn;
    @FXML private ToggleButton repeatBtn;

    private final LibraryService libraryService = new LibraryService();
    private final MusicPlayerService playerService = new MusicPlayerService();
    private boolean isSeeking = false;

    @FXML
    public void initialize() {
        setupTables();
        setupSidebar();
        setupQueue();
        setupPlayerBindings();
        setupListeners();
        
        // Force the UI to draw the pre-loaded library after the window is shown
        Platform.runLater(() -> {
            Playlist current = playlistView.getSelectionModel().getSelectedItem();
            songTable.setItems(null);
            if (current != null && !current.getName().equals("All Songs")) {
                songTable.setItems(current.getSongs());
            } else {
                songTable.setItems(libraryService.getFilteredSongs());
            }
        });
    }

    private void setupSidebar() {
        playlistView.setItems(libraryService.getPlaylists());
        playlistView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Playlist item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String icon = item.getName().equals("Favorites") ? "❤  " : "♫  ";
                    setText(icon + item.getName());
                }
            }
        });

        if (!libraryService.getPlaylists().isEmpty()) {
            playlistView.getSelectionModel().select(0);
        }

        playlistView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                currentPlaylistLabel.setText(newVal.getName());
                if (newVal.getName().equals("All Songs")) {
                    songTable.setItems(libraryService.getFilteredSongs());
                } else {
                    songTable.setItems(newVal.getSongs());
                }
            }
        });
    }

    private void setupTables() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        artistColumn.setCellValueFactory(new PropertyValueFactory<>("artist"));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));

        songTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Song song, boolean empty) {
                super.updateItem(song, empty);
                if (song == null || empty) {
                    getStyleClass().remove("playing-row");
                } else {
                    if (song.equals(playerService.currentSongProperty().get())) {
                        if (!getStyleClass().contains("playing-row")) {
                            getStyleClass().add("playing-row");
                        }
                    } else {
                        getStyleClass().remove("playing-row");
                    }
                }
            }
        });

        playerService.currentSongProperty().addListener((obs, oldVal, newVal) -> {
            songTable.refresh();
        });

        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button favBtn = new Button();
            private final Button queueBtn = new Button("+");
            private final HBox pane = new HBox(15, favBtn, queueBtn);

            {
                favBtn.getStyleClass().add("icon-btn");
                queueBtn.getStyleClass().add("icon-btn");
                pane.setAlignment(javafx.geometry.Pos.CENTER);
                
                pane.visibleProperty().bind(Bindings.createBooleanBinding(() -> {
                    TableRow<?> row = getTableRow();
                    return row != null && row.isHover() && !isEmpty();
                }, hoverProperty(), itemProperty()));

                favBtn.setOnAction(e -> {
                    Song song = getTableView().getItems().get(getIndex());
                    libraryService.toggleFavorite(song);
                    updateItem(null, emptyProperty().get()); 
                });
                
                queueBtn.setOnAction(e -> {
                    Song song = getTableView().getItems().get(getIndex());
                    playerService.enqueue(song);
                    if (!queuePanel.isVisible()) toggleQueuePanel();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Song song = (Song) getTableRow().getItem();
                    favBtn.setText(song.isFavorite() ? "❤" : "♡");
                    setGraphic(pane);
                }
            }
        });

        songTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Song selected = songTable.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    playerService.playSong(selected, songTable.getItems());
                }
            }
        });
    }
    
    private void setupQueue() {
        queueView.setItems(playerService.getQueue());
        queueView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Song song, boolean empty) {
                super.updateItem(song, empty);
                setText(empty || song == null ? null : song.getTitle());
            }
        });
        
        if (playerService.getQueue().isEmpty()) {
            queuePanel.setVisible(false);
            queuePanel.setManaged(false);
        }
        
        playerService.getQueue().addListener((ListChangeListener<Song>) c -> {
            if (playerService.getQueue().isEmpty() && queuePanel.isVisible()) {
                toggleQueuePanel();
            }
        });
    }

    @FXML
    private void toggleQueuePanel() {
        boolean isVisible = queuePanel.isVisible();
        queuePanel.setVisible(!isVisible);
        queuePanel.setManaged(!isVisible);
    }

    private void setupPlayerBindings() {
        playerService.currentSongProperty().addListener((obs, oldSong, newSong) -> {
            if (newSong != null) {
                currentSongLabel.setText(newSong.getTitle());
                currentArtistLabel.setText(newSong.getArtist());
                playPauseBtn.setText("⏸");
            }
        });

        playerService.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (!isSeeking) {
                currentTimeLabel.setText(TimeUtil.formatDuration(newTime));
                Duration total = playerService.totalDurationProperty().get();
                if (total != null && total.toMillis() > 0) {
                    progressSlider.setValue(newTime.toMillis() / total.toMillis() * 100.0);
                }
            }
        });

        playerService.totalDurationProperty().addListener((obs, oldTime, newTime) -> {
            totalTimeLabel.setText(TimeUtil.formatDuration(newTime));
        });

        volumeSlider.valueProperty().bindBidirectional(playerService.volumeProperty());
        volumeSlider.setValue(0.5);
    }

    private void setupListeners() {
        progressSlider.valueChangingProperty().addListener((obs, wasChanging, isChanging) -> {
            isSeeking = isChanging;
            if (!isChanging) seekFromSlider();
        });

        progressSlider.setOnMouseReleased(event -> {
            if (!isSeeking) seekFromSlider();
        });
        
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            libraryService.filterSongs(newVal);
            if (newVal != null && !newVal.isEmpty()) {
                playlistView.getSelectionModel().select(0);
            }
        });
    }

    private void seekFromSlider() {
        Duration total = playerService.totalDurationProperty().get();
        if (total != null && total.toMillis() > 0) {
            double percent = progressSlider.getValue() / 100.0;
            playerService.seek(total.multiply(percent));
        }
    }

    @FXML
    private void handlePlayPause() {
        Song selected = songTable.getSelectionModel().getSelectedItem();
        Song current = playerService.currentSongProperty().get();

        if (playerService.getStatus() == javafx.scene.media.MediaPlayer.Status.PLAYING) {
            playerService.pause();
            playPauseBtn.setText("▶");
        } else {
            if (selected != null && !selected.equals(current)) {
                playerService.playSong(selected, songTable.getItems());
                return;
            }
            if (playerService.getStatus() == javafx.scene.media.MediaPlayer.Status.UNKNOWN) {
                if (selected != null) {
                    playerService.playSong(selected, songTable.getItems());
                } else {
                    playerService.playNext();
                }
                return;
            }
            playerService.play();
            playPauseBtn.setText("⏸");
        }
    }

    @FXML private void handlePrev() { playerService.playPrevious(); }
    @FXML private void handleNext() { playerService.playNext(); }
    @FXML private void handleShuffle() { playerService.setShuffle(shuffleBtn.isSelected()); }
    @FXML private void handleRepeat() { playerService.setRepeat(repeatBtn.isSelected()); }

    @FXML
    private void handleLoadFolder() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Music Folder");
        File selectedDirectory = chooser.showDialog(playlistView.getScene().getWindow());
        
        if (selectedDirectory != null) {
            libraryService.loadSongsFromDirectory(selectedDirectory);
            
            // Force the TableView to completely redraw and hide the placeholder
            Playlist current = playlistView.getSelectionModel().getSelectedItem();
            songTable.setItems(null);
            if (current != null && !current.getName().equals("All Songs")) {
                songTable.setItems(current.getSongs());
            } else {
                playlistView.getSelectionModel().select(0);
                songTable.setItems(libraryService.getFilteredSongs());
            }
        }
    }
    
    @FXML
    private void handleClearLibrary() {
        libraryService.clearLibrary();
        playerService.stop();
        songTable.setItems(null);
        playlistView.getSelectionModel().select(0);
        songTable.setItems(libraryService.getFilteredSongs());
        currentSongLabel.setText("Not Playing");
        currentArtistLabel.setText("—");
        playPauseBtn.setText("▶");
    }
    
    @FXML private void handleExit() { Platform.exit(); System.exit(0); }
}
