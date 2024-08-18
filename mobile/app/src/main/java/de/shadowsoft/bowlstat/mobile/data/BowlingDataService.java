package de.shadowsoft.bowlstat.mobile.data;


import java.io.File;
import java.io.IOException;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.exception.DataLoadingException;
import de.shadowsoft.bowlstat.mobile.exception.NotImplementedException;

public interface BowlingDataService {

    void loadData() throws IOException, DataLoadingException;

    void saveData() throws NotImplementedException, IOException;

    List<BowlingSession> getData(File file) throws IOException, DataLoadingException;

}
