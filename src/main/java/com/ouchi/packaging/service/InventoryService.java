package com.ouchi.packaging.service;

import com.ouchi.packaging.dao.InventoryDao;
import com.ouchi.packaging.model.InventoryRecord;
import com.ouchi.packaging.model.StockInRecord;
import com.ouchi.packaging.util.ValidationUtil;

import java.util.List;
import java.util.Optional;

public class InventoryService {
    private final InventoryDao inventoryDao = new InventoryDao();

    public List<InventoryRecord> getInventory(String searchTerm) {
        return inventoryDao.findAll(searchTerm);
    }

    public List<InventoryRecord> getLowStockItems() {
        return inventoryDao.findLowStock();
    }

    public List<StockInRecord> getStockHistory(Integer productId) {
        return inventoryDao.getStockHistory(productId);
    }

    public Optional<InventoryRecord> getByProductId(int productId) {
        return inventoryDao.findByProductId(productId);
    }

    public void updateReorderLevel(int productId, int reorderLevel) {
        ValidationUtil.requireNonNegative(reorderLevel, "Reorder level");
        inventoryDao.updateReorderLevel(productId, reorderLevel);
    }

    public void recordStockIn(StockInRecord stockInRecord) {
        ValidationUtil.requirePositive(stockInRecord.getQuantityAdded(), "Quantity");
        ValidationUtil.requireNotBlank(stockInRecord.getSupplierName(), "Supplier name");
        inventoryDao.recordStockIn(stockInRecord);
    }
}
