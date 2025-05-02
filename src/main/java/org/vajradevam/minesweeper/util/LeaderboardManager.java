package org.vajradevam.minesweeper.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.vajradevam.minesweeper.model.Difficulty;
import org.vajradevam.minesweeper.model.LeaderboardEntry;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class LeaderboardManager {
    private static final String LEADERBOARD_FILE = "minesweeper_leaderboard.json";
    private static final int MAX_ENTRIES_PER_DIFFICULTY = 10;
    private final Gson gson;
    private final Path leaderboardPath;
    private Map<Difficulty, List<LeaderboardEntry>> leaderboards;

    public LeaderboardManager() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();

        String userHome = System.getProperty("user.home");
        Path appDir = Paths.get(userHome, ".minesweeper");
        this.leaderboardPath = appDir.resolve(LEADERBOARD_FILE);

        try {
            Files.createDirectories(appDir);
        } catch (IOException e) {
            e.printStackTrace();
        }

        this.leaderboards = new HashMap<>();
        loadLeaderboard();
    }

    public void addEntry(LeaderboardEntry entry) {
        Difficulty difficulty = entry.getDifficulty();
        if (difficulty == Difficulty.CUSTOM) {
            return;
        }

        leaderboards.computeIfAbsent(difficulty, k -> new ArrayList<>()).add(entry);

        List<LeaderboardEntry> entries = leaderboards.get(difficulty);
        Collections.sort(entries);

        if (entries.size() > MAX_ENTRIES_PER_DIFFICULTY) {
            leaderboards.put(difficulty, entries.subList(0, MAX_ENTRIES_PER_DIFFICULTY));
        }

        saveLeaderboard();
    }

    public List<LeaderboardEntry> getEntries(Difficulty difficulty) {
        return leaderboards.getOrDefault(difficulty, new ArrayList<>());
    }

    public boolean isTopScore(int timeSeconds, Difficulty difficulty) {
        if (difficulty == Difficulty.CUSTOM) {
            return false;
        }

        List<LeaderboardEntry> entries = getEntries(difficulty);
        if (entries.isEmpty() || entries.size() < MAX_ENTRIES_PER_DIFFICULTY) {
            return true;
        }

        return timeSeconds < entries.get(entries.size() - 1).getTimeSeconds();
    }

    private void saveLeaderboard() {
        try (Writer writer = new FileWriter(leaderboardPath.toFile())) {
            Map<String, List<LeaderboardEntry>> dataToSave = leaderboards.entrySet().stream()
                    .collect(Collectors.toMap(
                            e -> e.getKey().name(),
                            Map.Entry::getValue
                    ));
            gson.toJson(dataToSave, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadLeaderboard() {
        if (!Files.exists(leaderboardPath)) {
            return;
        }

        try (Reader reader = new FileReader(leaderboardPath.toFile())) {
            Type type = new TypeToken<Map<String, List<LeaderboardEntry>>>(){}.getType();
            Map<String, List<LeaderboardEntry>> loadedData = gson.fromJson(reader, type);

            if (loadedData != null) {
                leaderboards = loadedData.entrySet().stream()
                        .collect(Collectors.toMap(
                                e -> Difficulty.valueOf(e.getKey()),
                                Map.Entry::getValue
                        ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void clearLeaderboard() {
        leaderboards.clear();
        saveLeaderboard();
    }
}
