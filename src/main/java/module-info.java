module com.musicplayer {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires jaudiotagger;

    opens com.musicplayer to javafx.fxml;
    opens com.musicplayer.controller to javafx.fxml;
    opens com.musicplayer.model to javafx.base;

    exports com.musicplayer;
    exports com.musicplayer.controller;
    exports com.musicplayer.model;
}
