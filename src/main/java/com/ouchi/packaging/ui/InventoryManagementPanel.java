package com.ouchi.packaging.ui;

import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.model.InventoryRecord;
import com.ouchi.packaging.model.StockInRecord;
import com.ouchi.packaging.service.InventoryService;
import com.ouchi.packaging.util.ComponentFactory;
import com.ouchi.packaging.util.TableStyler;
import com.ouchi.packaging.util.UIConstants;
import com.ouchi.packaging.util.UiUtil;
import com.ouchi.packaging.util.ValidationUtil;
import net.miginfocom.swing.MigLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class InventoryManagementPanel extends JPanel implements Refreshable {
    private final InventoryService inventoryService = new InventoryService();
    private final JTextField searchField = ComponentFactory.createSearchField("Search by product or category");
    private final JLabel productsTrackedValue = new JLabel("0");
    private final JLabel unitsOnHandValue = new JLabel("0");
    private final JLabel lowStockValue = new JLabel("0");
    private final JLabel recentStockInValue = new JLabel("-");

    private final DefaultTableModel inventoryTableModel = UiUtil.createReadOnlyTableModel(
            "Inventory ID", "Product ID", "Product", "Category", "Qty On Hand", "Reorder Level", "Unit Price", "Status"
    );
    private final JTable inventoryTable = new JTable(inventoryTableModel);
    private final DefaultTableModel historyTableModel = UiUtil.createReadOnlyTableModel(
            "Date", "Product", "Supplier", "Quantity", "Remarks"
    );
    private final JTable historyTable = new JTable(historyTableModel);

    private final JLabel selectedProductLabel = new JLabel("No product selected");
    private final JTextField reorderLevelField = ComponentFactory.createTextField(12);
    private final JTextField supplierField = ComponentFactory.createTextField(18);
    private final JTextField quantityField = ComponentFactory.createTextField(12);
    private final JTextArea remarksArea = ComponentFactory.createTextArea(4, 18);
    private final javax.swing.JSpinner stockInDateSpinner = UiUtil.createDateSpinner();
    private Integer selectedProductId;
    private boolean lowStockOnly;

    public InventoryManagementPanel() {
        setOpaque(false);
        setLayout(new MigLayout("fill, insets 0, gap 18", "[grow,fill]", "[][][][grow,fill]"));
        buildUi();
        refreshData();
    }

    private void buildUi() {
        TableStyler.style(inventoryTable);
        TableStyler.style(historyTable);
        TableStyler.alignCenter(inventoryTable, 0, 1, 4, 5);
        TableStyler.alignRight(inventoryTable, 6);
        TableStyler.alignCenter(historyTable, 3);
        TableStyler.setPreferredWidths(inventoryTable, 110, 110, 220, 160, 120, 130, 110, 130);
        TableStyler.setPreferredWidths(historyTable, 130, 220, 190, 100, 360);

        inventoryTable.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());
        inventoryTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.getSelectionModel().addListSelectionListener(this::handleInventorySelection);

        add(ComponentFactory.createPageIntro(
                "Inventory Management",
                "Monitor stock health, keep reorder levels current, and record inbound stock cleanly."
        ), "growx, wrap");
        add(createSummaryCards(), "growx, wrap");
        add(createInventoryCard(), "growx, wrap");
        add(createLowerSection(), "grow");
    }

    private JPanel createSummaryCards() {
        JPanel panel = new JPanel(new MigLayout("fillx, insets 0, gap 16", "[grow,fill][grow,fill][grow,fill][grow,fill]", "[]"));
        panel.setOpaque(false);
        panel.add(ComponentFactory.createMetricCard("Tracked Products", productsTrackedValue, new JLabel("Catalogue items with inventory records")), "grow");
        panel.add(ComponentFactory.createMetricCard("Units On Hand", unitsOnHandValue, new JLabel("Current stock across products")), "grow");
        panel.add(ComponentFactory.createMetricCard("Low Stock", lowStockValue, new JLabel("At or below reorder level")), "grow");
        panel.add(ComponentFactory.createMetricCard("Recent Stock-In", recentStockInValue, new JLabel("Latest stock movement date")), "grow");
        return panel;
    }

    private JPanel createInventoryCard() {
        JPanel card = ComponentFactory.createCard("Inventory Snapshot", "Search inventory, focus low-stock items, and inspect product stock levels.");
        JPanel toolbar = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill][][][]", "[]"));
        toolbar.setOpaque(false);

        javax.swing.JButton searchButton = ComponentFactory.createSecondaryButton("Search");
        javax.swing.JButton lowStockButton = ComponentFactory.createSecondaryButton("Low Stock");
        javax.swing.JButton allButton = ComponentFactory.createSecondaryButton("Show All");
        searchButton.addActionListener(e -> loadInventory());
        lowStockButton.addActionListener(e -> {
            lowStockOnly = true;
            loadInventory();
        });
        allButton.addActionListener(e -> {
            lowStockOnly = false;
            loadInventory();
        });

        toolbar.add(searchField, "growx");
        toolbar.add(searchButton);
        toolbar.add(lowStockButton);
        toolbar.add(allButton);

        JScrollPane scrollPane = TableStyler.createScrollPane(inventoryTable);
        card.add(toolbar, "growx, wrap");
        card.add(scrollPane, "grow, h 360!");
        return card;
    }

    private JPanel createLowerSection() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 0, gap 18", "[360!,fill][grow,fill]", "[grow,fill]"));
        panel.setOpaque(false);
        panel.add(createActionCard(), "growy");
        panel.add(createHistoryCard(), "grow");
        return panel;
    }

    private JPanel createActionCard() {
        JPanel card = ComponentFactory.createCard("Stock Actions", "Update reorder levels and record supplier stock-in against the selected product.");
        JPanel form = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill]", "[][][][][][][][][][]push[]"));
        form.setOpaque(false);

        selectedProductLabel.setForeground(UIConstants.TEXT_PRIMARY);

        form.add(ComponentFactory.createSectionLabel("Selected Product"), "wrap");
        form.add(selectedProductLabel, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Reorder Level"), "wrap");
        form.add(reorderLevelField, "growx, wrap");

        javax.swing.JButton updateReorderButton = ComponentFactory.createPrimaryButton("Update Reorder Level");
        updateReorderButton.addActionListener(e -> updateReorderLevel());
        form.add(updateReorderButton, "growx, wrap");

        form.add(ComponentFactory.createSectionLabel("Supplier Name"), "wrap");
        form.add(supplierField, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Quantity Added"), "wrap");
        form.add(quantityField, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Stock-In Date"), "wrap");
        form.add(stockInDateSpinner, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Remarks"), "wrap");
        form.add(new JScrollPane(remarksArea), "growx, h 100!, wrap");

        javax.swing.JButton stockInButton = ComponentFactory.createPrimaryButton("Record Stock-In");
        stockInButton.addActionListener(e -> recordStockIn());
        form.add(stockInButton, "growx");

        card.add(form, "grow");
        return card;
    }

    private JPanel createHistoryCard() {
        JPanel card = ComponentFactory.createCard("Stock-In History", "Recent inbound stock records for the current selection.");
        card.add(TableStyler.createScrollPane(historyTable), "grow, h 320!");
        return card;
    }

    private void handleInventorySelection(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || inventoryTable.getSelectedRow() < 0) {
            return;
        }
        int row = inventoryTable.convertRowIndexToModel(inventoryTable.getSelectedRow());
        selectedProductId = (int) inventoryTableModel.getValueAt(row, 1);
        String productName = (String) inventoryTableModel.getValueAt(row, 2);
        int reorderLevel = (int) inventoryTableModel.getValueAt(row, 5);
        selectedProductLabel.setText(productName + " (Product ID: " + selectedProductId + ")");
        reorderLevelField.setText(String.valueOf(reorderLevel));
        loadStockHistory(selectedProductId);
    }

    private void updateReorderLevel() {
        if (selectedProductId == null) {
            UiUtil.showWarning(this, "Select a product from the inventory table first.");
            return;
        }
        try {
            int reorderLevel = ValidationUtil.parseInt(reorderLevelField.getText(), "Reorder level");
            inventoryService.updateReorderLevel(selectedProductId, reorderLevel);
            UiUtil.showInfo(this, "Reorder level updated successfully.");
            loadInventory();
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void recordStockIn() {
        if (selectedProductId == null) {
            UiUtil.showWarning(this, "Select a product from the inventory table first.");
            return;
        }
        try {
            StockInRecord record = new StockInRecord();
            record.setProductId(selectedProductId);
            record.setSupplierName(supplierField.getText().trim());
            record.setQuantityAdded(ValidationUtil.parseInt(quantityField.getText(), "Quantity"));
            record.setStockinDate(getSelectedDate(stockInDateSpinner.getValue()));
            record.setRemarks(remarksArea.getText().trim());
            inventoryService.recordStockIn(record);
            UiUtil.showInfo(this, "Stock-in recorded successfully.");
            supplierField.setText("");
            quantityField.setText("");
            remarksArea.setText("");
            loadInventory();
            loadStockHistory(selectedProductId);
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private LocalDate getSelectedDate(Object spinnerValue) {
        Date date = (Date) spinnerValue;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void loadInventory() {
        List<InventoryRecord> records = lowStockOnly ? inventoryService.getLowStockItems() : inventoryService.getInventory(searchField.getText());
        List<InventoryRecord> allRecords = inventoryService.getInventory("");
        List<StockInRecord> allHistory = inventoryService.getStockHistory(null);

        inventoryTableModel.setRowCount(0);
        int unitsOnHand = 0;
        for (InventoryRecord record : allRecords) {
            unitsOnHand += record.getQuantityOnHand();
        }

        for (InventoryRecord record : records) {
            inventoryTableModel.addRow(new Object[]{
                    record.getInventoryId(),
                    record.getProductId(),
                    record.getProductName(),
                    record.getCategory(),
                    record.getQuantityOnHand(),
                    record.getReorderLevel(),
                    record.getUnitPrice(),
                    record.isLowStock() ? "Low Stock" : "Healthy"
            });
        }

        productsTrackedValue.setText(String.valueOf(allRecords.size()));
        unitsOnHandValue.setText(String.valueOf(unitsOnHand));
        lowStockValue.setText(String.valueOf(inventoryService.getLowStockItems().size()));
        recentStockInValue.setText(allHistory.isEmpty() ? "-" : allHistory.get(0).getStockinDate().toString());

        if (selectedProductId != null) {
            loadStockHistory(selectedProductId);
        } else {
            loadStockHistory(null);
        }
    }

    private void loadStockHistory(Integer productId) {
        List<StockInRecord> records = inventoryService.getStockHistory(productId);
        historyTableModel.setRowCount(0);
        for (StockInRecord record : records) {
            historyTableModel.addRow(new Object[]{
                    record.getStockinDate(),
                    record.getProductName(),
                    record.getSupplierName(),
                    record.getQuantityAdded(),
                    record.getRemarks()
            });
        }
    }

    @Override
    public void refreshData() {
        loadInventory();
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(CENTER);
            label.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8));
            if (!isSelected) {
                boolean lowStock = "Low Stock".equals(value);
                label.setBackground(lowStock ? UIConstants.LOW_STOCK_SOFT : UIConstants.ACCENT_SOFT);
                label.setForeground(lowStock ? UIConstants.LOW_STOCK : UIConstants.ACCENT);
            }
            return label;
        }
    }
}
