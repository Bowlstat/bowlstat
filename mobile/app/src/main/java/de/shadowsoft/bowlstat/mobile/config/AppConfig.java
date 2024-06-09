package de.shadowsoft.bowlstat.mobile.config;

import java.util.Calendar;
import java.util.Locale;

public class AppConfig {

    private AppTheme theme;
    private int firstDayOfTheWeek;
    private String decimalSeparator;

    public AppConfig() {
        theme = AppTheme.SYSTEM;
        firstDayOfTheWeek = Calendar.MONDAY;
        decimalSeparator = ",";
    }

    public AppTheme getTheme() {
        return theme;
    }

    public void setTheme(AppTheme theme) {
        this.theme = theme;
    }

    public int getFirstDayOfTheWeek() {
        return firstDayOfTheWeek;
    }

    public void setFirstDayOfTheWeek(int firstDayOfTheWeek) {
        this.firstDayOfTheWeek = firstDayOfTheWeek;
    }

    public String getDecimalSeparator() {
        return decimalSeparator;
    }

    public void setDecimalSeparator(String decimalSeparator) {
        this.decimalSeparator = decimalSeparator;
    }
}
