package de.shadowsoft.bowlstat.mobile.data;

import java.time.LocalDate;

public class BowlingSingleResult {

    private int result;
    private LocalDate date;

    public BowlingSingleResult(int result, LocalDate date) {
        this.result = result;
        this.date = date;
    }

    public BowlingSingleResult() {
    }

    public int getResult() {
        return result;
    }

    public void setResult(int result) {
        this.result = result;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
