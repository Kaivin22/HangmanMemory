package com.example.hangmanmemory2;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HighScoresActivity extends AppCompatActivity {

    private ListView listViewEasy, listViewMedium, listViewHard;
    private TextView tvEasyTitle, tvMediumTitle, tvHardTitle;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_high_scores);

        initViews();
        loadAllScores();

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void initViews() {
        listViewEasy = findViewById(R.id.listViewEasy);
        listViewMedium = findViewById(R.id.listViewMedium);
        listViewHard = findViewById(R.id.listViewHard);

        tvEasyTitle = findViewById(R.id.tvEasyTitle);
        tvMediumTitle = findViewById(R.id.tvMediumTitle);
        tvHardTitle = findViewById(R.id.tvHardTitle);

        btnBack = findViewById(R.id.btnBack);
    }

    private void loadAllScores() {
        // Tải điểm cho từng độ khó
        loadScoresForDifficulty(1, listViewEasy, tvEasyTitle, "DỄ");
        loadScoresForDifficulty(2, listViewMedium, tvMediumTitle, "TRUNG BÌNH");
        loadScoresForDifficulty(3, listViewHard, tvHardTitle, "KHÓ");
    }

    private void loadScoresForDifficulty(int difficulty, ListView listView, TextView titleView, String title) {
        SharedPreferences rankingPrefs = getSharedPreferences("RankingScores", MODE_PRIVATE);

        // Lấy danh sách người chơi đã có điểm ở độ khó này
        String rankingListKey = "players_diff" + difficulty;
        Set<String> playerSet = rankingPrefs.getStringSet(rankingListKey, new HashSet<>());

        List<PlayerRanking> rankings = new ArrayList<>();

        // Lấy điểm của từng người chơi
        for (String playerName : playerSet) {
            String playerScoreKey = playerName + "_diff" + difficulty;
            String scoreData = rankingPrefs.getString(playerScoreKey, "0_999999");

            if (!scoreData.equals("0_999999")) {
                String[] parts = scoreData.split("_");
                if (parts.length == 2) {
                    try {
                        int score = Integer.parseInt(parts[0]);
                        int time = Integer.parseInt(parts[1]);
                        rankings.add(new PlayerRanking(playerName, score, time));
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        // Sắp xếp: ưu tiên điểm cao, nếu điểm bằng thì ưu tiên thời gian ít
        Collections.sort(rankings, new Comparator<PlayerRanking>() {
            @Override
            public int compare(PlayerRanking r1, PlayerRanking r2) {
                // So sánh điểm trước
                if (r1.score != r2.score) {
                    return Integer.compare(r2.score, r1.score); // Điểm cao hơn xếp trước
                }
                // Nếu điểm bằng, so sánh thời gian
                return Integer.compare(r1.time, r2.time); // Thời gian ít hơn xếp trước
            }
        });

        // Tạo danh sách hiển thị
        List<String> displayList = new ArrayList<>();
        for (int i = 0; i < rankings.size(); i++) {
            PlayerRanking ranking = rankings.get(i);

            int minutes = ranking.time / 60;
            int seconds = ranking.time % 60;

            String entry = String.format("%d. %s\n   Điểm: %d/120 | Thời gian: %02d:%02d",
                    i + 1,
                    ranking.playerName,
                    ranking.score,
                    minutes,
                    seconds);
            displayList.add(entry);
        }

        if (displayList.isEmpty()) {
            displayList.add("Chưa có thành tích");
        }

        // Cập nhật UI
        titleView.setText(title + " (" + rankings.size() + " người chơi)");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, displayList);
        listView.setAdapter(adapter);
    }

    // Lớp hỗ trợ lưu điểm xếp hạng
    private static class PlayerRanking {
        String playerName;
        int score;
        int time; // thời gian tính bằng giây

        PlayerRanking(String playerName, int score, int time) {
            this.playerName = playerName;
            this.score = score;
            this.time = time;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllScores();
    }
}