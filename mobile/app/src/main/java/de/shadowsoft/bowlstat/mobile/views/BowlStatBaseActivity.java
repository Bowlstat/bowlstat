package de.shadowsoft.bowlstat.mobile.views;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import de.shadowsoft.bowlstat.mobile.config.AppConfig;
import de.shadowsoft.bowlstat.mobile.config.AppConfigService;
import de.shadowsoft.bowlstat.mobile.config.AppTheme;

public abstract class BowlStatBaseActivity extends AppCompatActivity {

    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
//        AppConfigService.lastAppContext = this;
        setActivityTheme();
    }

    public void onResume() {
        super.onResume();
        setActivityTheme();
    }


    private void setActivityTheme() {
        int selectedTheme = getSelectedTheme(AppConfigService.getInstance(getApplicationContext()).getConfig().getTheme());
        SharedPreferences sharedPreferences = getSharedPreferences("settings", MODE_PRIVATE);
        int theme = sharedPreferences.getInt("theme", selectedTheme);
        AppCompatDelegate.setDefaultNightMode(theme);
    }

    protected int getSelectedTheme(AppTheme theme) {
        switch (theme) {
            case DARK:
                return AppCompatDelegate.MODE_NIGHT_YES;
            case LIGHT:
                return AppCompatDelegate.MODE_NIGHT_NO;
            case SYSTEM:
            default:
                return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
    }
}
