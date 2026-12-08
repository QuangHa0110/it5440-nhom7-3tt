package com.acme.billing.portal;

import com.acme.billing.model.Invoice;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import org.springframework.stereotype.Component;

@Component
public class InvoicePdfRenderer {

    public byte[] render(Invoice invoice) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document();
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("HÓA ĐƠN " + invoice.getNumber()));
        doc.add(new Paragraph("Khách hàng: " + invoice.getCustomerName() + " - MST " + invoice.getTaxCode()));
        doc.add(new Paragraph("Ngày phát hành: " + invoice.getIssuedAt() + "   Hạn thanh toán: " + invoice.getDueAt()));
        doc.add(new Paragraph("Số tiền: " + invoice.getAmount() + " " + invoice.getCurrency()));
        doc.close();
        return out.toByteArray();
    }
}
