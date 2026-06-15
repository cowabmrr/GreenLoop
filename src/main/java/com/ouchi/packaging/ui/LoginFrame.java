package com.ouchi.packaging.ui;

import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.model.AppUser;
import com.ouchi.packaging.service.AuthService;
import com.ouchi.packaging.util.AppConfig;
import com.ouchi.packaging.util.ComponentFactory;
import com.ouchi.packaging.util.UIConstants;
import com.ouchi.packaging.util.UiUtil;
import net.miginfocom.swing.MigLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final JTextField usernameField = ComponentFactory.createTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final javax.swing.JButton loginButton = ComponentFactory.createPrimaryButton("Sign In");

    public LoginFrame() {
        setTitle(AppConfig.getInstance().get("APP_TITLE", "PackFlow Operations"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        buildUi();
        UiUtil.centerWindow(this);
    }

    private void buildUi() {
        ComponentFactory.styleInput(passwordField);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.APP_BACKGROUND);
        root.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel shell = new JPanel(new MigLayout("fill, insets 0, gap 20", "[grow,fill][420!,fill]", "[grow,fill]"));
        shell.setOpaque(false);

        JPanel heroCard = ComponentFactory.createCard("PackFlow Operations Suite",
                "A modern desktop workspace for products, clients, stock, orders, delivery, and reporting.");
        JPanel heroContent = new JPanel(new MigLayout("fill, insets 0, gap 18", "[grow,fill]", "[]20[][]20[][]push[]"));
        heroContent.setOpaque(false);

        JLabel heroTitle = new JLabel("Run retail packaging operations with clarity.");
        heroTitle.setFont(heroTitle.getFont().deriveFont(Font.BOLD, 32f));
        heroTitle.setForeground(UIConstants.TEXT_PRIMARY);

        JLabel heroBody = new JLabel("<html>Track catalogue updates, stock levels, client orders, dispatch assignments, and monthly performance from a single refined admin dashboard.</html>");
        heroBody.setForeground(UIConstants.TEXT_SECONDARY);

        JPanel highlights = new JPanel(new MigLayout("fillx, insets 0, gap 12", "[grow,fill][grow,fill]", "[][]"));
        highlights.setOpaque(false);
        highlights.add(ComponentFactory.createTagLabel("Inventory alerts", UIConstants.ACCENT_SOFT, UIConstants.ACCENT));
        highlights.add(ComponentFactory.createTagLabel("Order dispatch emails", UIConstants.ACCENT_SOFT, UIConstants.ACCENT), "wrap");
        highlights.add(ComponentFactory.createTagLabel("Monthly reporting", UIConstants.ACCENT_SOFT, UIConstants.ACCENT));
        highlights.add(ComponentFactory.createTagLabel("SQL Server backed", UIConstants.ACCENT_SOFT, UIConstants.ACCENT));

        JLabel creds = new JLabel("<html><b>Seed login</b><br>Username: admin<br>Password: admin123</html>");
        creds.setForeground(UIConstants.TEXT_SECONDARY);

        heroContent.add(heroTitle, "wrap");
        heroContent.add(heroBody, "growx, wrap");
        heroContent.add(highlights, "growx, wrap");
        heroContent.add(creds, "gaptop 12");
        heroCard.add(heroContent, "grow");

        JPanel formCard = ComponentFactory.createCard("Sign In", "Enter your application credentials to continue.");
        JPanel formContent = new JPanel(new MigLayout("fillx, insets 0, gap 14", "[grow,fill]", "[][][][][][][]push[]"));
        formContent.setOpaque(false);

        usernameField.putClientProperty("JTextField.placeholderText", "Enter username");
        passwordField.putClientProperty("JTextField.placeholderText", "Enter password");

        JLabel configLabel = new JLabel("<html>Config file:<br>" + AppConfig.getInstance().getConfigPath() + "</html>");
        configLabel.setForeground(UIConstants.TEXT_SECONDARY);

        javax.swing.JButton openSettingsHint = ComponentFactory.createSecondaryButton("Use Seed Login");
        openSettingsHint.addActionListener(e -> {
            usernameField.setText("admin");
            passwordField.setText("admin123");
        });

        formContent.add(ComponentFactory.createSectionLabel("Username"), "wrap");
        formContent.add(usernameField, "growx, wrap");
        formContent.add(ComponentFactory.createSectionLabel("Password"), "wrap");
        formContent.add(passwordField, "growx, wrap");
        formContent.add(loginButton, "growx, h 40!, wrap");
        formContent.add(openSettingsHint, "growx, wrap");
        formContent.add(configLabel, "gaptop 12, growx");
        formCard.add(formContent, "grow");

        shell.add(heroCard, "grow");
        shell.add(formCard, "grow");
        root.add(shell, BorderLayout.CENTER);
        setContentPane(root);

        loginButton.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(loginButton);
    }

    private void handleLogin() {
        try {
            AppUser user = authService.loginRequired(usernameField.getText(), new String(passwordField.getPassword()));
            MainDashboardFrame dashboardFrame = new MainDashboardFrame(user);
            dashboardFrame.setVisible(true);
            dispose();
        } catch (AppException ex) {
            UiUtil.showError(this, ex.getMessage());
        }
    }
}
