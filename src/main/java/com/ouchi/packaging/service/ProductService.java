package com.ouchi.packaging.service;

import com.ouchi.packaging.dao.InventoryDao;
import com.ouchi.packaging.dao.ProductDao;
import com.ouchi.packaging.exception.DatabaseException;
import com.ouchi.packaging.model.Product;
import com.ouchi.packaging.util.DBConnection;
import com.ouchi.packaging.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductService {
    private final ProductDao productDao = new ProductDao();
    private final InventoryDao inventoryDao = new InventoryDao();

    public List<Product> getProducts(String searchTerm) {
        return productDao.findAll(searchTerm);
    }

    public List<Product> getActiveProducts() {
        return productDao.findActiveProducts();
    }

    public Optional<Product> getProductById(int productId) {
        return productDao.findById(productId);
    }

    public int createProduct(Product product) {
        validateProduct(product);
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            connection.setAutoCommit(false);
            int productId = productDao.insert(product, connection);
            inventoryDao.createInitialRecord(productId, 10, connection);
            connection.commit();
            return productId;
        } catch (SQLException ex) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new DatabaseException("Failed to create product.", ex);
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

    public void updateProduct(Product product) {
        if (product.getProductId() == null) {
            throw new IllegalArgumentException("Product ID is required for update.");
        }
        validateProduct(product);
        productDao.update(product);
    }

    public void deleteProduct(int productId) {
        productDao.deactivate(productId);
    }

    private void validateProduct(Product product) {
        ValidationUtil.requireNotBlank(product.getProductName(), "Product name");
        ValidationUtil.requireNotBlank(product.getCategory(), "Category");
        ValidationUtil.requireNonNegative(product.getUnitPrice(), "Unit price");
        ValidationUtil.requireRange(product.getEcoRating(), BigDecimal.ZERO, new BigDecimal("5.0"), "Eco rating");
    }
}
