package com.ouchi.packaging.ui;

import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.model.InventoryRecord;
import com.ouchi.packaging.model.InventorySummary;
import com.ouchi.packaging.model.MonthlySalesSummary;
import com.ouchi.packaging.model.TopSellingProduct;
import com.ouchi.packaging.report.ReportExportUtil;
import com.ouchi.packaging.util.ComponentFactory;
import com.ouchi.packaging.util.TableStyler;
import com.ouchi.packaging.util.UIConstants;
import com.ouchi.packaging.util.UiUtil;
import com.ouchi.packaging.util.ValidationUtil;
import net.miginfocom.swing.MigLayout;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.Cursor;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.ExecutionException;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public class ReportsPanel extends JPanel implements Refreshable {
    private final com.ouchi.packaging.service.ReportService analyticsService = new com.ouchi.packaging.service.ReportService();
    private final com.ouchi.packaging.report.ReportService pdfReportService = new com.ouchi.packaging.report.ReportService();
    private final JComboBox<Integer> monthCombo = new JComboBox<>(IntStream.rangeClosed(1, 12).boxed().toArray(Integer[]::new));
    private final JTextField yearField = ComponentFactory.createTextField(6);
    private final JLabel revenueValue = createMetricValue();
    private final JLabel totalOrdersValue = createMetricValue();
    private final JLabel lowStockCountValue = createMetricValue();
    private final JLabel topProductValue = createMetricValue();

    private final DefaultTableModel topSellingModel = UiUtil.createReadOnlyTableModel("Product", "Quantity Sold", "Revenue");
    private final JTable topSellingTable = new JTable(topSellingModel);
    private final DefaultTableModel inventorySummaryModel = UiUtil.createReadOnlyTableModel(
            "Product", "Category", "Qty On Hand", "Reorder Level", "Unit Price", "Stock Value"
    );
    private final JTable inventorySummaryTable = new JTable(inventorySummaryModel);
    private final DefaultTableModel lowStockModel = UiUtil.createReadOnlyTableModel(
            "Product", "Category", "Qty On Hand", "Reorder Level", "Unit Price"
    );
    private final JTable lowStockTable = new JTable(lowStockModel);

    public ReportsPanel() {
        setOpaque(false);
        setLayout(new MigLayout("fill, insets 0, gap 18", "[grow,fill]", "[][grow,fill]"));
        yearField.setText(String.valueOf(LocalDate.now().getYear()));
        buildUi();
        refreshData();
    }

    private void buildUi() {
        ComponentFactory.styleComboBox(monthCombo);
        TableStyler.style(topSellingTable);
        TableStyler.style(inventorySummaryTable);
        TableStyler.style(lowStockTable);
        TableStyler.alignCenter(topSellingTable, 1);
        TableStyler.alignRight(topSellingTable, 2);
        TableStyler.alignCenter(inventorySummaryTable, 2, 3);
        TableStyler.alignRight(inventorySummaryTable, 4, 5);
        TableStyler.alignCenter(lowStockTable, 2, 3);
        TableStyler.alignRight(lowStockTable, 4);
        TableStyler.setPreferredWidths(topSellingTable, 280, 120, 140);
        TableStyler.setPreferredWidths(inventorySummaryTable, 240, 150, 110, 120, 110, 140);
        TableStyler.setPreferredWidths(lowStockTable, 240, 150, 110, 120, 110);

        add(ComponentFactory.createPageIntro(
                "Reports",
                "Review monthly revenue, order volume, stock pressure, and top-performing products."
        ), "growx, wrap");
        add(createReportsContent(), "grow");
    }

    private JPanel createReportsContent() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 0, gap 18", "[grow,fill]", "[][grow,fill]"));
        panel.setOpaque(false);

        JPanel filtersCard = ComponentFactory.createCard("Report Filters", "Choose the reporting month and year to refresh the summary.");
        JPanel filterBar = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[][][90!][pref!]", "[]"));
        filterBar.setOpaque(false);
        javax.swing.JButton generateButton = ComponentFactory.createPrimaryButton("Generate");
        generateButton.addActionListener(e -> loadReports());
        filterBar.add(monthCombo);
        filterBar.add(yearField);
        filterBar.add(new JLabel());
        filterBar.add(generateButton);

        JPanel exportBar = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill][grow,fill][grow,fill][grow,fill]", "[]"));
        exportBar.setOpaque(false);
        javax.swing.JButton exportSalesButton = ComponentFactory.createPrimaryButton("Export Sales PDF");
        javax.swing.JButton exportInventoryButton = ComponentFactory.createSecondaryButton("Export Inventory PDF");
        javax.swing.JButton exportLowStockButton = ComponentFactory.createSecondaryButton("Export Low Stock PDF");
        javax.swing.JButton exportDeliveryButton = ComponentFactory.createSecondaryButton("Export Delivery PDF");
        exportSalesButton.addActionListener(e -> exportSalesPdf());
        exportInventoryButton.addActionListener(e -> exportInventoryPdf());
        exportLowStockButton.addActionListener(e -> exportLowStockPdf());
        exportDeliveryButton.addActionListener(e -> exportDeliveryPdf());
        exportBar.add(exportSalesButton, "growx");
        exportBar.add(exportInventoryButton, "growx");
        exportBar.add(exportLowStockButton, "growx");
        exportBar.add(exportDeliveryButton, "growx");

        JPanel metrics = new JPanel(new MigLayout("fillx, insets 0, gap 16", "[grow,fill][grow,fill][grow,fill][grow,fill]", "[]"));
        metrics.setOpaque(false);
        metrics.add(ComponentFactory.createMetricCard("Revenue", revenueValue, new JLabel("Monthly total revenue")), "grow");
        metrics.add(ComponentFactory.createMetricCard("Total Orders", totalOrdersValue, new JLabel("Orders in selected period")), "grow");
        metrics.add(ComponentFactory.createMetricCard("Low Stock Count", lowStockCountValue, new JLabel("Products below threshold")), "grow");
        metrics.add(ComponentFactory.createMetricCard("Top Product", topProductValue, new JLabel("Best-selling product for period")), "grow");

        filtersCard.add(filterBar, "growx, wrap");
        filtersCard.add(exportBar, "growx, gaptop 8, wrap");
        filtersCard.add(metrics, "growx");

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.putClientProperty("JTabbedPane.tabHeight", 34);

        JPanel topSellingCard = ComponentFactory.createCard("Top Selling Products", "Highest quantity sold during the selected month.");
        topSellingCard.add(TableStyler.createScrollPane(topSellingTable), "grow");

        JPanel inventoryCard = ComponentFactory.createCard("Inventory Summary", "Current stock position and estimated stock value.");
        inventoryCard.add(TableStyler.createScrollPane(inventorySummaryTable), "grow");

        JPanel lowStockCard = ComponentFactory.createCard("Low Stock Report", "Products needing replenishment attention.");
        lowStockCard.add(TableStyler.createScrollPane(lowStockTable), "grow");

        tabbedPane.addTab("Top Selling", topSellingCard);
        tabbedPane.addTab("Inventory", inventoryCard);
        tabbedPane.addTab("Low Stock", lowStockCard);

        panel.add(filtersCard, "growx, wrap");
        panel.add(tabbedPane, "grow");
        return panel;
    }

    private JLabel createMetricValue() {
        JLabel label = new JLabel("-");
        label.setFont(label.getFont().deriveFont(java.awt.Font.BOLD, 24f));
        label.setForeground(UIConstants.TEXT_PRIMARY);
        return label;
    }

    private void loadReports() {
        try {
            int month = (Integer) monthCombo.getSelectedItem();
            int year = ValidationUtil.parseInt(yearField.getText(), "Year");

            MonthlySalesSummary summary = analyticsService.getMonthlySalesSummary(month, year);
            List<TopSellingProduct> topSellingProducts = analyticsService.getTopSellingProducts(month, year);
            List<InventorySummary> inventorySummaries = analyticsService.getInventorySummary();
            List<InventoryRecord> lowStockRecords = analyticsService.getLowStockReport();

            revenueValue.setText(summary.getTotalRevenue() == null ? "0.00" : summary.getTotalRevenue().toPlainString());
            totalOrdersValue.setText(String.valueOf(summary.getTotalOrders()));
            lowStockCountValue.setText(String.valueOf(lowStockRecords.size()));
            topProductValue.setText(topSellingProducts.isEmpty() ? "-" : topSellingProducts.get(0).getProductName());

            topSellingModel.setRowCount(0);
            for (TopSellingProduct product : topSellingProducts) {
                topSellingModel.addRow(new Object[]{
                        product.getProductName(),
                        product.getQuantitySold(),
                        product.getRevenue()
                });
            }

            inventorySummaryModel.setRowCount(0);
            for (InventorySummary inventorySummary : inventorySummaries) {
                inventorySummaryModel.addRow(new Object[]{
                        inventorySummary.getProductName(),
                        inventorySummary.getCategory(),
                        inventorySummary.getQuantityOnHand(),
                        inventorySummary.getReorderLevel(),
                        inventorySummary.getUnitPrice(),
                        inventorySummary.getStockValue()
                });
            }

            lowStockModel.setRowCount(0);
            for (InventoryRecord record : lowStockRecords) {
                lowStockModel.addRow(new Object[]{
                        record.getProductName(),
                        record.getCategory(),
                        record.getQuantityOnHand(),
                        record.getReorderLevel(),
                        record.getUnitPrice()
                });
            }
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void exportSalesPdf() {
        try {
            int month = (Integer) monthCombo.getSelectedItem();
            int year = ValidationUtil.parseInt(yearField.getText(), "Year");
            Path outputPath = ReportExportUtil.chooseOrDefaultPdfFile(
                    this,
                    "Export Monthly Sales PDF",
                    pdfReportService.defaultSalesFileName(month, year)
            );
            runExportTask("Monthly sales report", () -> pdfReportService.exportMonthlySalesReport(month, year, outputPath));
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void exportInventoryPdf() {
        Path outputPath = ReportExportUtil.chooseOrDefaultPdfFile(
                this,
                "Export Inventory Summary PDF",
                pdfReportService.defaultInventoryFileName()
        );
        runExportTask("Inventory summary report", () -> pdfReportService.exportInventorySummaryReport(outputPath));
    }

    private void exportLowStockPdf() {
        Path outputPath = ReportExportUtil.chooseOrDefaultPdfFile(
                this,
                "Export Low Stock PDF",
                pdfReportService.defaultLowStockFileName()
        );
        runExportTask("Low-stock report", () -> pdfReportService.exportLowStockReport(outputPath));
    }

    private void exportDeliveryPdf() {
        try {
            int month = (Integer) monthCombo.getSelectedItem();
            int year = ValidationUtil.parseInt(yearField.getText(), "Year");
            Path outputPath = ReportExportUtil.chooseOrDefaultPdfFile(
                    this,
                    "Export Delivery Assignment PDF",
                    pdfReportService.defaultDeliveryFileName(month, year)
            );
            runExportTask("Delivery assignment report", () -> pdfReportService.exportDeliveryAssignmentReport(month, year, outputPath));
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void runExportTask(String label, Supplier<Path> exportSupplier) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SwingWorker<Path, Void> worker = new SwingWorker<>() {
            @Override
            protected Path doInBackground() {
                return exportSupplier.get();
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    Path savedPath = get();
                    UiUtil.showInfo(ReportsPanel.this, label + " saved to:\n" + savedPath);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    UiUtil.showError(ReportsPanel.this, "The report export was interrupted.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    UiUtil.showError(ReportsPanel.this, cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    @Override
    public void refreshData() {
        loadReports();
    }
}
