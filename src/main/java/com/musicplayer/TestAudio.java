package com.musicplayer;

import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class TestAudio {
    public static void main(String[] args) {
        Platform.startup(() -> {
            try {
                Media m = new Media(new java.io.File("/home/gopalakrishna/Downloads/audio/05_Naatu_Naatu.mp3").toURI().toString());
                System.out.println("Media created successfully.");
                MediaPlayer mp = new MediaPlayer(m);
                System.out.println("MediaPlayer created successfully.");
                
                mp.setOnError(() -> {
                    System.out.println("MediaPlayer ERROR: " + mp.getError());
                    Platform.exit();
                });
                
                mp.setOnReady(() -> {
                    System.out.println("MediaPlayer READY.");
                    Platform.exit();
                });
                
            } catch (Exception e) {
                System.out.println("EXCEPTION CAUGHT:");
                e.printStackTrace();
                Platform.exit();
            }
        });
    }
}
