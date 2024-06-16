package de.shadowsoft.bowlstat.mobile.data;

import com.google.gson.Gson;

import java.io.IOException;

import de.shadowsoft.bowlstat.mobile.exception.DataLoadingException;

public class BowlingDataImportExportService extends BowlingDataServiceDisk {
    public BowlingDataImportExportService() {
        super();
    }

    public Gson getGson() {
        return gson;
    }

}
