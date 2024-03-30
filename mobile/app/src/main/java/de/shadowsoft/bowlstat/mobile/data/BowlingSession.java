package de.shadowsoft.bowlstat.mobile.data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BowlingSession implements Serializable {

    private String id;
    private LocalDate date;
    private float firstBallAverage;
    private List<Integer> results;

    private int splits;
    private int killerShots;
    private int spares;
    private int strikes;

    public BowlingSession() {
        id = UUID.randomUUID().toString();
        results = new ArrayList<>();
        date = LocalDate.now();
    }

    public BowlingSession(LocalDate date, float firstBallAverage, int splits, int killerShots, int spares, int strikes, List<Integer> results) {
        this();
        this.date = date;
        this.firstBallAverage = firstBallAverage;
        this.results = results;
        this.splits = splits;
        this.killerShots = killerShots;
        this.spares = spares;
        this.strikes = strikes;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public float getFirstBallAverage() {
        return firstBallAverage;
    }

    public void setFirstBallAverage(float firstBallAverage) {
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
