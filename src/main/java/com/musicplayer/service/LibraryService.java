package com.musicplayer.service;

import com.musicplayer.model.Song;
import com.musicplayer.model.Playlist;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.io.File;

public class LibraryService {
    private final ObservableList<Song> allSongs;
    private final ObservableList<Playlist> playlists;
    private final Playlist favoritesPlaylist;
    private final FilteredList<Song> filteredSongs;

    private static final String LIBRARY_FILE = System.getProperty("user.home") + "/.aero_music_library.txt";

    public LibraryService() {
        allSongs = FXCollections.observableArrayList();
        filteredSongs = new FilteredList<>(allSongs, s -> true);
        
        playlists = FXCollections.observableArrayList();
        playlists.add(new Playlist("All Songs"));
        favoritesPlaylist = new Playlist("Favorites");
        playlists.add(favoritesPlaylist);
        
        loadLibraryFromFile();
    }

    private void loadLibraryFromFile() {
        File file = new File(LIBRARY_FILE);
        if (!file.exists()) return;
        
        Playlist allSongsPlaylist = playlists.get(0);
        
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    File songFile = new File(parts[0]);
                    if (songFile.exists()) {
                        Song song = new Song(parts[1], parts[2], parts[3], parts[0]);
                        if (Boolean.parseBoolean(parts[4])) {
                            song.setFavorite(true);
                            favoritesPlaylist.addSong(song);
                        }
                        allSongs.add(song);
                        allSongsPlaylist.addSong(song);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load library: " + e.getMessage());
        }
    }

    public void saveLibraryToFile() {
        try (java.io.PrintWriter out = new java.io.PrintWriter(new java.io.FileWriter(LIBRARY_FILE))) {
            for (Song song : allSongs) {
                out.println(song.getFilePath() + "|" + song.getTitle() + "|" + song.getArtist() + "|" + song.getDuration() + "|" + song.isFavorite());
            }
        } catch (Exception e) {
            System.err.println("Failed to save library: " + e.getMessage());
        }
    }

    public ObservableList<Song> getAllSongs() { return allSongs; }
    public FilteredList<Song> getFilteredSongs() { return filteredSongs; }
    public ObservableList<Playlist> getPlaylists() { return playlists; }

    public void loadSongsFromDirectory(File directory) {
        if (directory != null && directory.isDirectory()) {
            Playlist allSongsPlaylist = playlists.get(0);
            scanDirectory(directory, allSongsPlaylist);
            saveLibraryToFile();
        }
    }

    private void scanDirectory(File directory, Playlist allSongsPlaylist) {
        File[] files = directory.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, allSongsPlaylist); // Recursive call
            } else {
                String lower = file.getName().toLowerCase();
                if (lower.endsWith(".mp3") || lower.endsWith(".wav")) {
                    String name = file.getName();
                    String title = name.substring(0, name.lastIndexOf('.'));
                    String artist = "Unknown Artist";
                    String durationStr = "00:00";
                    
                    try {
                        org.jaudiotagger.audio.AudioFile f = org.jaudiotagger.audio.AudioFileIO.read(file);
                        int trackLength = f.getAudioHeader().getTrackLength();
                        durationStr = String.format("%02d:%02d", trackLength / 60, trackLength % 60);
                        
                        org.jaudiotagger.tag.Tag tag = f.getTag();
                        if (tag != null) {
                            String tagTitle = tag.getFirst(org.jaudiotagger.tag.FieldKey.TITLE);
                            String tagArtist = tag.getFirst(org.jaudiotagger.tag.FieldKey.ARTIST);
                            if (tagTitle != null && !tagTitle.trim().isEmpty()) title = tagTitle.trim();
                            if (tagArtist != null && !tagArtist.trim().isEmpty()) artist = tagArtist.trim();
                        } else {
                            String[] parts = title.split(" - ");
                            if (parts.length > 1) {
                                artist = parts[0].trim();
                                title = parts[1].trim();
                            }
                        }
                    } catch (Exception e) {
                        // Fallback to filename parsing
                        String[] parts = title.split(" - ");
                        if (parts.length > 1) {
                            artist = parts[0].trim();
                            title = parts[1].trim();
                        }
                    }
                    
                    Song song = new Song(title, artist, durationStr, file.getAbsolutePath());
                    
                    boolean exists = allSongs.stream().anyMatch(s -> s.getFilePath().equals(song.getFilePath()));
                    if (!exists) {
                        allSongs.add(song);
                        allSongsPlaylist.addSong(song);
                    }
                }
            }
        }
    }
    
    public void createPlaylist(String name) {
        playlists.add(new Playlist(name));
    }
    
    public void clearLibrary() {
        allSongs.clear();
        playlists.get(0).getSongs().clear();
        favoritesPlaylist.getSongs().clear();
        saveLibraryToFile();
    }

    public void toggleFavorite(Song song) {
        if (song.isFavorite()) {
            song.setFavorite(false);
            favoritesPlaylist.removeSong(song);
        } else {
            song.setFavorite(true);
            if (!favoritesPlaylist.getSongs().contains(song)) {
                favoritesPlaylist.addSong(song);
            }
        }
        saveLibraryToFile();
    }

    public void filterSongs(String query) {
        if (query == null || query.trim().isEmpty()) {
            filteredSongs.setPredicate(s -> true);
        } else {
            String lowerQuery = query.toLowerCase();
            filteredSongs.setPredicate(s -> 
                s.getTitle().toLowerCase().contains(lowerQuery) || 
                s.getArtist().toLowerCase().contains(lowerQuery)
            );
        }
    }
}
