package com.ouchi.packaging.util;

public final class XmlProviderUtil {
    private static final String DOCUMENT_BUILDER_FACTORY = "javax.xml.parsers.DocumentBuilderFactory";
    private static final String SAX_PARSER_FACTORY = "javax.xml.parsers.SAXParserFactory";
    private static final String TRANSFORMER_FACTORY = "javax.xml.transform.TransformerFactory";
    private static final String DEFAULT_DOCUMENT_BUILDER_FACTORY = "com.sun.org.apache.xerces.internal.jaxp.DocumentBuilderFactoryImpl";
    private static final String DEFAULT_SAX_PARSER_FACTORY = "com.sun.org.apache.xerces.internal.jaxp.SAXParserFactoryImpl";
    private static final String DEFAULT_TRANSFORMER_FACTORY = "com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl";

    private XmlProviderUtil() {
    }

    public static void configureJaxpDefaults() {
        installProvider(DOCUMENT_BUILDER_FACTORY, DEFAULT_DOCUMENT_BUILDER_FACTORY);
        installProvider(SAX_PARSER_FACTORY, DEFAULT_SAX_PARSER_FACTORY);
        installProvider(TRANSFORMER_FACTORY, DEFAULT_TRANSFORMER_FACTORY);
    }

    private static void installProvider(String key, String providerClass) {
        String current = System.getProperty(key);
        if (current == null || current.isBlank() || current.contains("xerces") || current.contains("xalan")) {
            System.setProperty(key, providerClass);
        }
    }
}
