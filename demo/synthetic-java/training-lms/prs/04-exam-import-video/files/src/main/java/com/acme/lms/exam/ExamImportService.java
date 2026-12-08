package com.acme.lms.exam;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

@Service
public class ExamImportService {

    public List<Question> importUploaded(InputStream upload) throws IOException {
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser parser = factory.newSAXParser();
            QuestionHandler handler = new QuestionHandler();
            parser.parse(upload, handler);
            return handler.questions;
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Đề thi XML không hợp lệ", e);
        }
    }

    public List<Question> blankTemplate() throws IOException {
        try (InputStream in = ExamImportService.class.getResourceAsStream("/exam-template.xml")) {
            DocumentBuilderFactory templates = DocumentBuilderFactory.newInstance();
            Document doc = templates.newDocumentBuilder().parse(in);
            NodeList nodes = doc.getElementsByTagName("question");
            List<Question> out = new ArrayList<>();
            for (int i = 0; i < nodes.getLength(); i++) {
                Element q = (Element) nodes.item(i);
                out.add(new Question(q.getAttribute("type"), Integer.parseInt(q.getAttribute("points")),
                        q.getElementsByTagName("text").item(0).getTextContent(), List.of(), 0));
            }
            return out;
        } catch (ParserConfigurationException | SAXException e) {
            throw new IllegalStateException("Mẫu đề đóng gói bị hỏng", e);
        }
    }

    private static final class QuestionHandler extends DefaultHandler {
        private final List<Question> questions = new ArrayList<>();
        private final StringBuilder text = new StringBuilder();
        private final List<String> options = new ArrayList<>();
        private String type;
        private int points;
        private int correct;
        private String questionText;

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attrs) {
            text.setLength(0);
            if ("question".equals(qName)) {
                type = attrs.getValue("type");
                points = Integer.parseInt(attrs.getValue("points"));
                options.clear();
                correct = -1;
            } else if ("option".equals(qName) && "true".equals(attrs.getValue("correct"))) {
                correct = options.size();
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            text.append(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            switch (qName) {
                case "text" -> questionText = text.toString().trim();
                case "option" -> options.add(text.toString().trim());
                case "question" -> questions.add(new Question(type, points, questionText, List.copyOf(options), correct));
                default -> { }
            }
        }
    }
}
