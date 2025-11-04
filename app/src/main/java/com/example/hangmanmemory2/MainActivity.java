package com.example.hangmanmemory2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnStart = findViewById(R.id.btnStart);
        Button btnHighScores = findViewById(R.id.btnHighScores);
        Button btnExit = findViewById(R.id.btnExit);

        // Nút "Bắt đầu chơi" - chuyển đến màn hình chọn độ khó
        btnStart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DifficultyActivity.class);
            startActivity(intent);
        });

        // Nút "Thành tích" - chuyển đến màn hình thành tích
        btnHighScores.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HighScoresActivity.class);
            startActivity(intent);
        });

        // Nút "Thoát" - đóng ứng dụng
        btnExit.setOnClickListener(v -> finish());
    }
}