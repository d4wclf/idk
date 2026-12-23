package com.example.data

import com.example.model.PracticeQuestion
import com.example.model.QuestionLevel
import com.example.model.VideoLessonTopic

object VideoTopicsData {
    val riskTags = listOf(
        "Tất cả dạng bài",
        "Tìm x lũy thừa",
        "Toán lời văn ƯCLN/BCNN",
        "Phá ngoặc số nguyên",
        "Hình có lối đi & lát gạch",
        "Trục & Tâm đối xứng",
        "Hai bài toán phân số",
        "Tỉ số phần trăm",
        "Trung điểm đoạn thẳng",
        "Xác suất thực nghiệm"
    )

    val topics: List<VideoLessonTopic> = listOf(
        VideoLessonTopic(
            id = "v_c1_luythua",
            semester = 1,
            chapterId = 1,
            title = "Thứ tự phép tính & Tìm x chứa lũy thừa",
            riskTag = "Tìm x lũy thừa",
            searchQuery = "Toan 6 Ket noi tri thuc Luy thua va thu tu thuc hien phep tinh tim x",
            keyNotes = listOf(
                "Luôn thực hiện: Lũy thừa → Nhân/Chia → Cộng/Trừ; ngoặc ( ) → [ ] → { }.",
                "Dạng aˣ = aᵐ (a > 1) ⇒ x = m; dạng xᵐ = bᵐ ⇒ x = b (với x ∈ ℕ).",
                "Tuyệt đối không lấy hiệu bên ngoài trừ hệ số đang nhân với ngoặc."
            ),
            quickQuiz = listOf(
                PracticeQuestion("vq1_1", 1, QuestionLevel.NHAN_BIET, "Tìm x ∈ ℕ biết 2ˣ = 32:", listOf("x = 4", "x = 5", "x = 6", "x = 16"), 1, "32 = 2⁵ ⇒ x = 5."),
                PracticeQuestion("vq1_2", 1, QuestionLevel.THONG_HIEU, "Tính giá trị 50 − 5 · 2³:", listOf("360", "10", "20", "40"), 1, "2³ = 8; 5 · 8 = 40; 50 − 40 = 10."),
                PracticeQuestion("vq1_3", 1, QuestionLevel.VAN_DUNG, "Tìm x ∈ ℕ biết (x − 1)³ = 27:", listOf("x = 3", "x = 4", "x = 10", "x = 28"), 1, "27 = 3³ ⇒ x − 1 = 3 ⇒ x = 4.")
            )
        ),
        VideoLessonTopic(
            id = "v_c2_ucln_bcnn",
            semester = 1,
            chapterId = 2,
            title = "Toán lời văn thực tế ƯCLN và BCNN",
            riskTag = "Toán lời văn ƯCLN/BCNN",
            searchQuery = "Toan 6 Ket noi tri thuc Bai toan thuc te UCLN BCNN thay Liem VietJack",
            keyNotes = listOf(
                "Đặt ẩn x rõ ràng kèm điều kiện x ∈ ℕ* và khoảng giá trị (nếu đề cho).",
                "Chia đều thành nhiều tổ/phần quà nhất ⇒ x = ƯCLN; xếp hàng vừa đủ/cùng trực nhật ⇒ x ∈ BC.",
                "Sau khi tìm được BCNN, liệt kê các bội của BCNN để chọn số thỏa mãn điều kiện đề bài."
            ),
            quickQuiz = listOf(
                PracticeQuestion("vq2_1", 2, QuestionLevel.NHAN_BIET, "An cứ 4 ngày trực một lần, Bình 6 ngày một lần. Hỏi ít nhất sau bao nhiêu ngày hai bạn lại cùng trực?", listOf("10 ngày", "12 ngày", "24 ngày", "2 ngày"), 1, "BCNN(4, 6) = 12 ngày."),
                PracticeQuestion("vq2_2", 2, QuestionLevel.THONG_HIEU, "Số học sinh khối 6 xếp hàng 10, 12, 15 đều vừa đủ và nằm trong khoảng 100 đến 150. Số học sinh là:", listOf("100", "120", "135", "150"), 1, "BCNN(10, 12, 15) = 60 ⇒ bội trong [100; 150] là 120."),
                PracticeQuestion("vq2_3", 2, QuestionLevel.VAN_DUNG, "Chia 24 nam và 36 nữ vào các nhóm nhiều nhất có số nam, nữ đều nhau. Mỗi nhóm có bao nhiêu bạn nam?", listOf("2 bạn", "3 bạn", "4 bạn", "12 bạn"), 0, "Số nhóm = ƯCLN(24, 36) = 12 nhóm ⇒ mỗi nhóm có 24 : 12 = 2 bạn nam.")
            )
        ),
        VideoLessonTopic(
            id = "v_c3_phangoac",
            semester = 1,
            chapterId = 3,
            title = "Quy tắc dấu ngoặc & Tính nhanh số nguyên",
            riskTag = "Phá ngoặc số nguyên",
            searchQuery = "Toan 6 Ket noi tri thuc Quy tac dau ngoac so nguyen tinh hop ly",
            keyNotes = listOf(
                "Trước ngoặc là dấu '+' → phá ngoặc GIỮ NGUYÊN dấu mọi số hạng bên trong.",
                "Trước ngoặc là dấu '−' → phá ngoặc ĐỔI DẤU tất cả '+' thành '−' và '−' thành '+'.",
                "Sau khi phá ngoặc, nhóm các cặp số đối nhau hoặc có tổng tròn chục/tròn trăm."
            ),
            quickQuiz = listOf(
                PracticeQuestion("vq3_1", 3, QuestionLevel.NHAN_BIET, "Phá ngoặc biểu thức 15 − (15 − 23) ta được:", listOf("15 − 15 − 23", "15 − 15 + 23", "15 + 15 − 23", "−23"), 1, "Đổi dấu cả 15 thành −15 và −23 thành +23 ⇒ kết quả = 23."),
                PracticeQuestion("vq3_2", 3, QuestionLevel.THONG_HIEU, "Tính nhanh (−47) + 125 + 47 − 25:", listOf("100", "150", "50", "−100"), 0, "[(−47) + 47] + (125 − 25) = 0 + 100 = 100."),
                PracticeQuestion("vq3_3", 3, QuestionLevel.VAN_DUNG, "Tính giá trị −(12 − 28) + (12 − 8):", listOf("20", "−20", "12", "36"), 0, "−12 + 28 + 12 − 8 = (−12 + 12) + (28 − 8) = 20.")
            )
        ),
        VideoLessonTopic(
            id = "v_c4_hinhphang",
            semester = 1,
            chapterId = 4,
            title = "Hình phẳng ghép, Bài toán lát gạch & Làm lối đi",
            riskTag = "Hình có lối đi & lát gạch",
            searchQuery = "Toan 6 Ket noi tri thuc Bai toan lat gach loi di dien tich hinh phang",
            keyNotes = listOf(
                "Cách 1: Chia hình phức tạp thành các hình chữ nhật/hình thang nhỏ rồi cộng diện tích.",
                "Cách 2: Lấy diện tích hình bao ngoài TRỪ đi diện tích phần khoét/lối đi.",
                "Kiểm tra kỹ đơn vị (m và cm) và đơn vị tiền (đồng/m² hay đồng/viên gạch)."
            ),
            quickQuiz = listOf(
                PracticeQuestion("vq4_1", 4, QuestionLevel.NHAN_BIET, "Vườn HCN 12 m × 8 m có lối đi rộng 2 m chạy dọc theo chiều rộng (dài 8 m). Diện tích lối đi là:", listOf("24 m²", "16 m²", "20 m²", "80 m²"), 1, "Lối đi là HCN 8 m × 2 m = 16 m²."),
                PracticeQuestion("vq4_2", 4, QuestionLevel.THONG_HIEU, "Trong bài trên, diện tích phần đất trồng cây còn lại là:", listOf("96 m²", "80 m²", "72 m²", "64 m²"), 1, "96 − 16 = 80 m²."),
                PracticeQuestion("vq4_3", 4, QuestionLevel.VAN_DUNG, "Nếu mỗi m² trồng cỏ tốn 50 000đ thì chi phí trồng cỏ cho 80 m² là:", listOf("400 000đ", "4 000 000đ", "40 000 000đ", "800 000đ"), 1, "80 · 50 000 = 4 000 000 đồng.")
            )
        ),
        VideoLessonTopic(
            id = "v_c5_doixung",
            semester = 1,
            chapterId = 5,
            title = "Phân biệt nhanh Trục đối xứng & Tâm đối xứng",
            riskTag = "Trục & Tâm đối xứng",
            searchQuery = "Toan 6 Ket noi tri thuc Truc doi xung tam doi xung hinh phang",
            keyNotes = listOf(
                "Trục đối xứng = đường gấp đôi trùng khít; Tâm đối xứng = điểm quay nửa vòng (180°) trùng khít.",
                "Nhớ 3 cặp bẫy kinh điển: HCN (2 trục, 1 tâm), Bình hành (0 trục, 1 tâm), Thang cân (1 trục, 0 tâm).",
                "Tam giác đều có 3 trục, 0 tâm; Hình vuông có 4 trục, 1 tâm; Lục giác đều có 6 trục, 1 tâm."
            ),
            quickQuiz = listOf(
                PracticeQuestion("vq5_1", 5, QuestionLevel.NHAN_BIET, "Hình nào có đúng 2 trục đối xứng và 1 tâm đối xứng?", listOf("Hình vuông", "Hình chữ nhật", "Tam giác đều", "Hình bình hành"), 1, "Hình chữ nhật (và hình thoi) có 2 trục và 1 tâm đối xứng."),
                PracticeQuestion("vq5_2", 5, QuestionLevel.THONG_HIEU, "Hình nào có tâm đối xứng nhưng KHÔNG có trục đối xứng?", listOf("Hình bình hành", "Hình thang cân", "Hình thoi", "Lục giác đều"), 0, "Hình bình hành tổng quát chỉ có tâm đối xứng."),
                PracticeQuestion("vq5_3", 5, QuestionLevel.VAN_DUNG, "Tổng số trục đối xứng của 1 hình vuông và 1 tam giác đều là:", listOf("5", "6", "7", "8"), 2, "4 + 3 = 7 trục đối xứng.")
            )
        ),
        VideoLessonTopic(
            id = "v_c6_phanso",
            semester = 2,
            chapterId = 6,
            title = "Hai bài toán cơ bản về phân số & Tính nhanh",
            riskTag = "Hai bài toán phân số",
            searchQuery = "Toan 6 Ket noi tri thuc Hai bai toan co ban ve phan so",
            keyNotes = listOf(
                "Bài toán 1: Tìm giá trị phân số m/n của số a ⇒ a · (m/n).",
                "Bài toán 2: Tìm một số biết m/n của số đó là b ⇒ b : (m/n).",
                "Trong bài toán nhiều ngày (ngày 1, ngày 2 đọc phần còn lại): luôn tính phân số chỉ PHẦN CÒN LẠI trước."
            ),
            quickQuiz = listOf(
                PracticeQuestion("vq6_1", 6, QuestionLevel.NHAN_BIET, "Tính 2/3 của 36:", listOf("18", "24", "54", "12"), 1, "36 · (2/3) = 24."),
                PracticeQuestion("vq6_2", 6, QuestionLevel.THONG_HIEU, "Tìm một số biết 3/4 của số đó là 18:", listOf("13,5", "24", "27", "21"), 1, "18 : (3/4) = 18 · (4/3) = 24."),
                PracticeQuestion("vq6_3", 6, QuestionLevel.VAN_DUNG, "An đọc 1/3 quyển sách ngày 1, còn lại 40 trang. Quyển sách có bao nhiêu trang?", listOf("60 trang", "80 trang", "120 trang", "50 trang"), 0, "Phân số còn lại = 1 − 1/3 = 2/3 ⇒ Tổng = 40 : (2/3) = 60 trang.")
            )
        ),
        VideoLessonTopic(
            id = "v_c7_phantram",
            semester = 2,
            chapterId = 7,
            title = "Số thập phân, Làm tròn & Tỉ số phần trăm thực tế",
            riskTag = "Tỉ số phần trăm",
            searchQuery = "Toan 6 Ket noi tri thuc Bai toan ti so phan tram so thap phan",
            keyNotes = listOf(
                "Muốn tìm p% của số a: tính a · (p / 100).",
                "Bài toán mua hàng giảm giá kép (giảm 10% rồi giảm tiếp 5% trên giá mới): KHÔNG được cộng thành giảm 15%!",
                "Kiểm tra chữ số làm tròn: hàng chục (10), hàng đơn vị (1), hàng phần mười (0,1), hàng phần trăm (0,01)."
            ),
            quickQuiz = listOf(
                PracticeQuestion("vq7_1", 7, QuestionLevel.NHAN_BIET, "Làm tròn 3,849 đến hàng phần trăm được:", listOf("3,8", "3,84", "3,85", "3,9"), 2, "Chữ số phần nghìn là 9 ≥ 5 ⇒ tăng 4 thành 5 ⇒ 3,85."),
                PracticeQuestion("vq7_2", 7, QuestionLevel.THONG_HIEU, "Gửi tiết kiệm 10 000 000đ lãi suất 6%/năm. Tiền lãi sau 1 năm là:", listOf("60 000đ", "600 000đ", "6 000 000đ", "106 000đ"), 1, "10 000 000 · 6% = 600 000 đồng."),
                PracticeQuestion("vq7_3", 7, QuestionLevel.VAN_DUNG, "Sản phẩm giá 500 000đ giảm 20% còn bao nhiêu?", listOf("400 000đ", "480 000đ", "350 000đ", "420 000đ"), 0, "500 000 · 80% = 400 000 đồng.")
            )
        ),
        VideoLessonTopic(
            id = "v_c8_trungdiem",
            semester = 2,
            chapterId = 8,
            title = "Đoạn thẳng, Trung điểm & Đọc số đo góc chuẩn",
            riskTag = "Trung điểm đoạn thẳng",
            searchQuery = "Toan 6 Ket noi tri thuc Trung diem doan thang goc va so do goc",
            keyNotes = listOf(
                "Trên tia Ox có OA < OB ⇒ A nằm giữa O và B ⇒ OA + AB = OB.",
                "Chứng minh M là trung điểm AB luôn viết đủ 2 ý: M nằm giữa A, B VÀ MA = MB.",
                "Khi đo góc bằng thước đo độ, đặt tâm thước trùng đỉnh góc và 1 cạnh góc đi qua vạch 0°."
            ),
            quickQuiz = listOf(
                PracticeQuestion("vq8_1", 8, QuestionLevel.NHAN_BIET, "M là trung điểm đoạn EF biết EM = 4,5 cm. Độ dài EF là:", listOf("2,25 cm", "9 cm", "8 cm", "4,5 cm"), 1, "EF = 2 · EM = 2 · 4,5 = 9 cm."),
                PracticeQuestion("vq8_2", 8, QuestionLevel.THONG_HIEU, "Trên tia Ox lấy OA = 5 cm, OB = 10 cm. Khẳng định đúng là:", listOf("O là trung điểm AB", "A là trung điểm OB", "B là trung điểm OA", "AB = 15 cm"), 1, "OA < OB nên A nằm giữa O, B; AB = 10 − 5 = 5 cm = OA ⇒ A là trung điểm OB."),
                PracticeQuestion("vq8_3", 8, QuestionLevel.VAN_DUNG, "Có 4 điểm thẳng hàng A, B, C, D theo thứ tự đó. Số đoạn thẳng tạo thành là:", listOf("3", "4", "6", "8"), 2, "C(4,2) = 4 · 3 / 2 = 6 đoạn thẳng (AB, AC, AD, BC, BD, CD).")
            )
        ),
        VideoLessonTopic(
            id = "v_c9_xacsuat",
            semester = 2,
            chapterId = 9,
            title = "Biểu đồ cột kép & Tính xác suất thực nghiệm",
            riskTag = "Xác suất thực nghiệm",
            searchQuery = "Toan 6 Ket noi tri thuc Bieu do cot kep xac suat thuc nghiem",
            keyNotes = listOf(
                "Luôn kiểm tra đơn vị trục dọc và chú thích màu sắc của biểu đồ cột kép trước khi đọc số.",
                "Xác suất thực nghiệm = (số lần sự kiện xuất hiện) : (tổng số lần thử), có thể viết dạng phân số tối giản hoặc số thập phân.",
                "Tỉ lệ phần trăm = Xác suất thực nghiệm × 100%."
            ),
            quickQuiz = listOf(
                PracticeQuestion("vq9_1", 9, QuestionLevel.NHAN_BIET, "Quay vòng quay 40 lần, kim dừng ở ô màu xanh 10 lần. XS thực nghiệm ô xanh là:", listOf("1/4", "1/3", "3/4", "4"), 0, "10 / 40 = 1/4 = 0,25."),
                PracticeQuestion("vq9_2", 9, QuestionLevel.THONG_HIEU, "Lớp 6A có 18 nam, 22 nữ. Tỉ lệ học sinh nam của lớp là:", listOf("40%", "45%", "50%", "55%"), 1, "Tổng 40 bạn; 18 / 40 = 0,45 = 45%."),
                PracticeQuestion("vq9_3", 9, QuestionLevel.VAN_DUNG, "Gieo xúc xắc 30 lần có 6 lần ra mặt 6 chấm. XS thực nghiệm KHÔNG ra mặt 6 chấm là:", listOf("1/5", "4/5", "5/6", "24/6"), 1, "Số lần không ra mặt 6 là 30 − 6 = 24 ⇒ 24/30 = 4/5 = 0,8.")
            )
        )
    )
}
