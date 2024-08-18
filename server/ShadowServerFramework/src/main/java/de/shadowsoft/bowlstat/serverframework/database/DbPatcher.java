package de.shadowsoft.bowlstat.serverframework.database;

import company.fss.utils.common.database.DbConnection;
import company.fss.utils.common.database.DbConnectionConfig;
import company.fss.utils.common.exception.ConnectionInstantiationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hsqldb.cmdline.SqlFile;
import org.springframework.core.io.ClassPathResource;

import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Created by shredher on 29.01.2017.
 */
public class DbPatcher {

    private static final String DROP = "drop";
    private static final String INIT = "init";
    private static final Logger LOGGER = LogManager.getLogger(DbPatcher.class);
    private final DbPatcherConfig config;

    public DbPatcher(final DbPatcherConfig config) {
        this.config = config;
    }

    public void clearDatabase() {
        executeDbScript(getDatabaseVersion(), DROP);
    }

    private boolean executeDbScript(final long version, final String script) {
        final ClassLoader classLoader = getClass().getClassLoader();
        final String baseDir = config.getScriptPath();
        final String versionDir = baseDir.concat(String.valueOf(version)).concat("/");
        final String scriptPath = versionDir + script + ".sql";
        LOGGER.info("Loading script '" + scriptPath + "'");
        File file = null;
        InputStream fis;
        try {
//            final URL url = classLoader.getResource(scriptPath);
//            if (url == null) {
//                LOGGER.info("Script not available");
//                return false;
//            }

            fis = new ClassPathResource("/" + scriptPath).getInputStream();
            file = File.createTempFile(System.currentTimeMillis() + scriptPath.replace("\\", "-"), ".sql");
            byte[] buffer = new byte[fis.available()];
            fis.read(buffer);
            OutputStream outStream = new FileOutputStream(file);
            outStream.write(buffer);
            outStream.close();
            LOGGER.debug(String.format("Patch file found: %s", file.getAbsolutePath()));
        } catch (final NullPointerException | IOException e) {
            if (file != null) {
                LOGGER.debug(String.format("No patch file found in %s", file.getAbsolutePath()));
            } else {
                LOGGER.debug(String.format("File is null"));
            }
            return false;
        }
        if (file.exists()) {
            try (final DbConnection con = getNewConnectionInstance()) {
                final SqlFile sqlFile = new SqlFile(file);
                sqlFile.setConnection(con.getConnection());
                sqlFile.execute();
            } catch (final Exception e) {
                LOGGER.error(String.format("Unable to execute script %s", file.getAbsolutePath()));
                deleteFile(file);
                return false;
            }
        } else {
            LOGGER.warn(String.format("File not found: %s", file.getAbsolutePath()));
            deleteFile(file);
            return false;
        }
        deleteFile(file);
        return true;
    }

    private void deleteFile(final File file) {
        try {
            file.delete();
        } catch (Exception e) {
            LOGGER.warn("Unable to delete temp file");
        }
    }

    private void executePatch(final long version, final long currentVersion) {
        LOGGER.info("Patching database...");
        for (long i = currentVersion + 1; i <= version; i++) {
            LOGGER.info("Patching to version: " + i);
            if (!executeDbScript(i, INIT)) {
                LOGGER.info("Done patching database");
                break;
            }
        }
    }

    public boolean exists(final String table) {
        try (final DbConnection con = getNewConnectionInstance()) {
            final DatabaseMetaData dbm = con.getMetaData();
            final ResultSet rs = dbm.getTables(null, null, table.toUpperCase(), null);
            LOGGER.debug("SQL statement OK");
            return rs.next();
        } catch (final SQLException e) {
            LOGGER.error("Excpetion in SQL Statement", e);
        } catch (final ConnectionInstantiationException e) {
            LOGGER.error("Unable to create connection instance", e);
        }
        LOGGER.warn("Table does not exists");
        return false;
    }

    private long getDatabaseVersion() {
        try (final DbConnection con = getNewConnectionInstance()) {
            final String sql = String.format("SELECT * FROM %s WHERE %s = ?", config.getConfigTableName(), config.getConfigPropertyColumn());
            LOGGER.debug(sql);
            final PreparedStatement ps = con.getPreparedStatement(sql);
            int idx = 0;
            ps.setString(++idx, config.getConfigKey());
            final ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                final String value = rs.getString(config.getConfigValueColumn());
                return Long.parseLong(value);
            }
        } catch (final SQLException | ConnectionInstantiationException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private DbConnection getNewConnectionInstance() throws ConnectionInstantiationException {
        try {
            final Class<? extends DbConnection> conClass = config.getConnectionClass();
            return conClass.getConstructor(DbConnectionConfig.class).newInstance(config.getConnectionConfig());
        } catch (final NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new ConnectionInstantiationException("Unable to instantiate connection class", e);
        }
    }

    public void patch() {
        patchToVersion(Long.MAX_VALUE);
    }

    public void patchToVersion(final long version) {
        if (!exists(config.getConfigTableName())) {
            LOGGER.warn("No config table found. Creating a new instance.");
            executePatch(version, -1);
        } else {
            final long currentVersion = getDatabaseVersion();
            LOGGER.debug("Current DB version: " + currentVersion);
            if (currentVersion >= 0) {
                executePatch(version, currentVersion);
            } else {
                LOGGER.debug("No need to patch Database");
            }
        }
    }
}
