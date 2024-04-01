package de.shadowsoft.bowlstat.mobile.data;

import java.io.IOException;

import de.shadowsoft.bowlstat.mobile.exception.DataLoadingException;

public class BowlingDataSerializer {
    public void loadData() throws DataLoadingException, IOException {
        BowlingDataService dataService = new BowlingDataSerializerMode().getDataService();
        dataService.loadData();

    }

    public void saveData() throws Exception {
        BowlingDataService dataService = new BowlingDataSerializerMode().getDataService();
        dataService.saveData();
    }
}
