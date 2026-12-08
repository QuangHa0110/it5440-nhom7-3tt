package com.acme.leave.admin;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class HolidayXmlParser {

    public record Holiday(LocalDate date, String name) {
    }

    public List<Holiday> parseUpload(InputStream upload) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            return read(builder.parse(upload));
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("File XML không hợp lệ", e);
        }
    }

    public List<Holiday> loadDefaults() throws IOException {
        try (InputStream in = HolidayXmlParser.class.getResourceAsStream("/holidays-default.xml")) {
            DocumentBuilderFactory defaults = DocumentBuilderFactory.newInstance();
            return read(defaults.newDocumentBuilder().parse(in));
        } catch (ParserConfigurationException | SAXException e) {
            throw new IllegalStateException("Lịch mặc định đóng gói bị hỏng", e);
        }
    }

    private static List<Holiday> read(Document doc) {
        NodeList nodes = doc.getElementsByTagName("holiday");
        List<Holiday> out = new ArrayList<>(nodes.getLength());
        for (int i = 0; i < nodes.getLength(); i++) {
            Element el = (Element) nodes.item(i);
            out.add(new Holiday(LocalDate.parse(el.getAttribute("date")), el.getAttribute("name")));
        }
        return out;
    }
}
