package com.ouchi.packaging.report;

import com.ouchi.packaging.report.dto.LowStockReportData;
import net.sf.dynamicreports.jasper.builder.JasperReportBuilder;
import net.sf.dynamicreports.report.builder.column.TextColumnBuilder;

import java.nio.file.Path;

import static net.sf.dynamicreports.report.builder.DynamicReports.col;
import static net.sf.dynamicreports.report.builder.DynamicReports.type;

public class LowStockReportGenerator {
    public Path generate(LowStockReportData data, Path outputFile) {
        TextColumnBuilder<Integer> productIdColumn = col.column("Product ID", "productId", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<String> productNameColumn = col.column("Product", "productName", type.stringType());
        TextColumnBuilder<Integer> quantityColumn = col.column("Qty On Hand", "quantityOnHand", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<Integer> reorderColumn = col.column("Reorder Level", "reorderLevel", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<String> shortageColumn = col.column("Shortage Indicator", "shortageIndicator", type.stringType())
                .setStyle(ReportStyles.centeredCellStyle());

        JasperReportBuilder report = ReportTemplateFactory.createBaseReport(
                "Low Stock Report",
                "Products at or below the configured reorder threshold",
                false
        );

        report.title(ReportTemplateFactory.createMetricStrip(
                new ReportMetric("Low-Stock Items", String.valueOf(data.totalLowStockItems()))
        ));

        report.columns(productIdColumn, productNameColumn, quantityColumn, reorderColumn, shortageColumn)
                .setDataSource(data.lowStockItems());

        return ReportExportUtil.exportPdf(report, outputFile);
    }
}
