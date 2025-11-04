package com.example.hangmanmemory2;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.DisplayMetrics;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameActivity extends AppCompatActivity {
    private int difficulty;
    private int totalTime;
    private int maxWrongAttempts;
    private int columns;
    private int totalCards;
    private CountDownTimer timer;
    private int wrongAttempts = 0;
    private TextView tvTime, tvWrongAttempts;
    private Button btnPause, btnExit;
    private boolean isPaused = false;

    // Biến cho memory game
    private List<Integer> cardValues;
    private boolean[] cardRevealed;
    private boolean[] cardMatched;
    private int firstSelected = -1;
    private int secondSelected = -1;
    private boolean isWaiting = false;

    // Biến theo dõi thời gian
    private long timeRemaining = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        difficulty = getIntent().getIntExtra("DIFFICULTY", 1);
        setupDifficulty();
        initGame();
        initViews();
        startGame();
    }

    private void setupDifficulty() {
        switch (difficulty) {
            case 1: // Dễ - bắt đầu từ ha4 đến ha10 (7 lần sai)
                totalTime = 60;
                maxWrongAttempts = 7;
                columns = 3;
                totalCards = 12;
                break;
            case 2: // Trung bình - bắt đầu từ ha2 đến ha10 (9 lần sai)
                totalTime = 150;
                maxWrongAttempts = 9;
                columns = 4;
                totalCards = 16;
                break;
            case 3: // Khó - bắt đầu từ ha0 đến ha10 (11 lần sai)
                totalTime = 240;
                maxWrongAttempts = 11;
                columns = 4;
                totalCards = 20;
                break;
        }
        timeRemaining = totalTime * 1000L;
    }

    private void initGame() {
        // Khởi tạo mảng trạng thái
        cardRevealed = new boolean[totalCards];
        cardMatched = new boolean[totalCards];

        // Tạo danh sách card values
        cardValues = new ArrayList<>();
        int pairs = totalCards / 2;

        for (int i = 0; i < pairs; i++) {
            cardValues.add(i);
            cardValues.add(i);
        }

        // Xáo trộn
        Collections.shuffle(cardValues);
    }

    private void initViews() {
        tvTime = findViewById(R.id.tvTime);
        tvWrongAttempts = findViewById(R.id.tvWrongAttempts);
        btnPause = findViewById(R.id.btnPause);
        btnExit = findViewById(R.id.btnExit);

        btnPause.setOnClickListener(v -> togglePause());
        btnExit.setOnClickListener(v -> showExitConfirm());

        // Tạo GridLayout động
        GridLayout gridLayout = findViewById(R.id.gridLayout);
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
//            card.setBackgroundColor(getResources().getColor(R.color.card));

            card.setOnClickListener(v -> onCardClick(card, position));
            gridLayout.addView(card);
        }
    }

    private int getCardSize() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenWidth = displayMetrics.widthPixels;

        switch (difficulty) {
            case 1: return screenWidth / 4;
            case 2:
            case 3: return screenWidth / 5;
            default: return screenWidth / 5;  // <-- ĐỔI THÀNH KHÁC CASE 1
        }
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

            // Kiểm tra matching sau 1 giây - SỬA: xóa parameter card không dùng
            card.postDelayed(() -> checkMatch(firstSelected, secondSelected), 1000);
        }
    }

    private void revealCard(ImageView card, int position) {
        cardRevealed[position] = true;
        int cardResource = getCardResources()[cardValues.get(position)];
        card.setImageResource(cardResource);
    }

    private void hideCard(ImageView card, int position) {
        cardRevealed[position] = false;
        card.setImageResource(R.color.card);
    }

    // SỬA: Xóa parameter 'card' không dùng
    private void checkMatch(int firstPos, int secondPos) {
        // Cách an toàn hơn: tìm GridLayout bằng ID
        GridLayout gridLayout = findViewById(R.id.gridLayout);
        if (gridLayout == null) {
            resetSelection();
            return;
        }

        // SỬA: Chuyển thành local variables
        ImageView firstCard = (ImageView) gridLayout.getChildAt(firstPos);
        ImageView secondCard = (ImageView) gridLayout.getChildAt(secondPos);

        if (firstCard == null || secondCard == null) {
            resetSelection();
            return;
        }

        if (cardValues.get(firstPos).equals(cardValues.get(secondPos))) {
            cardMatched[firstPos] = true;
            cardMatched[secondPos] = true;
            checkWin();
        } else {
            hideCard(firstCard, firstPos);
            hideCard(secondCard, secondPos);
            wrongAttempts++;
            updateUI();

            if (wrongAttempts >= maxWrongAttempts) {
                gameOver(false);
                return;
            }
        }
        resetSelection();
    }

    // Thêm phương thức reset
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
                R.drawable.card7, R.drawable.card8, R.drawable.card9, R.drawable.card10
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
        updateUI();
        startTimer();
    }

    private void startTimer() {
        timer = new CountDownTimer(totalTime * 1000L, 1000) {
            public void onTick(long millisUntilFinished) {
                if (!isPaused) {
                    timeRemaining = millisUntilFinished; // Cập nhật thời gian còn lại
                    tvTime.setText(getString(R.string.time_remaining, (int) (millisUntilFinished / 1000)));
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
            btnPause.setText(R.string.continue_game);
        } else {
            btnPause.setText(R.string.pause);
        }
    }

    private void showExitConfirm() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.exit_game)
                .setMessage(R.string.confirm_exit)
                .setPositiveButton(R.string.yes, (dialog, which) -> finish())
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void updateUI() {
        tvWrongAttempts.setText(getString(R.string.wrong_attempts, wrongAttempts, maxWrongAttempts));

        ImageView hangmanImage = findViewById(R.id.hangmanImage);
        int hangmanIndex = getHangmanImageIndex();

        // Tối ưu: tạo mảng resource ID trước
        int resourceId = getHangmanResource(hangmanIndex);
        hangmanImage.setImageResource(resourceId);
    }

    private int getHangmanResource(int index) {
        // Map index đến resource ID - hiệu quả hơn
        int[] hangmanResources = {
                R.drawable.ha0, R.drawable.ha1, R.drawable.ha2, R.drawable.ha3,
                R.drawable.ha4, R.drawable.ha5, R.drawable.ha6, R.drawable.ha7,
                R.drawable.ha8, R.drawable.ha9, R.drawable.ha10
        };

        if (index >= 0 && index < hangmanResources.length) {
            return hangmanResources[index];
        }

        // Fallback
        return hangmanResources[getStartingHangmanIndex()];
    }

    private int getHangmanImageIndex() {
        switch (difficulty) {
            case 1: // Dễ: ha4 đến ha10 (wrongAttempts 0-6 -> ha4-ha10)
                return Math.min(4 + wrongAttempts, 10);
            case 2: // Trung bình: ha2 đến ha10 (wrongAttempts 0-8 -> ha2-ha10)
                return Math.min(2 + wrongAttempts, 10);
            case 3: // Khó: ha0 đến ha10 (wrongAttempts 0-10 -> ha0-ha10)
                return Math.min(wrongAttempts, 10);
            default:
                return Math.min(3 + wrongAttempts, 10);  // <-- ĐỔI THÀNH KHÁC CASE 3
        }
    }

    private int getStartingHangmanIndex() {
        switch (difficulty) {
            case 1: return 4; // Dễ bắt đầu từ ha4
            case 2: return 2; // Trung bình bắt đầu từ ha2
            case 3: return 0; // Khó bắt đầu từ ha0
            default: return 0;
        }
    }

    private void saveScore() {
        SharedPreferences prefs = getSharedPreferences("HighScores", MODE_PRIVATE);

        int timeUsed = totalTime - (int) (timeRemaining / 1000);

        String timeKey = "best_time_" + difficulty;
        String wrongKey = "least_wrong_" + difficulty;

        int bestTime = prefs.getInt(timeKey, Integer.MAX_VALUE);
        int leastWrong = prefs.getInt(wrongKey, Integer.MAX_VALUE);

        SharedPreferences.Editor editor = prefs.edit();

        if (timeUsed < bestTime) {
            editor.putInt(timeKey, timeUsed);
        }

        if (wrongAttempts < leastWrong) {
            editor.putInt(wrongKey, wrongAttempts);
        }

        editor.apply();
    }

    private void gameOver(boolean isWin) {
        if (timer != null) {
            timer.cancel();
        }

        if (isWin) {
            saveScore();
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isWin ? R.string.win_title : R.string.lose_title)
                .setMessage(isWin ? R.string.win_message : R.string.lose_message)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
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