package com.ouchi.packaging.report;

import com.ouchi.packaging.model.TopSellingProduct;
import com.ouchi.packaging.report.dto.SalesReportData;
import net.sf.dynamicreports.jasper.builder.JasperReportBuilder;
import net.sf.dynamicreports.report.builder.column.TextColumnBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.Month;
import java.util.List;

import static net.sf.dynamicreports.report.builder.DynamicReports.cmp;
import static net.sf.dynamicreports.report.builder.DynamicReports.col;
import static net.sf.dynamicreports.report.builder.DynamicReports.report;
import static net.sf.dynamicreports.report.builder.DynamicReports.type;

public class SalesReportGenerator {
    public Path generate(SalesReportData data, Path outputFile) {
        TextColumnBuilder<Integer> orderIdColumn = col.column("Order ID", "orderId", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<String> orderDateColumn = col.column("Order Date", "orderDateText", type.stringType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<String> clientColumn = col.column("Client", "clientName", type.stringType());
        TextColumnBuilder<String> statusColumn = col.column("Status", "status", type.stringType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<BigDecimal> subtotalColumn = col.column("Subtotal", "subtotal", type.bigDecimalType())
                .setStyle(ReportStyles.rightAlignedCellStyle())
                .setPattern(ReportStyles.MONEY_PATTERN);
        TextColumnBuilder<BigDecimal> taxColumn = col.column("Tax", "tax", type.bigDecimalType())
                .setStyle(ReportStyles.rightAlignedCellStyle())
                .setPattern(ReportStyles.MONEY_PATTERN);
        TextColumnBuilder<BigDecimal> totalColumn = col.column("Total", "totalAmount", type.bigDecimalType())
                .setStyle(ReportStyles.rightAlignedCellStyle())
                .setPattern(ReportStyles.MONEY_PATTERN);

        JasperReportBuilder report = ReportTemplateFactory.createBaseReport(
                "Monthly Sales Report",
                Month.of(data.month()).name() + " " + data.year() + " revenue overview",
                true
        );

        report.title(
                ReportTemplateFactory.createMetricStrip(
                        new ReportMetric("Total Orders", String.valueOf(data.summary().getTotalOrders())),
                        new ReportMetric("Subtotal", safeMoney(data.summary().getSubtotal())),
                        new ReportMetric("Tax", safeMoney(data.summary().getTax())),
                        new ReportMetric("Revenue", safeMoney(data.summary().getTotalRevenue()))
                ),
                ReportTemplateFactory.createSectionHeader(
                        "Top-Selling Products",
                        "Highest-performing catalogue items for the selected period."
                )
        );

        if (data.topSellingProducts().isEmpty()) {
            report.title(ReportTemplateFactory.createNoDataComponent());
        } else {
            report.title(cmp.subreport(createTopSellingSubreport(data.topSellingProducts())));
        }

        report.title(ReportTemplateFactory.createSectionHeader(
                "Detailed Orders",
                "Itemized monthly sales ledger grouped by order."
        ));

        report.columns(orderIdColumn, orderDateColumn, clientColumn, statusColumn, subtotalColumn, taxColumn, totalColumn)
                .setDataSource(data.orders());

        return ReportExportUtil.exportPdf(report, outputFile);
    }

    private JasperReportBuilder createTopSellingSubreport(List<TopSellingProduct> products) {
        TextColumnBuilder<String> productColumn = col.column("Product", "productName", type.stringType());
        TextColumnBuilder<Integer> quantityColumn = col.column("Quantity Sold", "quantitySold", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<BigDecimal> revenueColumn = col.column("Revenue", "revenue", type.bigDecimalType())
                .setStyle(ReportStyles.rightAlignedCellStyle())
                .setPattern(ReportStyles.MONEY_PATTERN);

        return report()
                .setColumnTitleStyle(ReportStyles.tableHeaderStyle())
                .setColumnStyle(ReportStyles.tableCellStyle())
                .setDetailStyle(ReportStyles.tableCellStyle())
                .highlightDetailEvenRows()
                .columns(productColumn, quantityColumn, revenueColumn)
                .setDataSource(products);
    }

    private String safeMoney(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
