package com.example.lab1.ui.settings;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab1.R;

import java.util.Arrays;
import java.util.List;
import java.util.TimeZone;

public class SettingsActivity extends AppCompatActivity {

    private static final String KEY_TZ = "key_timezone";
    private static final String KEY_SEL_INDEX = "key_sel_index";

    private Spinner spTimezone;
    private Button btnConfirm;
    private List<String> timezones;
    private int selectedIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        spTimezone = findViewById(R.id.spTimezone);
        btnConfirm = findViewById(R.id.btnConfirm);

        // Список часових поясів
        String[] ids = TimeZone.getAvailableIDs();
        Arrays.sort(ids);
        timezones = Arrays.asList(ids);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                timezones
        );
        spTimezone.setAdapter(adapter);

        // Початкове виділення
        String current = getIntent().getStringExtra(KEY_TZ);
        if (savedInstanceState != null) {
            selectedIndex = savedInstanceState.getInt(KEY_SEL_INDEX, -1);
        } else if (current != null) {
            selectedIndex = timezones.indexOf(current);
        }

        if (selectedIndex >= 0 && selectedIndex < timezones.size()) {
            spTimezone.setSelection(selectedIndex);
        }

        btnConfirm.setOnClickListener(v -> {
            int idx = spTimezone.getSelectedItemPosition();
            String selected = idx >= 0 ? timezones.get(idx) : TimeZone.getDefault().getID();
            Intent data = new Intent().putExtra(KEY_TZ, selected);
            setResult(Activity.RESULT_OK, data);
            finish();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SEL_INDEX, spTimezone.getSelectedItemPosition());
    }
}