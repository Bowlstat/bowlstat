package de.shadowsoft.bowlstat.mobile.data;

import java.io.IOException;

import de.shadowsoft.bowlstat.mobile.exception.DataLoadingException;
import de.shadowsoft.bowlstat.mobile.exception.NotImplementedException;

public interface BowlingDataService {

    void loadData() throws IOException, DataLoadingException;

    void saveData() throws NotImplementedException, IOException;


}
