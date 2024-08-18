package de.shadowsoft.bowlstat.mobile.data;

import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.exception.DataLoadingException;
import de.shadowsoft.bowlstat.mobile.exception.NotImplementedException;
import de.shadowsoft.bowlstat.mobile.tools.ShadowLog;

public class BowlingDataServiceApi implements BowlingDataService {
    @Override
    public void loadData() {
        Log.e(ShadowLog.LOG_TAG, "Load failed: BowlingDataServiceApi not implemented!");
        throw new NotImplementedException();
    }

    @Override
    public void saveData() throws NotImplementedException {
        Log.e(ShadowLog.LOG_TAG, "Save failed: BowlingDataServiceApi not implemented!");
        throw new NotImplementedException();
    }

    @Override
    public List<BowlingSession> getData(File file) throws IOException, DataLoadingException {
        Log.e(ShadowLog.LOG_TAG, "Getting data failed: BowlingDataServiceApi not implemented!");
        throw new NotImplementedException();
    }
}
