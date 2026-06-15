package com.ouchi.packaging.dao;

import com.ouchi.packaging.exception.DatabaseException;
import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.model.DeliveryAssignment;
import com.ouchi.packaging.model.InventoryRecord;
import com.ouchi.packaging.model.InventorySummary;
import com.ouchi.packaging.model.MonthlySalesSummary;
import com.ouchi.packaging.model.TopSellingProduct;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportDao extends BaseDao {
    public MonthlySalesSummary getMonthlySalesSummary(int month, int year) {
        String sql = """
                SELECT ? AS report_month,
                       ? AS report_year,
                       COUNT(*) AS total_orders,
                       COALESCE(SUM(subtotal), 0) AS subtotal,
                       COALESCE(SUM(tax), 0) AS tax,
                       COALESCE(SUM(total_amount), 0) AS total_revenue
                FROM customer_order
                WHERE MONTH(order_date) = ? AND YEAR(order_date) = ? AND status <> 'Cancelled'
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, month);
            statement.setInt(2, year);
            statement.setInt(3, month);
            statement.setInt(4, year);
            try (ResultSet resultSet = statement.executeQuery()) {
                MonthlySalesSummary summary = new MonthlySalesSummary();
                if (resultSet.next()) {
                    summary.setMonth(resultSet.getInt("report_month"));
                    summary.setYear(resultSet.getInt("report_year"));
                    summary.setTotalOrders(resultSet.getInt("total_orders"));
                    summary.setSubtotal(resultSet.getBigDecimal("subtotal"));
                    summary.setTax(resultSet.getBigDecimal("tax"));
                    summary.setTotalRevenue(resultSet.getBigDecimal("total_revenue"));
                }
                return summary;
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load monthly sales summary.", ex);
        }
    }

    public List<TopSellingProduct> getTopSellingProducts(int month, int year) {
        String sql = """
                SELECT TOP 10 p.product_name, SUM(oi.quantity) AS quantity_sold, SUM(oi.line_total) AS revenue
                FROM order_item oi
                INNER JOIN customer_order o ON o.order_id = oi.order_id
                INNER JOIN product p ON p.product_id = oi.product_id
                WHERE MONTH(o.order_date) = ? AND YEAR(o.order_date) = ? AND o.status <> 'Cancelled'
                GROUP BY p.product_name
                ORDER BY quantity_sold DESC, revenue DESC
                """;
        List<TopSellingProduct> products = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, month);
            statement.setInt(2, year);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    TopSellingProduct product = new TopSellingProduct();
                    product.setProductName(resultSet.getString("product_name"));
                    product.setQuantitySold(resultSet.getInt("quantity_sold"));
                    product.setRevenue(resultSet.getBigDecimal("revenue"));
                    products.add(product);
                }
            }
            return products;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load top-selling products.", ex);
        }
    }

    public List<InventorySummary> getInventorySummary() {
        String sql = """
                SELECT p.product_id, p.product_name, p.category, i.quantity_on_hand, i.reorder_level, p.unit_price,
                       CAST(i.quantity_on_hand * p.unit_price AS DECIMAL(18, 2)) AS stock_value
                FROM inventory i
                INNER JOIN product p ON p.product_id = i.product_id
                WHERE p.active_status = 1
                ORDER BY p.product_name
                """;
        List<InventorySummary> inventorySummaries = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                InventorySummary summary = new InventorySummary();
                summary.setProductId(resultSet.getInt("product_id"));
                summary.setProductName(resultSet.getString("product_name"));
                summary.setCategory(resultSet.getString("category"));
                summary.setQuantityOnHand(resultSet.getInt("quantity_on_hand"));
                summary.setReorderLevel(resultSet.getInt("reorder_level"));
                summary.setUnitPrice(resultSet.getBigDecimal("unit_price"));
                summary.setStockValue(resultSet.getBigDecimal("stock_value"));
                inventorySummaries.add(summary);
            }
            return inventorySummaries;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load inventory summary.", ex);
        }
    }

    public List<InventoryRecord> getLowStockReport() {
        String sql = """
                SELECT i.inventory_id, i.product_id, p.product_name, p.category, p.unit_price,
                       i.quantity_on_hand, i.reorder_level, i.last_stock_update
                FROM inventory i
                INNER JOIN product p ON p.product_id = i.product_id
                WHERE p.active_status = 1 AND i.quantity_on_hand <= i.reorder_level
                ORDER BY p.product_name
                """;
        List<InventoryRecord> records = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                InventoryRecord record = new InventoryRecord();
                record.setInventoryId(resultSet.getInt("inventory_id"));
                record.setProductId(resultSet.getInt("product_id"));
                record.setProductName(resultSet.getString("product_name"));
                record.setCategory(resultSet.getString("category"));
                record.setUnitPrice(resultSet.getBigDecimal("unit_price"));
                record.setQuantityOnHand(resultSet.getInt("quantity_on_hand"));
                record.setReorderLevel(resultSet.getInt("reorder_level"));
                record.setLastStockUpdate(toLocalDateTime(resultSet.getTimestamp("last_stock_update")));
                records.add(record);
            }
            return records;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load low-stock report.", ex);
        }
    }

    public List<CustomerOrder> getMonthlySalesOrders(int month, int year) {
        String sql = """
                SELECT o.order_id, o.client_id, c.client_name, c.email AS client_email, o.order_date, o.status,
                       o.subtotal, o.tax, o.total_amount, o.notes, o.created_at
                FROM customer_order o
                INNER JOIN client c ON c.client_id = o.client_id
                WHERE MONTH(o.order_date) = ? AND YEAR(o.order_date) = ? AND o.status <> 'Cancelled'
                ORDER BY o.order_date DESC, o.order_id DESC
                """;
        List<CustomerOrder> orders = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, month);
            statement.setInt(2, year);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(mapOrderRow(resultSet));
                }
            }
            return orders;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load monthly sales detail records.", ex);
        }
    }

    public List<DeliveryAssignment> getDeliveryAssignmentReport(int month, int year) {
        String sql = """
                SELECT da.assignment_id, da.order_id, da.agent_id, da.assigned_date, da.scheduled_delivery_date,
                       da.delivery_status, da.remarks, c.client_name, o.status AS order_status,
                       a.full_name AS agent_name, a.email AS agent_email
                FROM delivery_assignment da
                INNER JOIN customer_order o ON o.order_id = da.order_id
                INNER JOIN client c ON c.client_id = o.client_id
                INNER JOIN delivery_agent a ON a.agent_id = da.agent_id
                WHERE MONTH(da.scheduled_delivery_date) = ? AND YEAR(da.scheduled_delivery_date) = ?
                ORDER BY da.scheduled_delivery_date DESC, da.assignment_id DESC
                """;
        List<DeliveryAssignment> assignments = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, month);
            statement.setInt(2, year);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    assignments.add(mapDeliveryAssignmentRow(resultSet));
                }
            }
            return assignments;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load delivery assignment report.", ex);
        }
    }

    private CustomerOrder mapOrderRow(ResultSet resultSet) throws SQLException {
        CustomerOrder order = new CustomerOrder();
        order.setOrderId(resultSet.getInt("order_id"));
        order.setClientId(resultSet.getInt("client_id"));
        order.setClientName(resultSet.getString("client_name"));
        order.setClientEmail(resultSet.getString("client_email"));
        Date orderDate = resultSet.getDate("order_date");
        if (orderDate != null) {
            order.setOrderDate(orderDate.toLocalDate());
        }
        order.setStatus(resultSet.getString("status"));
        order.setSubtotal(resultSet.getBigDecimal("subtotal"));
        order.setTax(resultSet.getBigDecimal("tax"));
        order.setTotalAmount(resultSet.getBigDecimal("total_amount"));
        order.setNotes(resultSet.getString("notes"));
        order.setCreatedAt(toLocalDateTime(resultSet.getTimestamp("created_at")));
        return order;
    }

    private DeliveryAssignment mapDeliveryAssignmentRow(ResultSet resultSet) throws SQLException {
        DeliveryAssignment assignment = new DeliveryAssignment();
        assignment.setAssignmentId(resultSet.getInt("assignment_id"));
        assignment.setOrderId(resultSet.getInt("order_id"));
        assignment.setAgentId(resultSet.getInt("agent_id"));
        Date assignedDate = resultSet.getDate("assigned_date");
        if (assignedDate != null) {
            assignment.setAssignedDate(assignedDate.toLocalDate());
        }
        Date scheduledDate = resultSet.getDate("scheduled_delivery_date");
        if (scheduledDate != null) {
            assignment.setScheduledDeliveryDate(scheduledDate.toLocalDate());
        }
        assignment.setDeliveryStatus(resultSet.getString("delivery_status"));
        assignment.setRemarks(resultSet.getString("remarks"));
        assignment.setClientName(resultSet.getString("client_name"));
        assignment.setOrderStatus(resultSet.getString("order_status"));
        assignment.setAgentName(resultSet.getString("agent_name"));
        assignment.setAgentEmail(resultSet.getString("agent_email"));
        return assignment;
    }
}
