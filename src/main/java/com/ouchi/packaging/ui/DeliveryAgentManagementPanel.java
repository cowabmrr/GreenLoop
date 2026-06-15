package com.ouchi.packaging.ui;

import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.model.DeliveryAgent;
import com.ouchi.packaging.service.DeliveryAgentService;
import com.ouchi.packaging.util.ComponentFactory;
import com.ouchi.packaging.util.TableStyler;
import com.ouchi.packaging.util.UiUtil;
import net.miginfocom.swing.MigLayout;

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class DeliveryAgentManagementPanel extends JPanel implements Refreshable {
    private final DeliveryAgentService deliveryAgentService = new DeliveryAgentService();
    private final JTextField searchField = ComponentFactory.createSearchField("Search by agent, phone, email, or vehicle");
    private final DefaultTableModel tableModel = UiUtil.createReadOnlyTableModel(
            "ID", "Full Name", "Phone", "Email", "Vehicle Type", "Vehicle No"
    );
    private final JTable table = new JTable(tableModel);
    private final JTextField fullNameField = ComponentFactory.createTextField(20);
    private final JTextField phoneField = ComponentFactory.createTextField(20);
    private final JTextField emailField = ComponentFactory.createTextField(20);
    private final JTextField vehicleTypeField = ComponentFactory.createTextField(20);
    private final JTextField vehicleNumberField = ComponentFactory.createTextField(20);
    private final JTextField licenseNumberField = ComponentFactory.createTextField(20);
    private final JCheckBox activeCheckBox = new JCheckBox("Active delivery agent");
    private Integer selectedAgentId;

    public DeliveryAgentManagementPanel() {
        setOpaque(false);
        setLayout(new MigLayout("fill, insets 0, gap 18", "[grow,fill][380!,fill]", "[][grow,fill]"));
        buildUi();
        refreshData();
    }

    private void buildUi() {
        ComponentFactory.styleCheckBox(activeCheckBox);
        TableStyler.style(table);
        TableStyler.alignCenter(table, 0);
        TableStyler.setPreferredWidths(table, 70, 220, 140, 220, 150, 130);

        add(ComponentFactory.createPageIntro(
                "Delivery Agents",
                "Keep delivery personnel records current, including contact details and vehicle information."
        ), "span 2, growx, wrap");
        add(createListCard(), "grow");
        add(createFormCard(), "growy");

        table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(this::handleSelection);
    }

    private JPanel createListCard() {
        JPanel card = ComponentFactory.createCard("Agent Directory", "Browse, search, and select delivery personnel for editing.");
        JPanel toolbar = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill][][]", "[]"));
        toolbar.setOpaque(false);

        javax.swing.JButton searchButton = ComponentFactory.createSecondaryButton("Search");
        javax.swing.JButton refreshButton = ComponentFactory.createSecondaryButton("Refresh");
        searchButton.addActionListener(e -> loadAgents(searchField.getText()));
        refreshButton.addActionListener(e -> refreshData());

        toolbar.add(searchField, "growx");
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        JScrollPane scrollPane = TableStyler.createScrollPane(table);
        card.add(toolbar, "growx, wrap");
        card.add(scrollPane, "grow");
        return card;
    }

    private JPanel createFormCard() {
        JPanel card = ComponentFactory.createCard("Agent Details", "Keep contact details compact and vehicle information grouped together.");
        JPanel form = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill][grow,fill]", "[][][][][][][][][][]push[]"));
        form.setOpaque(false);

        form.add(ComponentFactory.createSectionLabel("Full Name"), "span 2, wrap");
        form.add(fullNameField, "span 2, growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Phone"));
        form.add(ComponentFactory.createSectionLabel("Email"), "wrap");
        form.add(phoneField, "growx");
        form.add(emailField, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Vehicle Type"));
        form.add(ComponentFactory.createSectionLabel("Vehicle Number"), "wrap");
        form.add(vehicleTypeField, "growx");
        form.add(vehicleNumberField, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("License Number"), "span 2, wrap");
        form.add(licenseNumberField, "span 2, growx, wrap");
        form.add(activeCheckBox, "span 2, wrap");

        JPanel buttons = new JPanel(new MigLayout("insets 0, gap 10", "[grow,fill][grow,fill][grow,fill]", "[]"));
        buttons.setOpaque(false);
        javax.swing.JButton saveButton = ComponentFactory.createPrimaryButton("Save Agent");
        javax.swing.JButton clearButton = ComponentFactory.createSecondaryButton("Clear");
        javax.swing.JButton deleteButton = ComponentFactory.createDangerButton("Delete");
        saveButton.addActionListener(e -> saveAgent());
        clearButton.addActionListener(e -> clearForm());
        deleteButton.addActionListener(e -> deleteSelectedAgent());
        buttons.add(saveButton);
        buttons.add(clearButton);
        buttons.add(deleteButton);

        form.add(buttons, "span 2, growx");
        card.add(form, "grow");
        return card;
    }

    private void saveAgent() {
        try {
            DeliveryAgent agent = new DeliveryAgent();
            agent.setAgentId(selectedAgentId);
            agent.setFullName(fullNameField.getText().trim());
            agent.setPhone(phoneField.getText().trim());
            agent.setEmail(emailField.getText().trim());
            agent.setVehicleType(vehicleTypeField.getText().trim());
            agent.setVehicleNumber(vehicleNumberField.getText().trim());
            agent.setLicenseNumber(licenseNumberField.getText().trim());
            agent.setActiveStatus(activeCheckBox.isSelected());

            if (selectedAgentId == null) {
                deliveryAgentService.createAgent(agent);
                UiUtil.showInfo(this, "Delivery agent created successfully.");
            } else {
                deliveryAgentService.updateAgent(agent);
                UiUtil.showInfo(this, "Delivery agent updated successfully.");
            }
            clearForm();
            refreshData();
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void deleteSelectedAgent() {
        if (selectedAgentId == null) {
            UiUtil.showWarning(this, "Select an agent to delete.");
            return;
        }
        if (!UiUtil.confirm(this, "Delete the selected delivery agent?")) {
            return;
        }
        deliveryAgentService.deleteAgent(selectedAgentId);
        clearForm();
        refreshData();
    }

    private void handleSelection(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || table.getSelectedRow() < 0) {
            return;
        }
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        int agentId = (int) tableModel.getValueAt(row, 0);
        deliveryAgentService.getAgentById(agentId).ifPresent(this::populateForm);
    }

    private void populateForm(DeliveryAgent agent) {
        selectedAgentId = agent.getAgentId();
        fullNameField.setText(agent.getFullName());
        phoneField.setText(agent.getPhone());
        emailField.setText(agent.getEmail());
        vehicleTypeField.setText(agent.getVehicleType());
        vehicleNumberField.setText(agent.getVehicleNumber());
        licenseNumberField.setText(agent.getLicenseNumber());
        activeCheckBox.setSelected(agent.isActiveStatus());
    }

    private void clearForm() {
        selectedAgentId = null;
        table.clearSelection();
        fullNameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        vehicleTypeField.setText("");
        vehicleNumberField.setText("");
        licenseNumberField.setText("");
        activeCheckBox.setSelected(true);
    }

    private void loadAgents(String searchTerm) {
        List<DeliveryAgent> agents = deliveryAgentService.getAgents(searchTerm);
        tableModel.setRowCount(0);
        for (DeliveryAgent agent : agents) {
            tableModel.addRow(new Object[]{
                    agent.getAgentId(),
                    agent.getFullName(),
                    agent.getPhone(),
                    agent.getEmail(),
                    agent.getVehicleType(),
                    agent.getVehicleNumber()
            });
        }
    }

    @Override
    public void refreshData() {
        loadAgents(searchField.getText());
    }
}
