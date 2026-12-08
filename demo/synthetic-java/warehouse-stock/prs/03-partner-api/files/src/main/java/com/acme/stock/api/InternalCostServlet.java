package com.acme.stock.api;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Nguồn dữ liệu cho bảng báo cáo giá vốn chạy trên trình duyệt. Chỉ mở trong mạng văn phòng và VPN
 * (xem cấu hình RemoteAddrValve của context /internal), nên không yêu cầu đăng nhập.
 */
@WebServlet("/internal/cost-by-warehouse")
public class InternalCostServlet extends HttpServlet {

    private static final String COST_SQL =
            "SELECT s.warehouse_code, p.sku, p.name, s.quantity, p.unit_cost, s.quantity * p.unit_cost AS stock_value "
                    + "FROM stock s JOIN product p ON p.sku = s.sku ORDER BY s.warehouse_code, p.sku";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        allowBrowserTools(resp);
        resp.setContentType("application/json");
        try {
            StockJson.write(resp.getOutputStream(), StockJson.query(COST_SQL));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void allowBrowserTools(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET");
    }
}
