package com.ouchi.packaging.dao;

import com.ouchi.packaging.exception.DatabaseException;
import com.ouchi.packaging.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDao extends BaseDao {
    public List<Product> findAll(String searchTerm) {
        String sql = """
                SELECT product_id, product_name, category, description, unit_price, eco_rating,
                       active_status, created_at, updated_at
                FROM product
                WHERE active_status = 1
                  AND (? = '' OR product_name LIKE ? OR category LIKE ?)
                ORDER BY product_name
                """;
        String search = "%" + (searchTerm == null ? "" : searchTerm.trim()) + "%";
        List<Product> products = new ArrayList<>();
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, searchTerm == null ? "" : searchTerm.trim());
            statement.setString(2, search);
            statement.setString(3, search);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    products.add(mapRow(resultSet));
                }
            }
            return products;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load products.", ex);
        }
    }

    public List<Product> findActiveProducts() {
        return findAll("");
    }

    public Optional<Product> findById(int productId) {
        String sql = """
                SELECT product_id, product_name, category, description, unit_price, eco_rating,
                       active_status, created_at, updated_at
                FROM product
                WHERE product_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load product.", ex);
        }
    }

    public int insert(Product product, Connection connection) throws SQLException {
        String sql = """
                INSERT INTO product (product_name, category, description, unit_price, eco_rating, active_status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, SYSUTCDATETIME(), SYSUTCDATETIME())
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, product.getProductName());
            statement.setString(2, product.getCategory());
            statement.setString(3, product.getDescription());
            statement.setBigDecimal(4, product.getUnitPrice());
            statement.setBigDecimal(5, product.getEcoRating());
            statement.setBoolean(6, product.isActiveStatus());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                throw new SQLException("No product key was generated.");
            }
        }
    }

    public void update(Product product) {
        String sql = """
                UPDATE product
                SET product_name = ?, category = ?, description = ?, unit_price = ?, eco_rating = ?,
                    active_status = ?, updated_at = SYSUTCDATETIME()
                WHERE product_id = ?
                """;
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getProductName());
            statement.setString(2, product.getCategory());
            statement.setString(3, product.getDescription());
            statement.setBigDecimal(4, product.getUnitPrice());
            statement.setBigDecimal(5, product.getEcoRating());
            statement.setBoolean(6, product.isActiveStatus());
            statement.setInt(7, product.getProductId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to update product.", ex);
        }
    }

    public void deactivate(int productId) {
        String sql = "UPDATE product SET active_status = 0, updated_at = SYSUTCDATETIME() WHERE product_id = ?";
        try (var connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to delete product.", ex);
        }
    }

    private Product mapRow(ResultSet resultSet) throws SQLException {
        Product product = new Product();
        product.setProductId(resultSet.getInt("product_id"));
        product.setProductName(resultSet.getString("product_name"));
        product.setCategory(resultSet.getString("category"));
        product.setDescription(resultSet.getString("description"));
        product.setUnitPrice(resultSet.getBigDecimal("unit_price"));
        product.setEcoRating(resultSet.getBigDecimal("eco_rating"));
        product.setActiveStatus(resultSet.getBoolean("active_status"));
        product.setCreatedAt(toLocalDateTime(resultSet.getTimestamp("created_at")));
        product.setUpdatedAt(toLocalDateTime(resultSet.getTimestamp("updated_at")));
        return product;
    }
}
