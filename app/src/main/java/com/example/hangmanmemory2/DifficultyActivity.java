package com.example.hangmanmemory2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DifficultyActivity extends AppCompatActivity {

    private String playerName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_difficulty);

        // Nhận playerName từ MainActivity
        playerName = getIntent().getStringExtra("playerName");

        // Debug log
        Log.d("DifficultyActivity", "Received playerName from Intent: " + playerName);

        if (playerName == null) {
            // Thử lấy từ SharedPreferences
            SharedPreferencesHelper helper = new SharedPreferencesHelper(this);
            playerName = helper.getCurrentPlayer();
            Log.d("DifficultyActivity", "Got playerName from SharedPreferences: " + playerName);
        }

        Button btnEasy = findViewById(R.id.btnEasy);
        Button btnMedium = findViewById(R.id.btnMedium);
        Button btnHard = findViewById(R.id.btnHard);
        Button btnBack = findViewById(R.id.btnBack);

        btnEasy.setOnClickListener(v -> startGame(1));
        btnMedium.setOnClickListener(v -> startGame(2));
        btnHard.setOnClickListener(v -> startGame(3));
        btnBack.setOnClickListener(v -> finish());
    }

    private void startGame(int difficulty) {
        if (playerName == null || playerName.isEmpty()) {
            // Nếu không có playerName, quay lại MainActivity
            Toast.makeText(this, "Lỗi: Không tìm thấy người chơi. Vui lòng chọn lại.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Intent intent = new Intent(DifficultyActivity.this, GameActivity.class);
        intent.putExtra("difficulty", difficulty);
        intent.putExtra("playerName", playerName);
        startActivity(intent);
    }
}