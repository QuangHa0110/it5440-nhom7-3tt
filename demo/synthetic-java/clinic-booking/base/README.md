# clinic-booking

Hệ thống đặt lịch khám cho chuỗi phòng khám: web cho lễ tân, API cho ứng dụng di động của bệnh nhân.
Spring Boot 2.7, PostgreSQL 15.

## Chạy cục bộ

```bash
docker compose up -d postgres
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Cấu hình kết nối CSDL ở `application.yml`, mật khẩu lấy từ biến môi trường `CLINIC_DB_PASSWORD`.
