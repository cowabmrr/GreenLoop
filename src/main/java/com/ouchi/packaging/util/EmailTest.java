package com.ouchi.packaging.util;

import com.ouchi.packaging.exception.AppException;

public final class EmailTest {
    private EmailTest() {
    }

    public static void main(String[] args) {
        ConfigUtil config = ConfigUtil.getInstance();
        String testRecipient = resolveRecipient(args, config);

        EmailUtil emailUtil = new EmailUtil();
        emailUtil.sendEmail(
                testRecipient,
                "PackFlow Operations SMTP Test",
                """
                        Hello,

                        This is a test email from PackFlow Operations.
                        Your Gmail SMTP configuration is working correctly.
                        """
        );

        System.out.println("Test email sent to " + testRecipient + ".");
    }

    private static String resolveRecipient(String[] args, ConfigUtil config) {
        if (args.length > 0 && args[0] != null && !args[0].isBlank()) {
            return args[0].trim();
        }

        String configuredRecipient = config.getOptional("test.mail.to", "TEST_EMAIL_TO", config.getOptional("smtp.from", "SMTP_FROM", ""));
        if (!configuredRecipient.isBlank()) {
            return configuredRecipient;
        }

        throw new AppException("Provide a test recipient as a command argument, TEST_EMAIL_TO environment variable, or smtp.from in application.properties.");
    }
}
