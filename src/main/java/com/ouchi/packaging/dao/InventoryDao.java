package com.ouchi.packaging.dao;

import com.ouchi.packaging.exception.DatabaseException;
import com.ouchi.packaging.model.InventoryRecord;
import com.ouchi.packaging.model.StockInRecord;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InventoryDao extends BaseDao {
    public void createInitialRecord(int productId, int reorderLevel, Connection connection) throws SQLException {
        String sql = """
                INSERT INTO inventory (product_id, quantity_on_hand, reorder_level, last_stock_update)
                VALUES (?, 0, ?, SYSUTCDATETIME())
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            statement.setInt(2, reorderLevel);
            statement.executeUpdate();
        }
    }

    public List<InventoryRecord> findAll(String searchTerm) {
        String sql = """
                SELECT i.inventory_id, i.product_id, p.product_name, p.category, p.unit_price,
                       i.quantity_on_hand, i.reorder_level, i.last_stock_update
                FROM inventory i
                INNER JOIN product p ON p.product_id = i.product_id
                WHERE p.active_status = 1
                  AND (? = '' OR p.product_name LIKE ? OR p.category LIKE ?)
                ORDER BY p.product_name
                """;
        String term = searchTerm == null ? "" : searchTerm.trim();
        String likeValue = "%" + term + "%";
        List<InventoryRecord> records = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, term);
            statement.setString(2, likeValue);
            statement.setString(3, likeValue);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    records.add(mapInventoryRow(resultSet));
                }
            }
            return records;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load inventory.", ex);
        }
    }

    public Optional<InventoryRecord> findByProductId(int productId) {
        String sql = """
                SELECT i.inventory_id, i.product_id, p.product_name, p.category, p.unit_price,
                       i.quantity_on_hand, i.reorder_level, i.last_stock_update
                FROM inventory i
                INNER JOIN product p ON p.product_id = i.product_id
                WHERE i.product_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapInventoryRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load inventory record.", ex);
        }
    }

    public void updateReorderLevel(int productId, int reorderLevel) {
        String sql = """
                UPDATE inventory
                SET reorder_level = ?, last_stock_update = SYSUTCDATETIME()
                WHERE product_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reorderLevel);
            statement.setInt(2, productId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to update reorder level.", ex);
        }
    }

    public void recordStockIn(StockInRecord stockInRecord) {
        String insertSql = """
                INSERT INTO stock_in_history (product_id, supplier_name, quantity_added, stockin_date, remarks)
                VALUES (?, ?, ?, ?, ?)
                """;
        String updateInventorySql = """
                UPDATE inventory
                SET quantity_on_hand = quantity_on_hand + ?, last_stock_update = SYSUTCDATETIME()
                WHERE product_id = ?
                """;
        Connection connection = null;
        try {
            connection = getConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql);
                 PreparedStatement inventoryStatement = connection.prepareStatement(updateInventorySql)) {
                insertStatement.setInt(1, stockInRecord.getProductId());
                insertStatement.setString(2, stockInRecord.getSupplierName());
                insertStatement.setInt(3, stockInRecord.getQuantityAdded());
                insertStatement.setDate(4, Date.valueOf(stockInRecord.getStockinDate()));
                insertStatement.setString(5, stockInRecord.getRemarks());
                insertStatement.executeUpdate();

                inventoryStatement.setInt(1, stockInRecord.getQuantityAdded());
                inventoryStatement.setInt(2, stockInRecord.getProductId());
                inventoryStatement.executeUpdate();
            }

            connection.commit();
        } catch (SQLException ex) {
            rollbackQuietly(connection);
            throw new DatabaseException("Failed to record stock-in.", ex);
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

    public List<StockInRecord> getStockHistory(Integer productId) {
        String sql = """
                SELECT s.stockin_id, s.product_id, p.product_name, s.supplier_name, s.quantity_added,
                       s.stockin_date, s.remarks
                FROM stock_in_history s
                INNER JOIN product p ON p.product_id = s.product_id
                WHERE (? IS NULL OR s.product_id = ?)
                ORDER BY s.stockin_date DESC, s.stockin_id DESC
                """;
        List<StockInRecord> records = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (productId == null) {
                statement.setNull(1, java.sql.Types.INTEGER);
                statement.setNull(2, java.sql.Types.INTEGER);
            } else {
                statement.setInt(1, productId);
                statement.setInt(2, productId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    StockInRecord record = new StockInRecord();
                    record.setStockinId(resultSet.getInt("stockin_id"));
                    record.setProductId(resultSet.getInt("product_id"));
                    record.setProductName(resultSet.getString("product_name"));
                    record.setSupplierName(resultSet.getString("supplier_name"));
                    record.setQuantityAdded(resultSet.getInt("quantity_added"));
                    record.setStockinDate(resultSet.getDate("stockin_date").toLocalDate());
                    record.setRemarks(resultSet.getString("remarks"));
                    records.add(record);
                }
            }
            return records;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load stock history.", ex);
        }
    }

    public List<InventoryRecord> findLowStock() {
        String sql = """
                SELECT i.inventory_id, i.product_id, p.product_name, p.category, p.unit_price,
                       i.quantity_on_hand, i.reorder_level, i.last_stock_update
                FROM inventory i
                INNER JOIN product p ON p.product_id = i.product_id
                WHERE p.active_status = 1 AND i.quantity_on_hand <= i.reorder_level
                ORDER BY (i.reorder_level - i.quantity_on_hand) DESC, p.product_name
                """;
        List<InventoryRecord> records = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                records.add(mapInventoryRow(resultSet));
            }
            return records;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load low-stock records.", ex);
        }
    }

    private InventoryRecord mapInventoryRow(ResultSet resultSet) throws SQLException {
        InventoryRecord record = new InventoryRecord();
        record.setInventoryId(resultSet.getInt("inventory_id"));
        record.setProductId(resultSet.getInt("product_id"));
        record.setProductName(resultSet.getString("product_name"));
        record.setCategory(resultSet.getString("category"));
        record.setUnitPrice(resultSet.getBigDecimal("unit_price"));
        record.setQuantityOnHand(resultSet.getInt("quantity_on_hand"));
        record.setReorderLevel(resultSet.getInt("reorder_level"));
        record.setLastStockUpdate(toLocalDateTime(resultSet.getTimestamp("last_stock_update")));
        return record;
    }
}
