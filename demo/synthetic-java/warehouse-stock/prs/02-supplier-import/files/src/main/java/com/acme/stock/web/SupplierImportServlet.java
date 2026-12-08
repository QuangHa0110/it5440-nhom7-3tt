package com.acme.stock.web;

import com.acme.stock.order.DraftOrderStore;
import com.acme.stock.supplier.ParserRegistry;
import com.acme.stock.supplier.PriceLine;
import com.acme.stock.supplier.PriceListParser;
import com.acme.stock.supplier.SupplierDao;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/purchasing/price-lists")
@MultipartConfig(maxFileSize = 10_485_760)
public class SupplierImportServlet extends HttpServlet {

    private final ParserRegistry registry = new ParserRegistry();
    private final SupplierDao suppliers = new SupplierDao();
    private final DraftOrderStore drafts = new DraftOrderStore();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!req.isUserInRole("purchasing")) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String supplierCode = req.getParameter("supplier");
        try {
            long supplierId = suppliers.findIdByCode(supplierCode)
                    .orElseThrow(() -> new IllegalArgumentException("Không có nhà cung cấp"));
            PriceListParser parser = req.getParameter("parserClass") != null
                    ? customParser(req)
                    : registry.forFormat(req.getParameter("format"));
            Part file = req.getPart("file");
            List<PriceLine> lines;
            try (InputStream in = file.getInputStream()) {
                lines = parser.parse(in);
            }
            suppliers.savePrices(supplierId, lines);
            drafts.saveSnapshot(supplierId, new ArrayList<>(lines));
            req.setAttribute("imported", lines.size());
            req.setAttribute("previous", suppliers.currentPrices(Long.toString(supplierId)));
        } catch (SQLException e) {
            throw new ServletException("Lưu bảng giá thất bại", e);
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/price-import-result.jsp").forward(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        DraftOrderStore.DraftOrder draft = null;
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("po_draft".equals(c.getName())) {
                    draft = drafts.decode(c.getValue());
                }
            }
        }
        req.setAttribute("draft", draft);
        req.getRequestDispatcher("/WEB-INF/views/purchase-order.jsp").forward(req, resp);
    }

    private PriceListParser customParser(HttpServletRequest req) throws ServletException {
        String parserClass = req.getParameter("parserClass");
        try {
            Class<?> type = Class.forName(parserClass);
            return (PriceListParser) type.getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException | NoSuchMethodException | InstantiationException
                | IllegalAccessException | InvocationTargetException | ClassCastException e) {
            throw new ServletException("Parser không hợp lệ: " + parserClass, e);
        }
    }
}
