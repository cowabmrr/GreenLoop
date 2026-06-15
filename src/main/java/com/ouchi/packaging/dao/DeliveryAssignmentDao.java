package com.ouchi.packaging.dao;

import com.ouchi.packaging.exception.DatabaseException;
import com.ouchi.packaging.model.DeliveryAssignment;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DeliveryAssignmentDao extends BaseDao {
    public List<DeliveryAssignment> findAll(String searchTerm) {
        String sql = """
                SELECT da.assignment_id, da.order_id, da.agent_id, da.assigned_date, da.scheduled_delivery_date,
                       da.delivery_status, da.remarks, c.client_name, o.status AS order_status,
                       a.full_name AS agent_name, a.email AS agent_email
                FROM delivery_assignment da
                INNER JOIN customer_order o ON o.order_id = da.order_id
                INNER JOIN client c ON c.client_id = o.client_id
                INNER JOIN delivery_agent a ON a.agent_id = da.agent_id
                WHERE (? = '' OR c.client_name LIKE ? OR a.full_name LIKE ? OR CAST(da.order_id AS NVARCHAR(20)) LIKE ?)
                ORDER BY da.scheduled_delivery_date DESC, da.assignment_id DESC
                """;
        String term = searchTerm == null ? "" : searchTerm.trim();
        String likeValue = "%" + term + "%";
        List<DeliveryAssignment> assignments = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, term);
            statement.setString(2, likeValue);
            statement.setString(3, likeValue);
            statement.setString(4, likeValue);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    assignments.add(mapRow(resultSet));
                }
            }
            return assignments;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load delivery assignments.", ex);
        }
    }

    public Optional<DeliveryAssignment> findByOrderId(int orderId) {
        String sql = """
                SELECT da.assignment_id, da.order_id, da.agent_id, da.assigned_date, da.scheduled_delivery_date,
                       da.delivery_status, da.remarks, c.client_name, o.status AS order_status,
                       a.full_name AS agent_name, a.email AS agent_email
                FROM delivery_assignment da
                INNER JOIN customer_order o ON o.order_id = da.order_id
                INNER JOIN client c ON c.client_id = o.client_id
                INNER JOIN delivery_agent a ON a.agent_id = da.agent_id
                WHERE da.order_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load delivery assignment.", ex);
        }
    }

    public int insert(DeliveryAssignment assignment) {
        String sql = """
                INSERT INTO delivery_assignment (order_id, agent_id, assigned_date, scheduled_delivery_date, delivery_status, remarks)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, assignment.getOrderId());
            statement.setInt(2, assignment.getAgentId());
            statement.setDate(3, Date.valueOf(assignment.getAssignedDate()));
            statement.setDate(4, Date.valueOf(assignment.getScheduledDeliveryDate()));
            statement.setString(5, assignment.getDeliveryStatus());
            statement.setString(6, assignment.getRemarks());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                throw new SQLException("No assignment key was generated.");
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to create delivery assignment.", ex);
        }
    }

    public void update(DeliveryAssignment assignment) {
        String sql = """
                UPDATE delivery_assignment
                SET agent_id = ?, assigned_date = ?, scheduled_delivery_date = ?, delivery_status = ?, remarks = ?
                WHERE order_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, assignment.getAgentId());
            statement.setDate(2, Date.valueOf(assignment.getAssignedDate()));
            statement.setDate(3, Date.valueOf(assignment.getScheduledDeliveryDate()));
            statement.setString(4, assignment.getDeliveryStatus());
            statement.setString(5, assignment.getRemarks());
            statement.setInt(6, assignment.getOrderId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to update delivery assignment.", ex);
        }
    }

    public void updateStatus(int assignmentId, String deliveryStatus, String remarks) {
        String sql = "UPDATE delivery_assignment SET delivery_status = ?, remarks = ? WHERE assignment_id = ?";
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, deliveryStatus);
            statement.setString(2, remarks);
            statement.setInt(3, assignmentId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to update delivery status.", ex);
        }
    }

    private DeliveryAssignment mapRow(ResultSet resultSet) throws SQLException {
        DeliveryAssignment assignment = new DeliveryAssignment();
        assignment.setAssignmentId(resultSet.getInt("assignment_id"));
        assignment.setOrderId(resultSet.getInt("order_id"));
        assignment.setAgentId(resultSet.getInt("agent_id"));
        assignment.setAssignedDate(resultSet.getDate("assigned_date").toLocalDate());
        assignment.setScheduledDeliveryDate(resultSet.getDate("scheduled_delivery_date").toLocalDate());
        assignment.setDeliveryStatus(resultSet.getString("delivery_status"));
        assignment.setRemarks(resultSet.getString("remarks"));
        assignment.setClientName(resultSet.getString("client_name"));
        assignment.setOrderStatus(resultSet.getString("order_status"));
        assignment.setAgentName(resultSet.getString("agent_name"));
        assignment.setAgentEmail(resultSet.getString("agent_email"));
        return assignment;
    }
}
