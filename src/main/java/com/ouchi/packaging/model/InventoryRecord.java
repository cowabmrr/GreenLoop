package com.ouchi.packaging.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class InventoryRecord {
    private Integer inventoryId;
    private Integer productId;
    private String productName;
    private String category;
    private BigDecimal unitPrice;
    private int quantityOnHand;
    private int reorderLevel;
    private LocalDateTime lastStockUpdate;

    public Integer getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(Integer inventoryId) {
        this.inventoryId = inventoryId;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public void setQuantityOnHand(int quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public LocalDateTime getLastStockUpdate() {
        return lastStockUpdate;
    }

    public void setLastStockUpdate(LocalDateTime lastStockUpdate) {
        this.lastStockUpdate = lastStockUpdate;
    }

    public boolean isLowStock() {
        return quantityOnHand <= reorderLevel;
    }

    public int getShortageQuantity() {
        return Math.max(reorderLevel - quantityOnHand, 0);
    }

    public String getShortageIndicator() {
        return getShortageQuantity() <= 0 ? "At Level" : "Below by " + getShortageQuantity();
    }
}
