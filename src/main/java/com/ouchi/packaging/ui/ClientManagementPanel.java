package com.ouchi.packaging.ui;

import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.model.Client;
import com.ouchi.packaging.service.ClientService;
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

public class ClientManagementPanel extends JPanel implements Refreshable {
    private final ClientService clientService = new ClientService();
    private final JTextField searchField = ComponentFactory.createSearchField("Search by client, contact, email, or phone");
    private final DefaultTableModel tableModel = UiUtil.createReadOnlyTableModel(
            "ID", "Client Name", "Contact Person", "Phone", "Email", "City"
    );
    private final JTable clientTable = new JTable(tableModel);
    private final JTextField clientNameField = ComponentFactory.createTextField(20);
    private final JTextField contactPersonField = ComponentFactory.createTextField(20);
    private final JTextField phoneField = ComponentFactory.createTextField(20);
    private final JTextField emailField = ComponentFactory.createTextField(20);
    private final JTextField addressLine1Field = ComponentFactory.createTextField(20);
    private final JTextField addressLine2Field = ComponentFactory.createTextField(20);
    private final JTextField cityField = ComponentFactory.createTextField(20);
    private final JTextField stateField = ComponentFactory.createTextField(20);
    private final JTextField postalCodeField = ComponentFactory.createTextField(20);
    private final JCheckBox activeCheckBox = new JCheckBox("Active client");
    private Integer selectedClientId;

    public ClientManagementPanel() {
        setOpaque(false);
        setLayout(new MigLayout("fill, insets 0, gap 18", "[grow,fill][420!,fill]", "[][grow,fill]"));
        buildUi();
        refreshData();
    }

    private void buildUi() {
        ComponentFactory.styleCheckBox(activeCheckBox);
        TableStyler.style(clientTable);
        TableStyler.alignCenter(clientTable, 0);
        TableStyler.setPreferredWidths(clientTable, 70, 220, 180, 140, 220, 140);

        add(ComponentFactory.createPageIntro(
                "Client Management",
                "Maintain retail client profiles, contact details, and service addresses."
        ), "span 2, growx, wrap");
        add(createListCard(), "grow");
        add(createFormCard(), "growy");

        clientTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        clientTable.getSelectionModel().addListSelectionListener(this::handleSelection);
    }

    private JPanel createListCard() {
        JPanel card = ComponentFactory.createCard("Client Directory", "Browse clients, review contacts, and select records to edit.");
        JPanel toolbar = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill][][]", "[]"));
        toolbar.setOpaque(false);

        javax.swing.JButton searchButton = ComponentFactory.createSecondaryButton("Search");
        javax.swing.JButton refreshButton = ComponentFactory.createSecondaryButton("Refresh");
        searchButton.addActionListener(e -> loadClients(searchField.getText()));
        refreshButton.addActionListener(e -> refreshData());

        toolbar.add(searchField, "growx");
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        JScrollPane scrollPane = TableStyler.createScrollPane(clientTable);
        card.add(toolbar, "growx, wrap");
        card.add(scrollPane, "grow");
        return card;
    }

    private JPanel createFormCard() {
        JPanel card = ComponentFactory.createCard("Client Details", "Edit primary contacts and keep address records easy to scan.");
        JPanel form = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill][grow,fill]", "[][][][][][][][][][][][]push[]"));
        form.setOpaque(false);

        form.add(ComponentFactory.createSectionLabel("Client Name"), "span 2, wrap");
        form.add(clientNameField, "span 2, growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Contact Person"));
        form.add(ComponentFactory.createSectionLabel("Phone"), "wrap");
        form.add(contactPersonField, "growx");
        form.add(phoneField, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Email"), "span 2, wrap");
        form.add(emailField, "span 2, growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Address Line 1"), "span 2, wrap");
        form.add(addressLine1Field, "span 2, growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Address Line 2"), "span 2, wrap");
        form.add(addressLine2Field, "span 2, growx, wrap");
        form.add(ComponentFactory.createSectionLabel("City"));
        form.add(ComponentFactory.createSectionLabel("State"), "wrap");
        form.add(cityField, "growx");
        form.add(stateField, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Postal Code"), "span 2, wrap");
        form.add(postalCodeField, "span 2, growx, wrap");
        form.add(activeCheckBox, "span 2, wrap");

        JPanel actions = new JPanel(new MigLayout("insets 0, gap 10", "[grow,fill][grow,fill][grow,fill]", "[]"));
        actions.setOpaque(false);
        javax.swing.JButton saveButton = ComponentFactory.createPrimaryButton("Save Client");
        javax.swing.JButton clearButton = ComponentFactory.createSecondaryButton("Clear");
        javax.swing.JButton deleteButton = ComponentFactory.createDangerButton("Delete");
        saveButton.addActionListener(e -> saveClient());
        clearButton.addActionListener(e -> clearForm());
        deleteButton.addActionListener(e -> deleteSelectedClient());
        actions.add(saveButton);
        actions.add(clearButton);
        actions.add(deleteButton);

        form.add(actions, "span 2, growx");
        card.add(form, "grow");
        return card;
    }

    private void saveClient() {
        try {
            Client client = new Client();
            client.setClientId(selectedClientId);
            client.setClientName(clientNameField.getText().trim());
            client.setContactPerson(contactPersonField.getText().trim());
            client.setPhone(phoneField.getText().trim());
            client.setEmail(emailField.getText().trim());
            client.setAddressLine1(addressLine1Field.getText().trim());
            client.setAddressLine2(addressLine2Field.getText().trim());
            client.setCity(cityField.getText().trim());
            client.setState(stateField.getText().trim());
            client.setPostalCode(postalCodeField.getText().trim());
            client.setActiveStatus(activeCheckBox.isSelected());

            if (selectedClientId == null) {
                clientService.createClient(client);
                UiUtil.showInfo(this, "Client created successfully.");
            } else {
                clientService.updateClient(client);
                UiUtil.showInfo(this, "Client updated successfully.");
            }
            clearForm();
            refreshData();
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void deleteSelectedClient() {
        if (selectedClientId == null) {
            UiUtil.showWarning(this, "Select a client to delete.");
            return;
        }
        if (!UiUtil.confirm(this, "Delete the selected client?")) {
            return;
        }
        clientService.deleteClient(selectedClientId);
        clearForm();
        refreshData();
    }

    private void handleSelection(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || clientTable.getSelectedRow() < 0) {
            return;
        }
        int row = clientTable.convertRowIndexToModel(clientTable.getSelectedRow());
        int clientId = (int) tableModel.getValueAt(row, 0);
        clientService.getClientById(clientId).ifPresent(this::populateForm);
    }

    private void populateForm(Client client) {
        selectedClientId = client.getClientId();
        clientNameField.setText(client.getClientName());
        contactPersonField.setText(client.getContactPerson());
        phoneField.setText(client.getPhone());
        emailField.setText(client.getEmail());
        addressLine1Field.setText(client.getAddressLine1());
        addressLine2Field.setText(client.getAddressLine2());
        cityField.setText(client.getCity());
        stateField.setText(client.getState());
        postalCodeField.setText(client.getPostalCode());
        activeCheckBox.setSelected(client.isActiveStatus());
    }

    private void clearForm() {
        selectedClientId = null;
        clientTable.clearSelection();
        clientNameField.setText("");
        contactPersonField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressLine1Field.setText("");
        addressLine2Field.setText("");
        cityField.setText("");
        stateField.setText("");
        postalCodeField.setText("");
        activeCheckBox.setSelected(true);
    }

    private void loadClients(String searchTerm) {
        List<Client> clients = clientService.getClients(searchTerm);
        tableModel.setRowCount(0);
        for (Client client : clients) {
            tableModel.addRow(new Object[]{
                    client.getClientId(),
                    client.getClientName(),
                    client.getContactPerson(),
                    client.getPhone(),
                    client.getEmail(),
                    client.getCity()
            });
        }
    }

    @Override
    public void refreshData() {
        loadClients(searchField.getText());
    }
}
