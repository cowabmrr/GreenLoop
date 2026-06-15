package com.ouchi.packaging.dao;

import com.ouchi.packaging.exception.DatabaseException;
import com.ouchi.packaging.model.DeliveryAgent;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DeliveryAgentDao extends BaseDao {
    public List<DeliveryAgent> findAll(String searchTerm) {
        String sql = """
                SELECT agent_id, full_name, phone, email, vehicle_type, vehicle_number, license_number,
                       active_status, created_at, updated_at
                FROM delivery_agent
                WHERE active_status = 1
                  AND (? = '' OR full_name LIKE ? OR phone LIKE ? OR email LIKE ? OR vehicle_number LIKE ?)
                ORDER BY full_name
                """;
        String term = searchTerm == null ? "" : searchTerm.trim();
        String likeValue = "%" + term + "%";
        List<DeliveryAgent> agents = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, term);
            statement.setString(2, likeValue);
            statement.setString(3, likeValue);
            statement.setString(4, likeValue);
            statement.setString(5, likeValue);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    agents.add(mapRow(resultSet));
                }
            }
            return agents;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load delivery agents.", ex);
        }
    }

    public List<DeliveryAgent> findActiveAgents() {
        return findAll("");
    }

    public Optional<DeliveryAgent> findById(int agentId) {
        String sql = """
                SELECT agent_id, full_name, phone, email, vehicle_type, vehicle_number, license_number,
                       active_status, created_at, updated_at
                FROM delivery_agent
                WHERE agent_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load delivery agent.", ex);
        }
    }

    public int insert(DeliveryAgent agent) {
        String sql = """
                INSERT INTO delivery_agent (full_name, phone, email, vehicle_type, vehicle_number, license_number, active_status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, SYSUTCDATETIME(), SYSUTCDATETIME())
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, agent.getFullName());
            statement.setString(2, agent.getPhone());
            statement.setString(3, agent.getEmail());
            statement.setString(4, agent.getVehicleType());
            statement.setString(5, agent.getVehicleNumber());
            statement.setString(6, agent.getLicenseNumber());
            statement.setBoolean(7, agent.isActiveStatus());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                throw new SQLException("No agent key was generated.");
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to create delivery agent.", ex);
        }
    }

    public void update(DeliveryAgent agent) {
        String sql = """
                UPDATE delivery_agent
                SET full_name = ?, phone = ?, email = ?, vehicle_type = ?, vehicle_number = ?, license_number = ?,
                    active_status = ?, updated_at = SYSUTCDATETIME()
                WHERE agent_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, agent.getFullName());
            statement.setString(2, agent.getPhone());
            statement.setString(3, agent.getEmail());
            statement.setString(4, agent.getVehicleType());
            statement.setString(5, agent.getVehicleNumber());
            statement.setString(6, agent.getLicenseNumber());
            statement.setBoolean(7, agent.isActiveStatus());
            statement.setInt(8, agent.getAgentId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to update delivery agent.", ex);
        }
    }

    public void deactivate(int agentId) {
        String sql = "UPDATE delivery_agent SET active_status = 0, updated_at = SYSUTCDATETIME() WHERE agent_id = ?";
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agentId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to delete delivery agent.", ex);
        }
    }

    private DeliveryAgent mapRow(ResultSet resultSet) throws SQLException {
        DeliveryAgent agent = new DeliveryAgent();
        agent.setAgentId(resultSet.getInt("agent_id"));
        agent.setFullName(resultSet.getString("full_name"));
        agent.setPhone(resultSet.getString("phone"));
        agent.setEmail(resultSet.getString("email"));
        agent.setVehicleType(resultSet.getString("vehicle_type"));
        agent.setVehicleNumber(resultSet.getString("vehicle_number"));
        agent.setLicenseNumber(resultSet.getString("license_number"));
        agent.setActiveStatus(resultSet.getBoolean("active_status"));
        agent.setCreatedAt(toLocalDateTime(resultSet.getTimestamp("created_at")));
        agent.setUpdatedAt(toLocalDateTime(resultSet.getTimestamp("updated_at")));
        return agent;
    }
}
