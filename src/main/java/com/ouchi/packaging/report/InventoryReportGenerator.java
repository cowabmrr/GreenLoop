package com.ouchi.packaging.report;

import com.ouchi.packaging.report.dto.InventoryReportData;
import net.sf.dynamicreports.jasper.builder.JasperReportBuilder;
import net.sf.dynamicreports.report.builder.column.TextColumnBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;

import static net.sf.dynamicreports.report.builder.DynamicReports.col;
import static net.sf.dynamicreports.report.builder.DynamicReports.type;

public class InventoryReportGenerator {
    public Path generate(InventoryReportData data, Path outputFile) {
        TextColumnBuilder<Integer> productIdColumn = col.column("Product ID", "productId", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<String> productNameColumn = col.column("Product", "productName", type.stringType());
        TextColumnBuilder<String> categoryColumn = col.column("Category", "category", type.stringType());
        TextColumnBuilder<Integer> quantityColumn = col.column("Qty On Hand", "quantityOnHand", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<Integer> reorderColumn = col.column("Reorder Level", "reorderLevel", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<String> statusColumn = col.column("Stock Status", "stockStatus", type.stringType())
                .setStyle(ReportStyles.centeredCellStyle());

        JasperReportBuilder report = ReportTemplateFactory.createBaseReport(
                "Inventory Summary Report",
                "Current stock position and inventory health snapshot",
                true
        );

        report.title(ReportTemplateFactory.createMetricStrip(
                new ReportMetric("Active Products", String.valueOf(data.totalActiveProducts())),
                new ReportMetric("Units On Hand", String.valueOf(data.totalQuantityOnHand())),
                new ReportMetric("Average Stock", safeMoney(data.averageStockLevel())),
                new ReportMetric("Stock Value", safeMoney(data.totalStockValue()))
        ));

        report.columns(productIdColumn, productNameColumn, categoryColumn, quantityColumn, reorderColumn, statusColumn)
                .setDataSource(data.inventoryItems());

        return ReportExportUtil.exportPdf(report, outputFile);
    }

    private String safeMoney(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
