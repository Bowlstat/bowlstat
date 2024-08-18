package de.shadowsoft.bowlstat.serverframework.loader;


import com.mchange.v2.c3p0.ComboPooledDataSource;
import de.shadowsoft.bowlstat.serverframework.config.ConfigService;
import de.shadowsoft.bowlstat.serverframework.config.DatabaseConfig;

public class DatabaseUtility {
    private static ComboPooledDataSource cpds;

    static {
        DatabaseConfig dbConfig = ConfigService.getInstance().getDatabaseConfig();
        cpds = new ComboPooledDataSource();
        cpds.setJdbcUrl(String.format("jdbc:hsqldb:hsql://%s:%s/%s"
                , dbConfig.getHost()
                , dbConfig.getPort()
                , dbConfig.getDbName()
        ));
        cpds.setUser(dbConfig.getUsername());
        cpds.setPassword(dbConfig.getPassword());

        cpds.setInitialPoolSize(dbConfig.getInitialPoolSize());
        cpds.setMinPoolSize(dbConfig.getMinPoolSize());
        cpds.setAcquireIncrement(dbConfig.getAcquireIncrement());
        cpds.setMaxPoolSize(dbConfig.getMaxPoolSize());
        cpds.setMaxStatements(dbConfig.getMaxStatements());
        cpds.setMaxIdleTime(dbConfig.getMaxIdleTime());
        cpds.setAutoCommitOnClose(true);
    }


    public static ComboPooledDataSource getDataSource() {
        return cpds;
    }
}