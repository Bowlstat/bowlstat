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

    private int openFrames;
    private int splits;
    private int killerShots;
    private int spares;
    private int strikes;
    private int gutter;

    public BowlingSession() {
        id = UUID.randomUUID().toString();
        results = new ArrayList<>();
        date = LocalDate.now();
        openFrames = 0;
        gutter = 0;
    }

    public BowlingSession(LocalDate date, float firstBallAverage, int openFrames, int splits, int killerShots, int spares, int strikes, List<Integer> results) {
        this();
        this.date = date;
        this.firstBallAverage = firstBallAverage;
        this.results = results;
        this.splits = splits;
        this.killerShots = killerShots;
        this.spares = spares;
        this.strikes = strikes;
        this.openFrames = openFrames;
    }

    public void update(BowlingSession session) {
        this.date = session.getDate();
        this.firstBallAverage = session.getFirstBallAverage();
        this.results = session.getResults();
        this.splits = session.getSplits();
        this.killerShots = session.getKillerShots();
        this.spares = session.getSpares();
        this.strikes = session.getStrikes();
        this.openFrames = session.getOpenFrames();
        this.gutter = session.getGutter();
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

    public int getOpenFrames() {
        return openFrames;
    }

    public void setOpenFrames(int openFrames) {
        this.openFrames = openFrames;
    }

    public int getTotalPinFall() {
        int total = 0;
        for (int i : results) {
            total += i;
        }
        return total;
    }

    public int getGutter() {
        return gutter;
    }

    public void setGutter(int gutter) {
        this.gutter = gutter;
    }

    public float getAvgOpenFrames() {
        return (float) openFrames / (float) results.size();
    }

    public float getAverage() {
        return (float) getTotalPinFall() / getGameCount();
    }


}
