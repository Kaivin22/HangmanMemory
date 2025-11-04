package com.example.hangmanmemory2;

import android.content.SharedPreferences;
import android.os.Bundle;
//import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class HighScoresActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_high_scores);

        displayScores();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void displayScores() {
        SharedPreferences prefs = getSharedPreferences("HighScores", MODE_PRIVATE);

        TextView tvEasy = findViewById(R.id.tvEasyScore);
        TextView tvMedium = findViewById(R.id.tvMediumScore);
        TextView tvHard = findViewById(R.id.tvHardScore);

        // Dễ
        int easyBestTime = prefs.getInt("best_time_1", -1);
        int easyLeastWrong = prefs.getInt("least_wrong_1", -1);

        // Trung bình
        int mediumBestTime = prefs.getInt("best_time_2", -1);
        int mediumLeastWrong = prefs.getInt("least_wrong_2", -1);

        // Khó
        int hardBestTime = prefs.getInt("best_time_3", -1);
        int hardLeastWrong = prefs.getInt("least_wrong_3", -1);

        // Hiển thị kết quả
        tvEasy.setText(formatScore("Dễ", easyBestTime, easyLeastWrong));
        tvMedium.setText(formatScore("Trung bình", mediumBestTime, mediumLeastWrong));
        tvHard.setText(formatScore("Khó", hardBestTime, hardLeastWrong));
    }

    private String formatScore(String level, int bestTime, int leastWrong) {
        if (bestTime == -1 || leastWrong == -1) {
            return level + ": Chưa có thành tích";
        }

        int minutes = bestTime / 60;
        int seconds = bestTime % 60;

        return String.format("%s:\nThời gian: %02d:%02d\nSai: %d lần",
                level, minutes, seconds, leastWrong);
    }
}