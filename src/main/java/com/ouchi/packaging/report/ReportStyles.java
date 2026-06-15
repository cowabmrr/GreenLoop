package com.ouchi.packaging.report;

import com.ouchi.packaging.util.UIConstants;
import net.sf.dynamicreports.report.builder.style.PenBuilder;
import net.sf.dynamicreports.report.builder.style.StyleBuilder;
import net.sf.dynamicreports.report.constant.HorizontalAlignment;
import net.sf.dynamicreports.report.constant.VerticalAlignment;

import static net.sf.dynamicreports.report.builder.DynamicReports.stl;

public final class ReportStyles {
    public static final String MONEY_PATTERN = "#,##0.00";
    private static final PenBuilder BORDER_PEN = stl.pen1Point().setLineColor(UIConstants.BORDER);

    private ReportStyles() {
    }

    public static StyleBuilder baseStyle() {
        return stl.style()
                .setFontName("SansSerif")
                .setFontSize(10)
                .setPadding(6)
                .setForegroundColor(UIConstants.TEXT_PRIMARY);
    }

    public static StyleBuilder mutedTextStyle() {
        return stl.style(baseStyle())
                .setForegroundColor(UIConstants.TEXT_SECONDARY);
    }

    public static StyleBuilder companyNameStyle() {
        return stl.style(baseStyle())
                .bold()
                .setFontSize(22)
                .setForegroundColor(UIConstants.ACCENT);
    }

    public static StyleBuilder reportTitleStyle() {
        return stl.style(baseStyle())
                .bold()
                .setFontSize(18)
                .setForegroundColor(UIConstants.TEXT_PRIMARY);
    }

    public static StyleBuilder sectionTitleStyle() {
        return stl.style(baseStyle())
                .bold()
                .setFontSize(13)
                .setForegroundColor(UIConstants.TEXT_PRIMARY);
    }

    public static StyleBuilder metaLabelStyle() {
        return stl.style(baseStyle())
                .bold()
                .setForegroundColor(UIConstants.TEXT_SECONDARY);
    }

    public static StyleBuilder metaValueStyle() {
        return stl.style(baseStyle())
                .setForegroundColor(UIConstants.TEXT_PRIMARY);
    }

    public static StyleBuilder summaryCardStyle() {
        return stl.style(baseStyle())
                .bold()
                .setBackgroundColor(UIConstants.ACCENT_SOFT)
                .setBorder(BORDER_PEN)
                .setPadding(10)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);
    }

    public static StyleBuilder tableHeaderStyle() {
        return stl.style(baseStyle())
                .bold()
                .setBackgroundColor(UIConstants.ACCENT_SOFT)
                .setForegroundColor(UIConstants.ACCENT)
                .setBorder(BORDER_PEN)
                .setHorizontalAlignment(HorizontalAlignment.CENTER);
    }

    public static StyleBuilder tableCellStyle() {
        return stl.style(baseStyle())
                .setBorder(BORDER_PEN)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);
    }

    public static StyleBuilder centeredCellStyle() {
        return stl.style(tableCellStyle())
                .setHorizontalAlignment(HorizontalAlignment.CENTER);
    }

    public static StyleBuilder rightAlignedCellStyle() {
        return stl.style(tableCellStyle())
                .setHorizontalAlignment(HorizontalAlignment.RIGHT);
    }

    public static StyleBuilder footerStyle() {
        return stl.style(baseStyle())
                .setFontSize(9)
                .setForegroundColor(UIConstants.TEXT_SECONDARY);
    }

    public static StyleBuilder logoPlaceholderStyle() {
        return stl.style(baseStyle())
                .bold()
                .setForegroundColor(UIConstants.ACCENT)
                .setHorizontalAlignment(HorizontalAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setBorder(stl.pen1Point().setLineColor(UIConstants.ACCENT))
                .setPadding(12);
    }

    public static StyleBuilder accentDividerStyle() {
        return stl.style()
                .setTopBorder(stl.pen2Point().setLineColor(UIConstants.ACCENT));
    }

    public static StyleBuilder noteBoxStyle() {
        return stl.style(baseStyle())
                .setBorder(BORDER_PEN)
                .setBackgroundColor(UIConstants.SURFACE_MUTED)
                .setPadding(10);
    }
}
