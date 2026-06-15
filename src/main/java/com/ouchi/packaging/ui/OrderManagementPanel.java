package com.ouchi.packaging.ui;

import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.model.Client;
import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.model.OrderItem;
import com.ouchi.packaging.model.Product;
import com.ouchi.packaging.report.ReportExportUtil;
import com.ouchi.packaging.service.ClientService;
import com.ouchi.packaging.service.OrderService;
import com.ouchi.packaging.service.ProductService;
import com.ouchi.packaging.util.AppConfig;
import com.ouchi.packaging.util.AppConstants;
import com.ouchi.packaging.util.ComponentFactory;
import com.ouchi.packaging.util.TableStyler;
import com.ouchi.packaging.util.UIConstants;
import com.ouchi.packaging.util.UiUtil;
import com.ouchi.packaging.util.ValidationUtil;
import net.miginfocom.swing.MigLayout;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.Cursor;
import java.awt.Font;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

public class OrderManagementPanel extends JPanel implements Refreshable {
    private final OrderService orderService = new OrderService();
    private final ClientService clientService = new ClientService();
    private final ProductService productService = new ProductService();
    private final com.ouchi.packaging.report.ReportService pdfReportService = new com.ouchi.packaging.report.ReportService();

    private final JComboBox<Client> clientCombo = new JComboBox<>();
    private final javax.swing.JSpinner orderDateSpinner = UiUtil.createDateSpinner();
    private final JComboBox<String> orderStatusCombo = new JComboBox<>(AppConstants.ORDER_STATUSES.toArray(String[]::new));
    private final JTextField taxRateField = ComponentFactory.createTextField(8);
    private final JTextArea notesArea = ComponentFactory.createTextArea(5, 20);
    private final JComboBox<Product> productCombo = new JComboBox<>();
    private final JTextField quantityField = ComponentFactory.createTextField(6);
    private final DefaultTableModel orderItemsTableModel = UiUtil.createReadOnlyTableModel(
            "Product ID", "Product", "Quantity", "Unit Price", "Line Total"
    );
    private final JTable orderItemsTable = new JTable(orderItemsTableModel);
    private final JLabel subtotalLabel = createTotalValueLabel("0.00");
    private final JLabel taxLabel = createTotalValueLabel("0.00");
    private final JLabel totalLabel = createTotalValueLabel("0.00");

    private final JTextField orderSearchField = ComponentFactory.createSearchField("Search by order ID, client, or status");
    private final DefaultTableModel ordersTableModel = UiUtil.createReadOnlyTableModel(
            "Order ID", "Client", "Order Date", "Status", "Subtotal", "Tax", "Total"
    );
    private final JTable ordersTable = new JTable(ordersTableModel);
    private final JComboBox<String> updateStatusCombo = new JComboBox<>(AppConstants.ORDER_STATUSES.toArray(String[]::new));
    private final DefaultTableModel orderDetailTableModel = UiUtil.createReadOnlyTableModel(
            "Product", "Quantity", "Unit Price", "Line Total"
    );
    private final JTable orderDetailTable = new JTable(orderDetailTableModel);
    private Integer selectedOrderId;

    public OrderManagementPanel() {
        setOpaque(false);
        setLayout(new MigLayout("fill, insets 0, gap 18", "[grow,fill]", "[][grow,fill]"));
        buildUi();
        refreshData();
    }

    private void buildUi() {
        ComponentFactory.styleComboBox(clientCombo);
        ComponentFactory.styleComboBox(orderStatusCombo);
        ComponentFactory.styleComboBox(productCombo);
        ComponentFactory.styleComboBox(updateStatusCombo);
        quantityField.setText("1");
        taxRateField.setText(String.valueOf(AppConfig.getInstance().getDouble("DEFAULT_TAX_RATE", 10.0)));

        TableStyler.style(orderItemsTable);
        TableStyler.alignCenter(orderItemsTable, 0, 2);
        TableStyler.alignRight(orderItemsTable, 3, 4);
        TableStyler.setPreferredWidths(orderItemsTable, 90, 260, 100, 120, 130);

        TableStyler.style(ordersTable);
        TableStyler.alignCenter(ordersTable, 0, 3);
        TableStyler.alignRight(ordersTable, 4, 5, 6);
        TableStyler.setPreferredWidths(ordersTable, 90, 220, 130, 120, 110, 100, 120);

        TableStyler.style(orderDetailTable);
        TableStyler.alignCenter(orderDetailTable, 1);
        TableStyler.alignRight(orderDetailTable, 2, 3);
        TableStyler.setPreferredWidths(orderDetailTable, 260, 100, 120, 130);

        add(ComponentFactory.createPageIntro(
                "Orders",
                "Create polished client orders, calculate totals automatically, and monitor order progress."
        ), "growx, wrap");

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.putClientProperty("JTabbedPane.tabHeight", 34);
        tabbedPane.addTab("Order Entry", createOrderEntryTab());
        tabbedPane.addTab("Order Tracking", createOrderListTab());
        add(tabbedPane, "grow");

        taxRateField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                recalculateTotals();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recalculateTotals();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                recalculateTotals();
            }
        });

        ordersTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.getSelectionModel().addListSelectionListener(this::handleOrderSelection);
    }

    private JPanel createOrderEntryTab() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 16, gap 18", "[grow,fill][320!,fill]", "[grow,fill]"));
        panel.setOpaque(false);
        panel.add(createOrderBuilderCard(), "grow");
        panel.add(createSummaryCard(), "growy");
        return panel;
    }

    private JPanel createOrderBuilderCard() {
        JPanel card = ComponentFactory.createCard("Order Builder", "Select a client, add products, and prepare a clear itemized order.");
        JPanel content = new JPanel(new MigLayout("fillx, insets 0, gap 12", "[grow,fill][grow,fill]", "[][][][][][grow,fill]"));
        content.setOpaque(false);

        content.add(ComponentFactory.createSectionLabel("Client"));
        content.add(ComponentFactory.createSectionLabel("Order Date"), "wrap");
        content.add(clientCombo, "growx");
        content.add(orderDateSpinner, "growx, wrap");
        content.add(ComponentFactory.createSectionLabel("Status"));
        content.add(ComponentFactory.createSectionLabel("Tax %"), "wrap");
        content.add(orderStatusCombo, "growx");
        content.add(taxRateField, "growx, wrap");
        content.add(ComponentFactory.createSectionLabel("Notes"), "span 2, wrap");
        content.add(new JScrollPane(notesArea), "span 2, growx, h 110!, wrap");

        JPanel itemToolbar = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill][80!][pref!][pref!]", "[]"));
        itemToolbar.setOpaque(false);
        javax.swing.JButton addItemButton = ComponentFactory.createPrimaryButton("Add Item");
        javax.swing.JButton removeItemButton = ComponentFactory.createSecondaryButton("Remove Item");
        addItemButton.addActionListener(e -> addItemToOrder());
        removeItemButton.addActionListener(e -> removeSelectedOrderItem());
        itemToolbar.add(productCombo, "growx");
        itemToolbar.add(quantityField, "growx");
        itemToolbar.add(addItemButton);
        itemToolbar.add(removeItemButton);

        content.add(ComponentFactory.createSectionLabel("Order Items"), "span 2, wrap");
        content.add(itemToolbar, "span 2, growx, wrap");
        content.add(TableStyler.createScrollPane(orderItemsTable), "span 2, grow");

        card.add(content, "grow");
        return card;
    }

    private JPanel createSummaryCard() {
        JPanel card = ComponentFactory.createCard("Order Summary", "Review totals before saving the order.");
        JPanel content = new JPanel(new MigLayout("fillx, insets 0, gap 12", "[grow,fill]", "[][][][]20[]push[]"));
        content.setOpaque(false);

        content.add(createTotalRow("Subtotal", subtotalLabel), "growx, wrap");
        content.add(createTotalRow("Tax", taxLabel), "growx, wrap");
        content.add(createTotalRow("Grand Total", totalLabel), "growx, wrap");

        JLabel helper = new JLabel("<html>Use <b>Add Item</b> to build the order. Totals update automatically from the item list and tax rate.</html>");
        helper.setForeground(UIConstants.TEXT_SECONDARY);
        content.add(helper, "growx, wrap");

        javax.swing.JButton saveOrderButton = ComponentFactory.createPrimaryButton("Save Order");
        javax.swing.JButton clearButton = ComponentFactory.createSecondaryButton("Clear Draft");
        saveOrderButton.addActionListener(e -> saveOrder());
        clearButton.addActionListener(e -> clearCreateOrderForm());
        content.add(saveOrderButton, "growx, wrap");
        content.add(clearButton, "growx");

        card.add(content, "grow");
        return card;
    }

    private JPanel createTotalRow(String labelText, JLabel valueLabel) {
        JPanel row = new JPanel(new MigLayout("fillx, insets 0", "[grow,fill][right]", "[]"));
        row.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setForeground(UIConstants.TEXT_SECONDARY);
        if ("Grand Total".equals(labelText)) {
            label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        }
        row.add(label);
        row.add(valueLabel);
        return row;
    }

    private JLabel createTotalValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 24f));
        label.setForeground(UIConstants.TEXT_PRIMARY);
        return label;
    }

    private JPanel createOrderListTab() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 16, gap 18", "[grow,fill]", "[grow 65][grow 35]"));
        panel.setOpaque(false);
        panel.add(createOrdersListCard(), "grow, wrap");
        panel.add(createOrderItemsCard(), "grow");
        return panel;
    }

    private JPanel createOrdersListCard() {
        JPanel card = ComponentFactory.createCard("Order Tracking", "Search existing orders and update status when milestones change.");
        JPanel toolbar = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill][pref!][pref!][pref!][pref!][pref!]", "[]"));
        toolbar.setOpaque(false);

        javax.swing.JButton searchButton = ComponentFactory.createSecondaryButton("Search");
        javax.swing.JButton refreshButton = ComponentFactory.createSecondaryButton("Refresh");
        javax.swing.JButton invoiceButton = ComponentFactory.createSecondaryButton("Generate Invoice PDF");
        javax.swing.JButton updateStatusButton = ComponentFactory.createPrimaryButton("Update Status");
        searchButton.addActionListener(e -> loadOrders());
        refreshButton.addActionListener(e -> refreshData());
        invoiceButton.addActionListener(e -> generateInvoicePdf());
        updateStatusButton.addActionListener(e -> updateSelectedOrderStatus());

        toolbar.add(orderSearchField, "growx");
        toolbar.add(updateStatusCombo);
        toolbar.add(searchButton);
        toolbar.add(refreshButton);
        toolbar.add(invoiceButton);
        toolbar.add(updateStatusButton);

        card.add(toolbar, "growx, wrap");
        card.add(TableStyler.createScrollPane(ordersTable), "grow");
        return card;
    }

    private JPanel createOrderItemsCard() {
        JPanel card = ComponentFactory.createCard("Selected Order Items", "Review the item breakdown for the order selected above.");
        card.add(TableStyler.createScrollPane(orderDetailTable), "grow");
        return card;
    }

    private void addItemToOrder() {
        try {
            Product product = (Product) productCombo.getSelectedItem();
            if (product == null) {
                UiUtil.showWarning(this, "Select a product first.");
                return;
            }
            int quantity = ValidationUtil.parseInt(quantityField.getText(), "Quantity");
            BigDecimal lineTotal = product.getUnitPrice()
                    .multiply(BigDecimal.valueOf(quantity))
                    .setScale(2, RoundingMode.HALF_UP);

            int existingRow = findOrderItemRow(product.getProductId());
            if (existingRow >= 0) {
                int currentQty = (int) orderItemsTableModel.getValueAt(existingRow, 2);
                int newQty = currentQty + quantity;
                orderItemsTableModel.setValueAt(newQty, existingRow, 2);
                orderItemsTableModel.setValueAt(
                        product.getUnitPrice().multiply(BigDecimal.valueOf(newQty)).setScale(2, RoundingMode.HALF_UP),
                        existingRow, 4
                );
            } else {
                orderItemsTableModel.addRow(new Object[]{
                        product.getProductId(),
                        product.getProductName(),
                        quantity,
                        product.getUnitPrice(),
                        lineTotal
                });
            }

            quantityField.setText("1");
            recalculateTotals();
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private int findOrderItemRow(int productId) {
        for (int row = 0; row < orderItemsTableModel.getRowCount(); row++) {
            if ((int) orderItemsTableModel.getValueAt(row, 0) == productId) {
                return row;
            }
        }
        return -1;
    }

    private void removeSelectedOrderItem() {
        int selectedRow = orderItemsTable.getSelectedRow();
        if (selectedRow < 0) {
            UiUtil.showWarning(this, "Select an item to remove.");
            return;
        }
        orderItemsTableModel.removeRow(orderItemsTable.convertRowIndexToModel(selectedRow));
        recalculateTotals();
    }

    private void recalculateTotals() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (int row = 0; row < orderItemsTableModel.getRowCount(); row++) {
            subtotal = subtotal.add((BigDecimal) orderItemsTableModel.getValueAt(row, 4));
        }

        BigDecimal taxRate;
        try {
            taxRate = taxRateField.getText().isBlank() ? BigDecimal.ZERO : new BigDecimal(taxRateField.getText().trim());
        } catch (NumberFormatException ex) {
            taxRate = BigDecimal.ZERO;
        }
        BigDecimal tax = subtotal.multiply(taxRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax).setScale(2, RoundingMode.HALF_UP);

        subtotalLabel.setText(subtotal.setScale(2, RoundingMode.HALF_UP).toPlainString());
        taxLabel.setText(tax.toPlainString());
        totalLabel.setText(total.toPlainString());
    }

    private void saveOrder() {
        try {
            Client client = (Client) clientCombo.getSelectedItem();
            if (client == null) {
                UiUtil.showWarning(this, "Select a client first.");
                return;
            }
            CustomerOrder order = new CustomerOrder();
            order.setClientId(client.getClientId());
            order.setOrderDate(getSelectedDate(orderDateSpinner.getValue()));
            order.setStatus((String) orderStatusCombo.getSelectedItem());
            order.setNotes(notesArea.getText().trim());

            for (int row = 0; row < orderItemsTableModel.getRowCount(); row++) {
                OrderItem item = new OrderItem();
                item.setProductId((int) orderItemsTableModel.getValueAt(row, 0));
                item.setProductName((String) orderItemsTableModel.getValueAt(row, 1));
                item.setQuantity((int) orderItemsTableModel.getValueAt(row, 2));
                item.setUnitPrice((BigDecimal) orderItemsTableModel.getValueAt(row, 3));
                item.setLineTotal((BigDecimal) orderItemsTableModel.getValueAt(row, 4));
                order.getItems().add(item);
            }

            BigDecimal taxRate = taxRateField.getText().isBlank()
                    ? BigDecimal.ZERO
                    : new BigDecimal(taxRateField.getText().trim());
            int orderId = orderService.createOrder(order, taxRate);
            UiUtil.showInfo(this, "Order #" + orderId + " created successfully.");
            clearCreateOrderForm();
            refreshData();
        } catch (AppException | NumberFormatException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void clearCreateOrderForm() {
        clientCombo.setSelectedIndex(clientCombo.getItemCount() > 0 ? 0 : -1);
        orderStatusCombo.setSelectedItem("Pending");
        notesArea.setText("");
        quantityField.setText("1");
        taxRateField.setText(String.valueOf(AppConfig.getInstance().getDouble("DEFAULT_TAX_RATE", 10.0)));
        orderItemsTableModel.setRowCount(0);
        recalculateTotals();
    }

    private void handleOrderSelection(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || ordersTable.getSelectedRow() < 0) {
            return;
        }
        int row = ordersTable.convertRowIndexToModel(ordersTable.getSelectedRow());
        selectedOrderId = (int) ordersTableModel.getValueAt(row, 0);
        String status = String.valueOf(ordersTableModel.getValueAt(row, 3));
        updateStatusCombo.setSelectedItem(status);
        loadOrderDetails(selectedOrderId);
    }

    private void updateSelectedOrderStatus() {
        if (selectedOrderId == null) {
            UiUtil.showWarning(this, "Select an order first.");
            return;
        }
        try {
            orderService.updateOrderStatus(selectedOrderId, (String) updateStatusCombo.getSelectedItem());
            UiUtil.showInfo(this, "Order status updated successfully.");
            loadOrders();
            loadOrderDetails(selectedOrderId);
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void loadOrderDetails(int orderId) {
        List<OrderItem> items = orderService.getOrderItems(orderId);
        orderDetailTableModel.setRowCount(0);
        for (OrderItem item : items) {
            orderDetailTableModel.addRow(new Object[]{
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getLineTotal()
            });
        }
    }

    private LocalDate getSelectedDate(Object value) {
        return ((Date) value).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void loadOrders() {
        List<CustomerOrder> orders = orderService.getOrders(orderSearchField.getText());
        ordersTableModel.setRowCount(0);
        for (CustomerOrder order : orders) {
            ordersTableModel.addRow(new Object[]{
                    order.getOrderId(),
                    order.getClientName(),
                    order.getOrderDate(),
                    order.getStatus(),
                    order.getSubtotal(),
                    order.getTax(),
                    order.getTotalAmount()
            });
        }
    }

    private void generateInvoicePdf() {
        if (selectedOrderId == null) {
            UiUtil.showWarning(this, "Select an order first.");
            return;
        }
        Path outputPath = ReportExportUtil.chooseOrDefaultPdfFile(
                this,
                "Generate Order Invoice PDF",
                pdfReportService.defaultInvoiceFileName(selectedOrderId)
        );
        runExportTask("Order invoice", () -> pdfReportService.exportOrderInvoice(selectedOrderId, outputPath));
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
                    UiUtil.showInfo(OrderManagementPanel.this, label + " saved to:\n" + savedPath);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    UiUtil.showError(OrderManagementPanel.this, "The PDF export was interrupted.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    UiUtil.showError(OrderManagementPanel.this, cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void loadLookups() {
        clientCombo.removeAllItems();
        for (Client client : clientService.getActiveClients()) {
            clientCombo.addItem(client);
        }

        productCombo.removeAllItems();
        for (Product product : productService.getActiveProducts()) {
            productCombo.addItem(product);
        }
    }

    @Override
    public void refreshData() {
        loadLookups();
        loadOrders();
        recalculateTotals();
    }
}
