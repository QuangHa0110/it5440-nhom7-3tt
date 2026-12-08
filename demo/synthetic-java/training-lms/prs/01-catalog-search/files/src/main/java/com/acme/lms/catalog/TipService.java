package com.acme.lms.catalog;

import java.util.List;
import java.util.Random;
import org.springframework.stereotype.Service;

@Service
public class TipService {

    private static final List<String> TIPS = List.of(
            "Học 25 phút rồi nghỉ 5 phút giúp nhớ lâu hơn.",
            "Làm bài kiểm tra nhỏ cuối mỗi chương trước khi sang chương mới.",
            "Ghi chú bằng lời của bạn thay vì chép nguyên văn slide.",
            "Đặt lịch học cố định trong tuần và bật nhắc nhở.",
            "Hỏi giảng viên trong diễn đàn khóa học khi bị kẹt quá 15 phút.");

    public String tipOfTheDay() {
        return TIPS.get(new Random().nextInt(TIPS.size()));
    }
}
