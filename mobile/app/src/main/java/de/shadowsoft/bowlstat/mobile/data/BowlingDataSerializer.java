package de.shadowsoft.bowlstat.mobile.data;

public class BowlingDataSerializer {
    public void loadData() throws Exception {
        BowlingDataService dataService = new BowlingDataSerializerMode().getDataService();
        dataService.loadData();
    }

    public void saveData() throws Exception {
        BowlingDataService dataService = new BowlingDataSerializerMode().getDataService();
        dataService.saveData();
    }
}
