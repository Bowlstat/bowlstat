package de.shadowsoft.bowlstat.mobile.data;

import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.tools.ShadowLog;
import de.shadowsoft.bowlstat.mobile.views.BowlStat;

public class BowlingDataServiceDisk implements BowlingDataService {

    private static final String FILE_NAME = "bowlstat.data";

    @Override
    public boolean loadData() {
        File file = new File(BowlStat.getAppContext().getFilesDir(), FILE_NAME);
        try (FileInputStream fis = new FileInputStream(file)) {
            try (ObjectInputStream ois = new ObjectInputStream(fis)) {
                byte[] bytes = new byte[ois.available()];
                ois.read(bytes);
                String json = new String(bytes);
                Gson gson = new GsonBuilder().create();
                List<BowlingSession> sessions = gson.fromJson(json, ArrayList.class);
                BowlingData.getInstance().getSessions().clear();
                BowlingData.getInstance().getSessions().addAll(sessions);
            }
        } catch (IOException e) {
            Log.w(ShadowLog.LOG_TAG, "Unable to load data");
            return false;
        }
        return true;
    }

    @Override
    public void saveData() throws Exception {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(BowlingData.getInstance().getSessions());
        File parent = BowlStat.getAppContext().getFilesDir();
        File file = new File(parent, FILE_NAME);
        try (FileOutputStream fos = new FileOutputStream(file, true)) {
            try (ObjectOutputStream oos = new ObjectOutputStream(fos);) {
                oos.writeObject(json);
            }
        }
    }
}
