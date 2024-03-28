package de.shadowsoft.bowlstat.mobile;

import android.app.Application;
import android.content.Context;
import android.widget.Toast;

import de.shadowsoft.bowlstat.mobile.data.BowlingDataSerializer;

public class BowlStat extends Application {
    private static Context context;

    public void onCreate() {
        super.onCreate();
        BowlStat.context = getApplicationContext();
        BowlingDataSerializer bds = new BowlingDataSerializer();
        try {
            bds.loadData();
        } catch (Exception e) {
            Toast.makeText(context, "Unable to load data", Toast.LENGTH_LONG).show();
        }
    }

    public static Context getAppContext() {
        return BowlStat.context;
    }
}
