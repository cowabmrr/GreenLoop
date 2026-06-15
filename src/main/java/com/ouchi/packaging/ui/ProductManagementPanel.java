package com.ouchi.packaging.ui;

import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.model.Product;
import com.ouchi.packaging.service.ProductService;
import com.ouchi.packaging.util.ComponentFactory;
import com.ouchi.packaging.util.TableStyler;
import com.ouchi.packaging.util.UIConstants;
import com.ouchi.packaging.util.UiUtil;
import com.ouchi.packaging.util.ValidationUtil;
import net.miginfocom.swing.MigLayout;

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class ProductManagementPanel extends JPanel implements Refreshable {
    private final ProductService productService = new ProductService();
    private final JTextField searchField = ComponentFactory.createSearchField("Search by product or category");
    private final DefaultTableModel tableModel = UiUtil.createReadOnlyTableModel(
            "ID", "Product Name", "Category", "Unit Price", "Eco Rating", "Updated At"
    );
    private final JTable productTable = new JTable(tableModel);
    private final JTextField productNameField = ComponentFactory.createTextField(20);
    private final JTextField categoryField = ComponentFactory.createTextField(20);
    private final JTextArea descriptionArea = ComponentFactory.createTextArea(5, 20);
    private final JTextField unitPriceField = ComponentFactory.createTextField(20);
    private final JTextField ecoRatingField = ComponentFactory.createTextField(20);
    private final JCheckBox activeCheckBox = new JCheckBox("Active product");
    private Integer selectedProductId;

    public ProductManagementPanel() {
        setOpaque(false);
        setLayout(new MigLayout("fill, insets 0, gap 18", "[grow,fill][360!,fill]", "[][grow,fill]"));
        buildUi();
        refreshData();
    }

    private void buildUi() {
        ComponentFactory.styleCheckBox(activeCheckBox);
        TableStyler.style(productTable);
        TableStyler.alignCenter(productTable, 0, 4);
        TableStyler.alignRight(productTable, 3);
        TableStyler.setPreferredWidths(productTable, 70, 240, 170, 110, 100, 180);

        add(ComponentFactory.createPageIntro(
                "Product Catalogue",
                "Manage packaging products, pricing, eco ratings, and active catalogue entries."
        ), "span 2, growx, wrap");
        add(createListCard(), "grow");
        add(createFormCard(), "growy");

        productTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.getSelectionModel().addListSelectionListener(this::handleTableSelection);
    }

    private JPanel createListCard() {
        JPanel card = ComponentFactory.createCard("Catalogue List", "Search, review, and select products to edit.");
        JPanel toolbar = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill][][]", "[]"));
        toolbar.setOpaque(false);

        javax.swing.JButton searchButton = ComponentFactory.createSecondaryButton("Search");
        javax.swing.JButton refreshButton = ComponentFactory.createSecondaryButton("Refresh");
        searchButton.addActionListener(e -> loadProducts(searchField.getText()));
        refreshButton.addActionListener(e -> refreshData());

        toolbar.add(searchField, "growx");
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        JScrollPane scrollPane = TableStyler.createScrollPane(productTable);
        card.add(toolbar, "growx, wrap");
        card.add(scrollPane, "grow");
        return card;
    }

    private JPanel createFormCard() {
        JPanel card = ComponentFactory.createCard("Product Details", "Create new catalogue entries or update the selected product.");
        JPanel form = new JPanel(new MigLayout("fillx, insets 0, gap 10", "[grow,fill]", "[][][][][][][][][][][]push[]"));
        form.setOpaque(false);

        form.add(ComponentFactory.createSectionLabel("Product Name"), "wrap");
        form.add(productNameField, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Category"), "wrap");
        form.add(categoryField, "growx, wrap");
        form.add(ComponentFactory.createSectionLabel("Description"), "wrap");
        form.add(new JScrollPane(descriptionArea), "growx, h 110!, wrap");
        form.add(ComponentFactory.createSectionLabel("Unit Price"), "split 2");
        form.add(ComponentFactory.createSectionLabel("Eco Rating (0 - 5)"), "wrap");
        form.add(unitPriceField, "growx");
        form.add(ecoRatingField, "growx, wrap");
        form.add(activeCheckBox, "wrap");

        JPanel actions = new JPanel(new MigLayout("insets 0, gap 10", "[grow,fill][grow,fill][grow,fill]", "[]"));
        actions.setOpaque(false);
        javax.swing.JButton saveButton = ComponentFactory.createPrimaryButton("Save Product");
        javax.swing.JButton clearButton = ComponentFactory.createSecondaryButton("Clear");
        javax.swing.JButton deleteButton = ComponentFactory.createDangerButton("Delete");
        saveButton.addActionListener(e -> saveProduct());
        clearButton.addActionListener(e -> clearForm());
        deleteButton.addActionListener(e -> deleteSelectedProduct());
        actions.add(saveButton);
        actions.add(clearButton);
        actions.add(deleteButton);

        form.add(actions, "growx");
        card.add(form, "grow");
        return card;
    }

    private void saveProduct() {
        try {
            Product product = new Product();
            product.setProductId(selectedProductId);
            product.setProductName(productNameField.getText().trim());
            product.setCategory(categoryField.getText().trim());
            product.setDescription(descriptionArea.getText().trim());
            product.setUnitPrice(ValidationUtil.parseBigDecimal(unitPriceField.getText(), "Unit price"));
            product.setEcoRating(ValidationUtil.parseBigDecimal(ecoRatingField.getText(), "Eco rating"));
            product.setActiveStatus(activeCheckBox.isSelected());

            if (selectedProductId == null) {
                productService.createProduct(product);
                UiUtil.showInfo(this, "Product created successfully.");
            } else {
                productService.updateProduct(product);
                UiUtil.showInfo(this, "Product updated successfully.");
            }
            clearForm();
            refreshData();
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }

    private void deleteSelectedProduct() {
        if (selectedProductId == null) {
            UiUtil.showWarning(this, "Select a product to delete.");
            return;
        }
        if (!UiUtil.confirm(this, "Delete the selected product?")) {
            return;
        }
        productService.deleteProduct(selectedProductId);
        clearForm();
        refreshData();
    }

    private void handleTableSelection(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || productTable.getSelectedRow() < 0) {
            return;
        }
        int modelRow = productTable.convertRowIndexToModel(productTable.getSelectedRow());
        int productId = (int) tableModel.getValueAt(modelRow, 0);
        productService.getProductById(productId).ifPresent(this::populateForm);
    }

    private void populateForm(Product product) {
        selectedProductId = product.getProductId();
        productNameField.setText(product.getProductName());
        categoryField.setText(product.getCategory());
        descriptionArea.setText(product.getDescription());
        unitPriceField.setText(product.getUnitPrice() == null ? "" : product.getUnitPrice().toPlainString());
        ecoRatingField.setText(product.getEcoRating() == null ? "" : product.getEcoRating().toPlainString());
        activeCheckBox.setSelected(product.isActiveStatus());
    }

    private void clearForm() {
        selectedProductId = null;
        productTable.clearSelection();
        productNameField.setText("");
        categoryField.setText("");
        descriptionArea.setText("");
        unitPriceField.setText("");
        ecoRatingField.setText("");
        activeCheckBox.setSelected(true);
    }

    private void loadProducts(String searchTerm) {
        List<Product> products = productService.getProducts(searchTerm);
        tableModel.setRowCount(0);
        for (Product product : products) {
            tableModel.addRow(new Object[]{
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategory(),
                    product.getUnitPrice(),
                    product.getEcoRating(),
                    product.getUpdatedAt()
            });
        }
        if (productTable.getColumnModel().getColumnCount() > 0) {
            productTable.getColumnModel().getColumn(0).setMinWidth(60);
            productTable.getColumnModel().getColumn(0).setMaxWidth(80);
        }
    }

    @Override
    public void refreshData() {
        setBackground(UIConstants.APP_BACKGROUND);
        loadProducts(searchField.getText());
    }
}
