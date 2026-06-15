package com.ouchi.packaging.dao;

import com.ouchi.packaging.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public abstract class BaseDao {
    protected Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    protected void rollbackQuietly(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    protected LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
