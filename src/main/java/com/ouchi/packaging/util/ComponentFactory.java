package com.ouchi.packaging.util;

import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public final class ComponentFactory {
    private ComponentFactory() {
    }

    public static JPanel createPageIntro(String title, String subtitle) {
        JPanel panel = new JPanel(new MigLayout("fillx, insets 0, gap 2", "[grow,fill]", "[][]"));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));
        titleLabel.setForeground(UIConstants.TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("<html>" + subtitle + "</html>");
        subtitleLabel.setForeground(UIConstants.TEXT_SECONDARY);

        panel.add(titleLabel, "wrap");
        panel.add(subtitleLabel, "growx");
        return panel;
    }

    public static JPanel createCard(String title, String subtitle) {
        JPanel card = new JPanel(new MigLayout("fillx, insets 0, gap 16", "[grow,fill]", "[][][grow,fill]"));
        card.setOpaque(true);
        card.setBackground(UIConstants.SURFACE);
        card.setBorder(ThemeUtil.createCardBorder());

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        titleLabel.setForeground(UIConstants.TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("<html>" + subtitle + "</html>");
        subtitleLabel.setForeground(UIConstants.TEXT_SECONDARY);

        card.add(titleLabel, "wrap");
        card.add(subtitleLabel, "wrap");
        return card;
    }

    public static JPanel createMetricCard(String title, JLabel valueLabel, JLabel detailLabel) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setOpaque(true);
        card.setBackground(UIConstants.SURFACE);
        card.setBorder(ThemeUtil.createCardBorder());

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(UIConstants.TEXT_SECONDARY);

        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 28f));
        valueLabel.setForeground(UIConstants.TEXT_PRIMARY);

        detailLabel.setForeground(UIConstants.TEXT_SECONDARY);

        JPanel textPanel = new JPanel(new MigLayout("fillx, insets 0, gap 4", "[grow,fill]", "[][][]"));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, "wrap");
        textPanel.add(valueLabel, "wrap");
        textPanel.add(detailLabel, "growx");

        JPanel accentBar = new JPanel();
        accentBar.setBackground(UIConstants.ACCENT_SOFT);
        accentBar.setPreferredSize(new Dimension(10, 0));

        card.add(accentBar, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(UIConstants.ACCENT);
        button.setForeground(UIConstants.SURFACE);
        button.setPreferredSize(UIConstants.BUTTON_SIZE);
        button.putClientProperty("JButton.buttonType", "roundRect");
        ThemeUtil.applyRoundedStyle(button, UIConstants.ARC_SMALL);
        return button;
    }

    public static JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setPreferredSize(UIConstants.BUTTON_SIZE);
        button.putClientProperty("JButton.buttonType", "roundRect");
        ThemeUtil.applyRoundedStyle(button, UIConstants.ARC_SMALL);
        return button;
    }

    public static JButton createDangerButton(String text) {
        JButton button = createSecondaryButton(text);
        button.setForeground(UIConstants.DANGER);
        return button;
    }

    public static JToggleButton createNavButton(String text) {
        JToggleButton button = new JToggleButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        button.setOpaque(true);
        button.setBackground(UIConstants.SIDEBAR_BACKGROUND);
        button.setForeground(UIConstants.TEXT_SECONDARY);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.putClientProperty("JButton.buttonType", "roundRect");
        ThemeUtil.applyRoundedStyle(button, UIConstants.ARC_SMALL);
        return button;
    }

    public static JTextField createSearchField(String placeholder) {
        JTextField field = new JTextField(22);
        styleInput(field);
        field.putClientProperty("JTextField.placeholderText", placeholder);
        return field;
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        styleInput(field);
        return field;
    }

    public static JTextArea createTextArea(int rows, int columns) {
        JTextArea area = new JTextArea(rows, columns);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(UIConstants.SURFACE);
        ThemeUtil.applyRoundedStyle(area, UIConstants.ARC_SMALL);
        return area;
    }

    public static void styleInput(JComponent component) {
        component.setPreferredSize(UIConstants.INPUT_SIZE);
        ThemeUtil.applyRoundedStyle(component, UIConstants.ARC_SMALL);
    }

    public static void styleCheckBox(JCheckBox checkBox) {
        checkBox.setOpaque(false);
        checkBox.setForeground(UIConstants.TEXT_SECONDARY);
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setPreferredSize(UIConstants.INPUT_SIZE);
        ThemeUtil.applyRoundedStyle(comboBox, UIConstants.ARC_SMALL);
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setPreferredSize(UIConstants.INPUT_SIZE);
        ThemeUtil.applyRoundedStyle(spinner, UIConstants.ARC_SMALL);
    }

    public static JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 13f));
        label.setForeground(UIConstants.TEXT_SECONDARY);
        return label;
    }

    public static JLabel createTagLabel(String text, Color background, Color foreground) {
        JLabel label = new JLabel(" " + text + " ");
        label.setOpaque(true);
        label.setBackground(background);
        label.setForeground(foreground);
        label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        ThemeUtil.applyRoundedStyle(label, UIConstants.ARC_SMALL);
        return label;
    }
}
