package com.example.hangmanmemory2;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private ListView playerListView;
    private Button btnAddPlayer, btnDeletePlayer, btnViewRanking, btnStartGame, btnExit;
    private ArrayAdapter<String> adapter;
    private List<String> playerNames;
    private SharedPreferences playerPrefs;
    private int selectedPlayerPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        playerPrefs = getSharedPreferences("HangmanPlayers", MODE_PRIVATE);

        initViews();
        loadPlayers();
        setupListeners();
    }

    private void initViews() {
        playerListView = findViewById(R.id.playerListView);
        btnAddPlayer = findViewById(R.id.btnAddPlayer);
        btnDeletePlayer = findViewById(R.id.btnDeletePlayer);
        btnViewRanking = findViewById(R.id.btnViewRanking);
        btnStartGame = findViewById(R.id.btnStartGame);
        btnExit = findViewById(R.id.btnExit);

        playerNames = new ArrayList<>();
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_single_choice, playerNames);
        playerListView.setAdapter(adapter);
        playerListView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
    }

    private void loadPlayers() {
        Set<String> playerSet = playerPrefs.getStringSet("player_list", new HashSet<>());
        playerNames.clear();
        playerNames.addAll(playerSet);
        adapter.notifyDataSetChanged();
    }

    private void setupListeners() {
        // Chọn người chơi từ list
        playerListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectedPlayerPosition = position;
                playerListView.setItemChecked(position, true);
                Toast.makeText(MainActivity.this,
                        "Đã chọn: " + playerNames.get(position),
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Thêm người chơi mới
        btnAddPlayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddPlayerDialog();
            }
        });

        // Xóa người chơi
        btnDeletePlayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedPlayerPosition != -1) {
                    showDeleteConfirmationDialog();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Vui lòng chọn người chơi để xóa",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Xem bảng xếp hạng
        btnViewRanking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, HighScoresActivity.class);
                startActivity(intent);
            }
        });

        // Bắt đầu game
        btnStartGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedPlayerPosition != -1) {
                    String playerName = playerNames.get(selectedPlayerPosition);

                    // Lưu người chơi hiện tại
                    SharedPreferences.Editor editor = playerPrefs.edit();
                    editor.putString("current_player", playerName);
                    editor.apply();

                    Intent intent = new Intent(MainActivity.this, DifficultyActivity.class);
                    intent.putExtra("playerName", playerName);
                    startActivity(intent);
                } else {
                    Toast.makeText(MainActivity.this,
                            "Vui lòng chọn người chơi để bắt đầu",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Thoát game
        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishAffinity();
                System.exit(0);
            }
        });
    }

    private void showAddPlayerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm Người Chơi Mới");

        View view = getLayoutInflater().inflate(R.layout.dialog_add_player, null);
        TextInputEditText etPlayerName = view.findViewById(R.id.etPlayerName);

        builder.setView(view);
        builder.setPositiveButton("Thêm", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String playerName = etPlayerName.getText().toString().trim();
                if (!playerName.isEmpty()) {
                    // Kiểm tra tên đã tồn tại chưa
                    Set<String> playerSet = playerPrefs.getStringSet("player_list", new HashSet<>());
                    if (!playerSet.contains(playerName)) {
                        Set<String> newSet = new HashSet<>(playerSet);
                        newSet.add(playerName);
                        playerPrefs.edit().putStringSet("player_list", newSet).apply();

                        // Khởi tạo điểm số cho người chơi mới
                        SharedPreferences scoresPrefs = getSharedPreferences("HangmanScores", MODE_PRIVATE);
                        SharedPreferences.Editor scoresEditor = scoresPrefs.edit();
                        scoresEditor.putInt("score_" + playerName, 0);
                        scoresEditor.putInt("games_" + playerName, 0);
                        scoresEditor.putInt("wins_" + playerName, 0);
                        scoresEditor.apply();

                        loadPlayers();
                        Toast.makeText(MainActivity.this,
                                "Đã thêm người chơi: " + playerName,
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this,
                                "Tên người chơi đã tồn tại",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this,
                            "Vui lòng nhập tên người chơi",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void showDeleteConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận xóa");
        builder.setMessage("Bạn có chắc chắn muốn xóa người chơi '" +
                playerNames.get(selectedPlayerPosition) + "'?\n\nTất cả điểm số sẽ bị xóa!");

        builder.setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String playerName = playerNames.get(selectedPlayerPosition);

                // Xóa điểm số của người chơi này
                deletePlayerScores(playerName);

                // Xóa khỏi danh sách người chơi
                Set<String> playerSet = playerPrefs.getStringSet("player_list", new HashSet<>());
                Set<String> newSet = new HashSet<>(playerSet);
                newSet.remove(playerName);
                playerPrefs.edit().putStringSet("player_list", newSet).apply();

                // Xóa khỏi danh sách hiển thị
                playerNames.remove(selectedPlayerPosition);
                selectedPlayerPosition = -1;
                adapter.notifyDataSetChanged();

                Toast.makeText(MainActivity.this,
                        "Đã xóa người chơi: " + playerName,
                        Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void deletePlayerScores(String playerName) {
        SharedPreferences scoresPrefs = getSharedPreferences("HangmanScores", MODE_PRIVATE);
        SharedPreferences rankingPrefs = getSharedPreferences("RankingScores", MODE_PRIVATE);

        // Xóa thống kê tổng
        SharedPreferences.Editor editor = scoresPrefs.edit();
        editor.remove("score_" + playerName);
        editor.remove("games_" + playerName);
        editor.remove("wins_" + playerName);
        editor.apply();

        // Xóa điểm xếp hạng ở tất cả các độ khó
        SharedPreferences.Editor rankingEditor = rankingPrefs.edit();
        for (int difficulty = 1; difficulty <= 3; difficulty++) {
            // Xóa điểm cá nhân
            rankingEditor.remove(playerName + "_diff" + difficulty);

            // Xóa khỏi danh sách người chơi có điểm ở độ khó này
            String rankingListKey = "players_diff" + difficulty;
            Set<String> playerSet = rankingPrefs.getStringSet(rankingListKey, new HashSet<>());
            if (playerSet.contains(playerName)) {
                Set<String> newSet = new HashSet<>(playerSet);
                newSet.remove(playerName);
                rankingEditor.putStringSet(rankingListKey, newSet);
            }
        }
        rankingEditor.apply();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPlayers();
    }
}