# event-ticketing

Hệ thống bán vé sự kiện: trang mua vé, cổng check-in bằng mã QR và API cho đại lý bán lại.
Servlet 4 + MySQL 8, chạy trên Tomcat 9.

## Chạy cục bộ

```bash
docker compose up -d mysql
mvn package && cp target/event-ticketing.war $CATALINA_HOME/webapps/
```

Biến môi trường: `TICKET_DB_URL`, `TICKET_DB_USER`, `TICKET_DB_PASSWORD`.
