# warehouse-stock

Quản lý tồn kho cho các kho hàng: nhập, xuất, điều chuyển và kiểm kê. Servlet 4 + MySQL 8, chạy trên Tomcat 9.

## Chạy cục bộ

```bash
docker compose up -d mysql
mvn package && cp target/warehouse-stock.war $CATALINA_HOME/webapps/
```

Biến môi trường: `STOCK_DB_URL`, `STOCK_DB_USER`, `STOCK_DB_PASSWORD`.
Máy in nhãn cấu hình trong `/etc/warehouse-stock/printers.properties`.
