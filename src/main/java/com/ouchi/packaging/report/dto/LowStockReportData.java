package com.ouchi.packaging.report.dto;

import com.ouchi.packaging.model.InventoryRecord;

import java.time.LocalDateTime;
import java.util.List;

public record LowStockReportData(
        LocalDateTime generatedAt,
        List<InventoryRecord> lowStockItems,
        int totalLowStockItems
) {
}
