package com.ouchi.packaging.report;

import com.ouchi.packaging.report.dto.DeliveryReportData;
import net.sf.dynamicreports.jasper.builder.JasperReportBuilder;
import net.sf.dynamicreports.report.builder.column.TextColumnBuilder;

import java.nio.file.Path;
import java.time.Month;

import static net.sf.dynamicreports.report.builder.DynamicReports.col;
import static net.sf.dynamicreports.report.builder.DynamicReports.type;

public class DeliveryReportGenerator {
    public Path generate(DeliveryReportData data, Path outputFile) {
        TextColumnBuilder<Integer> assignmentColumn = col.column("Assignment ID", "assignmentId", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<Integer> orderColumn = col.column("Order ID", "orderId", type.integerType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<String> clientColumn = col.column("Client", "clientName", type.stringType());
        TextColumnBuilder<String> agentColumn = col.column("Agent", "agentName", type.stringType());
        TextColumnBuilder<String> scheduledDateColumn = col.column("Scheduled Date", "scheduledDeliveryDateText", type.stringType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<String> statusColumn = col.column("Delivery Status", "deliveryStatus", type.stringType())
                .setStyle(ReportStyles.centeredCellStyle());
        TextColumnBuilder<String> remarksColumn = col.column("Remarks", "remarks", type.stringType());

        JasperReportBuilder report = ReportTemplateFactory.createBaseReport(
                "Delivery Assignment Report",
                "Scheduled deliveries for " + Month.of(data.month()).name() + " " + data.year(),
                true
        );

        report.title(ReportTemplateFactory.createMetricStrip(
                new ReportMetric("Assignments", String.valueOf(data.assignments().size())),
                new ReportMetric("Delivered", String.valueOf(data.deliveredCount())),
                new ReportMetric("Active", String.valueOf(data.activeAssignments())),
                new ReportMetric("Failed / Returned", String.valueOf(data.failedCount()))
        ));

        report.columns(assignmentColumn, orderColumn, clientColumn, agentColumn, scheduledDateColumn, statusColumn, remarksColumn)
                .setDataSource(data.assignments());

        return ReportExportUtil.exportPdf(report, outputFile);
    }
}
