package com.ouchi.packaging.report.dto;

import com.ouchi.packaging.model.Client;
import com.ouchi.packaging.model.CustomerOrder;

import java.time.LocalDateTime;

public record InvoiceReportData(
        LocalDateTime generatedAt,
        CustomerOrder order,
        Client client
) {
}
