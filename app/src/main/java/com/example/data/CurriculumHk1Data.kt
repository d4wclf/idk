package com.example.data

import com.example.model.MathChapter
import com.example.model.PracticeQuestion
import com.example.model.QuestionLevel
import com.example.model.SpeedQuestion
import com.example.model.VisualizerKind

object CurriculumHk1Data {
    val chapters: List<MathChapter> = listOf(
        MathChapter(
            id = 1,
            romanNumeral = "Chương I",
            semester = 1,
            title = "Tập hợp các số tự nhiên",
            subtitle = "Tập hợp, ghi số tự nhiên, lũy thừa với số mũ tự nhiên và thứ tự phép tính",
            keyTopics = listOf("Tập hợp & phần tử (∈, ∉)", "Lũy thừa aⁿ", "Thứ tự thực hiện phép tính"),
            coreTheory = listOf(
                "Tập hợp số tự nhiên: ℕ = {0; 1; 2; 3; ...} và ℕ* = {1; 2; 3; ...}.",
                "Lũy thừa bậc n của a: aⁿ = a · a · ... · a (n thừa số a). Quy ước: a¹ = a, a⁰ = 1 (a ≠ 0).",
                "Nhân hai lũy thừa cùng cơ số: aᵐ · aⁿ = aᵐ⁺ⁿ. Chia hai lũy thừa cùng cơ số: aᵐ : aⁿ = aᵐ⁻ⁿ (a ≠ 0, m ≥ n).",
                "Thứ tự tính: Không ngoặc → Lũy thừa → Nhân, chia → Cộng, trừ. Có ngoặc → ( ) → [ ] → { }."
            ),
            memoryTricks = listOf(
                "Mẹo lũy thừa: 'Nhân thì cộng mũ, Chia thì trừ mũ' — đừng bao giờ nhân hai số mũ với nhau!",
                "Tránh bẫy 35 − 5 · (x − 2): Tuyệt đối KHÔNG lấy 35 − 5 = 30 trước, vì 5 đang 'ôm chặt' ngoặc bằng phép nhân!"
            ),
            visualizerKind = VisualizerKind.NONE,
            videoSearchQuery = "Toan 6 Ket noi tri thuc Chuong 1 Tap hop cac so tu nhien luy thua thu tu phep tinh",
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "c1_q1", chapterId = 1, level = QuestionLevel.NHAN_BIET,
                    prompt = "Cho tập hợp A = {x ∈ ℕ | 3 < x ≤ 7}. Cách viết liệt kê đúng của tập hợp A là:",
                    options = listOf("A = {3; 4; 5; 6; 7}", "A = {4; 5; 6; 7}", "A = {4; 5; 6}", "A = {3; 4; 5; 6}"),
                    correctIndex = 1,
                    explanation = "Vì 3 < x ≤ 7 và x ∈ ℕ nên x không lấy 3 nhưng lấy 7: A = {4; 5; 6; 7}.",
                    skillTag = "Tập hợp số tự nhiên"
                ),
                PracticeQuestion(
                    id = "c1_q2", chapterId = 1, level = QuestionLevel.NHAN_BIET,
                    prompt = "Giá trị của lũy thừa 2⁴ bằng bao nhiêu?",
                    options = listOf("8", "12", "16", "24"),
                    correctIndex = 2,
                    explanation = "2⁴ = 2 · 2 · 2 · 2 = 16 (tránh nhầm lấy 2 · 4 = 8).",
                    skillTag = "Lũy thừa số mũ tự nhiên"
                ),
                PracticeQuestion(
                    id = "c1_q3", chapterId = 1, level = QuestionLevel.THONG_HIEU,
                    prompt = "Kết quả của phép tính 35 − 5 · (7 − 4) là:",
                    options = listOf("90", "20", "15", "25"),
                    correctIndex = 1,
                    explanation = "Tính trong ngoặc trước: 7 − 4 = 3; nhân trước trừ sau: 35 − 5 · 3 = 35 − 15 = 20.",
                    skillTag = "Thứ tự thực hiện phép tính"
                ),
                PracticeQuestion(
                    id = "c1_q4", chapterId = 1, level = QuestionLevel.THONG_HIEU,
                    prompt = "Rút gọn biểu thức 3² · 3⁴ : 3³ ta được kết quả là:",
                    options = listOf("3³ = 27", "3² = 9", "3⁵ = 243", "3⁹"),
                    correctIndex = 0,
                    explanation = "3² · 3⁴ : 3³ = 3^(2 + 4 − 3) = 3³ = 27.",
                    skillTag = "Nhân chia lũy thừa cùng cơ số"
                ),
                PracticeQuestion(
                    id = "c1_q5", chapterId = 1, level = QuestionLevel.VAN_DUNG,
                    prompt = "Tìm số tự nhiên x biết: 2 · (x − 3) + 5 = 19",
                    options = listOf("x = 7", "x = 8", "x = 10", "x = 12"),
                    correctIndex = 2,
                    explanation = "2 · (x − 3) = 19 − 5 = 14 ⇒ x − 3 = 14 : 2 = 7 ⇒ x = 7 + 3 = 10.",
                    skillTag = "Tìm x số tự nhiên"
                )
            ),
            speedQuestions = listOf(
                SpeedQuestion("3⁰ bằng bao nhiêu?", listOf("0", "1", "3", "30"), 1, "Mọi số khác 0 mũ 0 đều bằng 1."),
                SpeedQuestion("5² bằng bao nhiêu?", listOf("10", "20", "25", "52"), 2, "5² = 5 · 5 = 25."),
                SpeedQuestion("Số 0 có thuộc tập ℕ* không?", listOf("Có", "Không", "Tùy bài", "Chỉ khi chẵn"), 1, "ℕ* = {1; 2; 3; ...} không chứa số 0."),
                SpeedQuestion("2³ · 2² = ?", listOf("2⁵", "2⁶", "4⁵", "4⁶"), 0, "Giữ nguyên cơ số 2, cộng mũ: 3 + 2 = 5."),
                SpeedQuestion("10 − 2 · 3 = ?", listOf("24", "4", "16", "5"), 1, "Nhân trước: 2 · 3 = 6; 10 − 6 = 4."),
                SpeedQuestion("7⁵ : 7² = ?", listOf("7³", "7⁷", "1³", "7¹⁰"), 0, "Chia cùng cơ số thì trừ số mũ: 5 − 2 = 3."),
                SpeedQuestion("Số La Mã XIV là số mấy?", listOf("16", "14", "15", "19"), 1, "X = 10, IV = 4 ⇒ XIV = 14."),
                SpeedQuestion("3³ bằng bao nhiêu?", listOf("9", "18", "27", "81"), 2, "3³ = 3 · 3 · 3 = 27."),
                SpeedQuestion("4 + 6 : 2 = ?", listOf("5", "7", "8", "10"), 1, "Chia trước: 6 : 2 = 3; 4 + 3 = 7."),
                SpeedQuestion("Tập hợp rỗng có mấy phần tử?", listOf("0", "1", "Vô số", "2"), 0, "Tập rỗng ∅ không có phần tử nào.")
            )
        ),
        MathChapter(
            id = 2,
            romanNumeral = "Chương II",
            semester = 1,
            title = "Tính chia hết trong tập hợp số tự nhiên",
            subtitle = "Dấu hiệu chia hết 2, 3, 5, 9; số nguyên tố; ƯCLN và BCNN trong bài toán thực tế",
            keyTopics = listOf("Dấu hiệu chia hết 2, 3, 5, 9", "Số nguyên tố & Hợp số", "ƯCLN & BCNN thực tế"),
            coreTheory = listOf(
                "Chia hết cho 2 (tận cùng 0, 2, 4, 6, 8); cho 5 (tận cùng 0, 5); cho 3 hoặc 9 (tổng các chữ số chia hết cho 3 hoặc 9).",
                "Số nguyên tố là số tự nhiên lớn hơn 1, chỉ có đúng 2 ước là 1 và chính nó (2, 3, 5, 7, 11, 13, ...). Số 0 và 1 không là số nguyên tố cũng không là hợp số.",
                "Tìm ƯCLN: Phân tích ra thừa số nguyên tố → chọn thừa số CHUNG → lấy số mũ NHỎ NHẤT.",
                "Tìm BCNN: Phân tích ra thừa số nguyên tố → chọn thừa số CHUNG và RIÊNG → lấy số mũ LỚN NHẤT."
            ),
            memoryTricks = listOf(
                "Câu thần chú siêu dễ nhớ: 'ƯCLN = Chung + Nhỏ'; 'BCNN = Chung Riêng + Lớn'.",
                "Đọc bài toán lời văn: Thấy 'chia đều thành nhiều phần nhất' ⇒ ƯCLN; thấy 'xếp hàng vừa đủ / cùng gặp nhau lần tiếp theo' ⇒ BCNN."
            ),
            visualizerKind = VisualizerKind.NONE,
            videoSearchQuery = "Toan 6 Ket noi tri thuc Chuong 2 Tinh chia het UCLN BCNN so nguyen to",
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "c2_q1", chapterId = 2, level = QuestionLevel.NHAN_BIET,
                    prompt = "Trong các số sau, số nào chia hết cho cả 2, 3, 5 và 9?",
                    options = listOf("150", "270", "315", "420"),
                    correctIndex = 1,
                    explanation = "270 tận cùng là 0 nên chia hết cho 2 và 5; tổng chữ số 2 + 7 + 0 = 9 chia hết cho 3 và 9.",
                    skillTag = "Dấu hiệu chia hết"
                ),
                PracticeQuestion(
                    id = "c2_q2", chapterId = 2, level = QuestionLevel.NHAN_BIET,
                    prompt = "Khẳng định nào sau đây là ĐÚNG về số nguyên tố?",
                    options = listOf("Số 1 là số nguyên tố nhỏ nhất", "Mọi số nguyên tố đều là số lẻ", "Số 2 là số nguyên tố chẵn duy nhất", "Số 9 là số nguyên tố"),
                    correctIndex = 2,
                    explanation = "Số 2 chỉ có hai ước là 1 và 2 nên là số nguyên tố chẵn duy nhất. Số 1 không phải số nguyên tố.",
                    skillTag = "Số nguyên tố & Hợp số"
                ),
                PracticeQuestion(
                    id = "c2_q3", chapterId = 2, level = QuestionLevel.THONG_HIEU,
                    prompt = "ƯCLN(36, 48) bằng bao nhiêu?",
                    options = listOf("6", "12", "18", "24"),
                    correctIndex = 1,
                    explanation = "36 = 2² · 3² và 48 = 2⁴ · 3 ⇒ ƯCLN(36, 48) = 2² · 3 = 12.",
                    skillTag = "Tìm ƯCLN"
                ),
                PracticeQuestion(
                    id = "c2_q4", chapterId = 2, level = QuestionLevel.THONG_HIEU,
                    prompt = "BCNN(12, 18) bằng bao nhiêu?",
                    options = listOf("24", "36", "54", "72"),
                    correctIndex = 1,
                    explanation = "12 = 2² · 3 và 18 = 2 · 3² ⇒ BCNN(12, 18) = 2² · 3² = 36.",
                    skillTag = "Tìm BCNN"
                ),
                PracticeQuestion(
                    id = "c2_q5", chapterId = 2, level = QuestionLevel.VAN_DUNG,
                    prompt = "Lớp 6A có 48 bút bi và 36 quyển vở. Muốn chia đều vào các phần thưởng sao cho số phần thưởng là nhiều nhất, có thể chia được bao nhiêu phần thưởng?",
                    options = listOf("6 phần thưởng", "8 phần thưởng", "12 phần thưởng", "16 phần thưởng"),
                    correctIndex = 2,
                    explanation = "Số phần thưởng nhiều nhất chính là ƯCLN(48, 36) = 12 phần thưởng (mỗi phần 4 bút và 3 vở).",
                    skillTag = "Bài toán thực tế ƯCLN"
                )
            ),
            speedQuestions = listOf(
                SpeedQuestion("Số 1 có phải số nguyên tố không?", listOf("Có", "Không", "Là hợp số", "Vừa là cả hai"), 1, "Số 1 không phải số nguyên tố, cũng không phải hợp số."),
                SpeedQuestion("123 có chia hết cho 3 không?", listOf("Có", "Không", "Chỉ chia hết 9", "Dư 2"), 0, "Tổng chữ số 1 + 2 + 3 = 6 chia hết cho 3."),
                SpeedQuestion("ƯCLN(8, 12) = ?", listOf("2", "4", "6", "24"), 1, "8 = 2³, 12 = 2² · 3 ⇒ ƯCLN = 4."),
                SpeedQuestion("BCNN(4, 6) = ?", listOf("12", "24", "2", "10"), 0, "4 = 2², 6 = 2 · 3 ⇒ BCNN = 12."),
                SpeedQuestion("Số nào sau đây là hợp số?", listOf("7", "11", "15", "19"), 2, "15 = 3 · 5 có hơn 2 ước nên là hợp số."),
                SpeedQuestion("Phân tích 20 ra thừa số nguyên tố:", listOf("4 · 5", "2² · 5", "2 · 10", "2 · 5²"), 1, "20 = 4 · 5 = 2² · 5."),
                SpeedQuestion("Số chia hết cho 5 có tận cùng là:", listOf("0 hoặc 2", "0 hoặc 5", "5 hoặc 9", "Chỉ 5"), 1, "Dấu hiệu chia hết cho 5: tận cùng 0 hoặc 5."),
                SpeedQuestion("ƯCLN(7, 13) bằng bao nhiêu?", listOf("1", "7", "13", "91"), 0, "7 và 13 nguyên tố cùng nhau nên ƯCLN = 1."),
                SpeedQuestion("Số 17 là số nguyên tố hay hợp số?", listOf("Số nguyên tố", "Hợp số", "Không thuộc cả hai", "Số chẵn"), 0, "17 chỉ chia hết cho 1 và 17."),
                SpeedQuestion("BCNN(5, 15) = ?", listOf("5", "15", "30", "75"), 1, "Vì 15 chia hết cho 5 nên BCNN(5, 15) = 15.")
            )
        ),
        MathChapter(
            id = 3,
            romanNumeral = "Chương III",
            semester = 1,
            title = "Số nguyên",
            subtitle = "Trục số nguyên, cộng trừ nhân chia số nguyên, quy tắc dấu ngoặc và tìm x",
            keyTopics = listOf("Tập hợp ℤ & Trục số", "4 phép tính số nguyên", "Quy tắc dấu ngoặc"),
            coreTheory = listOf(
                "Tập hợp số nguyên ℤ = {...; −3; −2; −1; 0; 1; 2; 3; ...}. Trên trục số nằm ngang, số nhỏ nằm bên trái số lớn.",
                "Cộng hai số nguyên khác dấu: Lấy số lớn trừ số bé (bỏ dấu), đặt dấu của số có phần tự nhiên lớn hơn.",
                "Phép trừ: a − b = a + (−b). Nhân/chia hai số cùng dấu cho kết quả DƯƠNG (+), khác dấu cho kết quả ÂM (−).",
                "Quy tắc dấu ngoặc: Bỏ ngoặc có dấu '+' đằng trước → GIỮ NGUYÊN dấu; có dấu '−' đằng trước → ĐỔI DẤU mọi số hạng trong ngoặc."
            ),
            memoryTricks = listOf(
                "Nhớ phép nhân/chia dấu: 'Cùng dấu ra DƯƠNG, Khác dấu ra ÂM' ((−)·(−) = (+), (+)·(−) = (−)).",
                "Mẹo trục số: Cộng số dương → bước sang PHẢI; cộng số âm → lùi sang TRÁI."
            ),
            visualizerKind = VisualizerKind.NUMBER_LINE,
            videoSearchQuery = "Toan 6 Ket noi tri thuc Chuong 3 So nguyen quy tac dau ngoac cong tru nhan chia",
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "c3_q1", chapterId = 3, level = QuestionLevel.NHAN_BIET,
                    prompt = "Số đối của số nguyên −15 là:",
                    options = listOf("−15", "0", "15", "1/15"),
                    correctIndex = 2,
                    explanation = "Hai số đối nhau có tổng bằng 0: (−15) + 15 = 0, nên số đối của −15 là 15.",
                    skillTag = "Số đối & Tập hợp ℤ"
                ),
                PracticeQuestion(
                    id = "c3_q2", chapterId = 3, level = QuestionLevel.NHAN_BIET,
                    prompt = "Kết quả của phép tính (−12) + 7 là:",
                    options = listOf("−19", "−5", "5", "19"),
                    correctIndex = 1,
                    explanation = "Hai số khác dấu: 12 − 7 = 5, lấy dấu của −12 nên kết quả là −5.",
                    skillTag = "Cộng số nguyên"
                ),
                PracticeQuestion(
                    id = "c3_q3", chapterId = 3, level = QuestionLevel.THONG_HIEU,
                    prompt = "Áp dụng quy tắc dấu ngoặc, tính 25 − (15 − 18):",
                    options = listOf("−8", "8", "22", "28"),
                    correctIndex = 3,
                    explanation = "Bỏ ngoặc có dấu trừ đằng trước phải đổi dấu: 25 − 15 + 18 = 10 + 18 = 28.",
                    skillTag = "Quy tắc dấu ngoặc"
                ),
                PracticeQuestion(
                    id = "c3_q4", chapterId = 3, level = QuestionLevel.THONG_HIEU,
                    prompt = "Tính hợp lý tích (−4) · 17 · (−25) ta được:",
                    options = listOf("−1700", "1700", "−170", "170"),
                    correctIndex = 1,
                    explanation = "Nhóm [(−4) · (−25)] · 17 = 100 · 17 = 1700 (âm nhân âm thành dương).",
                    skillTag = "Nhân số nguyên hợp lý"
                ),
                PracticeQuestion(
                    id = "c3_q5", chapterId = 3, level = QuestionLevel.VAN_DUNG,
                    prompt = "Tìm số nguyên x biết: 3 · x − (−7) = −14",
                    options = listOf("x = −7", "x = 7", "x = −3", "x = −21"),
                    correctIndex = 0,
                    explanation = "3x + 7 = −14 ⇒ 3x = −14 − 7 = −21 ⇒ x = (−21) : 3 = −7.",
                    skillTag = "Tìm x số nguyên"
                )
            ),
            speedQuestions = listOf(
                SpeedQuestion("(−3) + (−5) = ?", listOf("−8", "8", "−2", "2"), 0, "Cộng hai số âm: cộng phần tự nhiên và đặt dấu âm."),
                SpeedQuestion("(−6) · (−4) = ?", listOf("−24", "24", "−10", "10"), 1, "Âm nhân âm ra dương: 6 · 4 = 24."),
                SpeedQuestion("5 − 9 = ?", listOf("4", "−4", "14", "−14"), 1, "5 − 9 = 5 + (−9) = −4."),
                SpeedQuestion("So sánh −7 và −3:", listOf("−7 > −3", "−7 < −3", "−7 = −3", "Không so được"), 1, "Trên trục số, −7 nằm bên trái −3 nên −7 < −3."),
                SpeedQuestion("(−18) : 3 = ?", listOf("6", "−6", "−15", "15"), 1, "Khác dấu ra âm: −(18 : 3) = −6."),
                SpeedQuestion("−(−10) bằng bao nhiêu?", listOf("−10", "10", "0", "−1"), 1, "Số đối của −10 là 10."),
                SpeedQuestion("(−2)³ = ?", listOf("8", "−8", "−6", "6"), 1, "(−2)·(−2)·(−2) = −8 (mũ lẻ của số âm là âm)."),
                SpeedQuestion("(−3)² = ?", listOf("−9", "9", "−6", "6"), 1, "(−3)·(−3) = 9 (mũ chẵn của số âm là dương)."),
                SpeedQuestion("Tổng của −2026 và 2026 là:", listOf("4052", "−4052", "0", "1"), 2, "Hai số đối nhau có tổng bằng 0."),
                SpeedQuestion("−(a − b) khi bỏ ngoặc thành:", listOf("−a − b", "−a + b", "a − b", "a + b"), 1, "Đổi dấu cả a thành −a và −b thành +b.")
            )
        ),
        MathChapter(
            id = 4,
            romanNumeral = "Chương IV",
            semester = 1,
            title = "Một số hình phẳng trong thực tiễn",
            subtitle = "Chu vi & diện tích hình vuông, chữ nhật, tam giác, hình thang cân, bình hành, hình thoi",
            keyTopics = listOf("Hình vuông, HCN, Tam giác đều", "Hình bình hành, Hình thoi, Hình thang cân", "Bài toán lát gạch & lối đi"),
            coreTheory = listOf(
                "Hình vuông cạnh a: Chu vi C = 4a, Diện tích S = a².",
                "Hình chữ nhật cạnh a, b: C = 2(a + b), S = a · b.",
                "Hình bình hành đáy a, cao h: S = a · h. Hình thoi hai đường chéo m, n: S = (m · n) / 2.",
                "Hình thang cân hai đáy a, b, cao h: S = (a + b) · h / 2."
            ),
            memoryTricks = listOf(
                "Đừng quên chia 2 cho Diện tích Hình thoi và Hình thang! Hình bình hành thì KHÔNG chia 2 (S = a · h).",
                "Bài toán lát gạch: Luôn kiểm tra đơn vị m và cm ngay dòng đầu tiên (1 m² = 10 000 cm²)."
            ),
            visualizerKind = VisualizerKind.SYMMETRY_BOARD,
            videoSearchQuery = "Toan 6 Ket noi tri thuc Chuong 4 Mot so hinh phang trong thuc tien chu vi dien tich",
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "c4_q1", chapterId = 4, level = QuestionLevel.NHAN_BIET,
                    prompt = "Diện tích của một hình vuông có cạnh bằng 7 cm là:",
                    options = listOf("14 cm²", "28 cm²", "49 cm²", "49 cm"),
                    correctIndex = 2,
                    explanation = "Diện tích hình vuông S = 7 · 7 = 49 cm² (chú ý đơn vị diện tích là cm²).",
                    skillTag = "Diện tích hình vuông"
                ),
                PracticeQuestion(
                    id = "c4_q2", chapterId = 4, level = QuestionLevel.NHAN_BIET,
                    prompt = "Một hình bình hành có độ dài cạnh đáy 12 cm và chiều cao tương ứng 5 cm. Diện tích của nó là:",
                    options = listOf("30 cm²", "34 cm²", "60 cm²", "120 cm²"),
                    correctIndex = 2,
                    explanation = "Diện tích hình bình hành S = a · h = 12 · 5 = 60 cm².",
                    skillTag = "Diện tích hình bình hành"
                ),
                PracticeQuestion(
                    id = "c4_q3", chapterId = 4, level = QuestionLevel.THONG_HIEU,
                    prompt = "Hình thoi có độ dài hai đường chéo là 10 cm và 14 cm thì diện tích là:",
                    options = listOf("140 cm²", "70 cm²", "48 cm²", "24 cm²"),
                    correctIndex = 1,
                    explanation = "S = (m · n) / 2 = (10 · 14) / 2 = 70 cm².",
                    skillTag = "Diện tích hình thoi"
                ),
                PracticeQuestion(
                    id = "c4_q4", chapterId = 4, level = QuestionLevel.THONG_HIEU,
                    prompt = "Hình thang cân có hai đáy dài 8 cm và 12 cm, chiều cao 6 cm. Diện tích hình thang là:",
                    options = listOf("60 cm²", "120 cm²", "48 cm²", "72 cm²"),
                    correctIndex = 0,
                    explanation = "S = (8 + 12) · 6 / 2 = 20 · 6 / 2 = 60 cm².",
                    skillTag = "Diện tích hình thang cân"
                ),
                PracticeQuestion(
                    id = "c4_q5", chapterId = 4, level = QuestionLevel.VAN_DUNG,
                    prompt = "Một sân hình chữ nhật dài 8 m, rộng 6 m. Người ta lát kín sân bằng gạch vuông cạnh 40 cm. Cần bao nhiêu viên gạch?",
                    options = listOf("120 viên", "240 viên", "300 viên", "480 viên"),
                    correctIndex = 2,
                    explanation = "S sân = 8 · 6 = 48 m² = 480 000 cm². S 1 viên gạch = 40 · 40 = 1600 cm². Số viên = 480 000 : 1600 = 300 viên.",
                    skillTag = "Bài toán lát gạch thực tế"
                )
            ),
            speedQuestions = listOf(
                SpeedQuestion("Chu vi hình vuông cạnh 6 cm là:", listOf("12 cm", "24 cm", "36 cm", "18 cm"), 1, "C = 4 · 6 = 24 cm."),
                SpeedQuestion("Hai đường chéo hình thoi có tính chất gì?", listOf("Song song", "Vuông góc với nhau", "Bằng nhau", "Không cắt nhau"), 1, "Hai đường chéo hình thoi vuông góc tại trung điểm mỗi đường."),
                SpeedQuestion("Tam giác đều có 3 góc đều bằng:", listOf("45°", "60°", "90°", "120°"), 1, "Tam giác đều có 3 cạnh bằng nhau và 3 góc bằng 60°."),
                SpeedQuestion("Diện tích HCN dài 9 m, rộng 4 m là:", listOf("26 m²", "36 m²", "13 m²", "18 m²"), 1, "S = 9 · 4 = 36 m²."),
                SpeedQuestion("Hình lục giác đều có mấy cạnh bằng nhau?", listOf("4", "5", "6", "8"), 2, "Lục giác đều có 6 cạnh bằng nhau và 6 góc 120°."),
                SpeedQuestion("1 m² bằng bao nhiêu cm²?", listOf("100", "1 000", "10 000", "100 000"), 2, "1 m = 100 cm ⇒ 1 m² = 100 · 100 = 10 000 cm²."),
                SpeedQuestion("Chu vi HCN dài 7 cm, rộng 3 cm là:", listOf("10 cm", "20 cm", "21 cm", "14 cm"), 1, "C = 2 · (7 + 3) = 20 cm."),
                SpeedQuestion("Diện tích hình thoi chéo 6 cm, 8 cm là:", listOf("48 cm²", "24 cm²", "14 cm²", "28 cm²"), 1, "S = (6 · 8) / 2 = 24 cm²."),
                SpeedQuestion("Hình thang cân có hai đường chéo:", listOf("Vuông góc", "Bằng nhau", "Song song", "Cắt ở đỉnh"), 1, "Hình thang cân có hai cạnh bên bằng nhau và hai đường chéo bằng nhau."),
                SpeedQuestion("Chu vi hình thoi cạnh 5 cm là:", listOf("10 cm", "20 cm", "25 cm", "15 cm"), 1, "Hình thoi có 4 cạnh bằng nhau nên C = 4 · 5 = 20 cm.")
            )
        ),
        MathChapter(
            id = 5,
            romanNumeral = "Chương V",
            semester = 1,
            title = "Tính đối xứng của hình phẳng trong tự nhiên",
            subtitle = "Hình có trục đối xứng, hình có tâm đối xứng và ứng dụng trong thực tế",
            keyTopics = listOf("Trục đối xứng", "Tâm đối xứng", "So sánh đối xứng các hình phẳng"),
            coreTheory = listOf(
                "Hình có trục đối xứng: Khi gấp theo đường thẳng d (trục đối xứng), hai phần hình chồng khít lên nhau.",
                "Hình có tâm đối xứng: Khi quay 180° quanh điểm O (tâm đối xứng), hình thu được chồng khít với hình ban đầu.",
                "Số trục đối xứng cần thuộc: Hình chữ nhật (2), Hình thoi (2), Tam giác đều (3), Hình vuông (4), Lục giác đều (6), Hình tròn (vô số).",
                "Chú ý: Hình bình hành CÓ tâm đối xứng nhưng KHÔNG có trục đối xứng; Tam giác đều & Hình thang cân CÓ trục đối xứng nhưng KHÔNG có tâm đối xứng."
            ),
            memoryTricks = listOf(
                "Mẹo kiểm tra nhanh Tâm đối xứng: Xoay ngược tờ giấy (lộn đầu 180°) xem hình/chữ cái có trông y hệt ban đầu không!",
                "Bảng vàng hay ra trắc nghiệm: Bình hành (0 trục, 1 tâm) ↔ Thang cân (1 trục, 0 tâm) ↔ Tam giác đều (3 trục, 0 tâm)."
            ),
            visualizerKind = VisualizerKind.SYMMETRY_BOARD,
            videoSearchQuery = "Toan 6 Ket noi tri thuc Chuong 5 Tinh doi xung truc doi xung tam doi xung",
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "c5_q1", chapterId = 5, level = QuestionLevel.NHAN_BIET,
                    prompt = "Hình vuông có tất cả bao nhiêu trục đối xứng?",
                    options = listOf("2 trục", "3 trục", "4 trục", "Vô số trục"),
                    correctIndex = 2,
                    explanation = "Hình vuông có 4 trục đối xứng: 2 đường chéo và 2 đường đi qua trung điểm các cặp cạnh đối.",
                    skillTag = "Trục đối xứng"
                ),
                PracticeQuestion(
                    id = "c5_q2", chapterId = 5, level = QuestionLevel.NHAN_BIET,
                    prompt = "Trong các hình dưới đây, hình nào KHÔNG có tâm đối xứng?",
                    options = listOf("Hình bình hành", "Hình chữ nhật", "Tam giác đều", "Lục giác đều"),
                    correctIndex = 2,
                    explanation = "Tam giác đều khi quay 180° sẽ lộn ngược đỉnh, không chồng khít lên hình ban đầu.",
                    skillTag = "Tâm đối xứng"
                ),
                PracticeQuestion(
                    id = "c5_q3", chapterId = 5, level = QuestionLevel.THONG_HIEU,
                    prompt = "Hình lục giác đều có đặc điểm đối xứng nào sau đây?",
                    options = listOf("3 trục đối xứng, không có tâm", "6 trục đối xứng và 1 tâm đối xứng", "4 trục đối xứng và 1 tâm đối xứng", "Chỉ có tâm đối xứng"),
                    correctIndex = 1,
                    explanation = "Lục giác đều có 6 trục đối xứng (3 đường chéo chính + 3 đường qua trung điểm cạnh đối) và 1 tâm đối xứng.",
                    skillTag = "Đối xứng đa giác đều"
                ),
                PracticeQuestion(
                    id = "c5_q4", chapterId = 5, level = QuestionLevel.THONG_HIEU,
                    prompt = "Trong các chữ cái in hoa A, E, H, N, chữ cái nào có CẢ trục đối xứng và tâm đối xứng?",
                    options = listOf("Chữ A", "Chữ E", "Chữ H", "Chữ N"),
                    correctIndex = 2,
                    explanation = "Chữ H có 2 trục đối xứng (ngang và dọc) và 1 tâm đối xứng. Chữ N chỉ có tâm; A, E chỉ có trục.",
                    skillTag = "Đối xứng trong chữ cái"
                ),
                PracticeQuestion(
                    id = "c5_q5", chapterId = 5, level = QuestionLevel.VAN_DUNG,
                    prompt = "Phát biểu nào sau đây là ĐÚNG về hình thang cân (không phải hình chữ nhật)?",
                    options = listOf("Có 2 trục đối xứng và 1 tâm đối xứng", "Có đúng 1 trục đối xứng và không có tâm đối xứng", "Không có trục đối xứng nhưng có 1 tâm đối xứng", "Không có cả trục lẫn tâm đối xứng"),
                    correctIndex = 1,
                    explanation = "Hình thang cân có đúng 1 trục đối xứng (đường nối trung điểm hai đáy) và không có tâm đối xứng.",
                    skillTag = "Phân biệt trục & tâm đối xứng"
                )
            ),
            speedQuestions = listOf(
                SpeedQuestion("Hình tròn có bao nhiêu trục đối xứng?", listOf("1", "2", "4", "Vô số"), 3, "Mọi đường thẳng đi qua tâm hình tròn đều là trục đối xứng."),
                SpeedQuestion("Hình chữ nhật có mấy trục đối xứng?", listOf("1", "2", "4", "0"), 1, "HCN có 2 trục đối xứng (đường chéo KHÔNG phải trục đối xứng của HCN!)."),
                SpeedQuestion("Hình bình hành có tâm đối xứng không?", listOf("Có", "Không", "Chỉ khi là hình vuông", "Có 2 tâm"), 0, "Giao điểm hai đường chéo là tâm đối xứng của hình bình hành."),
                SpeedQuestion("Chữ S in hoa có tính chất nào?", listOf("Có trục đối xứng", "Có tâm đối xứng", "Có cả hai", "Không có gì"), 1, "Quay chữ S 180° vẫn là chữ S nên có tâm đối xứng."),
                SpeedQuestion("Tam giác đều có mấy trục đối xứng?", listOf("1", "2", "3", "6"), 2, "Tam giác đều có 3 trục đối xứng đi qua 3 đỉnh."),
                SpeedQuestion("Đoạn thẳng AB có tâm đối xứng ở đâu?", listOf("Đầu mút A", "Đầu mút B", "Trung điểm AB", "Không có"), 2, "Trung điểm của đoạn thẳng là tâm đối xứng của nó."),
                SpeedQuestion("Hình thoi có mấy trục đối xứng?", listOf("1", "2", "4", "0"), 1, "Hai đường chéo chính là 2 trục đối xứng của hình thoi."),
                SpeedQuestion("Chữ A in hoa có mấy trục đối xứng?", listOf("0", "1", "2", "4"), 1, "Chữ A có 1 trục đối xứng thẳng đứng."),
                SpeedQuestion("Chữ O (hình tròn) có tâm đối xứng không?", listOf("Có", "Không", "Chỉ trục", "Vô số tâm"), 0, "Hình tròn có duy nhất 1 tâm đối xứng là tâm đường tròn."),
                SpeedQuestion("Đường chéo HCN có phải trục đối xứng không?", listOf("Có", "Không", "Luôn đúng", "Tùy góc"), 1, "Gấp HCN (không phải hình vuông) theo đường chéo sẽ KHÔNG chồng khít!")
            )
        )
    )
}
