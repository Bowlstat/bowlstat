package de.shadowsoft.bowlstat.mobile.data;

import java.time.LocalDate;

public class RankedBowlingSingleResult extends BowlingSingleResult {
    private int rank;

    public RankedBowlingSingleResult(BowlingSingleResult singleResult, int rank) {
        super(singleResult.getResult(), singleResult.getDate());
        this.rank = rank;
    }

    public RankedBowlingSingleResult(int result, LocalDate date, int rank) {
        super(result, date);
        this.rank = rank;
    }

    public RankedBowlingSingleResult() {
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }
}
