package com.ouchi.packaging.ui;

import com.ouchi.packaging.model.AppUser;
import com.ouchi.packaging.util.AppConfig;
import com.ouchi.packaging.util.ComponentFactory;
import com.ouchi.packaging.util.UIConstants;
import com.ouchi.packaging.util.UiUtil;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainDashboardFrame extends JFrame {
    private final AppUser currentUser;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel moduleTitleLabel = new JLabel();
    private final JLabel breadcrumbLabel = new JLabel("Operations workspace");
    private final JLabel userStatusLabel = new JLabel();
    private final JLabel moduleChipLabel = new JLabel();
    private final Map<String, JComponent> screens = new LinkedHashMap<>();
    private final Map<String, NavigationTarget> navigationTargets = new LinkedHashMap<>();
    private final Map<String, JToggleButton> navButtons = new LinkedHashMap<>();
    private final ButtonGroup navGroup = new ButtonGroup();

    public MainDashboardFrame(AppUser currentUser) {
        this.currentUser = currentUser;
        setTitle(AppConfig.getInstance().get("APP_TITLE", "PackFlow Operations"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1480, 920));
        buildUi();
        UiUtil.centerWindow(this);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.APP_BACKGROUND);
        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createMainArea(), BorderLayout.CENTER);

        registerScreens();
        setContentPane(root);
        showScreen("dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new MigLayout("fillx, insets 24 18 20 18, gap 12", "[grow,fill]", "[][]18[]12[grow,top]push[]"));
        sidebar.setBackground(UIConstants.SIDEBAR_BACKGROUND);
        sidebar.setPreferredSize(UIConstants.SIDEBAR_SIZE);

        JLabel appLabel = new JLabel("PackFlow");
        appLabel.setFont(appLabel.getFont().deriveFont(Font.BOLD, 22f));
        appLabel.setForeground(UIConstants.TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Operations dashboard");
        subtitleLabel.setForeground(UIConstants.TEXT_SECONDARY);

        sidebar.add(appLabel, "wrap");
        sidebar.add(subtitleLabel, "wrap");

        JLabel navLabel = new JLabel("Navigation");
        navLabel.setForeground(UIConstants.TEXT_SECONDARY);
        navLabel.setFont(navLabel.getFont().deriveFont(Font.BOLD, 12f));
        sidebar.add(navLabel, "wrap");

        addNavButton(sidebar, new NavigationTarget("dashboard", "Dashboard", "Business overview and quick alerts", new DashboardPanel()));
        addNavButton(sidebar, new NavigationTarget("products", "Products", "Manage packaging catalogue, pricing, and eco ratings", new ProductManagementPanel()));
        addNavButton(sidebar, new NavigationTarget("clients", "Clients", "Maintain retail client records and contact details", new ClientManagementPanel()));
        addNavButton(sidebar, new NavigationTarget("inventory", "Inventory", "Track stock, reorder levels, and stock-in history", new InventoryManagementPanel()));
        addNavButton(sidebar, new NavigationTarget("orders", "Orders", "Create client orders and manage order statuses", new OrderManagementPanel()));
        addNavButton(sidebar, new NavigationTarget("deliveryAgents", "Delivery Agents", "Maintain delivery personnel and vehicle details", new DeliveryAgentManagementPanel()));
        addNavButton(sidebar, new NavigationTarget("deliveryAssignments", "Delivery Assignments", "Assign agents, schedule deliveries, and track delivery status", new DeliveryAssignmentPanel()));
        addNavButton(sidebar, new NavigationTarget("reports", "Reports", "Review sales, revenue, and inventory insights", new ReportsPanel()));
        addNavButton(sidebar, new NavigationTarget("settings", "Settings", "Review configuration and connectivity details", new SettingsPanel()));

        JPanel accountCard = ComponentFactory.createCard("Session", "Current user and quick access");
        accountCard.add(new JLabel(currentUser.getFullName()), "growx, wrap");
        JLabel usernameLabel = new JLabel("@" + currentUser.getUsername());
        usernameLabel.setForeground(UIConstants.TEXT_SECONDARY);
        accountCard.add(usernameLabel, "wrap");
        javax.swing.JButton logoutButton = ComponentFactory.createSecondaryButton("Logout");
        logoutButton.addActionListener(e -> logout());
        accountCard.add(logoutButton, "gaptop 8, growx");
        sidebar.add(accountCard, "dock south");

        return sidebar;
    }

    private JPanel createMainArea() {
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(UIConstants.APP_BACKGROUND);
        mainArea.add(createHeader(), BorderLayout.NORTH);

        contentPanel.setOpaque(false);
        mainArea.add(contentPanel, BorderLayout.CENTER);
        return mainArea;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new MigLayout("fillx, insets 16 28 16 28, gap 10", "[grow,fill][pref!][pref!]", "[][]"));
        header.setBackground(UIConstants.SURFACE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER));

        moduleTitleLabel.setFont(moduleTitleLabel.getFont().deriveFont(Font.BOLD, 18f));
        moduleTitleLabel.setForeground(UIConstants.TEXT_PRIMARY);
        breadcrumbLabel.setForeground(UIConstants.TEXT_SECONDARY);
        breadcrumbLabel.setFont(breadcrumbLabel.getFont().deriveFont(Font.PLAIN, 12f));

        userStatusLabel.setForeground(UIConstants.TEXT_SECONDARY);
        userStatusLabel.setOpaque(true);
        userStatusLabel.setBackground(UIConstants.SURFACE_MUTED);
        userStatusLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        userStatusLabel.putClientProperty("JComponent.roundRect", Boolean.TRUE);

        moduleChipLabel.setOpaque(true);
        moduleChipLabel.setBackground(UIConstants.ACCENT_SOFT);
        moduleChipLabel.setForeground(UIConstants.ACCENT);
        moduleChipLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        moduleChipLabel.setFont(moduleChipLabel.getFont().deriveFont(Font.BOLD, 12f));

        header.add(breadcrumbLabel, "growx");
        header.add(moduleChipLabel);
        header.add(userStatusLabel, "wrap");
        header.add(moduleTitleLabel, "growx");
        return header;
    }

    private void registerScreens() {
        navigationTargets.values().forEach(target -> {
            screens.put(target.key(), target.component());
            contentPanel.add(createScrollablePage(target.component()), target.key());
        });
    }

    private void addNavButton(JPanel sidebar, NavigationTarget target) {
        navigationTargets.put(target.key(), target);
        JToggleButton button = ComponentFactory.createNavButton(target.title());
        button.addActionListener(e -> showScreen(target.key()));
        navButtons.put(target.key(), button);
        navGroup.add(button);
        sidebar.add(button, "growx, wrap");
    }

    private void showScreen(String key) {
        NavigationTarget target = navigationTargets.get(key);
        if (target == null) {
            return;
        }

        navButtons.forEach((navKey, button) -> applyNavButtonState(button, navKey.equals(key)));
        moduleTitleLabel.setText("Current module: " + target.title());
        moduleChipLabel.setText(target.title());
        userStatusLabel.setText(currentUser.getFullName());

        if (target.component() instanceof Refreshable refreshable) {
            refreshable.refreshData();
        }

        cardLayout.show(contentPanel, key);
    }

    private JComponent createScrollablePage(JComponent component) {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        page.add(component, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(page);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UIConstants.APP_BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private void applyNavButtonState(JToggleButton button, boolean selected) {
        button.setSelected(selected);
        button.setBackground(selected ? UIConstants.SIDEBAR_ACTIVE : UIConstants.SIDEBAR_BACKGROUND);
        button.setForeground(selected ? UIConstants.SURFACE : UIConstants.TEXT_SECONDARY);
    }

    private void logout() {
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        dispose();
    }

    private record NavigationTarget(String key, String title, String subtitle, JComponent component) {
    }
}
