package de.shadowsoft.bowlstat.mobile.config;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.Locale;

public class AppConfig {

    private AppTheme theme;
    private int firstDayOfTheWeek;
    private String decimalSeparator;
    private LocalDate lastFrom;
    private LocalDate lastTo;
    private boolean lastToWasToday;

    public AppConfig() {
        theme = AppTheme.SYSTEM;
        firstDayOfTheWeek = Calendar.MONDAY;
        decimalSeparator = ",";
        lastFrom = LocalDate.now().withDayOfMonth(1).withMonth(1);
        lastToWasToday = true;
        postLoadTrigger();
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


    public LocalDate getLastFrom() {
        return lastFrom;
    }

    public void setLastFrom(LocalDate lastFrom) {
        this.lastFrom = lastFrom;
    }

    public LocalDate getLastTo() {
        return lastTo;
    }

    public void setLastTo(LocalDate lastTo) {
        this.lastTo = lastTo;
    }

    public boolean isLastToWasToday() {
        return lastToWasToday;
    }

    public void setLastToWasToday(boolean lastToWasToday) {
        this.lastToWasToday = lastToWasToday;
    }

    public void postLoadTrigger() {
        if (lastToWasToday) {
            lastTo = LocalDate.now();
        }
    }
}
