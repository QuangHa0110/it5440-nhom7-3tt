# invoice-billing

Dịch vụ lập hóa đơn và thu tiền cho khách hàng doanh nghiệp: tạo hóa đơn, gửi PDF qua email, nhận thanh toán
qua cổng thanh toán. Spring Boot 2.7, PostgreSQL.

## Chạy cục bộ

```bash
docker compose up -d postgres mailhog
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Biến môi trường chính: `BILLING_DB_URL`, `BILLING_DB_USER`, `BILLING_DB_PASSWORD`, `BILLING_PDF_DIR`.
