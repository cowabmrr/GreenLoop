package com.ouchi.packaging.report;

import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.util.XmlProviderUtil;
import net.sf.dynamicreports.jasper.builder.JasperReportBuilder;
import net.sf.dynamicreports.report.exception.DRException;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ReportExportUtil {
    private ReportExportUtil() {
    }

    public static Path chooseOrDefaultPdfFile(Component parent, String dialogTitle, String defaultFileName) {
        Path defaultDirectory = ensureReportsDirectory();
        JFileChooser chooser = new JFileChooser(defaultDirectory.toFile());
        chooser.setDialogTitle(dialogTitle);
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        chooser.setSelectedFile(defaultDirectory.resolve(ensurePdfExtension(defaultFileName)).toFile());

        int result = chooser.showSaveDialog(parent);
        if (result == JFileChooser.APPROVE_OPTION) {
            return normalizePdfPath(chooser.getSelectedFile().toPath());
        }
        return defaultDirectory.resolve(ensurePdfExtension(defaultFileName));
    }

    public static Path resolveOutputPath(Path targetFile, String defaultFileName) {
        if (targetFile != null) {
            return normalizePdfPath(targetFile);
        }
        return ensureReportsDirectory().resolve(ensurePdfExtension(defaultFileName));
    }

    public static Path exportPdf(JasperReportBuilder reportBuilder, Path targetFile) {
        XmlProviderUtil.configureJaxpDefaults();
        Path normalized = normalizePdfPath(targetFile);
        try {
            Files.createDirectories(normalized.getParent());
        } catch (IOException ex) {
            throw new AppException("Failed to prepare the PDF output folder.", ex);
        }
        try (OutputStream outputStream = Files.newOutputStream(normalized)) {
            reportBuilder.toPdf(outputStream);
            return normalized.toAbsolutePath();
        } catch (IOException ex) {
            throw new AppException("Failed to prepare the PDF output folder.", ex);
        } catch (DRException ex) {
            throw new AppException("Failed to generate the PDF report.", ex);
        }
    }

    public static Path ensureReportsDirectory() {
        Path reportsDirectory = Paths.get("reports");
        try {
            Files.createDirectories(reportsDirectory);
            return reportsDirectory.toAbsolutePath();
        } catch (IOException ex) {
            throw new AppException("Failed to create the reports directory.", ex);
        }
    }

    private static Path normalizePdfPath(Path path) {
        Path normalized = path.toAbsolutePath().normalize();
        Path parent = normalized.getParent();
        if (parent == null) {
            parent = ensureReportsDirectory();
            normalized = parent.resolve(normalized.getFileName());
        }
        String fileName = normalized.getFileName().toString();
        if (!fileName.toLowerCase().endsWith(".pdf")) {
            normalized = parent.resolve(fileName + ".pdf");
        }
        return normalized;
    }

    private static String ensurePdfExtension(String fileName) {
        return fileName.toLowerCase().endsWith(".pdf") ? fileName : fileName + ".pdf";
    }
}
