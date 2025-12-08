package com.example.hangmanmemory2;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SharedPreferencesHelper {
    private static final String PREF_NAME = "HangmanMemoryPrefs";
    private static final String PLAYERS_KEY = "players";
    private static final String CURRENT_PLAYER_KEY = "current_player";
    private static final String PLAYER_SCORE_PREFIX = "score_";
    private static final String PLAYER_GAMES_PREFIX = "games_";
    private static final String PLAYER_WINS_PREFIX = "wins_";

    private SharedPreferences sharedPreferences;

    public SharedPreferencesHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Lấy danh sách tên người chơi
    public List<String> getPlayerNames() {
        try {
            Set<String> playerSet = sharedPreferences.getStringSet(PLAYERS_KEY, new HashSet<>());
            return new ArrayList<>(playerSet);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // Thêm người chơi mới
    public void addPlayer(String playerName) {
        try {
            Set<String> playerSet = new HashSet<>(getPlayerNames());
            playerSet.add(playerName);
            sharedPreferences.edit().putStringSet(PLAYERS_KEY, playerSet).apply();

            // Khởi tạo điểm số mặc định
            setPlayerScore(playerName, 0);
            setPlayerGames(playerName, 0);
            setPlayerWins(playerName, 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Xóa người chơi
    public void removePlayer(String playerName) {
        try {
            Set<String> playerSet = new HashSet<>(getPlayerNames());
            playerSet.remove(playerName);
            sharedPreferences.edit().putStringSet(PLAYERS_KEY, playerSet).apply();

            // Xóa điểm số
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.remove(PLAYER_SCORE_PREFIX + playerName)
                    .remove(PLAYER_GAMES_PREFIX + playerName)
                    .remove(PLAYER_WINS_PREFIX + playerName);
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Điểm số
    public int getPlayerScore(String playerName) {
        return sharedPreferences.getInt(PLAYER_SCORE_PREFIX + playerName, 0);
    }

    public void setPlayerScore(String playerName, int score) {
        sharedPreferences.edit().putInt(PLAYER_SCORE_PREFIX + playerName, score).apply();
    }

    public void addPlayerScore(String playerName, int points) {
        int currentScore = getPlayerScore(playerName);
        setPlayerScore(playerName, currentScore + points);
    }

    // Số game đã chơi
    public int getPlayerGames(String playerName) {
        return sharedPreferences.getInt(PLAYER_GAMES_PREFIX + playerName, 0);
    }

    public void setPlayerGames(String playerName, int games) {
        sharedPreferences.edit().putInt(PLAYER_GAMES_PREFIX + playerName, games).apply();
    }

    public void incrementPlayerGames(String playerName) {
        int currentGames = getPlayerGames(playerName);
        setPlayerGames(playerName, currentGames + 1);
    }

    // Số game thắng
    public int getPlayerWins(String playerName) {
        return sharedPreferences.getInt(PLAYER_WINS_PREFIX + playerName, 0);
    }

    public void setPlayerWins(String playerName, int wins) {
        sharedPreferences.edit().putInt(PLAYER_WINS_PREFIX + playerName, wins).apply();
    }

    public void incrementPlayerWins(String playerName) {
        int currentWins = getPlayerWins(playerName);
        setPlayerWins(playerName, currentWins + 1);
    }

    // Người chơi hiện tại
    public String getCurrentPlayer() {
        return sharedPreferences.getString(CURRENT_PLAYER_KEY, null);
    }

    public void setCurrentPlayer(String playerName) {
        sharedPreferences.edit().putString(CURRENT_PLAYER_KEY, playerName).apply();
    }

    // Tính tỷ lệ thắng
    public double getPlayerWinRate(String playerName) {
        int games = getPlayerGames(playerName);
        int wins = getPlayerWins(playerName);
        if (games == 0) return 0;
        return (wins * 100.0) / games;
    }
}