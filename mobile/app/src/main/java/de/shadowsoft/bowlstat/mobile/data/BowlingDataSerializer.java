package de.shadowsoft.bowlstat.mobile.data;

public class BowlingDataSerializer {
    public boolean loadData() {
        BowlingDataService dataService = new BowlingDataSerializerMode().getDataService();
        return dataService.loadData();

    }

    public void saveData() throws Exception {
        BowlingDataService dataService = new BowlingDataSerializerMode().getDataService();
        dataService.saveData();
    }
}
