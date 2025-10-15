package com.example.lab1.ui.timer;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab1.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TimerActivity extends AppCompatActivity {

    private static final String KEY_RUNNING = "k_running";
    private static final String KEY_PAUSED = "k_paused";
    private static final String KEY_BASE = "k_base";
    private static final String KEY_ACC = "k_acc";
    private static final String KEY_LAST_LAP = "k_last_lap";
    private static final String KEY_LAPS = "k_laps";

    private TextView tvTimer;
    private Button btnStart, btnPause, btnStop, btnLap;
    private ListView lvLaps;

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Runnable updateRunnable = new Runnable() {
        @Override public void run() {
            updateTimerText();
            uiHandler.postDelayed(this, 80);
        }
    };

    private boolean isRunning = false;
    private boolean isPaused = false;
    private long baseStartTimeMs = 0L;
    private long accumulatedPauseMs = 0L;   // время на момент паузы
    private long lastLapElapsedMs = 0L;     // суммарное время на момент прошлого круга

    private final List<String> lapItems = new ArrayList<>();
    private ArrayAdapter<String> lapsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);

        tvTimer = findViewById(R.id.tvTimer);
        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnStop = findViewById(R.id.btnStop);
        btnLap = findViewById(R.id.btnLap);
        lvLaps = findViewById(R.id.lvLaps);

        lapsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lapItems);
        lvLaps.setAdapter(lapsAdapter);

        if (savedInstanceState != null) {
            isRunning = savedInstanceState.getBoolean(KEY_RUNNING);
            isPaused = savedInstanceState.getBoolean(KEY_PAUSED);
            baseStartTimeMs = savedInstanceState.getLong(KEY_BASE);
            accumulatedPauseMs = savedInstanceState.getLong(KEY_ACC);
            lastLapElapsedMs = savedInstanceState.getLong(KEY_LAST_LAP);
            ArrayList<String> restored = savedInstanceState.getStringArrayList(KEY_LAPS);
            if (restored != null) {
                lapItems.clear();
                lapItems.addAll(restored);
                lapsAdapter.notifyDataSetChanged();
            }
            btnPause.setText(isPaused ? R.string.btn_resume : R.string.btn_pause);
            updateTimerText();
        }

        btnStart.setOnClickListener(v -> onStartClicked());
        btnPause.setOnClickListener(v -> onPauseResumeClicked());
        btnStop.setOnClickListener(v -> onStopClicked());
        btnLap.setOnClickListener(v -> onLapClicked());
    }

    @Override protected void onStart() {
        super.onStart();
        if (isRunning && !isPaused) uiHandler.post(updateRunnable);
    }

    @Override protected void onStop() {
        super.onStop();
        uiHandler.removeCallbacks(updateRunnable);
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_RUNNING, isRunning);
        outState.putBoolean(KEY_PAUSED, isPaused);
        outState.putLong(KEY_BASE, baseStartTimeMs);
        outState.putLong(KEY_ACC, accumulatedPauseMs);
        outState.putLong(KEY_LAST_LAP, lastLapElapsedMs);
        outState.putStringArrayList(KEY_LAPS, new ArrayList<>(lapItems));
    }

    private void onStartClicked() {
        if (!isRunning) {
            // новый запуск: очищаем
            lapItems.clear();
            lapsAdapter.notifyDataSetChanged();
            isRunning = true;
            isPaused = false;
            accumulatedPauseMs = 0L;
            lastLapElapsedMs = 0L;
            baseStartTimeMs = SystemClock.elapsedRealtime();
            btnPause.setText(R.string.btn_pause);
            uiHandler.post(updateRunnable);
        }
    }

    private void onPauseResumeClicked() {
        if (!isRunning) return;
        if (!isPaused) {
            // ставим на паузу
            isPaused = true;
            accumulatedPauseMs = elapsedMs();
            uiHandler.removeCallbacks(updateRunnable);
            btnPause.setText(R.string.btn_resume);
        } else {
            // продолжаем
            isPaused = false;
            baseStartTimeMs = SystemClock.elapsedRealtime() - accumulatedPauseMs;
            btnPause.setText(R.string.btn_pause);
            uiHandler.post(updateRunnable);
        }
    }

    private void onStopClicked() {
        if (!isRunning) return;
        isRunning = false;
        isPaused = false;
        uiHandler.removeCallbacks(updateRunnable);
        updateTimerText(0L);
        // прошлые круги сохраняются на экране; очистятся при следующем Start
    }

    private void onLapClicked() {
        if (!isRunning) return;
        long total = elapsedMs();
        long lap = total - lastLapElapsedMs;
        lastLapElapsedMs = total;
        lapItems.add(formatMs(lap));
        lapsAdapter.notifyDataSetChanged();
    }

    private long elapsedMs() {
        if (!isRunning) return 0L;
        if (isPaused) return accumulatedPauseMs;
        return SystemClock.elapsedRealtime() - baseStartTimeMs;
    }

    private void updateTimerText() {
        updateTimerText(elapsedMs());
    }

    private void updateTimerText(long ms) {
        tvTimer.setText(formatMs(ms));
    }

    private String formatMs(long ms) {
        long totalSeconds = ms / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        long centis = (ms % 1000) / 10;
        return String.format(Locale.getDefault(), "%02d:%02d.%02d", minutes, seconds, centis);
    }
}