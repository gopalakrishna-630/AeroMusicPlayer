package com.musicplayer.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Playlist {
    private String name;
    private final ObservableList<Song> songs;

    public Playlist(String name) {
        this.name = name;
        this.songs = FXCollections.observableArrayList();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public ObservableList<Song> getSongs() { return songs; }
    public void addSong(Song song) { songs.add(song); }
    public void removeSong(Song song) { songs.remove(song); }
    
    @Override
    public String toString() { return name; }
}
