package com.ouchi.packaging.report;

import com.ouchi.packaging.model.Client;
import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.report.dto.InvoiceReportData;
import net.sf.dynamicreports.jasper.builder.JasperReportBuilder;
import net.sf.dynamicreports.report.builder.column.TextColumnBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;

import static net.sf.dynamicreports.report.builder.DynamicReports.cmp;
import static net.sf.dynamicreports.report.builder.DynamicReports.col;
import static net.sf.dynamicreports.report.builder.DynamicReports.type;

public class InvoiceReportGenerator {
    public Path generate(InvoiceReportData data, Path outputFile) {
        CustomerOrder order = data.order();
        Client client = data.client();

        TextColumnBuilder<String> productColumn = col.column("Product", "productName", type.stringType());
        TextColumnBuilder<Integer> quantityColumn = col.column("Quantity", "quantity", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<BigDecimal> unitPriceColumn = col.column("Unit Price", "unitPrice", type.bigDecimalType())
                .setStyle(ReportStyles.rightAlignedCellStyle())
                .setPattern(ReportStyles.MONEY_PATTERN);
        TextColumnBuilder<BigDecimal> lineTotalColumn = col.column("Line Total", "lineTotal", type.bigDecimalType())
                .setStyle(ReportStyles.rightAlignedCellStyle())
                .setPattern(ReportStyles.MONEY_PATTERN);

        JasperReportBuilder report = ReportTemplateFactory.createBaseReport(
                "Order Invoice / Summary",
                "Invoice for order #" + order.getOrderId(),
                false
        );

        report.title(
                cmp.horizontalList(
                        ReportTemplateFactory.createKeyValueBlock(
                                "Bill To",
                                client.getClientName(),
                                safe(client.getContactPerson()),
                                safe(client.getAddressLine1()),
                                safe(client.getAddressLine2()),
                                safe(joinAddress(client)),
                                safe(client.getEmail()),
                                safe(client.getPhone())
                        ),
                        ReportTemplateFactory.createKeyValueBlock(
                                "Order Details",
                                "Order ID: #" + order.getOrderId(),
                                "Order Date: " + order.getOrderDate(),
                                "Status: " + order.getStatus(),
                                "Generated: " + data.generatedAt().toLocalDate()
                        )
                )
        );

        report.columns(productColumn, quantityColumn, unitPriceColumn, lineTotalColumn)
                .setDataSource(order.getItems())
                .summary(
                        ReportTemplateFactory.createSectionHeader("Totals", "Financial summary for this order"),
                        cmp.horizontalList(
                                ReportTemplateFactory.createKeyValueBlock(
                                        "Notes",
                                        safe(order.getNotes(), "No notes added."),
                                        "Thank you for your business.",
                                        "Signature: ________________________"
                                ),
                                ReportTemplateFactory.createKeyValueBlock(
                                        "Amount Summary",
                                        "Subtotal: " + safeMoney(order.getSubtotal()),
                                        "Tax: " + safeMoney(order.getTax()),
                                        "Total: " + safeMoney(order.getTotalAmount())
                                )
                        )
                );

        return ReportExportUtil.exportPdf(report, outputFile);
    }

    private String safeMoney(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String safe(String value) {
        return safe(value, null);
    }

    private String safe(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback == null ? "" : fallback;
        }
        return value;
    }

    private String joinAddress(Client client) {
        String cityState = safe(client.getCity());
        if (!safe(client.getState()).isBlank()) {
            cityState = cityState.isBlank() ? client.getState() : cityState + ", " + client.getState();
        }
        if (!safe(client.getPostalCode()).isBlank()) {
            cityState = cityState.isBlank() ? client.getPostalCode() : cityState + " " + client.getPostalCode();
        }
        return cityState;
    }
}
