package de.shadowsoft.bowlstat.mobile.data;

import de.shadowsoft.bowlstat.mobile.exception.NotImplementedException;

public class BowlingDataSerializerMode {

    public BowlingDataService getDataService() {
        return getDataService(SerializerMode.DISK);
    }

    public BowlingDataService getDataService(SerializerMode mode) {
        switch (mode) {
            case DISK:
                return new BowlingDataServiceDisk();

            case API:
            default:
                return new BowlingDataServiceApi();
        }
    }

}
