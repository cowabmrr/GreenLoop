package com.ouchi.packaging.report;

import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.model.Client;
import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.model.DeliveryAssignment;
import com.ouchi.packaging.model.InventoryRecord;
import com.ouchi.packaging.model.InventorySummary;
import com.ouchi.packaging.model.MonthlySalesSummary;
import com.ouchi.packaging.model.TopSellingProduct;
import com.ouchi.packaging.report.dto.DeliveryReportData;
import com.ouchi.packaging.report.dto.InventoryReportData;
import com.ouchi.packaging.report.dto.InvoiceReportData;
import com.ouchi.packaging.report.dto.LowStockReportData;
import com.ouchi.packaging.report.dto.SalesReportData;
import com.ouchi.packaging.service.ClientService;
import com.ouchi.packaging.service.OrderService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class ReportService {
    private final com.ouchi.packaging.service.ReportService reportingQueryService = new com.ouchi.packaging.service.ReportService();
    private final OrderService orderService = new OrderService();
    private final ClientService clientService = new ClientService();
    private final SalesReportGenerator salesReportGenerator = new SalesReportGenerator();
    private final InventoryReportGenerator inventoryReportGenerator = new InventoryReportGenerator();
    private final LowStockReportGenerator lowStockReportGenerator = new LowStockReportGenerator();
    private final DeliveryReportGenerator deliveryReportGenerator = new DeliveryReportGenerator();
    private final InvoiceReportGenerator invoiceReportGenerator = new InvoiceReportGenerator();

    public Path exportMonthlySalesReport(int month, int year, Path outputFile) {
        MonthlySalesSummary summary = reportingQueryService.getMonthlySalesSummary(month, year);
        List<TopSellingProduct> topSellingProducts = reportingQueryService.getTopSellingProducts(month, year);
        List<CustomerOrder> orders = reportingQueryService.getMonthlySalesOrders(month, year);
        SalesReportData reportData = new SalesReportData(
                LocalDateTime.now(),
                month,
                year,
                summary,
                topSellingProducts,
                orders
        );
        Path resolved = ReportExportUtil.resolveOutputPath(outputFile, defaultSalesFileName(month, year));
        return salesReportGenerator.generate(reportData, resolved);
    }

    public Path exportInventorySummaryReport(Path outputFile) {
        List<InventorySummary> inventoryItems = reportingQueryService.getInventorySummary();
        int totalQuantityOnHand = inventoryItems.stream()
                .mapToInt(InventorySummary::getQuantityOnHand)
                .sum();
        BigDecimal totalStockValue = inventoryItems.stream()
                .map(InventorySummary::getStockValue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal averageStockLevel = inventoryItems.isEmpty()
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(totalQuantityOnHand)
                .divide(BigDecimal.valueOf(inventoryItems.size()), 2, RoundingMode.HALF_UP);

        InventoryReportData reportData = new InventoryReportData(
                LocalDateTime.now(),
                inventoryItems,
                inventoryItems.size(),
                totalQuantityOnHand,
                averageStockLevel,
                totalStockValue
        );
        Path resolved = ReportExportUtil.resolveOutputPath(outputFile, defaultInventoryFileName());
        return inventoryReportGenerator.generate(reportData, resolved);
    }

    public Path exportLowStockReport(Path outputFile) {
        List<InventoryRecord> lowStockItems = reportingQueryService.getLowStockReport();
        LowStockReportData reportData = new LowStockReportData(
                LocalDateTime.now(),
                lowStockItems,
                lowStockItems.size()
        );
        Path resolved = ReportExportUtil.resolveOutputPath(outputFile, defaultLowStockFileName());
        return lowStockReportGenerator.generate(reportData, resolved);
    }

    public Path exportDeliveryAssignmentReport(int month, int year, Path outputFile) {
        List<DeliveryAssignment> assignments = reportingQueryService.getDeliveryAssignmentReport(month, year);
        int deliveredCount = (int) assignments.stream()
                .filter(assignment -> "Delivered".equalsIgnoreCase(assignment.getDeliveryStatus()))
                .count();
        int failedCount = (int) assignments.stream()
                .filter(assignment -> "Failed".equalsIgnoreCase(assignment.getDeliveryStatus())
                        || "Returned".equalsIgnoreCase(assignment.getDeliveryStatus()))
                .count();
        int activeCount = assignments.size() - deliveredCount - failedCount;

        DeliveryReportData reportData = new DeliveryReportData(
                LocalDateTime.now(),
                month,
                year,
                assignments,
                deliveredCount,
                activeCount,
                failedCount
        );
        Path resolved = ReportExportUtil.resolveOutputPath(outputFile, defaultDeliveryFileName(month, year));
        return deliveryReportGenerator.generate(reportData, resolved);
    }

    public Path exportOrderInvoice(int orderId, Path outputFile) {
        CustomerOrder order = orderService.getOrderById(orderId)
                .orElseThrow(() -> new AppException("Order #" + orderId + " was not found."));
        if (order.getClientId() == null) {
            throw new AppException("The selected order is missing a client reference.");
        }

        Client client = clientService.getClientById(order.getClientId())
                .orElseThrow(() -> new AppException("Client details for order #" + orderId + " were not found."));
        InvoiceReportData reportData = new InvoiceReportData(LocalDateTime.now(), order, client);
        Path resolved = ReportExportUtil.resolveOutputPath(outputFile, defaultInvoiceFileName(orderId));
        return invoiceReportGenerator.generate(reportData, resolved);
    }

    public String defaultSalesFileName(int month, int year) {
        return "sales_report_" + year + "_" + pad(month) + ".pdf";
    }

    public String defaultInventoryFileName() {
        return "inventory_summary_report_" + LocalDateTime.now().toLocalDate() + ".pdf";
    }

    public String defaultLowStockFileName() {
        return "low_stock_report_" + LocalDateTime.now().toLocalDate() + ".pdf";
    }

    public String defaultDeliveryFileName(int month, int year) {
        return "delivery_assignment_report_" + year + "_" + pad(month) + ".pdf";
    }

    public String defaultInvoiceFileName(int orderId) {
        return "invoice_order_" + orderId + ".pdf";
    }

    private String pad(int value) {
        return value < 10 ? "0" + value : String.valueOf(value);
    }
}
