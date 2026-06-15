package com.ouchi.packaging.util;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Calendar;
import java.util.Date;

public final class UiUtil {
    private UiUtil() {
    }

    public static void applyGlobalStyles() {
        Font baseFont = UIManager.getFont("Label.font");
        if (baseFont != null) {
            UIManager.put("defaultFont", baseFont.deriveFont(Font.PLAIN, 13f));
        }
    }

    public static JButton createPrimaryButton(String text) {
        return ComponentFactory.createPrimaryButton(text);
    }

    public static DefaultTableModel createReadOnlyTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JSpinner createDateSpinner() {
        SpinnerDateModel model = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        spinner.setPreferredSize(new Dimension(160, 38));
        ComponentFactory.styleSpinner(spinner);
        return spinner;
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static void setPadding(JComponent component, int padding) {
        component.setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    public static void centerWindow(Component component) {
        if (component instanceof JFrame frame) {
            frame.setLocationRelativeTo(null);
        } else if (component instanceof JDialog dialog) {
            dialog.setLocationRelativeTo(null);
        }
    }
}
