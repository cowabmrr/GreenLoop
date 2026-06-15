package com.ouchi.packaging.dao;

import com.ouchi.packaging.exception.DatabaseException;
import com.ouchi.packaging.model.Client;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDao extends BaseDao {
    public List<Client> findAll(String searchTerm) {
        String sql = """
                SELECT client_id, client_name, contact_person, phone, email, address_line1, address_line2,
                       city, state, postal_code, active_status, created_at, updated_at
                FROM client
                WHERE active_status = 1
                  AND (? = '' OR client_name LIKE ? OR contact_person LIKE ? OR email LIKE ? OR phone LIKE ?)
                ORDER BY client_name
                """;
        String term = searchTerm == null ? "" : searchTerm.trim();
        String likeValue = "%" + term + "%";
        List<Client> clients = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, term);
            statement.setString(2, likeValue);
            statement.setString(3, likeValue);
            statement.setString(4, likeValue);
            statement.setString(5, likeValue);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    clients.add(mapRow(resultSet));
                }
            }
            return clients;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load clients.", ex);
        }
    }

    public List<Client> findActiveClients() {
        return findAll("");
    }

    public Optional<Client> findById(int clientId) {
        String sql = """
                SELECT client_id, client_name, contact_person, phone, email, address_line1, address_line2,
                       city, state, postal_code, active_status, created_at, updated_at
                FROM client
                WHERE client_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, clientId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load client.", ex);
        }
    }

    public int insert(Client client) {
        String sql = """
                INSERT INTO client (client_name, contact_person, phone, email, address_line1, address_line2, city, state, postal_code, active_status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, SYSUTCDATETIME(), SYSUTCDATETIME())
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, client.getClientName());
            statement.setString(2, client.getContactPerson());
            statement.setString(3, client.getPhone());
            statement.setString(4, client.getEmail());
            statement.setString(5, client.getAddressLine1());
            statement.setString(6, client.getAddressLine2());
            statement.setString(7, client.getCity());
            statement.setString(8, client.getState());
            statement.setString(9, client.getPostalCode());
            statement.setBoolean(10, client.isActiveStatus());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                throw new SQLException("No client key was generated.");
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to create client.", ex);
        }
    }

    public void update(Client client) {
        String sql = """
                UPDATE client
                SET client_name = ?, contact_person = ?, phone = ?, email = ?, address_line1 = ?, address_line2 = ?,
                    city = ?, state = ?, postal_code = ?, active_status = ?, updated_at = SYSUTCDATETIME()
                WHERE client_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, client.getClientName());
            statement.setString(2, client.getContactPerson());
            statement.setString(3, client.getPhone());
            statement.setString(4, client.getEmail());
            statement.setString(5, client.getAddressLine1());
            statement.setString(6, client.getAddressLine2());
            statement.setString(7, client.getCity());
            statement.setString(8, client.getState());
            statement.setString(9, client.getPostalCode());
            statement.setBoolean(10, client.isActiveStatus());
            statement.setInt(11, client.getClientId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to update client.", ex);
        }
    }

    public void deactivate(int clientId) {
        String sql = "UPDATE client SET active_status = 0, updated_at = SYSUTCDATETIME() WHERE client_id = ?";
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, clientId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to delete client.", ex);
        }
    }

    private Client mapRow(ResultSet resultSet) throws SQLException {
        Client client = new Client();
        client.setClientId(resultSet.getInt("client_id"));
        client.setClientName(resultSet.getString("client_name"));
        client.setContactPerson(resultSet.getString("contact_person"));
        client.setPhone(resultSet.getString("phone"));
        client.setEmail(resultSet.getString("email"));
        client.setAddressLine1(resultSet.getString("address_line1"));
        client.setAddressLine2(resultSet.getString("address_line2"));
        client.setCity(resultSet.getString("city"));
        client.setState(resultSet.getString("state"));
        client.setPostalCode(resultSet.getString("postal_code"));
        client.setActiveStatus(resultSet.getBoolean("active_status"));
        client.setCreatedAt(toLocalDateTime(resultSet.getTimestamp("created_at")));
        client.setUpdatedAt(toLocalDateTime(resultSet.getTimestamp("updated_at")));
        return client;
    }
}
