package de.shadowsoft.bowlstat.mobile.data;

import java.util.ArrayList;
import java.util.List;

public class BowlingData {
    private static BowlingData instance;

    public static BowlingData getInstance() {
        if (instance == null) {
            instance = new BowlingData();
        }
        return instance;
    }

    private final List<BowlingSession> sessions;

    private BowlingData() {
        sessions = new ArrayList<>();
    }

    public List<BowlingSession> getSessions() {
        return sessions;
    }
}
