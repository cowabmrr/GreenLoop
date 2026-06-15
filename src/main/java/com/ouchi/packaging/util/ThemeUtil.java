package com.ouchi.packaging.util;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Font;

public final class ThemeUtil {
    private ThemeUtil() {
    }

    public static void installLightTheme() {
        FlatLightLaf.setup();

        Font baseFont = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("defaultFont", baseFont);
        UIManager.put("Button.arc", UIConstants.ARC_SMALL);
        UIManager.put("Component.arc", UIConstants.ARC_MEDIUM);
        UIManager.put("TextComponent.arc", UIConstants.ARC_SMALL);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("TableHeader.height", 34);
        UIManager.put("Panel.background", UIConstants.APP_BACKGROUND);
        UIManager.put("TextField.background", UIConstants.SURFACE);
        UIManager.put("ComboBox.background", UIConstants.SURFACE);
        UIManager.put("Spinner.background", UIConstants.SURFACE);
        UIManager.put("Table.selectionBackground", UIConstants.ACCENT);
        UIManager.put("Table.selectionForeground", UIConstants.SURFACE);
        UIManager.put("Table.gridColor", UIConstants.BORDER);
        UIManager.put("Button.default.background", UIConstants.ACCENT);
        UIManager.put("Button.default.foreground", UIConstants.SURFACE);
        UIManager.put("Button.focusedBorderColor", UIConstants.ACCENT);
        UIManager.put("Component.focusColor", UIConstants.ACCENT);
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER, 1, true),
                BorderFactory.createEmptyBorder(UIConstants.CARD_PADDING, UIConstants.CARD_PADDING,
                        UIConstants.CARD_PADDING, UIConstants.CARD_PADDING)
        );
    }

    public static void applyRoundedStyle(JComponent component, int arc) {
        component.putClientProperty("FlatLaf.style", "arc:" + arc + ";focusWidth:1;innerFocusWidth:0");
    }
}
