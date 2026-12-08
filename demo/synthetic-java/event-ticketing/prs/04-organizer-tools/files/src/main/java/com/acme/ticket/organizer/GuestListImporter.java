package com.acme.ticket.organizer;

import com.acme.ticket.db.Database;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class GuestListImporter {

    public int importGuests(long eventId, InputStream xml) throws IOException, SQLException {
        Document doc;
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setIgnoringComments(true);
            doc = dbf.newDocumentBuilder().parse(xml);
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Danh sách khách mời không đọc được", e);
        }
        NodeList guests = doc.getElementsByTagName("guest");
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO guest(event_id, full_name, email, company) VALUES (?, ?, ?, ?)")) {
            for (int i = 0; i < guests.getLength(); i++) {
                Element g = (Element) guests.item(i);
                ps.setLong(1, eventId);
                ps.setString(2, g.getAttribute("name"));
                ps.setString(3, g.getAttribute("email"));
                ps.setString(4, g.getAttribute("company"));
                ps.addBatch();
            }
            return ps.executeBatch().length;
        }
    }
}
