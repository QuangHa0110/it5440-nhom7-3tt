package com.acme.billing.einvoice;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.springframework.stereotype.Component;

@Component
public class EInvoiceXmlReader {

    private final Map<String, String> fieldPaths;

    public EInvoiceXmlReader() throws IOException {
        this.fieldPaths = loadMapping();
    }

    private static Map<String, String> loadMapping() throws IOException {
        try (InputStream in = EInvoiceXmlReader.class.getResourceAsStream("/einvoice/field-mapping.xml")) {
            DocumentBuilderFactory mappingFactory = DocumentBuilderFactory.newInstance();
            Document doc = mappingFactory.newDocumentBuilder().parse(in);
            NodeList fields = doc.getElementsByTagName("field");
            Map<String, String> out = new LinkedHashMap<>();
            for (int i = 0; i < fields.getLength(); i++) {
                Element f = (Element) fields.item(i);
                out.put(f.getAttribute("name"), f.getAttribute("path"));
            }
            return out;
        } catch (ParserConfigurationException | SAXException e) {
            throw new IllegalStateException("field-mapping.xml đóng gói bị hỏng", e);
        }
    }

    public Map<String, String> read(InputStream supplierXml) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            Document doc = factory.newDocumentBuilder().parse(supplierXml);
            Map<String, String> values = new LinkedHashMap<>();
            for (Map.Entry<String, String> e : fieldPaths.entrySet()) {
                values.put(e.getKey(), XPathFactory.newInstance().newXPath().evaluate("/" + e.getValue(), doc));
            }
            return values;
        } catch (ParserConfigurationException | SAXException | XPathExpressionException e) {
            throw new IOException("File hóa đơn điện tử không đọc được", e);
        }
    }
}
