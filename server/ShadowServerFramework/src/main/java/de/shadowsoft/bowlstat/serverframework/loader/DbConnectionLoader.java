package de.shadowsoft.bowlstat.serverframework.loader;

import company.fss.utils.common.database.DbConnection;
import company.fss.utils.common.database.HsqlDbConnection;
import de.shadowsoft.bowlstat.serverframework.config.ConfigService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;

public class DbConnectionLoader {
    private static final Logger LOGGER = LogManager.getLogger(DbConnectionLoader.class);

    public static Connection createInstance() throws SQLException {
        LOGGER.debug(String.format("Creating new DB instance"));
        int connections = DatabaseUtility.getDataSource().getNumConnections();
        int busy = DatabaseUtility.getDataSource().getNumBusyConnections();
//        StatTracer.getInstance().traceBusyConnection(busy);
//        StatTracer.getInstance().traceOpenConnections(connections);
        return DatabaseUtility.getDataSource().getConnection();
    }

    public static DbConnection createPatchInstance() throws SQLException, ClassNotFoundException {
        LOGGER.debug(String.format("Creating new DB PATCH-instance"));
        return new HsqlDbConnection(ConfigService.getInstance().getDatabaseConfig());
    }
}
    
    