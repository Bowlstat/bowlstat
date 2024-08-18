package de.shadowsoft.bowlstat.serverframework.database;

import company.fss.utils.common.database.DbConnection;
import company.fss.utils.common.database.DbConnectionConfig;

public class DbPatcherConfig {
    private final DbConnection connection;
    private final DbConnectionConfig connectionConfig;
    private String configKey;
    private String configPropertyColumn;
    private String configTableName;
    private String configValueColumn;
    private Class<? extends DbConnection> connectionClass;
    private String scriptPath;

    public DbPatcherConfig(DbConnection connection, DbConnectionConfig connectionConfig) {
        configKey = "databaseVersion";
        configPropertyColumn = "config_property";
        configTableName = "config";
        configValueColumn = "config_value";
        scriptPath = "database/mysql/";
        this.connection = connection;
        this.connectionConfig = connectionConfig;
    }

    public String getConfigKey() {
        return configKey;
    }

    public void setConfigKey(final String configKey) {
        this.configKey = configKey;
    }

    public String getConfigPropertyColumn() {
        return configPropertyColumn;
    }

    public void setConfigPropertyColumn(final String configPropertyColumn) {
        this.configPropertyColumn = configPropertyColumn;
    }

    public String getConfigTableName() {
        return configTableName;
    }

    public void setConfigTableName(final String configTableName) {
        this.configTableName = configTableName;
    }

    public String getConfigValueColumn() {
        return configValueColumn;
    }

    public void setConfigValueColumn(final String configValueColumn) {
        this.configValueColumn = configValueColumn;
    }

    public DbConnection getConnection() {
        return connection;
    }

    public Class<? extends DbConnection> getConnectionClass() {
        return connectionClass;
    }

    public void setConnectionClass(final Class<? extends DbConnection> connectionClass) {
        this.connectionClass = connectionClass;
    }

    public DbConnectionConfig getConnectionConfig() {
        return connectionConfig;
    }

    public String getScriptPath() {
        return scriptPath;
    }

    public void setScriptPath(final String scriptPath) {
        this.scriptPath = scriptPath;
    }
}
    
    