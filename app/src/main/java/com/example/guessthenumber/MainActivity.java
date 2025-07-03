package com.example.guessthenumber;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends AppCompatActivity {
    
    private EditText etGuess;
    private Button btnSubmit;
    private TextView tvHint, tvAttempt, tvTotalScore;
    private ProgressBar progressAttempts;
    private ListView lvHistory;
    
    private int secretNumber;
    private int currentAttempt;
    private int totalScore;
    private ArrayList<String> guessHistory;
    private ArrayAdapter<String> historyAdapter;
    private Random random;
    
    private static final int MAX_ATTEMPTS = 6;
    private static final int POINTS_PER_WIN = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupGame();
        setupListeners();
    }

    private void initializeViews() {
        etGuess = findViewById(R.id.et_guess);
        btnSubmit = findViewById(R.id.btn_submit);
        tvHint = findViewById(R.id.tv_hint);
        tvAttempt = findViewById(R.id.tv_attempt);
        tvTotalScore = findViewById(R.id.tv_total_score);
        progressAttempts = findViewById(R.id.progress_attempts);
        lvHistory = findViewById(R.id.lv_history);
        
        guessHistory = new ArrayList<>();
        historyAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_list_item_1, guessHistory);
        lvHistory.setAdapter(historyAdapter);
        random = new Random();
    }

    private void setupGame() {
        secretNumber = random.nextInt(100) + 1;
        currentAttempt = 1;
        tvHint.setText(getString(R.string.start_hint));
        updateAttemptDisplay();
        progressAttempts.setMax(MAX_ATTEMPTS);
        progressAttempts.setProgress(0);
        guessHistory.clear();
        historyAdapter.notifyDataSetChanged();
        etGuess.requestFocus();
        
        Log.d("GuessGame", "New game started. Secret number: " + secretNumber);
    }

    private void setupListeners() {
        btnSubmit.setOnClickListener(v -> processGuess());
    }

    private void processGuess() {
        String input = etGuess.getText().toString().trim();
        
        if (input.isEmpty()) {
            showToast(getString(R.string.enter_number));
            return;
        }

        try {
            int guess = Integer.parseInt(input);
            
            if (guess < 1 || guess > 100) {
                showToast(getString(R.string.number_range));
                return;
            }

            String result = evaluateGuess(guess);
            guessHistory.add(0, getString(R.string.attempt_format, currentAttempt, guess, result));
            historyAdapter.notifyDataSetChanged();
            
            if (guess == secretNumber) {
                handleWin();
            } else if (currentAttempt >= MAX_ATTEMPTS) {
                handleLoss();
            } else {
                currentAttempt++;
                updateAttemptDisplay();
                progressAttempts.setProgress(currentAttempt - 1);
            }
            
            etGuess.setText("");
            
        } catch (NumberFormatException e) {
            showToast(getString(R.string.invalid_number));
        }
    }

    private String evaluateGuess(int guess) {
        if (guess == secretNumber) {
            tvHint.setText(getString(R.string.congratulations));
            return getString(R.string.correct);
        } else if (guess < secretNumber) {
            tvHint.setText(getString(R.string.too_small));
            return getString(R.string.too_small);
        } else {
            tvHint.setText(getString(R.string.too_big));
            return getString(R.string.too_big);
        }
    }

    private void handleWin() {
        totalScore += POINTS_PER_WIN;
        tvTotalScore.setText(String.valueOf(totalScore));
        progressAttempts.setProgress(MAX_ATTEMPTS);
        showGameOverDialog(true);
    }

    private void handleLoss() {
        tvHint.setText(getString(R.string.game_over, secretNumber));
        progressAttempts.setProgress(MAX_ATTEMPTS);
        showGameOverDialog(false);
    }

    private void showGameOverDialog(boolean won) {
        String title = won ? getString(R.string.you_won) : getString(R.string.you_lost);
        String message = won ? 
            getString(R.string.win_message, currentAttempt) : 
            getString(R.string.loss_message, secretNumber);

        new AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(R.string.play_again, (dialog, which) -> setupGame())
            .setNegativeButton(R.string.exit, (dialog, which) -> finish())
            .setCancelable(false)
            .show();
    }

    private void updateAttemptDisplay() {
        tvAttempt.setText(getString(R.string.attempt_display, currentAttempt, MAX_ATTEMPTS));
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}