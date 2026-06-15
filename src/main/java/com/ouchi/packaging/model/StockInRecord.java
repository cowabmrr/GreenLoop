package com.ouchi.packaging.model;

import java.time.LocalDate;

public class StockInRecord {
    private Integer stockinId;
    private Integer productId;
    private String productName;
    private String supplierName;
    private int quantityAdded;
    private LocalDate stockinDate;
    private String remarks;

    public Integer getStockinId() {
        return stockinId;
    }

    public void setStockinId(Integer stockinId) {
        this.stockinId = stockinId;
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

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public int getQuantityAdded() {
        return quantityAdded;
    }

    public void setQuantityAdded(int quantityAdded) {
        this.quantityAdded = quantityAdded;
    }

    public LocalDate getStockinDate() {
        return stockinDate;
    }

    public void setStockinDate(LocalDate stockinDate) {
        this.stockinDate = stockinDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
