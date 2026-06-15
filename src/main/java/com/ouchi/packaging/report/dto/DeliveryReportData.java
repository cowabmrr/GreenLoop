package com.ouchi.packaging.report.dto;

import com.ouchi.packaging.model.DeliveryAssignment;

import java.time.LocalDateTime;
import java.util.List;

public record DeliveryReportData(
        LocalDateTime generatedAt,
        int month,
        int year,
        List<DeliveryAssignment> assignments,
        int deliveredCount,
        int activeAssignments,
        int failedCount
) {
}
