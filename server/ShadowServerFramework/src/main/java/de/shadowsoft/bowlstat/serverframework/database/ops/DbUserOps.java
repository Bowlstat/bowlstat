package de.shadowsoft.bowlstat.serverframework.database.ops;

import de.shadowsoft.bowlstat.serverframework.database.definitions.TblUsers;
import de.shadowsoft.bowlstat.serverframework.loader.DbConnectionLoader;
import de.shadowsoft.bowlstat.serverframework.config.ConfigService;
import de.shadowsoft.bowlstat.serverframework.database.definitions.TblUserRoles;

import java.sql.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DbUserOps extends DbBase {
    private static final Logger LOGGER = LoggerFactory.getLogger(DbUserOps.class);

    public boolean adminUserExists() {
        final String sql = String.format("SELECT * FROM %s WHERE %s = ? AND %s = ?"
                , TblUsers.TABLE
                , TblUsers.LOGIN
                , TblUsers.ACTIVE
        );
        try (final Connection con = DbConnectionLoader.createInstance()) {
            try (final PreparedStatement ps = con.prepareStatement(sql)) {
                int idx = 0;
                ps.setString(++idx, ConfigService.getInstance().getDefaultAdminName());
                ps.setBoolean(++idx, true);
                final ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return !rs.getString(TblUsers.PASSWORD).isEmpty();
                }
            }
        } catch (final SQLException e) {
            LOGGER.error("Unable to check for existing admin user!", e);
        }
        return false;
    }

    public boolean reinstateAdminUser(final String passwordHash) {
        Boolean recordExists = null;
        try (final Connection con = DbConnectionLoader.createInstance()) {
            final String sql = String.format("SELECT * FROM %s WHERE %s = ?"
                    , TblUsers.TABLE
                    , TblUsers.LOGIN
            );
            try (final PreparedStatement ps = con.prepareStatement(sql)) {
                int idx = 0;
                ps.setString(++idx, ConfigService.getInstance().getDefaultAdminName());
                final ResultSet rs = ps.executeQuery();
                recordExists = rs.next();
            }
        } catch (final SQLException e) {
            LOGGER.error("Unable to query database for admin user", e);
        }

        if (recordExists != null) {
            if (recordExists) {
                return updateAdminUser(passwordHash);
            } else {
                return createNewAdminUser(passwordHash);
            }
        }
        return false;
    }

    private boolean updateAdminUser(final String passwordHash) {
        try (final Connection con = DbConnectionLoader.createInstance()) {
            final String sql = String.format("UPDATE %s SET " +
                            "       %s = ?," +
                            "       %s = ?" +
                            "WHERE  %s = ?"
                    , TblUsers.TABLE
                    , TblUsers.PASSWORD
                    , TblUsers.ACTIVE
                    , TblUsers.LOGIN
            );
            try (final PreparedStatement ps = con.prepareStatement(sql)) {
                int idx = 0;
                ps.setString(++idx, passwordHash);
                ps.setBoolean(++idx, true);
                ps.setString(++idx, ConfigService.getInstance().getDefaultAdminName());
                return resetAdminRoles(executeAndGetKey(ps).get(0));
            }
        } catch (final SQLException e) {
            LOGGER.error("Unable to create ne admin user!", e);
        }
        return false;
    }

    private boolean createNewAdminUser(final String passwordHash) {
        try (final Connection con = DbConnectionLoader.createInstance()) {
            final String sql = String.format("INSERT INTO %s VALUES (NULL, ?, ?, ?, ?)"
                    , TblUsers.TABLE
            );
            try (final PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                int idx = 0;
                ps.setString(++idx, ConfigService.getInstance().getDefaultAdminName());
                ps.setString(++idx, passwordHash);
                ps.setString(++idx, "admin@localhost");
                ps.setBoolean(++idx, true);
                return resetAdminRoles(executeAndGetKey(ps).get(0));
            }
        } catch (final SQLException e) {
            LOGGER.error("Unable to create new admin user!", e);
        }
        return false;
    }

    private boolean resetAdminRoles(final long adminId) {
        if (adminId > -1) {
            try (final Connection con = DbConnectionLoader.createInstance()) {
                String sql = String.format("DELETE FROM %s WHERE %s = ?", TblUserRoles.TABLE, TblUserRoles.USER);
                try (final PreparedStatement ps = con.prepareStatement(sql)) {
                    int idx = 0;
                    ps.setLong(++idx, adminId);
                    ps.execute();

                    sql = String.format("INSERT INTO %s VALUES (?, ?)", TblUserRoles.TABLE);
                    idx = 0;
                    try (PreparedStatement ps2 = con.prepareStatement(sql)) {
                        ps2.setLong(++idx, adminId);
                        ps2.setLong(++idx, 0);
                        ps2.execute();
                        return true;
                    }
                }
            } catch (final SQLException e) {
                LOGGER.error("Unable to reset admin role!", e);
            }
        }
        LOGGER.error(String.format("Invalid user ID [%s]", adminId));
        return false;
    }
}
