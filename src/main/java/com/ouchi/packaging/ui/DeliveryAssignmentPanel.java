package com.ouchi.packaging.ui;

import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.model.DeliveryAgent;
import com.ouchi.packaging.model.DeliveryAssignment;
import com.ouchi.packaging.service.DeliveryAgentService;
import com.ouchi.packaging.service.DeliveryAssignmentService;
import com.ouchi.packaging.service.OrderService;
import com.ouchi.packaging.util.AppConstants;
import com.ouchi.packaging.util.ComponentFactory;
import com.ouchi.packaging.util.TableStyler;
import com.ouchi.packaging.util.UIConstants;
import com.ouchi.packaging.util.UiUtil;
import net.miginfocom.swing.MigLayout;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class DeliveryAssignmentPanel extends JPanel implements Refreshable {
    private final DeliveryAssignmentService assignmentService = new DeliveryAssignmentService();
    private final OrderService orderService = new OrderService();
    private final DeliveryAgentService agentService = new DeliveryAgentService();

    private final JTextField searchField = ComponentFactory.createSearchField("Search by order, client, or agent");
    private final JComboBox<CustomerOrder> orderCombo = new JComboBox<>();
    private final JComboBox<DeliveryAgent> agentCombo = new JComboBox<>();
    private final javax.swing.JSpinner assignedDateSpinner = UiUtil.createDateSpinner();
    private final javax.swing.JSpinner scheduledDateSpinner = UiUtil.createDateSpinner();
    private final JComboBox<String> deliveryStatusCombo = new JComboBox<>(AppConstants.DELIVERY_STATUSES.toArray(String[]::new));
    private final JTextArea remarksArea = ComponentFactory.createTextArea(5, 18);
    private final JLabel orderInfoLabel = new JLabel("Select an order to view details");

    private final DefaultTableModel tableModel = UiUtil.createReadOnlyTableModel(
            "Assignment ID", "Order ID", "Client", "Agent", "Assigned Date", "Scheduled Date", "Status", "Order Status"
    );
    private final JTable assignmentTable = new JTable(tableModel);
    private Integer selectedAssignmentId;
    private Integer selectedOrderId;

    public DeliveryAssignmentPanel() {
        setOpaque(false);
        setLayout(new MigLayout("fill, insets 0, gap 18", "[grow,fill]", "[][][grow,fill]"));
        buildUi();
        refreshData();
    }

    private void buildUi() {
        ComponentFactory.styleComboBox(orderCombo);
        ComponentFactory.styleComboBox(agentCombo);
        ComponentFactory.styleComboBox(deliveryStatusCombo);
        TableStyler.style(assignmentTable);
        TableStyler.alignCenter(assignmentTable, 0, 1, 6, 7);
        TableStyler.setPreferredWidths(assignmentTable, 120, 100, 220, 220, 130, 160, 140, 140);

        add(ComponentFactory.createPageIntro(
                "Delivery Assignments",
                "Assign orders to delivery personnel, schedule dispatches, and keep delivery status organized."
        ), "growx, wrap");
        add(createAssignmentsCard(), "growx, wrap");
        add(createAssignmentFormCard(), "grow");

        orderCombo.addActionListener(e -> updateOrderInfo());
        assignmentTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        assignmentTable.getSelectionModel().addListSelectionListener(this::handleAssignmentSelection);
    }

    private JPanel createAssignmentsCard() {
        JPanel card = ComponentFactory.createCard("Assignment Queue", "Search assignments, review delivery progress, and select one to update.");
        JPanel toolbar = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill][][]", "[]"));
        toolbar.setOpaque(false);

        javax.swing.JButton searchButton = ComponentFactory.createSecondaryButton("Search");
        javax.swing.JButton refreshButton = ComponentFactory.createSecondaryButton("Refresh");
        searchButton.addActionListener(e -> loadAssignments());
        refreshButton.addActionListener(e -> refreshData());

        toolbar.add(searchField, "growx");
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        card.add(toolbar, "growx, wrap");
        card.add(TableStyler.createScrollPane(assignmentTable), "grow, h 360!");
        return card;
    }

    private JPanel createAssignmentFormCard() {
        JPanel card = ComponentFactory.createCard("Assignment Details", "Keep the delivery schedule, agent, and status visible at a glance.");
        JPanel form = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill]", "[][][][][][][][][][]push[]"));
        form.setOpaque(false);

        orderInfoLabel.setForeground(UIConstants.TEXT_SECONDARY);

        form.add(ComponentFactory.createSectionLabel("Order"), "wrap");
        form.add(orderCombo, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Order Snapshot"), "wrap");
        form.add(orderInfoLabel, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Delivery Agent"), "wrap");
        form.add(agentCombo, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Assigned Date"), "wrap");
        form.add(assignedDateSpinner, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Scheduled Delivery Date"), "wrap");
        form.add(scheduledDateSpinner, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Delivery Status"), "wrap");
        form.add(deliveryStatusCombo, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Remarks"), "wrap");
        form.add(new JScrollPane(remarksArea), "growx, h 110!, wrap");

        JPanel buttons = new JPanel(new MigLayout("insets 0, gap 10", "[grow,fill][grow,fill][grow,fill]", "[]"));
        buttons.setOpaque(false);
        javax.swing.JButton saveButton = ComponentFactory.createPrimaryButton("Save Assignment");
        javax.swing.JButton updateStatusButton = ComponentFactory.createSecondaryButton("Update Status");
        javax.swing.JButton clearButton = ComponentFactory.createSecondaryButton("Clear");
        saveButton.addActionListener(e -> saveAssignment());
        updateStatusButton.addActionListener(e -> updateDeliveryStatusOnly());
        clearButton.addActionListener(e -> clearForm());
        buttons.add(saveButton);
        buttons.add(updateStatusButton);
        buttons.add(clearButton);

        form.add(buttons, "growx");
        card.add(form, "grow");
        return card;
    }

    private void updateOrderInfo() {
        CustomerOrder order = (CustomerOrder) orderCombo.getSelectedItem();
        if (order == null) {
            orderInfoLabel.setText("Select an order to view details");
            return;
        }
        orderInfoLabel.setText("<html>" + order.getClientName() + " | Order #" + order.getOrderId() + " | Status: " + order.getStatus() + "</html>");
    }

    private void saveAssignment() {
        try {
            CustomerOrder order = (CustomerOrder) orderCombo.getSelectedItem();
            DeliveryAgent agent = (DeliveryAgent) agentCombo.getSelectedItem();
            if (order == null || agent == null) {
                UiUtil.showWarning(this, "Select both an order and a delivery agent.");
                return;
            }

            DeliveryAssignment assignment = new DeliveryAssignment();
            assignment.setAssignmentId(selectedAssignmentId);
            assignment.setOrderId(order.getOrderId());
            assignment.setAgentId(agent.getAgentId());
            assignment.setAssignedDate(getSelectedDate(assignedDateSpinner.getValue()));
            assignment.setScheduledDeliveryDate(getSelectedDate(scheduledDateSpinner.getValue()));
            assignment.setDeliveryStatus((String) deliveryStatusCombo.getSelectedItem());
            assignment.setRemarks(remarksArea.getText().trim());

            assignmentService.assignDelivery(assignment);
            UiUtil.showInfo(this, "Delivery assignment saved successfully.");
            clearForm();
            refreshData();
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void updateDeliveryStatusOnly() {
        if (selectedAssignmentId == null) {
            UiUtil.showWarning(this, "Select an assignment first.");
            return;
        }
        try {
            assignmentService.updateDeliveryStatus(
                    selectedAssignmentId,
                    (String) deliveryStatusCombo.getSelectedItem(),
                    remarksArea.getText().trim()
            );
            UiUtil.showInfo(this, "Delivery status updated successfully.");
            refreshData();
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void handleAssignmentSelection(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || assignmentTable.getSelectedRow() < 0) {
            return;
        }
        int row = assignmentTable.convertRowIndexToModel(assignmentTable.getSelectedRow());
        selectedAssignmentId = (int) tableModel.getValueAt(row, 0);
        selectedOrderId = (int) tableModel.getValueAt(row, 1);
        assignmentService.getByOrderId(selectedOrderId).ifPresent(this::populateForm);
    }

    private void populateForm(DeliveryAssignment assignment) {
        selectedAssignmentId = assignment.getAssignmentId();
        selectedOrderId = assignment.getOrderId();
        selectOrderById(assignment.getOrderId());
        selectAgentById(assignment.getAgentId());
        assignedDateSpinner.setValue(Date.from(assignment.getAssignedDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        scheduledDateSpinner.setValue(Date.from(assignment.getScheduledDeliveryDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        deliveryStatusCombo.setSelectedItem(assignment.getDeliveryStatus());
        remarksArea.setText(assignment.getRemarks());
    }

    private void selectOrderById(int orderId) {
        for (int i = 0; i < orderCombo.getItemCount(); i++) {
            CustomerOrder order = orderCombo.getItemAt(i);
            if (order.getOrderId() == orderId) {
                orderCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectAgentById(int agentId) {
        for (int i = 0; i < agentCombo.getItemCount(); i++) {
            DeliveryAgent agent = agentCombo.getItemAt(i);
            if (agent.getAgentId() == agentId) {
                agentCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        selectedAssignmentId = null;
        selectedOrderId = null;
        assignmentTable.clearSelection();
        if (orderCombo.getItemCount() > 0) {
            orderCombo.setSelectedIndex(0);
        }
        if (agentCombo.getItemCount() > 0) {
            agentCombo.setSelectedIndex(0);
        }
        deliveryStatusCombo.setSelectedItem("Assigned");
        remarksArea.setText("");
        updateOrderInfo();
    }

    private LocalDate getSelectedDate(Object value) {
        return ((Date) value).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void loadAssignments() {
        List<DeliveryAssignment> assignments = assignmentService.getAssignments(searchField.getText());
        tableModel.setRowCount(0);
        for (DeliveryAssignment assignment : assignments) {
            tableModel.addRow(new Object[]{
                    assignment.getAssignmentId(),
                    assignment.getOrderId(),
                    assignment.getClientName(),
                    assignment.getAgentName(),
                    assignment.getAssignedDate(),
                    assignment.getScheduledDeliveryDate(),
                    assignment.getDeliveryStatus(),
                    assignment.getOrderStatus()
            });
        }
    }

    private void loadLookups() {
        orderCombo.removeAllItems();
        for (CustomerOrder order : orderService.getOrdersForDelivery()) {
            orderCombo.addItem(order);
        }

        agentCombo.removeAllItems();
        for (DeliveryAgent agent : agentService.getActiveAgents()) {
            agentCombo.addItem(agent);
        }
    }

    @Override
    public void refreshData() {
        loadLookups();
        loadAssignments();
        updateOrderInfo();
    }
}
