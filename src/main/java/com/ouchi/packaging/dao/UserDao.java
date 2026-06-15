package com.ouchi.packaging.dao;

import com.ouchi.packaging.exception.DatabaseException;
import com.ouchi.packaging.model.AppUser;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDao extends BaseDao {
    public Optional<AppUser> authenticate(String username, String passwordHash) {
        String sql = """
                SELECT user_id, username, full_name, email, password_hash, active_status, created_at
                FROM app_user
                WHERE username = ? AND password_hash = ? AND active_status = 1
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to authenticate user.", ex);
        }
    }

    private AppUser mapRow(ResultSet resultSet) throws SQLException {
        AppUser user = new AppUser();
        user.setUserId(resultSet.getInt("user_id"));
        user.setUsername(resultSet.getString("username"));
        user.setFullName(resultSet.getString("full_name"));
        user.setEmail(resultSet.getString("email"));
        user.setPasswordHash(resultSet.getString("password_hash"));
        user.setActiveStatus(resultSet.getBoolean("active_status"));
        user.setCreatedAt(toLocalDateTime(resultSet.getTimestamp("created_at")));
        return user;
    }
}
