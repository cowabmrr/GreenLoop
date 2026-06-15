package com.ouchi.packaging.ui;

import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.model.InventoryRecord;
import com.ouchi.packaging.service.ClientService;
import com.ouchi.packaging.service.InventoryService;
import com.ouchi.packaging.service.OrderService;
import com.ouchi.packaging.service.ProductService;
import com.ouchi.packaging.util.ComponentFactory;
import com.ouchi.packaging.util.TableStyler;
import com.ouchi.packaging.util.UIConstants;
import net.miginfocom.swing.MigLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.util.List;

public class DashboardPanel extends JPanel implements Refreshable {
    private final ProductService productService = new ProductService();
    private final ClientService clientService = new ClientService();
    private final OrderService orderService = new OrderService();
    private final InventoryService inventoryService = new InventoryService();

    private final JLabel totalProductsValue = new JLabel("0");
    private final JLabel totalClientsValue = new JLabel("0");
    private final JLabel pendingOrdersValue = new JLabel("0");
    private final JLabel lowStockValue = new JLabel("0");
    private final JLabel totalProductsMeta = new JLabel("Active catalogue items");
    private final JLabel totalClientsMeta = new JLabel("Retail clients on file");
    private final JLabel pendingOrdersMeta = new JLabel("Awaiting fulfillment");
    private final JLabel lowStockMeta = new JLabel("Needs attention soon");

    private final DefaultTableModel recentOrdersModel = new DefaultTableModel(
            new Object[]{"Order ID", "Client", "Order Date", "Status", "Total"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable recentOrdersTable = new JTable(recentOrdersModel);

    private final DefaultTableModel lowStockModel = new DefaultTableModel(
            new Object[]{"Product", "Category", "Qty On Hand", "Reorder Level"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable lowStockTable = new JTable(lowStockModel);

    public DashboardPanel() {
        setOpaque(false);
        setLayout(new MigLayout("fill, insets 0, gap 18", "[grow,fill][grow,fill]", "[][grow,fill]"));
        buildUi();
    }

    private void buildUi() {
        add(ComponentFactory.createPageIntro(
                "Welcome back",
                "Monitor key activity, recent orders, and stock alerts from one place."
        ), "span 2, growx, wrap");

        JPanel cards = new JPanel(new MigLayout("fillx, insets 0, gap 16", "[grow,fill][grow,fill][grow,fill][grow,fill]", "[grow,fill]"));
        cards.setOpaque(false);
        cards.add(ComponentFactory.createMetricCard("Total Products", totalProductsValue, totalProductsMeta), "grow");
        cards.add(ComponentFactory.createMetricCard("Total Clients", totalClientsValue, totalClientsMeta), "grow");
        cards.add(ComponentFactory.createMetricCard("Pending Orders", pendingOrdersValue, pendingOrdersMeta), "grow");
        cards.add(ComponentFactory.createMetricCard("Low Stock Items", lowStockValue, lowStockMeta), "grow");
        add(cards, "span 2, growx, wrap");

        JPanel recentOrdersCard = ComponentFactory.createCard("Recent Orders", "Latest client orders and their current state");
        recentOrdersCard.add(TableStyler.createScrollPane(recentOrdersTable), "grow");
        add(recentOrdersCard, "grow");

        JPanel lowStockCard = ComponentFactory.createCard("Low Stock Alerts", "Products at or below reorder threshold");
        lowStockCard.add(TableStyler.createScrollPane(lowStockTable), "grow");
        add(lowStockCard, "grow");

        TableStyler.alignCenter(recentOrdersTable, 0, 3);
        TableStyler.alignRight(recentOrdersTable, 4);
        TableStyler.alignCenter(lowStockTable, 2, 3);
        TableStyler.setPreferredWidths(recentOrdersTable, 90, 220, 120, 130, 120);
        TableStyler.setPreferredWidths(lowStockTable, 220, 150, 110, 120);
    }

    @Override
    public void refreshData() {
        List<CustomerOrder> orders = orderService.getOrders("");
        List<InventoryRecord> lowStockItems = inventoryService.getLowStockItems();

        totalProductsValue.setText(String.valueOf(productService.getActiveProducts().size()));
        totalClientsValue.setText(String.valueOf(clientService.getActiveClients().size()));
        pendingOrdersValue.setText(String.valueOf(
                orders.stream().filter(order -> "Pending".equalsIgnoreCase(order.getStatus())).count()
        ));
        lowStockValue.setText(String.valueOf(lowStockItems.size()));

        recentOrdersModel.setRowCount(0);
        orders.stream().limit(8).forEach(order -> recentOrdersModel.addRow(new Object[]{
                order.getOrderId(),
                order.getClientName(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount()
        }));

        lowStockModel.setRowCount(0);
        lowStockItems.stream().limit(8).forEach(record -> lowStockModel.addRow(new Object[]{
                record.getProductName(),
                record.getCategory(),
                record.getQuantityOnHand(),
                record.getReorderLevel()
        }));

        lowStockTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                                    boolean hasFocus, int row, int column) {
                java.awt.Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    component.setBackground(new Color(UIConstants.LOW_STOCK_SOFT.getRGB()));
                    component.setForeground(UIConstants.LOW_STOCK);
                }
                return component;
            }
        });
        TableStyler.alignCenter(lowStockTable, 2, 3);
    }
}
