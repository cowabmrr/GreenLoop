package com.ouchi.packaging.util;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

public final class TableStyler {
    private TableStyler() {
    }

    public static void style(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(false);
        table.setGridColor(UIConstants.BORDER);
        table.setSelectionBackground(UIConstants.ACCENT);
        table.setSelectionForeground(UIConstants.SURFACE);
        table.setAutoCreateRowSorter(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setIntercellSpacing(new java.awt.Dimension(0, 0));
        table.setBackground(UIConstants.SURFACE);
        table.setForeground(UIConstants.TEXT_PRIMARY);
        table.setOpaque(true);
        table.setRowMargin(0);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 13f));
        header.setBackground(UIConstants.SURFACE_MUTED);
        header.setForeground(UIConstants.TEXT_PRIMARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER));
        header.setDefaultRenderer(new HeaderRenderer());

        table.setDefaultRenderer(Object.class, createRenderer(SwingConstants.LEFT));
    }

    public static JScrollPane createScrollPane(JTable table) {
        style(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER, 1, true));
        scrollPane.getViewport().setBackground(UIConstants.SURFACE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        return scrollPane;
    }

    public static void alignRight(JTable table, int... columns) {
        DefaultTableCellRenderer renderer = createRenderer(SwingConstants.RIGHT);
        for (int column : columns) {
            table.getColumnModel().getColumn(column).setCellRenderer(renderer);
        }
    }

    public static void alignCenter(JTable table, int... columns) {
        DefaultTableCellRenderer renderer = createRenderer(SwingConstants.CENTER);
        for (int column : columns) {
            table.getColumnModel().getColumn(column).setCellRenderer(renderer);
        }
    }

    public static void setPreferredWidths(JTable table, int... widths) {
        int count = Math.min(table.getColumnModel().getColumnCount(), widths.length);
        for (int i = 0; i < count; i++) {
            TableColumn column = table.getColumnModel().getColumn(i);
            column.setPreferredWidth(widths[i]);
        }
    }

    public static Color mix(Color a, Color b) {
        return new Color(
                (a.getRed() + b.getRed()) / 2,
                (a.getGreen() + b.getGreen()) / 2,
                (a.getBlue() + b.getBlue()) / 2
        );
    }

    private static DefaultTableCellRenderer createRenderer(int alignment) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(alignment);
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!isSelected) {
                    label.setBackground(row % 2 == 0 ? UIConstants.SURFACE : UIConstants.SURFACE_MUTED);
                    label.setForeground(UIConstants.TEXT_PRIMARY);
                }
                return label;
            }
        };
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(SwingConstants.LEFT);
            label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            label.setBackground(UIConstants.SURFACE_MUTED);
            label.setForeground(UIConstants.TEXT_PRIMARY);
            return label;
        }
    }
}
