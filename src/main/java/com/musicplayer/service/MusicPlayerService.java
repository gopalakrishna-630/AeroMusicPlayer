package com.musicplayer.service;

import com.musicplayer.model.Song;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;
import java.util.List;

public class MusicPlayerService {
    private MediaPlayer mediaPlayer;
    private final ObjectProperty<Song> currentSong = new SimpleObjectProperty<>();
    private final ObjectProperty<Duration> currentTime = new SimpleObjectProperty<>(Duration.ZERO);
    private final ObjectProperty<Duration> totalDuration = new SimpleObjectProperty<>(Duration.ZERO);
    private final DoubleProperty volume = new SimpleDoubleProperty(0.5);
    
    private final ObservableList<Song> queue = FXCollections.observableArrayList();
    private List<Song> currentPlaylist;
    private int currentIndex = -1;
    private boolean isShuffle = false;
    private boolean isRepeat = false;

    public ObservableList<Song> getQueue() { return queue; }
    public void enqueue(Song song) { if (song != null) queue.add(song); }

    public void playSong(Song song, List<Song> playlist) {
        if (song == null) return;
        
        if (playlist != null) {
            this.currentPlaylist = playlist;
            this.currentIndex = playlist.indexOf(song);
        }

        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        try {
            File file = new File(song.getFilePath());
            Media media = new Media(file.toURI().toString());
            mediaPlayer = new MediaPlayer(media);
            
            mediaPlayer.setOnError(() -> System.err.println("MediaPlayer Error: " + mediaPlayer.getError()));
            
            mediaPlayer.volumeProperty().bindBidirectional(volume);
            
            mediaPlayer.setOnReady(() -> {
                totalDuration.set(media.getDuration());
                currentSong.set(song);
                mediaPlayer.play();
            });
            
            mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> currentTime.set(newTime));

            mediaPlayer.setOnEndOfMedia(() -> {
                if (isRepeat) {
                    seek(Duration.ZERO);
                    mediaPlayer.play();
                } else {
                    playNext();
                }
            });
        } catch (Exception e) {
            System.err.println("Failed to load media: " + e.getMessage());
        }
    }

    public void play() { if (mediaPlayer != null) mediaPlayer.play(); }
    public void pause() { if (mediaPlayer != null) mediaPlayer.pause(); }
    public void stop() { if (mediaPlayer != null) mediaPlayer.stop(); }

    public void playNext() {
        if (!queue.isEmpty()) {
            Song next = queue.remove(0);
            playSong(next, null); // Keep existing playlist context
            return;
        }

        if (currentPlaylist == null || currentPlaylist.isEmpty()) return;
        
        if (isShuffle) {
            currentIndex = (int) (Math.random() * currentPlaylist.size());
        } else {
            currentIndex++;
            if (currentIndex >= currentPlaylist.size()) currentIndex = 0;
        }
        playSong(currentPlaylist.get(currentIndex), currentPlaylist);
    }

    public void playPrevious() {
        if (currentPlaylist == null || currentPlaylist.isEmpty()) return;
        currentIndex--;
        if (currentIndex < 0) currentIndex = currentPlaylist.size() - 1;
        playSong(currentPlaylist.get(currentIndex), currentPlaylist);
    }

    public void seek(Duration time) { if (mediaPlayer != null) mediaPlayer.seek(time); }

    public ObjectProperty<Song> currentSongProperty() { return currentSong; }
    public ObjectProperty<Duration> currentTimeProperty() { return currentTime; }
    public ObjectProperty<Duration> totalDurationProperty() { return totalDuration; }
    public DoubleProperty volumeProperty() { return volume; }

    public boolean isShuffle() { return isShuffle; }
    public void setShuffle(boolean shuffle) { isShuffle = shuffle; }
    public boolean isRepeat() { return isRepeat; }
    public void setRepeat(boolean repeat) { isRepeat = repeat; }
    
    public MediaPlayer.Status getStatus() {
        return mediaPlayer != null ? mediaPlayer.getStatus() : MediaPlayer.Status.UNKNOWN;
    }
}
