package com.musicplayer.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import java.io.File;

public class Song {
    private final StringProperty title;
    private final StringProperty artist;
    private final StringProperty duration;
    private final String filePath;
    private final BooleanProperty isFavorite;

    public Song(String title, String artist, String duration, String filePath) {
        this.title = new SimpleStringProperty(title);
        this.artist = new SimpleStringProperty(artist);
        this.duration = new SimpleStringProperty(duration);
        this.filePath = filePath;
        this.isFavorite = new SimpleBooleanProperty(false);
    }

    public String getTitle() { return title.get(); }
    public StringProperty titleProperty() { return title; }
    
    public String getArtist() { return artist.get(); }
    public StringProperty artistProperty() { return artist; }
    
    public String getDuration() { return duration.get(); }
    public StringProperty durationProperty() { return duration; }
    
    public String getFilePath() { return filePath; }
    public File getFile() { return new File(filePath); }
    
    public boolean isFavorite() { return isFavorite.get(); }
    public void setFavorite(boolean fav) { isFavorite.set(fav); }
    public BooleanProperty favoriteProperty() { return isFavorite; }
    
    @Override
    public String toString() { return getTitle() + " - " + getArtist(); }
}
