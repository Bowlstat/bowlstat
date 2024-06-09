package de.shadowsoft.bowlstat.mobile.views;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.Spinner;

import java.io.IOException;
import java.util.Calendar;


import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.adapter.WeekDayViewAdapter;
import de.shadowsoft.bowlstat.mobile.adapter.ThemeViewAdapter;
import de.shadowsoft.bowlstat.mobile.config.AppConfig;
import de.shadowsoft.bowlstat.mobile.config.AppConfigService;
import de.shadowsoft.bowlstat.mobile.config.AppTheme;
import de.shadowsoft.bowlstat.mobile.errorHandling.ErrorBox;
import de.shadowsoft.bowlstat.mobile.tools.IntentData;

public class SettingsActivity extends BowlStatBaseActivity {

    private Button btnApply;
    private Button btnCancel;
    private Button btnExport;
    private Spinner spTheme;
    private Spinner spFdow;

    private ThemeViewAdapter themeViewAdapter;
    private WeekDayViewAdapter weekDayViewAdapter;

    private AppTheme selectedAppTheme;
    private int selectedFirstDayOfWeek;
    private Context context;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = this;
        AppConfigService.lastAppContext = context;
        assignViews();
        installListeners();
        updateSettingsView();
        setOnBackBehaviour();
    }

    private void updateSettingsView() {
        AppConfig config = AppConfigService.getInstance().getConfig();
        selectedAppTheme = config.getTheme();
        selectedFirstDayOfWeek = config.getFirstDayOfTheWeek();
        if (selectedAppTheme != null) {
            spTheme.setSelection(themeViewAdapter.getPosition(selectedAppTheme));
        }

        spFdow.setSelection(weekDayViewAdapter.getPosition(selectedFirstDayOfWeek));

    }

    private void installListeners() {
        AppTheme[] items = {AppTheme.DARK, AppTheme.LIGHT, AppTheme.SYSTEM};
        Integer[] daysOfWeek = {Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY};
        themeViewAdapter = new ThemeViewAdapter(this, items);
        weekDayViewAdapter = new WeekDayViewAdapter(this, daysOfWeek);
        spTheme.setAdapter(themeViewAdapter);
        spTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedAppTheme = (AppTheme) parent.getItemAtPosition(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
        spFdow.setAdapter(weekDayViewAdapter);
        spFdow.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFirstDayOfWeek = weekDayViewAdapter.getWeekday(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
        btnApply.setOnClickListener(v -> {
            AppConfig config = AppConfigService.getInstance().getConfig();
            config.setTheme(selectedAppTheme);
            config.setFirstDayOfTheWeek(selectedFirstDayOfWeek);
            int themeMode = getSelectedTheme(selectedAppTheme);
            AppCompatDelegate.setDefaultNightMode(themeMode);

            SharedPreferences.Editor editor = getSharedPreferences("settings", MODE_PRIVATE).edit();
            editor.putInt("theme", themeMode);
            editor.apply();
            recreate();
            try {
                AppConfigService.getInstance().saveData();
                loadMainActivity();
            } catch (IOException e) {
                new ErrorBox(
                        getString(R.string.err_unable_to_persist_data_title),
                        getString(R.string.err_unable_to_persist_data_description),
                        context
                ).show();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadMainActivity();
            }
        });
    }

    private void loadMainActivity() {
        Intent intent = new Intent(this, BowlStatActivity.class);
        intent.putExtra(IntentData.MAIN_ACTIVITY_OPEN_TAB_ID, IntentData.MAIN_ACTIVITY_DATA_TAB_ID);
        startActivity(intent);
    }

    private void assignViews() {
        setContentView(R.layout.activity_settings);
        btnApply = findViewById(R.id.settings_btnApply);
        btnCancel = findViewById(R.id.settings_btnCancel);
        btnExport = findViewById(R.id.settings_btnExport);
        spTheme = findViewById(R.id.settings_spTheme);
        spFdow = findViewById(R.id.settings_spFirstDayOfWeek);
    }

    private void setOnBackBehaviour() {

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                loadMainActivity();
            }
        });
    }
}
