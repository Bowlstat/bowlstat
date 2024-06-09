package de.shadowsoft.bowlstat.mobile.data;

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

import de.shadowsoft.bowlstat.mobile.config.AppConfigService;
import de.shadowsoft.bowlstat.mobile.exception.DataLoadingException;
import de.shadowsoft.bowlstat.mobile.views.BowlStatActivity;

public class BowlingDataServiceDisk implements BowlingDataService {

    private static final String FILE_NAME = "./bowlstat.data";
    private static final String FILE_NAME_DEV = "./bowlstat.dev.data";
    private Gson gson;

    public BowlingDataServiceDisk() {
        final JsonSerializer<LocalDate> serializer = (src, typeOfSrc, context) -> src == null ? null : context.serialize(src.format(DateTimeFormatter.ISO_LOCAL_DATE));
        final JsonDeserializer<LocalDate> deserializer = (json, typeOfT, context) -> LocalDate.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE);
        gson = new GsonBuilder().setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, serializer)
                .registerTypeAdapter(LocalDate.class, deserializer)
                .create();
    }

    @Override
    public void loadData() throws IOException, DataLoadingException {
        File parent = BowlStatActivity.getAppContext().getFilesDir();
        File file = new File(parent, AppConfigService.DEV_MODE ? FILE_NAME_DEV : FILE_NAME);
        try (FileInputStream fis = new FileInputStream(file)) {
            int fileLength = (int) file.length();
            byte[] bytes = new byte[fileLength];
            fis.read(bytes);
            String json = new String(bytes);
            Type listType = new TypeToken<List<BowlingSession>>() {
            }.getType();
            List<BowlingSession> sessions = gson.fromJson(json, listType);
            BowlingData.getInstance().getSessions().clear();
            if (sessions != null) {
                BowlingData.getInstance().getSessions().addAll(sessions);
            } else {
                throw new DataLoadingException("Unable to load data from storage!");
            }
        } catch (Exception e) {
            throw new DataLoadingException(e);
        }
    }

    @Override
    public void saveData() throws IOException {
        String json = gson.toJson(BowlingData.getInstance().getSessions());

        File parent = BowlStatActivity.getAppContext().getFilesDir();
        File file = new File(parent, AppConfigService.DEV_MODE ? FILE_NAME_DEV : FILE_NAME);

        try (FileWriter writer = new FileWriter(file, false)) {
            writer.write(json);
        }
    }
}
