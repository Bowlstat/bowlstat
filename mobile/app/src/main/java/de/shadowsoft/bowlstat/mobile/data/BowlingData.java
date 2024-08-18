package de.shadowsoft.bowlstat.mobile.data;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.exception.UnexpectedErrorException;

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

    public void sortDataByDateDesc() {
        sessions.sort((o1, o2) -> o2.getDate().compareTo(o1.getDate()));
    }

    public void saveSession(BowlingSession session) throws UnexpectedErrorException, IOException {
        try {
            for (BowlingSession s : sessions) {
                if (s.getId().equals(session.getId())) {
                    s.update(session);
                    sortDataByDateDesc();
                    persistSessions();
                    return;
                }
            }
            sessions.add(session);
            sortDataByDateDesc();
        } catch (Exception e) {
            throw new UnexpectedErrorException(e);
        }
        persistSessions();
    }

    public void addMultiple(Collection<BowlingSession> sessionList) throws IOException {
        sessions.addAll(sessionList);
        sortDataByDateDesc();
        persistSessions();
    }

    public void removeSession(BowlingSession session) throws IOException {
        sessions.removeIf(item -> item.getId().equals(session.getId()));
        sortDataByDateDesc();
        persistSessions();
    }

    private void persistSessions() throws IOException {
        BowlingDataService bds = new BowlingDataSerializerMode().getDataService();
        bds.saveData();
    }

    public void save() throws IOException {
        persistSessions();
    }

}
