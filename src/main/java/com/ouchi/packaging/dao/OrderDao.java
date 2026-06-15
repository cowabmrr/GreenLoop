package com.ouchi.packaging.dao;

import com.ouchi.packaging.exception.DatabaseException;
import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.model.OrderItem;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDao extends BaseDao {
    public List<CustomerOrder> findAll(String searchTerm) {
        String sql = """
                SELECT o.order_id, o.client_id, c.client_name, c.email AS client_email, o.order_date, o.status,
                       o.subtotal, o.tax, o.total_amount, o.notes, o.created_at
                FROM customer_order o
                INNER JOIN client c ON c.client_id = o.client_id
                WHERE (? = '' OR c.client_name LIKE ? OR o.status LIKE ? OR CAST(o.order_id AS NVARCHAR(20)) LIKE ?)
                ORDER BY o.order_date DESC, o.order_id DESC
                """;
        String term = searchTerm == null ? "" : searchTerm.trim();
        String likeValue = "%" + term + "%";
        List<CustomerOrder> orders = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, term);
            statement.setString(2, likeValue);
            statement.setString(3, likeValue);
            statement.setString(4, likeValue);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(mapOrderRow(resultSet));
                }
            }
            return orders;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load orders.", ex);
        }
    }

    public List<CustomerOrder> findOrdersForDelivery() {
        String sql = """
                SELECT o.order_id, o.client_id, c.client_name, c.email AS client_email, o.order_date, o.status,
                       o.subtotal, o.tax, o.total_amount, o.notes, o.created_at
                FROM customer_order o
                INNER JOIN client c ON c.client_id = o.client_id
                WHERE o.status <> 'Cancelled'
                ORDER BY o.order_date DESC, o.order_id DESC
                """;
        List<CustomerOrder> orders = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                orders.add(mapOrderRow(resultSet));
            }
            return orders;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load orders for delivery.", ex);
        }
    }

    public Optional<CustomerOrder> findById(int orderId) {
        String sql = """
                SELECT o.order_id, o.client_id, c.client_name, c.email AS client_email, o.order_date, o.status,
                       o.subtotal, o.tax, o.total_amount, o.notes, o.created_at
                FROM customer_order o
                INNER JOIN client c ON c.client_id = o.client_id
                WHERE o.order_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    CustomerOrder order = mapOrderRow(resultSet);
                    order.setItems(findItemsByOrderId(orderId));
                    return Optional.of(order);
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load order.", ex);
        }
    }

    public List<OrderItem> findItemsByOrderId(int orderId) {
        String sql = """
                SELECT oi.order_item_id, oi.order_id, oi.product_id, p.product_name, oi.quantity, oi.unit_price, oi.line_total
                FROM order_item oi
                INNER JOIN product p ON p.product_id = oi.product_id
                WHERE oi.order_id = ?
                ORDER BY oi.order_item_id
                """;
        List<OrderItem> items = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    OrderItem item = new OrderItem();
                    item.setOrderItemId(resultSet.getInt("order_item_id"));
                    item.setOrderId(resultSet.getInt("order_id"));
                    item.setProductId(resultSet.getInt("product_id"));
                    item.setProductName(resultSet.getString("product_name"));
                    item.setQuantity(resultSet.getInt("quantity"));
                    item.setUnitPrice(resultSet.getBigDecimal("unit_price"));
                    item.setLineTotal(resultSet.getBigDecimal("line_total"));
                    items.add(item);
                }
            }
            return items;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load order items.", ex);
        }
    }

    public int createOrder(CustomerOrder order) {
        String orderSql = """
                INSERT INTO customer_order (client_id, order_date, status, subtotal, tax, total_amount, notes, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, SYSUTCDATETIME())
                """;
        String itemSql = """
                INSERT INTO order_item (order_id, product_id, quantity, unit_price, line_total)
                VALUES (?, ?, ?, ?, ?)
                """;

        Connection connection = null;
        try {
            connection = getConnection();
            connection.setAutoCommit(false);

            int orderId;
            try (PreparedStatement orderStatement = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                orderStatement.setInt(1, order.getClientId());
                orderStatement.setDate(2, Date.valueOf(order.getOrderDate()));
                orderStatement.setString(3, order.getStatus());
                orderStatement.setBigDecimal(4, order.getSubtotal());
                orderStatement.setBigDecimal(5, order.getTax());
                orderStatement.setBigDecimal(6, order.getTotalAmount());
                orderStatement.setString(7, order.getNotes());
                orderStatement.executeUpdate();

                try (ResultSet generatedKeys = orderStatement.getGeneratedKeys()) {
                    if (!generatedKeys.next()) {
                        throw new SQLException("No order key was generated.");
                    }
                    orderId = generatedKeys.getInt(1);
                }
            }

            try (PreparedStatement itemStatement = connection.prepareStatement(itemSql)) {
                for (OrderItem item : order.getItems()) {
                    itemStatement.setInt(1, orderId);
                    itemStatement.setInt(2, item.getProductId());
                    itemStatement.setInt(3, item.getQuantity());
                    itemStatement.setBigDecimal(4, item.getUnitPrice());
                    itemStatement.setBigDecimal(5, item.getLineTotal());
                    itemStatement.addBatch();
                }
                itemStatement.executeBatch();
            }

            connection.commit();
            return orderId;
        } catch (SQLException ex) {
            rollbackQuietly(connection);
            throw new DatabaseException("Failed to create order.", ex);
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public void updateStatus(int orderId, String status) {
        String sql = "UPDATE customer_order SET status = ? WHERE order_id = ?";
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, orderId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to update order status.", ex);
        }
    }

    private CustomerOrder mapOrderRow(ResultSet resultSet) throws SQLException {
        CustomerOrder order = new CustomerOrder();
        order.setOrderId(resultSet.getInt("order_id"));
        order.setClientId(resultSet.getInt("client_id"));
        order.setClientName(resultSet.getString("client_name"));
        order.setClientEmail(resultSet.getString("client_email"));
        order.setOrderDate(resultSet.getDate("order_date").toLocalDate());
        order.setStatus(resultSet.getString("status"));
        order.setSubtotal(resultSet.getBigDecimal("subtotal"));
        order.setTax(resultSet.getBigDecimal("tax"));
        order.setTotalAmount(resultSet.getBigDecimal("total_amount"));
        order.setNotes(resultSet.getString("notes"));
        order.setCreatedAt(toLocalDateTime(resultSet.getTimestamp("created_at")));
        return order;
    }
}
