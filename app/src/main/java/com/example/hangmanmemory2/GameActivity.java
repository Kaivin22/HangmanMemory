package com.example.hangmanmemory2;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.DisplayMetrics;
import android.util.Log;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameActivity extends AppCompatActivity {
    private int difficulty;
    private int totalTime;
    private int maxWrongAttempts;
    private int columns;
    private int totalCards;
    private CountDownTimer timer;
    private int wrongAttempts = 0;
    private TextView tvTime, tvScore;
    private Button btnPause, btnExit;
    private boolean isPaused = false;

    // Biến cho memory game
    private List<Integer> cardValues;
    private boolean[] cardRevealed;
    private boolean[] cardMatched;
    private int firstSelected = -1;
    private int secondSelected = -1;
    private boolean isWaiting = false;

    private long startTime;
    private long timeRemaining = 0;
    private String playerName;
    private int score = 0;
    private int correctPairs = 0;
    private int totalPairs;
    private int pointsPerCorrect;
    private int pointsPerWrong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Lấy độ khó từ intent
        difficulty = getIntent().getIntExtra("difficulty", 1);
        playerName = getIntent().getStringExtra("playerName");

        if (playerName == null || playerName.isEmpty()) {
            Toast.makeText(this, "Lỗi: Không tìm thấy người chơi", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Log.d("GameActivity", "Player: " + playerName + ", Difficulty: " + difficulty);

        setupDifficulty();
        initGame();
        initViews();
        startGame();
    }

    private void setupDifficulty() {
        switch (difficulty) {
            case 1: // Dễ
                totalTime = 60; // 1 phút
                maxWrongAttempts = 7;
                columns = 3;
                totalCards = 12;
                pointsPerCorrect = 20; // +20 điểm mỗi cặp đúng
                pointsPerWrong = 20;   // -20 điểm mỗi lần sai
                break;
            case 2: // Trung bình
                totalTime = 120; // 2 phút
                maxWrongAttempts = 9;
                columns = 4;
                totalCards = 16;
                pointsPerCorrect = 15; // +15 điểm mỗi cặp đúng
                pointsPerWrong = 15;   // -15 điểm mỗi lần sai
                break;
            case 3: // Khó
                totalTime = 180; // 3 phút
                maxWrongAttempts = 11;
                columns = 4;
                totalCards = 20;
                pointsPerCorrect = 12; // +12 điểm mỗi cặp đúng
                pointsPerWrong = 12;   // -12 điểm mỗi lần sai
                break;
            default:
                totalTime = 120;
                maxWrongAttempts = 7;
                columns = 3;
                totalCards = 12;
                pointsPerCorrect = 20;
                pointsPerWrong = 20;
                break;
        }
        totalPairs = totalCards / 2;
        timeRemaining = totalTime * 1000L;

        Log.d("GameActivity", "Difficulty setup: " + difficulty +
                ", Cards: " + totalCards + ", Pairs: " + totalPairs +
                ", Points: +" + pointsPerCorrect + "/-" + pointsPerWrong);
    }

    private void initGame() {
        // Khởi tạo mảng trạng thái
        cardRevealed = new boolean[totalCards];
        cardMatched = new boolean[totalCards];

        // Tạo danh sách card values - chỉ sử dụng số lượng card cần thiết
        cardValues = new ArrayList<>();
        int pairs = totalCards / 2;

        // Sử dụng card từ 0 đến pairs-1
        for (int i = 0; i < pairs; i++) {
            cardValues.add(i);
            cardValues.add(i);
        }

        // Xáo trộn
        Collections.shuffle(cardValues);

        Log.d("GameActivity", "Game initialized with " + totalCards + " cards, " + pairs + " pairs");
    }

    private void initViews() {
        tvTime = findViewById(R.id.tvTime);
        tvScore = findViewById(R.id.tvScore);
        btnPause = findViewById(R.id.btnPause);
        btnExit = findViewById(R.id.btnExit);

        btnPause.setOnClickListener(v -> togglePause());
        btnExit.setOnClickListener(v -> showExitConfirm());

        // Cập nhật hiển thị điểm
        updateScoreDisplay();

        // Tạo GridLayout động
        GridLayout gridLayout = findViewById(R.id.gridLayout);
        gridLayout.removeAllViews(); // Xóa views cũ nếu có
        gridLayout.setColumnCount(columns);

        final int cardSize = getCardSize();
        for (int i = 0; i < totalCards; i++) {
            final int position = i;
            ImageView card = new ImageView(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = cardSize;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(4, 4, 4, 4);
            card.setLayoutParams(params);

            // Đặt ảnh mặt sau
            card.setImageResource(R.color.card);
            card.setTag(R.drawable.ic_launcher_background); // Lưu tag để reset

            card.setOnClickListener(v -> onCardClick(card, position));
            gridLayout.addView(card);
        }

        Log.d("GameActivity", "Grid created with " + columns + " columns, " + totalCards + " cards");
    }

    private int getCardSize() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenWidth = displayMetrics.widthPixels;

        // Tính toán kích thước card dựa trên số cột
        int cardWidth = (screenWidth - (columns * 8)) / columns;
        return cardWidth; // Bỏ giới hạn chiều cao
    }

    private void onCardClick(ImageView card, int position) {
        if (isPaused || isWaiting || cardRevealed[position] || cardMatched[position]) {
            return;
        }

        // Lật card
        revealCard(card, position);

        if (firstSelected == -1) {
            // Chọn card đầu tiên
            firstSelected = position;
        } else {
            // Chọn card thứ hai
            secondSelected = position;
            isWaiting = true;

            // Kiểm tra matching sau 1 giây
            card.postDelayed(() -> checkMatch(), 1000);
        }
    }

    private void revealCard(ImageView card, int position) {
        cardRevealed[position] = true;
        int[] cardResources = getCardResources();
        int cardIndex = cardValues.get(position);

        // Kiểm tra index hợp lệ
        if (cardIndex >= 0 && cardIndex < cardResources.length) {
            card.setImageResource(cardResources[cardIndex]);
        } else {
            card.setImageResource(R.drawable.ic_launcher_background);
            Log.e("GameActivity", "Invalid card index: " + cardIndex);
        }
    }

    private void hideCard(ImageView card, int position) {
        cardRevealed[position] = false;
        card.setImageResource(R.color.card);
    }

    private void checkMatch() {
        GridLayout gridLayout = findViewById(R.id.gridLayout);
        if (gridLayout == null || firstSelected < 0 || secondSelected < 0) {
            resetSelection();
            return;
        }

        ImageView firstCard = (ImageView) gridLayout.getChildAt(firstSelected);
        ImageView secondCard = (ImageView) gridLayout.getChildAt(secondSelected);

        if (firstCard == null || secondCard == null) {
            resetSelection();
            return;
        }

        if (cardValues.get(firstSelected).equals(cardValues.get(secondSelected))) {
            // Match thành công
            cardMatched[firstSelected] = true;
            cardMatched[secondSelected] = true;
            correctPairs++;

            // Cộng điểm cho cặp đúng
            score += pointsPerCorrect;
            updateScoreDisplay();

            checkWin();
        } else {
            // Match thất bại
            hideCard(firstCard, firstSelected);
            hideCard(secondCard, secondSelected);

            // Tăng số lần chọn sai và trừ điểm
            wrongAttempts++;
            score = Math.max(0, score - pointsPerWrong); // Không để điểm âm

            updateScoreDisplay();
            updateUI();

            if (wrongAttempts >= maxWrongAttempts) {
                gameOver(false);
                return;
            }
        }
        resetSelection();
    }

    private void updateScoreDisplay() {
        if (tvScore != null) {
            tvScore.setText(String.format("Điểm: %d/120",
                    score, wrongAttempts, maxWrongAttempts));
        }
    }

    private void resetSelection() {
        firstSelected = -1;
        secondSelected = -1;
        isWaiting = false;
    }

    private int[] getCardResources() {
        // Map từ giá trị số sang resource ID thực tế
        return new int[]{
                R.drawable.card1, R.drawable.card2, R.drawable.card3,
                R.drawable.card4, R.drawable.card5, R.drawable.card6,
                R.drawable.card7, R.drawable.card8, R.drawable.card9,
                R.drawable.card10
        };
    }

    private void checkWin() {
        for (boolean matched : cardMatched) {
            if (!matched) {
                return; // Còn card chưa match
            }
        }
        // Tất cả card đã match - chiến thắng
        gameOver(true);
    }

    private void startGame() {
        startTime = System.currentTimeMillis();
        updateUI();
        startTimer();
    }

    private void startTimer() {
        timer = new CountDownTimer(totalTime * 1000L, 1000) {
            public void onTick(long millisUntilFinished) {
                if (!isPaused) {
                    timeRemaining = millisUntilFinished;
                    int seconds = (int) (millisUntilFinished / 1000);
                    tvTime.setText(String.format("Thời gian: %02d:%02d", seconds / 60, seconds % 60));
                }
            }

            public void onFinish() {
                if (!isPaused) {
                    timeRemaining = 0;
                    gameOver(false);
                }
            }
        }.start();
    }

    private void togglePause() {
        isPaused = !isPaused;
        if (isPaused) {
            btnPause.setText("Tiếp tục");
            if (timer != null) {
                timer.cancel();
            }
        } else {
            btnPause.setText("Tạm dừng");
            startTimer();
        }
    }

    private void showExitConfirm() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thoát game")
                .setMessage("Bạn có chắc chắn muốn thoát?")
                .setPositiveButton("Có", (dialog, which) -> {
                    finish();
                })
                .setNegativeButton("Không", null)
                .show();
    }

    private void updateUI() {
        updateScoreDisplay();

        ImageView hangmanImage = findViewById(R.id.hangmanImage);
        int hangmanIndex = getHangmanImageIndex();

        int resourceId = getHangmanResource(hangmanIndex);
        if (hangmanImage != null) {
            hangmanImage.setImageResource(resourceId);
        }
    }

    private int getHangmanResource(int index) {
        int[] hangmanResources = {
                R.drawable.ha0, R.drawable.ha1, R.drawable.ha2, R.drawable.ha3,
                R.drawable.ha4, R.drawable.ha5, R.drawable.ha6, R.drawable.ha7,
                R.drawable.ha8, R.drawable.ha9, R.drawable.ha10
        };

        if (index >= 0 && index < hangmanResources.length) {
            return hangmanResources[index];
        }

        return hangmanResources[getStartingHangmanIndex()];
    }

    private int getHangmanImageIndex() {
        int startingIndex = getStartingHangmanIndex();
        int currentIndex = startingIndex + wrongAttempts;
        return Math.min(currentIndex, 10); // Không vượt quá ha10
    }

    private int getStartingHangmanIndex() {
        switch (difficulty) {
            case 1: return 4; // Dễ bắt đầu từ ha4
            case 2: return 2; // Trung bình bắt đầu từ ha2
            case 3: return 0; // Khó bắt đầu từ ha0
            default: return 0;
        }
    }

    private void gameOver(boolean isWin) {
        if (timer != null) {
            timer.cancel();
        }

        // Tính thời gian chơi
        long endTime = System.currentTimeMillis();
        long timeTaken = (endTime - startTime) / 1000; // tính bằng giây

        // Lưu điểm vào bảng xếp hạng nếu thắng
        if (isWin) {
            saveScoreToRanking((int)timeTaken);
        }

        // Cập nhật thống kê người chơi
        updatePlayerStats(isWin);

        // Hiển thị dialog kết quả
        int minutes = (int)timeTaken / 60;
        int seconds = (int)timeTaken % 60;

        String message;
        if (isWin) {
            message = String.format("CHIẾN THẮNG!\n\n" +
                            "Điểm: %d/120\n" +
                            "Thời gian: %02d:%02d\n" +
                            "Sai: %d lần\n" +
                            "Cặp đúng: %d/%d",
                    score, minutes, seconds, wrongAttempts, correctPairs, totalPairs);
        } else {
            message = String.format("THẤT BẠI!\n\n" +
                            "Điểm: %d/120\n" +
                            "Thời gian: %02d:%02d\n" +
                            "Sai: %d/%d lần\n" +
                            "Cặp đúng: %d/%d",
                    score, minutes, seconds, wrongAttempts, maxWrongAttempts, correctPairs, totalPairs);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isWin ? "🎉 CHÚC MỪNG!" : "😞 GAME OVER")
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    // PHƯƠNG THỨC QUAN TRỌNG: Lưu điểm vào bảng xếp hạng
    private void saveScoreToRanking(int timeTaken) {
        if (playerName == null || playerName.isEmpty()) {
            return;
        }

        SharedPreferences rankingPrefs = getSharedPreferences("RankingScores", MODE_PRIVATE);

        // Tạo key cho người chơi ở độ khó này
        String playerScoreKey = playerName + "_diff" + difficulty;

        // Lấy điểm hiện tại của người chơi này ở độ khó này
        String currentScoreStr = rankingPrefs.getString(playerScoreKey, "0_999999");
        String[] parts = currentScoreStr.split("_");
        int currentBestScore = Integer.parseInt(parts[0]);
        int currentBestTime = Integer.parseInt(parts[1]);

        // Kiểm tra nếu điểm mới cao hơn HOẶC điểm bằng nhưng thời gian tốt hơn
        boolean shouldSave = false;
        if (score > currentBestScore) {
            shouldSave = true;
        } else if (score == currentBestScore && timeTaken < currentBestTime) {
            shouldSave = true;
        }

        if (shouldSave) {
            // Lưu điểm và thời gian
            String scoreData = score + "_" + timeTaken;
            rankingPrefs.edit().putString(playerScoreKey, scoreData).apply();

            // Lưu danh sách người chơi đã có điểm ở độ khó này
            savePlayerToRankingList(difficulty, playerName);

            Log.d("GameActivity", "Đã lưu điểm: " + playerName +
                    " - Độ khó " + difficulty +
                    " - Điểm: " + score +
                    " - Thời gian: " + timeTaken + "s");
        }
    }

    private void savePlayerToRankingList(int difficulty, String playerName) {
        SharedPreferences rankingPrefs = getSharedPreferences("RankingScores", MODE_PRIVATE);
        String rankingListKey = "players_diff" + difficulty;

        // Lấy danh sách hiện tại
        Set<String> playerSet = rankingPrefs.getStringSet(rankingListKey, new HashSet<>());
        Set<String> newSet = new HashSet<>(playerSet);
        newSet.add(playerName);

        // Lưu danh sách mới
        rankingPrefs.edit().putStringSet(rankingListKey, newSet).apply();
    }

    private void updatePlayerStats(boolean won) {
        try {
            // Sử dụng SharedPreferencesHelper để lưu thống kê tổng
            SharedPreferencesHelper helper = new SharedPreferencesHelper(this);

            // Cập nhật số game đã chơi
            helper.incrementPlayerGames(playerName);

            if (won) {
                // Cập nhật số game thắng và tổng điểm
                helper.incrementPlayerWins(playerName);
                helper.addPlayerScore(playerName, score);
            }

        } catch (Exception e) {
            Log.e("GameActivity", "Error updating player stats: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}