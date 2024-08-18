package de.shadowsoft.bowlstat;

import company.fss.utils.common.database.DbConnection;
import company.fss.utils.common.database.HsqlDbConnection;
import company.fss.utils.common.database.HsqlDbServer;
import company.fss.utils.common.database.HsqlDbServerConfig;
import company.fss.utils.crypto.GeneratorConfig;
import company.fss.utils.crypto.PasswordGenerator;
import de.shadowsoft.bowlstat.serverframework.config.ConfigService;
import de.shadowsoft.bowlstat.serverframework.config.DatabaseConfig;
import de.shadowsoft.bowlstat.serverframework.config.WebServiceConfig;
import de.shadowsoft.bowlstat.serverframework.database.DbPatcher;
import de.shadowsoft.bowlstat.serverframework.database.DbPatcherConfig;
import de.shadowsoft.bowlstat.serverframework.database.ops.DbUserOps;
import de.shadowsoft.bowlstat.serverframework.exception.ComponentStartException;
import de.shadowsoft.bowlstat.serverframework.loader.DbConnectionLoader;
import de.shadowsoft.bowlstat.serverframework.tools.UserTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@SpringBootApplication
public class BowlStatServer {

    private static final Logger LOGGER = LoggerFactory.getLogger(BowlStatServer.class);

    public void start() throws ComponentStartException {
        try {
            LOGGER.info(String.format("Launching bowl stat server ..."));
            checkSaltFile();
            DatabaseConfig dbConfig = ConfigService.getInstance().getDatabaseConfig();
            dbConfig.setUsername("bowlstat");
            dbConfig.setDbName("bowlstat");
            dbConfig.setDbPath(ConfigService.getInstance().getBasePath() + "./db/bowlstat");
            ConfigService.getInstance().saveDbConfig();
            initiateDatabase();
            patchDatabase(ConfigService.getInstance().getDatabaseConfig());
            if (!new DbUserOps().adminUserExists()) {
                createNewAdminUser();
            }
            startSpringContext();
        } catch (ComponentStartException e) {
            throw new ComponentStartException(e);
        }
    }

    private void patchDatabase(final DatabaseConfig dbConfig) throws ComponentStartException {
        LOGGER.info("Patching database...");
        try (DbConnection con = new HsqlDbConnection(dbConfig)) {
            DbPatcherConfig dbpc = new DbPatcherConfig(con, dbConfig);
            dbpc.setConfigTableName("config");
            dbpc.setConnectionClass(DbConnectionLoader.createPatchInstance().getClass());
            DbPatcher patcher = new DbPatcher(dbpc);
            patcher.patch();
            LOGGER.info("Patching complete");
        } catch (IllegalArgumentException | SQLException | ClassNotFoundException e) {
            throw new ComponentStartException("Unable to load database patcher", e);
        }
    }

    private DatabaseConfig initiateDatabase() {
        LOGGER.debug(String.format("Starting HSQL database ..."));
        HsqlDbServerConfig config = new HsqlDbServerConfig();
        DatabaseConfig dbCfg = ConfigService.getInstance().getDatabaseConfig();
        config.setDbName(dbCfg.getDbName());
        config.setDbPath(ConfigService.getInstance().getBasePath() + dbCfg.getDbPath());
        config.setUsername(dbCfg.getUsername());
        config.setPassword(dbCfg.getPassword());
        config.setMinPort(dbCfg.getMinPort());
        config.setMaxPort(dbCfg.getMaxPort());
        LOGGER.info(String.format("Starting HSQL DB server"));
        HsqlDbServer.createInstance(config).startServer();
        dbCfg.setPort(HsqlDbServer.getInstance().getPort());
        LOGGER.info(String.format("Database started successfully on port [%s]", HsqlDbServer.getInstance().getPort()));
        ConfigService.getInstance().saveConfigs();
        return dbCfg;
    }

    private void startSpringContext() throws ComponentStartException {
        try {
            LOGGER.debug(String.format("Starting spring service"));
            final SpringApplication app = new SpringApplication(BowlStatServer.class);
            Map<String, Object> springSettings = new HashMap<>();
            WebServiceConfig wsConfig = ConfigService.getInstance().getWebServiceConfig();
            springSettings.put("server.port", wsConfig.getBindPort());

            springSettings.put("server.address", wsConfig.getBindIp());
            springSettings.put("spring.main.log-startup-info", wsConfig.isLogSpring() ? "on" : "off");
            app.setDefaultProperties(springSettings);
            app.setBannerMode(wsConfig.isShowBanner() ? Banner.Mode.LOG : Banner.Mode.OFF);
            app.run("");
            String osName = System.getProperty("os.name");
            LOGGER.debug(String.format("OS: %s", osName));
            LOGGER.info(String.format("Webservice launched on port [%s]", wsConfig.getBindPort()));
        } catch (Exception e) {
            throw new ComponentStartException("Unable to launch webservice", e);
        }
    }

    private void createNewAdminUser() {
        LOGGER.info("Creating new admin user");
        GeneratorConfig gc = new GeneratorConfig();
        gc.setMax(30);
        gc.setMin(15);
        gc.setIncludeSpecial(false);
        gc.setIncludeBrackets(false);
        gc.setIncludeNumbers(true);
        gc.setIncludeAzUpper(true);
        gc.setIncludeAzLower(true);
        gc.setExclude("oO0iIlL1");
        PasswordGenerator pg = new PasswordGenerator(gc);
        String password = pg.generate();
        String passwordHash = UserTools.hashPassword("admin", password);
        DbUserOps db = new DbUserOps();
        if (db.reinstateAdminUser(passwordHash)) {
            LOGGER.info("Created new admin user");
            LOGGER.info(String.format(
                            "       \n" +
                                    "**************** Admin password ****************\n" +
                                    "*%s%s%s*\n" +
                                    "************************************************\n"
                            , padLeft(password, 46)
                            , password
                            , padRight(password, 46)
                    )
            );
        } else {
            LOGGER.error("Unable to create new admin user!");
        }
    }

    private void checkSaltFile() throws ComponentStartException {
        LOGGER.info("Checking integrity");
        File appSaltFile = new File(ConfigService.getInstance().getBasePath() + ConfigService.getInstance().getAppSaltFile());
        if (!appSaltFile.exists()) {
            createNewAppSalt(appSaltFile);
        }
    }

    private void createNewAppSalt(final File file) throws ComponentStartException {
        LOGGER.info(String.format("Creating new salt file: %s", file.getAbsolutePath()));
        byte[] data = new byte[2097152];
        for (int i = 0; i < 2097152; i++) {
            data[i] = (byte) ThreadLocalRandom.current().nextInt(0, 256);
        }
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(data);
            LOGGER.info("File created");
        } catch (IOException e) {
            throw new ComponentStartException("Unable to create salt file", e);
        }
    }

    private String padLeft(final String password, final int length) {
        return padString(password, length, true);
    }

    private String padRight(final String password, final int length) {
        return padString(password, length, false);
    }

    private String padString(final String password, final int totalLength, boolean abs) {
        int pad;
        int passwdLength = password.length();
        if (abs) {
            pad = Math.abs((totalLength - passwdLength) / 2);
        } else {
            pad = (int) Math.ceil(((float) (totalLength - passwdLength)) / 2f);
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < pad; i++) {
            builder.append(" ");
        }
        return builder.toString();
    }
}