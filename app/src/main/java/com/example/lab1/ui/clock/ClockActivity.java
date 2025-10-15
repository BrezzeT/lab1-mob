package com.example.lab1.ui.clock;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab1.R;
import com.example.lab1.ui.settings.SettingsActivity;
import com.example.lab1.ui.timer.TimerActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ClockActivity extends AppCompatActivity {

    private static final int REQ_SETTINGS = 1001;
    private static final String KEY_TZ = "key_timezone";

    private TextView tvYear, tvDate, tvTime, tvTimezone;
    private Button btnOpenTimer, btnOpenSettings;

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Runnable clockRunnable = new Runnable() {
        @Override public void run() {
            updateClock();
            uiHandler.postDelayed(this, 1000);
        }
    };

    private String currentTimezoneId = TimeZone.getDefault().getID();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clock);

        tvYear = findViewById(R.id.tvYear);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        tvTimezone = findViewById(R.id.tvTimezone);
        btnOpenTimer = findViewById(R.id.btnOpenTimer);
        btnOpenSettings = findViewById(R.id.btnOpenSettings);

        if (savedInstanceState != null) {
            String savedTz = savedInstanceState.getString(KEY_TZ);
            if (savedTz != null) currentTimezoneId = savedTz;
        }

        btnOpenTimer.setOnClickListener(v ->
                startActivity(new Intent(this, TimerActivity.class))
        );

        btnOpenSettings.setOnClickListener(v -> {
            Intent i = new Intent(this, SettingsActivity.class);
            i.putExtra(KEY_TZ, currentTimezoneId);
            startActivityForResult(i, REQ_SETTINGS);
        });
    }

    @Override protected void onStart() {
        super.onStart();
        uiHandler.post(clockRunnable);
    }

    @Override protected void onStop() {
        super.onStop();
        uiHandler.removeCallbacks(clockRunnable);
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_TZ, currentTimezoneId);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SETTINGS && resultCode == Activity.RESULT_OK && data != null) {
            String tz = data.getStringExtra(KEY_TZ);
            if (tz != null) currentTimezoneId = tz;
            updateClock();
        }
    }

    private void updateClock() {
        TimeZone tz = TimeZone.getTimeZone(currentTimezoneId);
        Date now = new Date();

        SimpleDateFormat yearFmt = new SimpleDateFormat("yyyy", Locale.getDefault());
        SimpleDateFormat dateFmt = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        yearFmt.setTimeZone(tz);
        dateFmt.setTimeZone(tz);
        timeFmt.setTimeZone(tz);

        tvYear.setText(yearFmt.format(now));
        tvDate.setText(dateFmt.format(now));
        tvTime.setText(timeFmt.format(now));
        tvTimezone.setText(tz.getID());
    }
}