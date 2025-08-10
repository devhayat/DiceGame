package com.hyt.dicegame;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private ImageView dice1, dice2;
    private TextView player1Score, player2Score, rollResult, totalRolls;
    private Button rollButton, resetButton, settingsButton;

    private int player1Points = 0;
    private int player2Points = 0;
    private int currentPlayer = 1;
    private int totalRollCount = 0;
    private boolean isRolling = false;

    private Random random;
    private Handler animationHandler;
    private Handler faceHandler; // GLOBAL to stop dice animation properly
    private int elapsedTime = 0; // For face animation timing control

    private int[] diceImages = {
            R.drawable.dice_1,
            R.drawable.dice_2,
            R.drawable.dice_3,
            R.drawable.dice_4,
            R.drawable.dice_5,
            R.drawable.dice_6
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        random = new Random();
        animationHandler = new Handler();
        faceHandler = new Handler();

        initializeUIComponents();
        setupButtonListeners();
        initializeGameState();
        showWelcomeMessage();
    }

    private void initializeUIComponents() {
        dice1 = findViewById(R.id.dice1);
        dice2 = findViewById(R.id.dice2);
        player1Score = findViewById(R.id.player1Score);
        player2Score = findViewById(R.id.player2Score);
        rollResult = findViewById(R.id.rollResult);
        totalRolls = findViewById(R.id.totalRolls);
        rollButton = findViewById(R.id.rollButton);
        resetButton = findViewById(R.id.resetButton);
        settingsButton = findViewById(R.id.settingsButton);
    }

    private void setupButtonListeners() {
        rollButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isRolling) {
                    performDiceRoll();
                }
            }
        });

        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetGame();
            }
        });

        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSettingsDialog();
            }
        });
    }

    private void initializeGameState() {
        player1Points = 0;
        player2Points = 0;
        currentPlayer = 1;
        totalRollCount = 0;

        updateScoreDisplays();
        updateTotalRollsDisplay();

        dice1.setImageResource(diceImages[0]);
        dice2.setImageResource(diceImages[0]);
    }

    private void performDiceRoll() {
        isRolling = true;
        rollButton.setEnabled(false);
        rollButton.setText("🎲 Player " + currentPlayer + " Rolling...");

        startDiceRollingAnimation();

        final int dice1Value = random.nextInt(6) + 1;
        final int dice2Value = random.nextInt(6) + 1;

        animationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                finishDiceRoll(dice1Value, dice2Value);
            }
        }, 2000);
    }

    private void startDiceRollingAnimation() {
        ObjectAnimator rotate1 = ObjectAnimator.ofFloat(dice1, "rotation", 0f, 720f);
        ObjectAnimator rotate2 = ObjectAnimator.ofFloat(dice2, "rotation", 0f, 720f);
        ObjectAnimator scale1X = ObjectAnimator.ofFloat(dice1, "scaleX", 1f, 1.2f, 1f);
        ObjectAnimator scale1Y = ObjectAnimator.ofFloat(dice1, "scaleY", 1f, 1.2f, 1f);
        ObjectAnimator scale2X = ObjectAnimator.ofFloat(dice2, "scaleX", 1f, 1.2f, 1f);
        ObjectAnimator scale2Y = ObjectAnimator.ofFloat(dice2, "scaleY", 1f, 1.2f, 1f);

        rotate1.setDuration(2000);
        rotate2.setDuration(2000);
        scale1X.setDuration(2000);
        scale1Y.setDuration(2000);
        scale2X.setDuration(2000);
        scale2Y.setDuration(2000);

        AccelerateDecelerateInterpolator interpolator = new AccelerateDecelerateInterpolator();
        rotate1.setInterpolator(interpolator);
        rotate2.setInterpolator(interpolator);
        scale1X.setInterpolator(interpolator);
        scale1Y.setInterpolator(interpolator);
        scale2X.setInterpolator(interpolator);
        scale2Y.setInterpolator(interpolator);

        AnimatorSet animationSet = new AnimatorSet();
        animationSet.playTogether(rotate1, rotate2, scale1X, scale1Y, scale2X, scale2Y);
        animationSet.start();

        animateDiceFaces();
    }

    private void animateDiceFaces() {
        elapsedTime = 0;
        final int animationDuration = 2000;
        final int frameRate = 100;

        final Runnable faceChanger = new Runnable() {
            @Override
            public void run() {
                if (elapsedTime < animationDuration) {
                    dice1.setImageResource(diceImages[random.nextInt(6)]);
                    dice2.setImageResource(diceImages[random.nextInt(6)]);

                    elapsedTime += frameRate;
                    faceHandler.postDelayed(this, frameRate);
                }
            }
        };

        faceHandler.post(faceChanger);
    }

    private void finishDiceRoll(int dice1Value, int dice2Value) {
        // 🔥 Stop dice face animation
        if (faceHandler != null) {
            faceHandler.removeCallbacksAndMessages(null);
        }

        dice1.setImageResource(diceImages[dice1Value - 1]);
        dice2.setImageResource(diceImages[dice2Value - 1]);

        int rollTotal = dice1Value + dice2Value;

        if (currentPlayer == 1) {
            player1Points += rollTotal;
        } else {
            player2Points += rollTotal;
        }

        totalRollCount++;

        updateScoreDisplays();
        updateRollResultDisplay(dice1Value, dice2Value, rollTotal);
        updateTotalRollsDisplay();

        checkForWinner();
        switchPlayer();

        if (rollButton.isEnabled()) {
            rollButton.setText("🎲 Player " + currentPlayer + ": ROLL 🎲");
        }

        rollButton.setEnabled(true);
        isRolling = false;
    }

    private void updateScoreDisplays() {
        player1Score.setText(String.valueOf(player1Points));
        player2Score.setText(String.valueOf(player2Points));

        if (currentPlayer == 1) {
            player1Score.setTextColor(0xFF4CAF50);
            player2Score.setTextColor(0xFFFFFFFF);
        } else {
            player1Score.setTextColor(0xFFFFFFFF);
            player2Score.setTextColor(0xFF2196F3);
        }
    }

    private void updateRollResultDisplay(int dice1Val, int dice2Val, int total) {
        String resultMessage = String.format("Player %d rolled: %d + %d = %d points!",
                currentPlayer, dice1Val, dice2Val, total);
        rollResult.setText(resultMessage);
    }

    private void updateTotalRollsDisplay() {
        totalRolls.setText("Total Rolls: " + totalRollCount);
    }

    private void checkForWinner() {
        final int WINNING_SCORE = 50;

        if ((currentPlayer == 1 && player1Points >= WINNING_SCORE) ||
                (currentPlayer == 2 && player2Points >= WINNING_SCORE)) {

            String winnerMessage = String.format(
                    "🎉 PLAYER %d WINS! 🎉\nFinal Score: %d points in %d rolls!",
                    currentPlayer,
                    (currentPlayer == 1) ? player1Points : player2Points,
                    totalRollCount
            );

            Toast.makeText(this, winnerMessage, Toast.LENGTH_LONG).show();
            rollResult.setText(winnerMessage);
            rollButton.setEnabled(false);
            rollButton.setText("🏆 GAME OVER 🏆");
        }
    }

    private void switchPlayer() {
        currentPlayer = (currentPlayer == 1) ? 2 : 1;
        updateScoreDisplays();
    }

    private void resetGame() {
        player1Points = 0;
        player2Points = 0;
        currentPlayer = 1;
        totalRollCount = 0;
        isRolling = false;

        updateScoreDisplays();
        updateTotalRollsDisplay();

        dice1.setImageResource(diceImages[0]);
        dice2.setImageResource(diceImages[0]);

        rollResult.setText("Ready to roll!");
        rollButton.setEnabled(true);
        rollButton.setText("🎲 ROLL DICE 🎲");

        Toast.makeText(this, "Game reset! Player 1 starts.", Toast.LENGTH_SHORT).show();
    }

    private void showSettingsDialog() {
        Toast.makeText(this, "⚙️ Premium settings coming soon! ⚙️", Toast.LENGTH_SHORT).show();
    }

    private void showWelcomeMessage() {
        String welcomeText = "🎲 Welcome to Premium Dice Master! 🎲\n" +
                "First to 50 points wins!\n" +
                "Player 1 starts - Good luck!";
        Toast.makeText(this, welcomeText, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (animationHandler != null) {
            animationHandler.removeCallbacksAndMessages(null);
        }
        if (faceHandler != null) {
            faceHandler.removeCallbacksAndMessages(null);
        }
    }
}
