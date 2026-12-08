# leave-portal

Cổng đăng ký và duyệt nghỉ phép cho nhân viên. Servlet 4 + PostgreSQL, triển khai trên Tomcat 9.

## Chạy cục bộ

```bash
docker compose up -d db
mvn package && cp target/leave-portal.war $CATALINA_HOME/webapps/
```

Cấu hình kết nối qua biến môi trường `LEAVE_DB_URL`, `LEAVE_DB_USER`, `LEAVE_DB_PASSWORD`.
