package com.ouchi.packaging;

import com.ouchi.packaging.ui.LoginFrame;
import com.ouchi.packaging.util.ThemeUtil;
import com.ouchi.packaging.util.UiUtil;
import com.ouchi.packaging.util.XmlProviderUtil;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        XmlProviderUtil.configureJaxpDefaults();
        ThemeUtil.installLightTheme();
        UiUtil.applyGlobalStyles();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
