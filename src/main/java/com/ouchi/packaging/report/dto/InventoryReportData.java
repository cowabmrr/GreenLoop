package com.ouchi.packaging.report.dto;

import com.ouchi.packaging.model.InventorySummary;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record InventoryReportData(
        LocalDateTime generatedAt,
        List<InventorySummary> inventoryItems,
        int totalActiveProducts,
        int totalQuantityOnHand,
        BigDecimal averageStockLevel,
        BigDecimal totalStockValue
) {
}
