package com.example.witeczna;

import android.app.AlertDialog;
import android.media.SoundPool;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private static final int GRID_SIZE = 16;
    private static final int MAX_MISSES = GRID_SIZE / 2;
    private ImageButton[] buttons = new ImageButton[GRID_SIZE];
    private TextView txtMisses;
    private int santaPosition;
    private int misses = 0;
    private boolean gameFinished = false;
    private SoundPool soundPool;
    private int missSoundId;
    private int winSoundId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_game);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.game_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int[] buttonIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3,
                R.id.btn_4, R.id.btn_5, R.id.btn_6, R.id.btn_7,
                R.id.btn_8, R.id.btn_9, R.id.btn_10, R.id.btn_11,
                R.id.btn_12, R.id.btn_13, R.id.btn_14, R.id.btn_15
        };
        for (int i = 0; i < GRID_SIZE; i++) {
            buttons[i] = findViewById(buttonIds[i]);
        }
        txtMisses = findViewById(R.id.txt_misses);

        soundPool = new SoundPool.Builder().setMaxStreams(4).build();
        missSoundId = soundPool.load(this, R.raw.miss_pop, 1);
        winSoundId = soundPool.load(this, R.raw.win_jingle, 1);

        MusicManager.start(this);
        setupGame();
    }

    private void setupGame() {
        gameFinished = false;
        misses = 0;
        txtMisses.setText("Pudła: 0 / " + MAX_MISSES);

        Random random = new Random();
        santaPosition = random.nextInt(GRID_SIZE);

        int[] emptyDrawables = {
                R.drawable.tree,
                R.drawable.house,
                R.drawable.reindeer,
                R.drawable.snowman
        };

        for (int i = 0; i < GRID_SIZE; i++) {
            final int currentIndex = i;
            buttons[i].setImageResource(R.drawable.gift);
            buttons[i].setEnabled(true);
            buttons[i].setAlpha(1.0f);
            buttons[i].setScaleX(1.0f);
            buttons[i].setScaleY(1.0f);
            buttons[i].setRotation(0f);

            buttons[i].setOnClickListener(v -> {
                if (gameFinished) return;

                if (currentIndex == santaPosition) {
                    buttons[currentIndex].setImageResource(R.drawable.santa);
                    gameFinished = true;

                    soundPool.play(winSoundId, 1f, 1f, 0, 0, 1f);

                    v.animate()
                            .scaleX(1.2f)
                            .scaleY(1.2f)
                            .rotation(360f)
                            .setDuration(450)
                            .withEndAction(this::showWinDialog)
                            .start();
                } else {
                    int idx = random.nextInt(emptyDrawables.length);
                    buttons[currentIndex].setImageResource(emptyDrawables[idx]);
                    buttons[currentIndex].setEnabled(false);

                    misses++;
                    soundPool.play(missSoundId, 1f, 1f, 0, 0, 1f);

                    v.animate()
                            .scaleX(0.9f)
                            .scaleY(0.9f)
                            .alpha(0.7f)
                            .setDuration(150)
                            .start();

                    if (misses >= MAX_MISSES) {
                        txtMisses.setText("Pudła: " + misses + " / " + MAX_MISSES);
                        gameFinished = true;
                        buttons[santaPosition].setImageResource(R.drawable.santa);
                        showLoseDialog();
                    } else {
                        txtMisses.setText("Pudła: " + misses + " / " + MAX_MISSES);
                    }
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }

    private void showWinDialog() {
        if (isFinishing() || isDestroyed()) return;

        new AlertDialog.Builder(this)
                .setTitle("Gratulacje!")
                .setMessage("Udało Ci się znaleźć Mikołaja! Wesołych Świąt!")
                .setPositiveButton("Zagraj od nowa", (dialog, which) -> setupGame())
                .setNegativeButton("Zakończ", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void showLoseDialog() {
        if (isFinishing() || isDestroyed()) return;

        new AlertDialog.Builder(this)
                .setTitle("Przegrana!")
                .setMessage("Za dużo pudeł (" + misses + "/" + MAX_MISSES + ")! Mikołaj był w innym miejscu.")
                .setPositiveButton("Zagraj od nowa", (dialog, which) -> setupGame())
                .setNegativeButton("Zakończ", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }
}
