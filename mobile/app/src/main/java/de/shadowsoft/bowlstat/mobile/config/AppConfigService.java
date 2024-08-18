package de.shadowsoft.bowlstat.mobile.config;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;
import de.shadowsoft.bowlstat.mobile.exception.DataLoadingException;
import de.shadowsoft.bowlstat.mobile.views.BowlStatActivity;

public class AppConfigService {
    public static boolean DEV_MODE = false;
    private static Context lastAppContext;

    private static AppConfigService instance;
    private final static String CONFIG_FILE_DEV = "./config.dev.json";
    private final static String CONFIG_FILE = "./config.json";


    public static AppConfigService getInstance(Context context) {
        lastAppContext = context;
        if (instance == null) {
            instance = new AppConfigService();
        }
        return instance;
    }

    private AppConfig config;
    private Gson gson;

    private AppConfigService() {
        config = new AppConfig();
        gson = new GsonBuilder().setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, JsonConfiguration.getLocalDateSerializer())
                .registerTypeAdapter(LocalDate.class, JsonConfiguration.getLocalDateDeserializer())
                .create();
        try {
            loadData();
        } catch (DataLoadingException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadData() throws DataLoadingException, IOException {
        File parent = lastAppContext.getFilesDir();
        File file = new File(parent, AppConfigService.DEV_MODE ? CONFIG_FILE_DEV : CONFIG_FILE);
        if (!file.exists()) {
            saveData();
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            int fileLength = (int) file.length();
            byte[] bytes = new byte[fileLength];
            fis.read(bytes);
            String json = new String(bytes);
            Type listType = new TypeToken<AppConfig>() {
            }.getType();
            config = gson.fromJson(json, listType);
            config.postLoadTrigger();
        } catch (Exception e) {
            throw new DataLoadingException(e);
        }
    }

    public void saveData() throws IOException {
        String json = gson.toJson(config);
        File parent = lastAppContext.getFilesDir();
        File file = new File(parent, AppConfigService.DEV_MODE ? CONFIG_FILE_DEV : CONFIG_FILE);
        try (FileWriter writer = new FileWriter(file, false)) {
            writer.write(json);
        }
    }

    public AppConfig getConfig() {
        return config;
    }
}
