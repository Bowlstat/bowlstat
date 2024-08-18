package de.shadowsoft.bowlstat.serverframework.config;

import company.fss.utils.common.database.DbConnectionConfig;
import company.fss.utils.crypto.GeneratorConfig;
import company.fss.utils.crypto.PasswordGenerator;

public class DatabaseConfig extends DbConnectionConfig {

    private int acquireIncrement;
    private String dbPath;
    private int initialPoolSize;
    private int maxIdleTime;
    private int maxPoolSize;
    private int maxPort;
    private int maxStatements;
    private int minPoolSize;
    private int minPort;

    public DatabaseConfig() {
        setPort(-1);
        setDbName("nodb");
        setHost("localhost");
        GeneratorConfig gcfg = new GeneratorConfig();
        gcfg.setIncludeAzLower(true);
        gcfg.setIncludeAzUpper(true);
        gcfg.setIncludeNumbers(true);
        gcfg.setIncludeBrackets(false);
        gcfg.setIncludeSpecial(false);
        gcfg.setMin(35);
        gcfg.setMax(55);
        setMinPort(10000);
        setMaxPort(65536);
        PasswordGenerator pg = new PasswordGenerator(gcfg);
        setPassword(pg.generate());
        setUsername("nouser");
        setDbPath("./db/nopath");
        setInitialPoolSize(10);
        setMinPoolSize(10);
        setAcquireIncrement(20);
        setMaxPoolSize(300);
        setMaxStatements(900);
        setMaxIdleTime(30);
    }

    public int getAcquireIncrement() {
        return acquireIncrement;
    }

    public void setAcquireIncrement(final int acquireIncrement) {
        this.acquireIncrement = acquireIncrement;
    }

    public String getDbPath() {
        return dbPath;
    }

    public void setDbPath(final String dbPath) {
        this.dbPath = dbPath;
    }

    public int getInitialPoolSize() {
        return initialPoolSize;
    }

    public void setInitialPoolSize(final int initialPoolSize) {
        this.initialPoolSize = initialPoolSize;
    }

    public int getMaxIdleTime() {
        return maxIdleTime;
    }

    public void setMaxIdleTime(final int maxIdleTime) {
        this.maxIdleTime = maxIdleTime;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public void setMaxPoolSize(final int maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }

    public int getMaxPort() {
        return maxPort;
    }

    public void setMaxPort(final int maxPort) {
        this.maxPort = maxPort;
    }

    public int getMaxStatements() {
        return maxStatements;
    }

    public void setMaxStatements(final int maxStatements) {
        this.maxStatements = maxStatements;
    }

    public int getMinPoolSize() {
        return minPoolSize;
    }

    public void setMinPoolSize(final int minPoolSize) {
        this.minPoolSize = minPoolSize;
    }

    public int getMinPort() {
        return minPort;
    }

    public void setMinPort(final int minPort) {
        this.minPort = minPort;
    }
}
    
    