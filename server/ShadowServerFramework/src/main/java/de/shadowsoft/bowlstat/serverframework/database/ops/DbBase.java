package de.shadowsoft.bowlstat.serverframework.database.ops;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbBase {
    protected List<Long> executeAndGetKey(final PreparedStatement ps) throws SQLException {
        List<Long> res = new ArrayList<>();
        ps.execute();
        ResultSet rs = ps.getGeneratedKeys();
        while (rs.next()) {
            res.add(rs.getLong(1));
        }
        return res;
    }
}
