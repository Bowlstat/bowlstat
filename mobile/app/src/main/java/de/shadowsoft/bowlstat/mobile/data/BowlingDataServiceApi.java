package de.shadowsoft.bowlstat.mobile.data;

import android.util.Log;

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
}
