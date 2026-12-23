package com.example.data

import com.example.model.MathChapter
import com.example.model.PracticeQuestion
import com.example.model.QuestionLevel
import com.example.model.SpeedQuestion
import com.example.model.VisualizerKind

object CurriculumHk2Data {
    val chapters: List<MathChapter> = listOf(
        MathChapter(
            id = 6,
            romanNumeral = "Chương VI",
            semester = 2,
            title = "Phân số",
            subtitle = "Mở rộng phân số, quy đồng, so sánh, 4 phép tính và hai bài toán cơ bản về phân số",
            keyTopics = listOf("Phân số bằng nhau & Rút gọn", "4 phép tính phân số & Hỗn số", "Hai bài toán cơ bản về phân số"),
            coreTheory = listOf(
                "Phân số a/b với a, b ∈ ℤ, b ≠ 0. Hai phân số a/b = c/d khi a · d = b · c.",
                "Muốn rút gọn phân số về tối giản, chia cả tử và mẫu cho ƯCLN(|a|, |b|). Luôn đưa dấu âm lên tử số trước khi tính.",
                "Cộng/trừ: Quy đồng mẫu dương rồi cộng/trừ tử, giữ nguyên mẫu. Chia phân số: Nhân với phân số nghịch đảo.",
                "Hai bài toán cơ bản: (1) Tìm m/n của số a ⇒ tính a · (m/n). (2) Tìm số biết m/n của nó bằng b ⇒ tính b : (m/n)."
            ),
            memoryTricks = listOf(
                "Nhớ ngay không bao giờ nhầm Hai bài toán phân số: 'Tìm của số đã biết thì NHÂN, tìm số ban đầu chưa biết thì CHIA'.",
                "Luôn chuyển mẫu âm thành mẫu dương ngay bước đầu: 3/(−5) = −3/5."
            ),
            visualizerKind = VisualizerKind.FRACTION_BAR,
            videoSearchQuery = "Toan 6 Ket noi tri thuc Chuong 6 Phan so hai bai toan co ban ve phan so",
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "c6_q1", chapterId = 6, level = QuestionLevel.NHAN_BIET,
                    prompt = "Rút gọn phân số −18/24 về phân số tối giản ta được:",
                    options = listOf("−9/12", "−6/8", "−3/4", "3/4"),
                    correctIndex = 2,
                    explanation = "ƯCLN(18, 24) = 6 ⇒ chia cả tử và mẫu cho 6 được −3/4.",
                    skillTag = "Rút gọn phân số"
                ),
                PracticeQuestion(
                    id = "c6_q2", chapterId = 6, level = QuestionLevel.NHAN_BIET,
                    prompt = "Số nghịch đảo của phân số −5/7 là:",
                    options = listOf("5/7", "−7/5", "7/5", "−5/7"),
                    correctIndex = 1,
                    explanation = "Hai số nghịch đảo có tích bằng 1: (−5/7) · (−7/5) = 1. Nghịch đảo giữ nguyên dấu âm!",
                    skillTag = "Số nghịch đảo"
                ),
                PracticeQuestion(
                    id = "c6_q3", chapterId = 6, level = QuestionLevel.THONG_HIEU,
                    prompt = "Kết quả của phép tính −3/4 + 5/6 bằng:",
                    options = listOf("1/12", "2/10", "−1/12", "19/12"),
                    correctIndex = 0,
                    explanation = "Mẫu chung 12: −9/12 + 10/12 = 1/12.",
                    skillTag = "Cộng trừ phân số"
                ),
                PracticeQuestion(
                    id = "c6_q4", chapterId = 6, level = QuestionLevel.THONG_HIEU,
                    prompt = "Tìm 3/5 của 45 ta được kết quả là:",
                    options = listOf("15", "27", "75", "30"),
                    correctIndex = 1,
                    explanation = "Bài toán 1: 45 · (3/5) = 9 · 3 = 27.",
                    skillTag = "Bài toán 1 về phân số"
                ),
                PracticeQuestion(
                    id = "c6_q5", chapterId = 6, level = QuestionLevel.VAN_DUNG,
                    prompt = "Biết 2/7 số học sinh của lớp 6B là 12 bạn đạt danh hiệu Giỏi. Tổng số học sinh lớp 6B là:",
                    options = listOf("36 bạn", "40 bạn", "42 bạn", "48 bạn"),
                    correctIndex = 2,
                    explanation = "Bài toán 2: Tổng số học sinh = 12 : (2/7) = 12 · (7/2) = 42 bạn.",
                    skillTag = "Bài toán 2 về phân số"
                )
            ),
            speedQuestions = listOf(
                SpeedQuestion("Phân số 2/3 bằng phân số nào?", listOf("4/9", "6/9", "4/5", "3/2"), 1, "Nhân cả tử và mẫu với 3 được 6/9."),
                SpeedQuestion("Số đối của 3/5 là:", listOf("5/3", "−5/3", "−3/5", "0"), 2, "Số đối đổi dấu; đừng nhầm với nghịch đảo!"),
                SpeedQuestion("1/2 + 1/4 = ?", listOf("2/6", "3/4", "1/6", "2/4"), 1, "2/4 + 1/4 = 3/4."),
                SpeedQuestion("Hỗn số 2 1/3 viết thành phân số là:", listOf("5/3", "7/3", "6/3", "3/2"), 1, "(2 · 3 + 1)/3 = 7/3."),
                SpeedQuestion("(2/5) · (5/7) = ?", listOf("2/7", "7/12", "10/7", "2/35"), 0, "Rút gọn thừa số 5 ở tử và mẫu còn 2/7."),
                SpeedQuestion("1/3 : 2/3 = ?", listOf("2/9", "1/2", "2", "3/2"), 1, "(1/3) · (3/2) = 1/2."),
                SpeedQuestion("1/4 của 20 bằng:", listOf("4", "5", "80", "16"), 1, "20 · (1/4) = 5."),
                SpeedQuestion("Phân số nào lớn hơn: −1/2 hay −1/3?", listOf("−1/2", "−1/3", "Bằng nhau", "Không so được"), 1, "−3/6 < −2/6 nên −1/3 lớn hơn −1/2."),
                SpeedQuestion("Nghịch đảo của −4 là:", listOf("4", "1/4", "−1/4", "0"), 2, "(−4) · (−1/4) = 1."),
                SpeedQuestion("Biết 1/2 số đó là 9, số đó là:", listOf("4,5", "18", "11", "7"), 1, "9 : (1/2) = 18.")
            )
        ),
        MathChapter(
            id = 7,
            romanNumeral = "Chương VII",
            semester = 2,
            title = "Số thập phân",
            subtitle = "Tính toán với số thập phân âm/dương, làm tròn, ước lượng và bài toán tỉ số phần trăm",
            keyTopics = listOf("4 phép tính số thập phân", "Làm tròn & Ước lượng", "Tỉ số phần trăm & Giảm giá"),
            coreTheory = listOf(
                "Cộng, trừ, nhân, chia số thập phân âm áp dụng y hệt quy tắc dấu của số nguyên.",
                "Làm tròn số: Nhìn chữ số ngay bên phải hàng làm tròn — nếu < 5 thì giữ nguyên (bỏ phần sau), nếu ≥ 5 thì cộng thêm 1 vào hàng làm tròn.",
                "Tỉ số phần trăm của a và b là (a / b) · 100%.",
                "Giảm giá p%: Giá sau giảm = Giá gốc · (100% − p%)."
            ),
            memoryTricks = listOf(
                "Hàng phần mười = 1 chữ số sau dấu phẩy; Hàng phần trăm = 2 chữ số sau dấu phẩy.",
                "Áo giảm 20% nghĩa là em chỉ phải trả 80% giá gốc → nhân thẳng với 0,8 cực nhanh!"
            ),
            visualizerKind = VisualizerKind.FRACTION_BAR,
            videoSearchQuery = "Toan 6 Ket noi tri thuc Chuong 7 So thap phan lam tron ti so phan tram",
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "c7_q1", chapterId = 7, level = QuestionLevel.NHAN_BIET,
                    prompt = "Làm tròn số 12,468 đến hàng phần mười ta được:",
                    options = listOf("12,4", "12,5", "12,47", "12"),
                    correctIndex = 1,
                    explanation = "Chữ số ngay sau hàng phần mười là 6 ≥ 5 nên tăng 4 thành 5 ⇒ 12,5.",
                    skillTag = "Làm tròn số thập phân"
                ),
                PracticeQuestion(
                    id = "c7_q2", chapterId = 7, level = QuestionLevel.NHAN_BIET,
                    prompt = "Kết quả phép tính (−2,5) + 4,8 là:",
                    options = listOf("−7,3", "7,3", "2,3", "−2,3"),
                    correctIndex = 2,
                    explanation = "4,8 − 2,5 = 2,3 (mang dấu của 4,8 là dấu dương).",
                    skillTag = "Cộng trừ số thập phân"
                ),
                PracticeQuestion(
                    id = "c7_q3", chapterId = 7, level = QuestionLevel.THONG_HIEU,
                    prompt = "Giá trị của tích (−1,5) · (−4) là:",
                    options = listOf("−6", "6", "−0,6", "60"),
                    correctIndex = 1,
                    explanation = "Âm nhân âm ra dương: 1,5 · 4 = 6.",
                    skillTag = "Nhân số thập phân"
                ),
                PracticeQuestion(
                    id = "c7_q4", chapterId = 7, level = QuestionLevel.THONG_HIEU,
                    prompt = "Tỉ số phần trăm của 15 và 60 là:",
                    options = listOf("15%", "20%", "25%", "40%"),
                    correctIndex = 2,
                    explanation = "(15 : 60) · 100% = 0,25 · 100% = 25%.",
                    skillTag = "Tỉ số phần trăm"
                ),
                PracticeQuestion(
                    id = "c7_q5", chapterId = 7, level = QuestionLevel.VAN_DUNG,
                    prompt = "Một chiếc áo niêm yết giá 200 000 đồng, cửa hàng giảm giá 15%. Số tiền cần trả để mua chiếc áo là:",
                    options = listOf("170 000 đồng", "185 000 đồng", "160 000 đồng", "175 000 đồng"),
                    correctIndex = 0,
                    explanation = "Số tiền giảm: 200 000 · 15% = 30 000đ. Giá cần trả: 200 000 − 30 000 = 170 000 đồng.",
                    skillTag = "Bài toán giảm giá phần trăm"
                )
            ),
            speedQuestions = listOf(
                SpeedQuestion("0,5 viết dưới dạng phần trăm là:", listOf("5%", "50%", "0,5%", "500%"), 1, "0,5 · 100% = 50%."),
                SpeedQuestion("2,4 + 1,6 = ?", listOf("3,0", "4,0", "3,10", "4,1"), 1, "2,4 + 1,6 = 4."),
                SpeedQuestion("Làm tròn 7,32 đến hàng đơn vị:", listOf("7", "8", "7,3", "7,4"), 0, "Chữ số phần mười là 3 < 5 nên giữ nguyên 7."),
                SpeedQuestion("3,5 · 10 = ?", listOf("0,35", "35", "350", "3,50"), 1, "Nhân 10 dời dấu phẩy sang phải 1 chữ số."),
                SpeedQuestion("25% của 80 là:", listOf("15", "20", "25", "40"), 1, "25% = 1/4; 80 : 4 = 20."),
                SpeedQuestion("(−0,2) · 5 = ?", listOf("1", "−1", "−0,1", "−10"), 1, "Khác dấu ra âm: −(0,2 · 5) = −1."),
                SpeedQuestion("12,5 : 100 = ?", listOf("1,25", "0,125", "1250", "0,0125"), 1, "Chia 100 dời dấu phẩy sang trái 2 chữ số."),
                SpeedQuestion("3/4 viết thành số thập phân là:", listOf("0,34", "0,75", "0,25", "0,8"), 1, "3 : 4 = 0,75."),
                SpeedQuestion("Ước lượng tổng 19,8 + 30,1 khoảng:", listOf("40", "50", "60", "45"), 1, "19,8 ≈ 20 và 30,1 ≈ 30 ⇒ tổng khoảng 50."),
                SpeedQuestion("10% của 450 000đ là:", listOf("4 500đ", "45 000đ", "90 000đ", "450đ"), 1, "Chia 10 được 45 000đ.")
            )
        ),
        MathChapter(
            id = 8,
            romanNumeral = "Chương VIII",
            semester = 2,
            title = "Những hình học cơ bản",
            subtitle = "Điểm, đường thẳng, tia, đoạn thẳng, trung điểm của đoạn thẳng, góc và số đo góc",
            keyTopics = listOf("Điểm, Đường thẳng, Tia", "Đoạn thẳng & Trung điểm", "Góc & Số đo góc (nhọn, vuông, tù, bẹt)"),
            coreTheory = listOf(
                "Có một và chỉ một đường thẳng đi qua hai điểm phân biệt A và B.",
                "Nếu điểm M nằm giữa hai điểm A và B thì AM + MB = AB.",
                "Trung điểm M của đoạn thẳng AB là điểm nằm giữa A, B và cách đều A, B: MA = MB = AB / 2.",
                "Phân loại góc: Góc nhọn (0° < α < 90°), Góc vuông (90°), Góc tù (90° < α < 180°), Góc bẹt (180°)."
            ),
            memoryTricks = listOf(
                "Muốn chứng minh M là trung điểm AB: Phải có ĐỦ 2 gạch đầu dòng — (1) M nằm giữa A, B và (2) MA = MB.",
                "Trên cùng tia Ox, nếu OA < OB thì chắc chắn điểm A nằm giữa O và B ⇒ AB = OB − OA."
            ),
            visualizerKind = VisualizerKind.ANGLE_PROTRACTOR,
            videoSearchQuery = "Toan 6 Ket noi tri thuc Chuong 8 Nhung hinh hoc co ban trung diem doan thang goc",
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "c8_q1", chapterId = 8, level = QuestionLevel.NHAN_BIET,
                    prompt = "Qua hai điểm phân biệt A và B cho trước, ta vẽ được bao nhiêu đường thẳng?",
                    options = listOf("Không có", "Đúng 1 đường thẳng", "2 đường thẳng", "Vô số đường thẳng"),
                    correctIndex = 1,
                    explanation = "Tiên đề cơ bản: Có một và chỉ một đường thẳng đi qua hai điểm phân biệt.",
                    skillTag = "Điểm & Đường thẳng"
                ),
                PracticeQuestion(
                    id = "c8_q2", chapterId = 8, level = QuestionLevel.NHAN_BIET,
                    prompt = "Góc có số đo bằng 135° thuộc loại góc nào?",
                    options = listOf("Góc nhọn", "Góc vuông", "Góc tù", "Góc bẹt"),
                    correctIndex = 2,
                    explanation = "Vì 90° < 135° < 180° nên góc 135° là góc tù.",
                    skillTag = "Phân loại góc"
                ),
                PracticeQuestion(
                    id = "c8_q3", chapterId = 8, level = QuestionLevel.THONG_HIEU,
                    prompt = "Cho điểm M nằm giữa hai điểm A và B. Biết AM = 4 cm và AB = 10 cm, độ dài đoạn MB là:",
                    options = listOf("14 cm", "6 cm", "5 cm", "4 cm"),
                    correctIndex = 1,
                    explanation = "Vì M nằm giữa A và B nên AM + MB = AB ⇒ MB = 10 − 4 = 6 cm.",
                    skillTag = "Tính độ dài đoạn thẳng"
                ),
                PracticeQuestion(
                    id = "c8_q4", chapterId = 8, level = QuestionLevel.THONG_HIEU,
                    prompt = "I là trung điểm của đoạn thẳng CD dài 14 cm. Độ dài đoạn IC bằng:",
                    options = listOf("28 cm", "7 cm", "6 cm", "14 cm"),
                    correctIndex = 1,
                    explanation = "I là trung điểm CD nên IC = ID = CD / 2 = 14 / 2 = 7 cm.",
                    skillTag = "Trung điểm đoạn thẳng"
                ),
                PracticeQuestion(
                    id = "c8_q5", chapterId = 8, level = QuestionLevel.VAN_DUNG,
                    prompt = "Trên tia Ox lấy OA = 3 cm, OB = 9 cm. Gọi M là trung điểm đoạn AB. Độ dài đoạn OM bằng:",
                    options = listOf("3 cm", "4,5 cm", "6 cm", "7,5 cm"),
                    correctIndex = 2,
                    explanation = "Trên tia Ox có OA < OB (3 < 9) ⇒ A nằm giữa O, B ⇒ AB = 9 − 3 = 6 cm. M là trung điểm AB ⇒ AM = 3 cm ⇒ OM = OA + AM = 3 + 3 = 6 cm.",
                    skillTag = "Vận dụng trung điểm trên tia"
                )
            ),
            speedQuestions = listOf(
                SpeedQuestion("Góc vuông có số đo bằng:", listOf("45°", "60°", "90°", "180°"), 2, "Góc vuông luôn bằng 90°."),
                SpeedQuestion("Góc bẹt có số đo bằng:", listOf("90°", "120°", "180°", "360°"), 2, "Góc bẹt bằng 180°."),
                SpeedQuestion("Góc 75° là góc gì?", listOf("Góc nhọn", "Góc vuông", "Góc tù", "Góc bẹt"), 0, "0° < 75° < 90° là góc nhọn."),
                SpeedQuestion("Tia Ox có gốc là điểm nào?", listOf("Điểm x", "Điểm O", "Không có gốc", "Hai gốc"), 1, "Khi đọc tên tia, chữ cái đầu tiên luôn là điểm gốc."),
                SpeedQuestion("Hai đường thẳng song song có mấy điểm chung?", listOf("0", "1", "2", "Vô số"), 0, "Hai đường thẳng song song không có điểm chung nào."),
                SpeedQuestion("Trung điểm đoạn AB = 8 cm chia thành 2 đoạn dài:", listOf("2 cm", "4 cm", "16 cm", "6 cm"), 1, "8 : 2 = 4 cm."),
                SpeedQuestion("Lúc 3 giờ đúng, kim giờ và kim phút tạo góc:", listOf("60°", "90°", "120°", "180°"), 1, "3 giờ đúng tạo thành góc vuông 90°."),
                SpeedQuestion("Lúc 6 giờ đúng, kim giờ và kim phút tạo góc:", listOf("90°", "120°", "180°", "0°"), 2, "6 giờ đúng hai kim thẳng hàng ngược chiều tạo góc bẹt 180°."),
                SpeedQuestion("Góc 91° là góc gì?", listOf("Góc nhọn", "Góc vuông", "Góc tù", "Góc bẹt"), 2, "Vì 90° < 91° < 180° nên là góc tù."),
                SpeedQuestion("Hai tia đối nhau chung gốc và tạo thành:", listOf("Đoạn thẳng", "Đường thẳng", "Góc vuông", "Tam giác"), 1, "Hai tia đối nhau tạo thành một đường thẳng.")
            )
        ),
        MathChapter(
            id = 9,
            romanNumeral = "Chương IX",
            semester = 2,
            title = "Dữ liệu và xác suất thực nghiệm",
            subtitle = "Thu thập dữ liệu, bảng thống kê, biểu đồ tranh/cột/cột kép và xác suất thực nghiệm",
            keyTopics = listOf("Bảng thống kê & Biểu đồ cột", "Kết quả có thể & Sự kiện", "Xác suất thực nghiệm"),
            coreTheory = listOf(
                "Dữ liệu không hợp lý là dữ liệu sai quy tắc/ngoài phạm vi thực tế (ví dụ: chiều cao 500 cm, sĩ số lớp −2).",
                "Biểu đồ cột kép dùng để so sánh trực quan 2 nhóm dữ liệu theo cùng tiêu chí (ví dụ: Nam và Nữ qua các lớp).",
                "Xác suất thực nghiệm của sự kiện A trong n lần thực hiện thí nghiệm là: P = k / n (trong đó k là số lần sự kiện A xảy ra).",
                "Xác suất thực nghiệm luôn thỏa mãn 0 ≤ P ≤ 1."
            ),
            memoryTricks = listOf(
                "Công thức 1 dòng: Xác suất thực nghiệm = (Số lần xảy ra) : (Tổng số lần thử).",
                "Đọc biểu đồ tranh phải nhìn thật kỹ CHÚ THÍCH xem 1 hình vẽ ứng với mấy đơn vị (ví dụ 1 ngôi sao = 5 bạn)."
            ),
            visualizerKind = VisualizerKind.NONE,
            videoSearchQuery = "Toan 6 Ket noi tri thuc Chuong 9 Du lieu va xac suat thuc nghiem bieu do cot",
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "c9_q1", chapterId = 9, level = QuestionLevel.NHAN_BIET,
                    prompt = "Tung một đồng xu cân đối 20 lần thấy có 9 lần xuất hiện mặt Ngửa. Xác suất thực nghiệm xuất hiện mặt Ngửa là:",
                    options = listOf("9/11", "9/20", "11/20", "20/9"),
                    correctIndex = 1,
                    explanation = "Xác suất thực nghiệm = số lần xuất hiện mặt Ngửa / tổng số lần tung = 9/20 = 0,45.",
                    skillTag = "Xác suất thực nghiệm"
                ),
                PracticeQuestion(
                    id = "c9_q2", chapterId = 9, level = QuestionLevel.NHAN_BIET,
                    prompt = "Khi gieo một con xúc xắc 6 mặt (từ 1 đến 6 chấm), sự kiện 'Xuất hiện mặt 7 chấm' là:",
                    options = listOf("Sự kiện chắc chắn xảy ra", "Sự kiện có thể xảy ra", "Sự kiện không thể xảy ra", "Sự kiện có xác suất 1/6"),
                    correctIndex = 2,
                    explanation = "Xúc xắc chỉ có các mặt từ 1 đến 6 chấm nên không thể ra mặt 7 chấm.",
                    skillTag = "Nhận biết sự kiện"
                ),
                PracticeQuestion(
                    id = "c9_q3", chapterId = 9, level = QuestionLevel.THONG_HIEU,
                    prompt = "Khảo sát môn học yêu thích lớp 6C: Toán (14), Văn (8), Tiếng Anh (10), KHTN (8). Tỉ lệ học sinh thích môn Toán là:",
                    options = listOf("25%", "30%", "35%", "40%"),
                    correctIndex = 2,
                    explanation = "Tổng số học sinh: 14 + 8 + 10 + 8 = 40 bạn. Tỉ lệ thích Toán: (14 / 40) · 100% = 35%.",
                    skillTag = "Đọc & tính bảng thống kê"
                ),
                PracticeQuestion(
                    id = "c9_q4", chapterId = 9, level = QuestionLevel.THONG_HIEU,
                    prompt = "Trong hộp có 3 viên bi xanh và 2 viên bi đỏ kích thước giống hệt nhau. Lấy ngẫu nhiên 1 viên bi, tập hợp các kết quả có thể về màu sắc là:",
                    options = listOf("{Xanh; Đỏ}", "{3; 2}", "{Xanh; Đỏ; Vàng}", "{5}"),
                    correctIndex = 0,
                    explanation = "Chỉ có 2 màu bi trong hộp nên kết quả có thể là màu Xanh hoặc màu Đỏ.",
                    skillTag = "Kết quả có thể"
                ),
                PracticeQuestion(
                    id = "c9_q5", chapterId = 9, level = QuestionLevel.VAN_DUNG,
                    prompt = "Gieo xúc xắc 50 lần, thấy mặt có số chấm chẵn xuất hiện 27 lần. Xác suất thực nghiệm xuất hiện mặt có số chấm LẺ là:",
                    options = listOf("27/50", "23/50", "23/27", "1/2"),
                    correctIndex = 1,
                    explanation = "Số lần xuất hiện mặt lẻ là 50 − 27 = 23 lần ⇒ xác suất thực nghiệm là 23/50 = 0,46.",
                    skillTag = "Vận dụng xác suất thực nghiệm"
                )
            ),
            speedQuestions = listOf(
                SpeedQuestion("Xác suất thực nghiệm có thể lớn hơn 1 không?", listOf("Có", "Không bao giờ", "Đôi khi", "Khi n > 100"), 1, "Vì k ≤ n nên 0 ≤ k/n ≤ 1."),
                SpeedQuestion("Tung đồng xu 10 lần được 6 Sấp ⇒ XS thực nghiệm Sấp là:", listOf("0,4", "0,6", "0,5", "6"), 1, "6 / 10 = 0,6."),
                SpeedQuestion("Biểu đồ nào so sánh 2 nhóm Nam/Nữ rõ nhất?", listOf("Biểu đồ tranh", "Biểu đồ cột kép", "Bảng liệt kê", "Đoạn thẳng"), 1, "Biểu đồ cột kép đặt 2 cột cạnh nhau rất dễ so sánh."),
                SpeedQuestion("Gieo xúc xắc có bao nhiêu kết quả có thể?", listOf("2", "4", "6", "12"), 2, "6 kết quả: {1; 2; 3; 4; 5; 6}."),
                SpeedQuestion("1 biểu tượng = 4 HS, có 3,5 biểu tượng thì có mấy HS?", listOf("12", "14", "15", "16"), 1, "3,5 · 4 = 14 học sinh."),
                SpeedQuestion("Sự kiện 'Gieo xúc xắc ra số < 7' là:", listOf("Không thể", "Chắc chắn", "Khó xảy ra", "XS = 0"), 1, "Mọi mặt từ 1 đến 6 đều nhỏ hơn 7."),
                SpeedQuestion("Bắn cung 25 lần trúng hồng tâm 15 lần, XS trúng là:", listOf("3/5", "2/5", "3/2", "15/10"), 0, "15/25 = 3/5 = 0,6."),
                SpeedQuestion("Dữ liệu nào sau đây KHÔNG hợp lý cho tuổi học sinh lớp 6?", listOf("11", "12", "−11", "11 tuổi"), 2, "Tuổi không thể là số âm."),
                SpeedQuestion("Tổng XS thực nghiệm mặt Sấp và Ngửa bằng:", listOf("0", "0,5", "1", "2"), 2, "Tổng số lần Sấp + Ngửa = n ⇒ tổng XS = n/n = 1."),
                SpeedQuestion("Tung đồng xu 1 lần có mấy kết quả có thể?", listOf("1", "2", "3", "4"), 1, "2 kết quả: Sấp (S) hoặc Ngửa (N).")
            )
        )
    )
}
