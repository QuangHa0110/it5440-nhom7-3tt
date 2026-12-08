package com.acme.stock.web;

import com.acme.stock.dao.StockDao;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/stock")
public class StockListServlet extends HttpServlet {

    private final StockDao dao = new StockDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String warehouse = (String) req.getSession().getAttribute("warehouse");
        if (warehouse == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chưa chọn kho làm việc");
            return;
        }
        try {
            req.setAttribute("items", dao.findByWarehouse(warehouse));
        } catch (SQLException e) {
            throw new ServletException("Không đọc được tồn kho", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/stock.jsp").forward(req, resp);
    }
}
