package com.musicplayer.util;

import javafx.util.Duration;

public class TimeUtil {
    public static String formatDuration(Duration duration) {
        if (duration == null || duration.isUnknown()) {
            return "00:00";
        }
        int seconds = (int) duration.toSeconds();
        int absSeconds = Math.abs(seconds);
        String positive = String.format("%02d:%02d", absSeconds / 60, absSeconds % 60);
        return seconds < 0 ? "-" + positive : positive;
    }
}
