# training-lms

Hệ thống đào tạo nội bộ: danh mục khóa học, nộp bài tập, chấm điểm và cấp chứng chỉ.
Spring Boot 2.7, PostgreSQL, giao diện Thymeleaf.

## Chạy cục bộ

```bash
docker compose up -d postgres
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Thư mục lưu bài nộp cấu hình bằng `lms.storage.root` (mặc định `/srv/lms/uploads`).
