package de.shadowsoft.bowlstat.mobile.data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BowlingSession {

    private long id;
    private LocalDate date;
    private int firstBallAverage;
    private List<Integer> results;

    private int splits;
    private int killerShots;
    private int spares;
    private int strikes;

    public BowlingSession() {
        results = new ArrayList<>();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getFirstBallAverage() {
        return firstBallAverage;
    }

    public void setFirstBallAverage(int firstBallAverage) {
        this.firstBallAverage = firstBallAverage;
    }

    public List<Integer> getResults() {
        return results;
    }

    public void setResults(List<Integer> results) {
        this.results = results;
    }

    public int getSplits() {
        return splits;
    }

    public void setSplits(int splits) {
        this.splits = splits;
    }

    public int getKillerShots() {
        return killerShots;
    }

    public void setKillerShots(int killerShots) {
        this.killerShots = killerShots;
    }

    public int getSpares() {
        return spares;
    }

    public void setSpares(int spares) {
        this.spares = spares;
    }

    public int getStrikes() {
        return strikes;
    }

    public void setStrikes(int strikes) {
        this.strikes = strikes;
    }

    public int getGameCount() {
        return results.size();
    }
}
