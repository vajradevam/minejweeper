package org.vajradevam.minesweeper.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LeaderboardEntry implements Comparable<LeaderboardEntry> {
    private final String playerName;
    private final int timeSeconds;
    private final Difficulty difficulty;
    private final LocalDateTime timestamp;

    public LeaderboardEntry(String playerName, int timeSeconds, Difficulty difficulty) {
        this.playerName = playerName;
        this.timeSeconds = timeSeconds;
        this.difficulty = difficulty;
        this.timestamp = LocalDateTime.now();
    }

    public LeaderboardEntry(String playerName, int timeSeconds, Difficulty difficulty, LocalDateTime timestamp) {
        this.playerName = playerName;
        this.timeSeconds = timeSeconds;
        this.difficulty = difficulty;
        this.timestamp = timestamp;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getTimeSeconds() {
        return timeSeconds;
    }

    public String getFormattedTime() {
        int minutes = timeSeconds / 60;
        int seconds = timeSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return timestamp.format(formatter);
    }

    @Override
    public int compareTo(LeaderboardEntry other) {
        return Integer.compare(this.timeSeconds, other.timeSeconds);
    }
}
