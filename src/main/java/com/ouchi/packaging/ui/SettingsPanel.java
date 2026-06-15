package com.ouchi.packaging.ui;

import com.ouchi.packaging.util.AppConfig;
import com.ouchi.packaging.util.ConfigUtil;
import com.ouchi.packaging.util.ComponentFactory;
import com.ouchi.packaging.util.DBConnection;
import com.ouchi.packaging.util.UIConstants;
import com.ouchi.packaging.util.UiUtil;
import net.miginfocom.swing.MigLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.sql.Connection;
import java.sql.SQLException;

public class SettingsPanel extends JPanel implements Refreshable {
    private final JTextArea detailsArea = ComponentFactory.createTextArea(18, 20);
    private final JLabel connectionHintLabel = new JLabel("Configuration loaded.");

    public SettingsPanel() {
        setOpaque(false);
        setLayout(new MigLayout("fill, insets 0, gap 18", "[grow,fill][320!,fill]", "[][grow,fill]"));
        buildUi();
        refreshData();
    }

    private void buildUi() {
        detailsArea.setEditable(false);

        add(ComponentFactory.createPageIntro(
                "Settings",
                "Review configuration, reload runtime properties, and validate database connectivity."
        ), "span 2, growx, wrap");
        add(createConfigurationCard(), "grow");
        add(createActionCard(), "growy");
    }

    private JPanel createConfigurationCard() {
        JPanel card = ComponentFactory.createCard("Configuration Overview", "Current database and mail settings resolved from file and environment.");
        card.add(new JScrollPane(detailsArea), "grow");
        return card;
    }

    private JPanel createActionCard() {
        JPanel card = ComponentFactory.createCard("Actions", "Reload configuration and test the current runtime connection.");
        JPanel content = new JPanel(new MigLayout("fillx, insets 0, gap 12", "[grow,fill]", "[][][]push[]"));
        content.setOpaque(false);

        javax.swing.JButton reloadButton = ComponentFactory.createPrimaryButton("Reload Config");
        javax.swing.JButton testDbButton = ComponentFactory.createSecondaryButton("Test Database");
        reloadButton.addActionListener(e -> {
            AppConfig.getInstance().load();
            ConfigUtil.getInstance().load();
            refreshData();
            UiUtil.showInfo(this, "Configuration reloaded.");
        });
        testDbButton.addActionListener(e -> testDatabaseConnection());

        connectionHintLabel.setForeground(UIConstants.TEXT_SECONDARY);

        content.add(reloadButton, "growx, wrap");
        content.add(testDbButton, "growx, wrap");
        content.add(connectionHintLabel, "growx");

        card.add(content, "grow");
        return card;
    }

    private void testDatabaseConnection() {
        try (Connection ignored = DBConnection.getConnection()) {
            connectionHintLabel.setText("Database connection successful.");
            UiUtil.showInfo(this, "Database connection successful.");
        } catch (SQLException ex) {
            connectionHintLabel.setText("Database connection failed.");
            UiUtil.showError(this, "Database connection failed: " + ex.getMessage());
        }
    }

    @Override
    public void refreshData() {
        AppConfig config = AppConfig.getInstance();
        ConfigUtil smtpConfig = ConfigUtil.getInstance();
        AppConfig.DbSettings dbSettings = config.getDbSettings();
        String details = """
                Config file path:
                %s

                Database settings:
                JDBC URL: %s
                Server: %s
                Database: %s
                Integrated Security: %s
                Trust Server Certificate: %s

                SMTP settings:
                Host: %s
                Port: %s
                Username: %s
                From: %s
                TLS: %s

                Notes:
                - Update config/application.properties or environment variables to change these values.
                - Sensitive values such as DB and SMTP passwords can be sourced from environment variables.
                """
                .formatted(
                        config.getConfigPath(),
                        dbSettings.getJdbcUrl(),
                        dbSettings.getServer(),
                        dbSettings.getDatabase(),
                        dbSettings.isIntegratedSecurity(),
                        dbSettings.isTrustServerCertificate(),
                        smtpConfig.getOptional("smtp.host", "SMTP_HOST", "(not set)"),
                        smtpConfig.getOptional("smtp.port", "SMTP_PORT", "(not set)"),
                        smtpConfig.getOptional("smtp.username", "SMTP_USERNAME", "(not set)"),
                        smtpConfig.getOptional("smtp.from", "SMTP_FROM", "(not set)"),
                        smtpConfig.getOptional("smtp.tls", "SMTP_TLS", "(not set)")
                );
        detailsArea.setText(details);
        detailsArea.setCaretPosition(0);
        connectionHintLabel.setText("Configuration loaded from " + config.getConfigPath());
    }
}
