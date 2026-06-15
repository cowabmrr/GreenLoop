package com.ouchi.packaging.report.dto;

import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.model.MonthlySalesSummary;
import com.ouchi.packaging.model.TopSellingProduct;

import java.time.LocalDateTime;
import java.util.List;

public record SalesReportData(
        LocalDateTime generatedAt,
        int month,
        int year,
        MonthlySalesSummary summary,
        List<TopSellingProduct> topSellingProducts,
        List<CustomerOrder> orders
) {
}
