package de.shadowsoft.bowlstat.serverframework.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ConfigService {

    private static ConfigService instance;
    private static final String BASE_PATH_ENV_VAR = "APP_BASEPATH";
    private static final String WEB_SERVICE_CONFIG_FILE = "/server.json";
    private static final String DB_CONFIG_FILE = "/database.json";
    private static final String CONFIG_DIR = "/config";
    private static final String SALT_FILE = "salt.dat";
    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigService.class);

    public static ConfigService getInstance() {
        if (instance == null) {
            instance = new ConfigService();

        }
        return instance;
    }

    private WebServiceConfig webServiceConfig;
    private DatabaseConfig databaseConfig;
    private final String basePath;
    private final String appSaltFile;
    private final String defaultAdminName;

    private ConfigService() {

        String basePathVar;
        try {
            basePathVar = System.getenv(BASE_PATH_ENV_VAR);
            if (!basePathVar.endsWith("/") || !basePathVar.endsWith("\\")) {
                basePathVar = basePathVar.concat("/");
            }
        } catch (NullPointerException npe) {
            basePathVar = "./";
        }
        basePath = basePathVar;
        appSaltFile = SALT_FILE;
        defaultAdminName = "admin";
        webServiceConfig = new WebServiceConfig();
        databaseConfig = new DatabaseConfig();

        try {
            loadConfigs();
        } catch (Exception e) {
            LOGGER.error(String.format("Unable to load configs from %s.", new File(basePath + CONFIG_DIR)));
            LOGGER.debug("", e);
        }
    }

    private void loadConfigs() {
        try {
            loadDatabaseConfig();
            loadWebServiceConfig();
        } catch (IOException e) {
            LOGGER.error(String.format("Unable to load config files! - %s", e.getMessage()));
            LOGGER.debug("", e);
        }
    }

    private void loadWebServiceConfig() throws IOException {
        File file = new File(basePath + CONFIG_DIR + WEB_SERVICE_CONFIG_FILE);
        if (file.exists()) {
            if (!file.canRead()) {
                throw new IOException(String.format("Unable to read file %s", file.getAbsolutePath()));
            }

            try (FileReader fr = new FileReader(file)) {
                webServiceConfig = new Gson().fromJson(fr, WebServiceConfig.class);
            }
        }
    }

    private void loadDatabaseConfig() throws IOException {
        File file = new File(basePath + CONFIG_DIR + DB_CONFIG_FILE);
        if (file.exists()) {
            if (!file.canRead()) {
                throw new IOException(String.format("Unable to read file %s", file.getAbsolutePath()));
            }

            try (FileReader fr = new FileReader(file)) {
                databaseConfig = new Gson().fromJson(fr, DatabaseConfig.class);
            }
        }
    }

    public DatabaseConfig getDatabaseConfig() {
        return databaseConfig;
    }

    public void setDatabaseConfig(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public WebServiceConfig getWebServiceConfig() {
        return webServiceConfig;
    }

    public void setWebServiceConfig(WebServiceConfig webServiceConfig) {
        this.webServiceConfig = webServiceConfig;
    }

    public String getBasePath() {
        return basePath;
    }

    public String getAppSaltFile() {
        return appSaltFile;
    }

    public void saveConfigs() {
        LOGGER.debug(String.format("Saving configs to %s", new File(basePath + CONFIG_DIR).getAbsolutePath()));
        saveDbConfig();
        saveWebConfig();
    }

    public void saveDbConfig() {
        try {
            LOGGER.debug(String.format("Saving database config ..."));
            File file = new File(basePath + CONFIG_DIR + DB_CONFIG_FILE);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String json = gson.toJson(databaseConfig, DatabaseConfig.class);
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(json);
            }
            LOGGER.info(String.format("Database config saved"));
        } catch (Exception e) {
            LOGGER.error(String.format("Unable to save database config file! - %s", e.getMessage()));
            LOGGER.debug("", e);
        }
    }

    public void saveWebConfig() {
        try {
            LOGGER.debug(String.format("Saving web config ..."));
            File file = new File(basePath + CONFIG_DIR + WEB_SERVICE_CONFIG_FILE);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String json = gson.toJson(webServiceConfig, WebServiceConfig.class);
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(json);
            }
            LOGGER.info(String.format("Web config saved"));
        } catch (Exception e) {
            LOGGER.error(String.format("Unable to save server config file! - %s", e.getMessage()));
            LOGGER.debug("", e);
        }
    }

    public String getDefaultAdminName() {
        return defaultAdminName;
    }
}
