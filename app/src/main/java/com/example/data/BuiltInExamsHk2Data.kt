package com.example.data

import com.example.model.ExamEssayProblem
import com.example.model.ExamMcqQuestion
import com.example.model.GeometryDiagramType
import com.example.model.MathExam

object BuiltInExamsHk2Data {
    val exam3 = MathExam(
        id = "exam_mid_hk2",
        title = "Đề 3: Đề Giữa Học Kì II (Phân số & Hình cơ bản)",
        period = "Giữa HKII",
        provinceStyle = "Chuẩn Đà Nẵng / Hải Phòng",
        durationMinutes = 90,
        levelLabel = "Trọng tâm Chương VI & VIII",
        mcqQuestions = listOf(
            ExamMcqQuestion(1, 6, "Trong các cách viết sau, cách viết nào cho ta phân số?", listOf("3/0", "1,5/4", "−5/7", "2/3,5"), 2, 0.25, "Tử và mẫu phải là số nguyên, mẫu khác 0."),
            ExamMcqQuestion(2, 6, "Tìm số nguyên x biết x/6 = −2/3:", listOf("x = 4", "x = −4", "x = −3", "x = 3"), 1, 0.25, "x · 3 = 6 · (−2) = −12 ⇒ x = −4."),
            ExamMcqQuestion(3, 6, "Phân số tối giản của 24/(−36) là:", listOf("−2/3", "2/3", "−4/6", "−6/9"), 0, 0.25, "Đưa dấu âm lên tử, chia cả tử và mẫu cho 12 được −2/3."),
            ExamMcqQuestion(4, 6, "Số đối của phân số −4/9 là:", listOf("−9/4", "9/4", "4/9", "−4/9"), 2, 0.25, "Hai số đối nhau có tổng bằng 0."),
            ExamMcqQuestion(5, 6, "Hỗn số 3 2/5 viết dưới dạng phân số là:", listOf("11/5", "17/5", "15/5", "6/5"), 1, 0.25, "(3 · 5 + 2) / 5 = 17/5."),
            ExamMcqQuestion(6, 6, "Kết quả phép nhân (−3/8) · (4/9) là:", listOf("−1/6", "1/6", "−12/17", "−1/3"), 0, 0.25, "−12/72 = −1/6."),
            ExamMcqQuestion(7, 6, "3/4 của 32 bằng bao nhiêu?", listOf("24", "18", "28", "42"), 0, 0.25, "32 · 3 / 4 = 24."),
            ExamMcqQuestion(8, 6, "Biết 2/5 của một số là 14, số đó là:", listOf("5,6", "35", "28", "70"), 1, 0.25, "14 : (2/5) = 14 · 5 / 2 = 35."),
            ExamMcqQuestion(9, 8, "Có bao nhiêu đường thẳng đi qua hai điểm phân biệt M và N?", listOf("0", "1", "2", "Vô số"), 1, 0.25, "Có duy nhất 1 đường thẳng."),
            ExamMcqQuestion(10, 8, "Ba điểm thẳng hàng là ba điểm:", listOf("Cùng thuộc một đường thẳng", "Tạo thành tam giác", "Cách đều nhau", "Không trùng nhau"), 0, 0.25, "Định nghĩa ba điểm thẳng hàng."),
            ExamMcqQuestion(11, 8, "Điểm I là trung điểm của đoạn thẳng AB khi:", listOf("IA = IB", "I nằm giữa A và B", "I nằm giữa A, B và IA = IB", "IA + IB > AB"), 2, 0.25, "Phải đủ cả 2 điều kiện."),
            ExamMcqQuestion(12, 8, "Biết K là trung điểm đoạn PQ = 16 cm. Độ dài PK là:", listOf("32 cm", "8 cm", "4 cm", "12 cm"), 1, 0.25, "PK = 16 : 2 = 8 cm.")
        ),
        essayProblems = listOf(
            ExamEssayProblem(
                number = 1, chapterId = 6,
                title = "Bài 1 (1,5 điểm) — Tính giá trị biểu thức phân số",
                prompt = "a) (−5/12) + 7/18\nb) (3/7) · (5/9) + (3/7) · (4/9) − 10/7",
                maxPoints = 1.5,
                modelSolution = "a) (−5/12) + 7/18 = (−15/36) + 14/36 = −1/36.\n\nb) (3/7) · (5/9 + 4/9) − 10/7\n= (3/7) · 1 − 10/7\n= 3/7 − 10/7 = −7/7 = −1.",
                rubricSteps = listOf(
                    "Ý a: Quy đồng mẫu chung 36 (0,5đ); ra kết quả −1/36 (0,25đ).",
                    "Ý b: Đặt thừa số chung 3/7 (0,25đ); tính trong ngoặc = 1 (0,25đ); kết quả −1 (0,25đ)."
                )
            ),
            ExamEssayProblem(
                number = 2, chapterId = 6,
                title = "Bài 2 (1,5 điểm) — Tìm x",
                prompt = "a) x + 2/5 = −3/10\nb) (2/3) · x − 1/2 = 5/6",
                maxPoints = 1.5,
                modelSolution = "a) x = −3/10 − 2/5 = −3/10 − 4/10 = −7/10.\n\nb) (2/3) · x = 5/6 + 1/2 = 5/6 + 3/6 = 8/6 = 4/3\n⇒ x = (4/3) : (2/3) = (4/3) · (3/2) = 2.",
                rubricSteps = listOf(
                    "Ý a: Chuyển vế và quy đồng mẫu 10 (0,5đ); ra x = −7/10 (0,25đ).",
                    "Ý b: Tính (2/3)x = 4/3 (0,5đ); tìm đúng x = 2 (0,25đ)."
                )
            ),
            ExamEssayProblem(
                number = 3, chapterId = 6,
                title = "Bài 3 (1,5 điểm) — Hai bài toán về phân số",
                prompt = "Lớp 6A có 40 học sinh. Tổng kết kì I, số học sinh đạt mức Tốt chiếm 1/5 cả lớp; số học sinh mức Khá bằng 3/4 số học sinh còn lại; còn lại là học sinh mức Đạt. Tính số học sinh mỗi mức của lớp 6A.",
                maxPoints = 1.5,
                modelSolution = "Số học sinh mức Tốt là: 40 · (1/5) = 8 (học sinh).\nSố học sinh còn lại là: 40 − 8 = 32 (học sinh).\nSố học sinh mức Khá là: 32 · (3/4) = 24 (học sinh).\nSố học sinh mức Đạt là: 32 − 24 = 8 (học sinh).",
                rubricSteps = listOf(
                    "Tính đúng 8 HS Tốt (0,5đ).",
                    "Tính đúng số còn lại 32 HS và 24 HS Khá (0,5đ).",
                    "Tính đúng 8 HS Đạt và kết luận đầy đủ (0,5đ)."
                )
            ),
            ExamEssayProblem(
                number = 4, chapterId = 8,
                title = "Bài 4 (2,0 điểm) — Đoạn thẳng & Trung điểm",
                prompt = "Trên tia Ox lấy hai điểm A và B sao cho OA = 4 cm, OB = 10 cm.\na) Trong ba điểm O, A, B điểm nào nằm giữa hai điểm còn lại? Tính độ dài đoạn thẳng AB.\nb) Gọi M là trung điểm của đoạn thẳng AB. Tính độ dài đoạn thẳng OM.",
                maxPoints = 2.0,
                modelSolution = "a) Trên tia Ox có OA < OB (4 cm < 10 cm) nên điểm A nằm giữa hai điểm O và B.\nDo đó OA + AB = OB ⇒ AB = OB − OA = 10 − 4 = 6 (cm).\n\nb) Vì M là trung điểm đoạn thẳng AB nên AM = MB = AB / 2 = 6 / 2 = 3 (cm).\nVì A nằm giữa O và M nên OM = OA + AM = 4 + 3 = 7 (cm).",
                rubricSteps = listOf(
                    "Vẽ hình đúng tỉ lệ (0,25đ).",
                    "Ý a: Lập luận OA < OB nên A nằm giữa (0,5đ); tính đúng AB = 6 cm (0,5đ).",
                    "Ý b: Tính đúng AM = 3 cm (0,25đ); tính đúng OM = 7 cm (0,5đ)."
                ),
                diagramType = GeometryDiagramType.SEGMENT_MIDPOINT,
                diagramCaption = "Tia Ox với OA = 4 cm, OB = 10 cm và trung điểm M của AB"
            ),
            ExamEssayProblem(
                number = 5, chapterId = 6,
                title = "Bài 5 (0,5 điểm) — Tính nhanh tổng phân số quy luật",
                prompt = "Tính giá trị của tổng: S = 1/(1·2) + 1/(2·3) + 1/(3·4) + ... + 1/(19·20).",
                maxPoints = 0.5,
                modelSolution = "Nhận xét 1/[n(n+1)] = 1/n − 1/(n+1).\nDo đó: S = (1 − 1/2) + (1/2 − 1/3) + (1/3 − 1/4) + ... + (1/19 − 1/20)\n= 1 − 1/20 = 19/20.",
                rubricSteps = listOf(
                    "Tách đúng mỗi phân số thành hiệu hai phân số (0,25đ).",
                    "Triệt tiêu số đối nhau và tính đúng 19/20 (0,25đ)."
                )
            )
        )
    )

    val exam4 = MathExam(
        id = "exam_final_year",
        title = "Đề 4: Đề Tổng Hợp Cuối Năm Lớp 6 (Full 9 Chương)",
        period = "Cuối HKII",
        provinceStyle = "Tổng hợp Toàn Quốc & TP.HCM",
        durationMinutes = 90,
        levelLabel = "Tổng ôn toàn năm lớp 6",
        mcqQuestions = listOf(
            ExamMcqQuestion(1, 1, "Số tự nhiên lớn nhất có 3 chữ số chia hết cho 9 là:", listOf("990", "999", "909", "996"), 1, 0.25, "9 + 9 + 9 = 27 ⋮ 9."),
            ExamMcqQuestion(2, 2, "BCNN(8, 12) bằng:", listOf("4", "24", "48", "96"), 1, 0.25, "8 = 2³, 12 = 2² · 3 ⇒ BCNN = 24."),
            ExamMcqQuestion(3, 3, "Giá trị biểu thức (−15) − (−20) là:", listOf("−35", "−5", "5", "35"), 2, 0.25, "(−15) + 20 = 5."),
            ExamMcqQuestion(4, 4, "Hình vuông có chu vi 36 cm thì diện tích là:", listOf("81 cm²", "36 cm²", "144 cm²", "18 cm²"), 0, 0.25, "Cạnh = 36 : 4 = 9 cm ⇒ S = 81 cm²."),
            ExamMcqQuestion(5, 5, "Hình bình hành (không phải HCN) có đặc điểm:", listOf("Có 2 trục đối xứng", "Chỉ có tâm đối xứng", "Có 1 trục đối xứng", "Không có tâm đối xứng"), 1, 0.25, "Chỉ có 1 tâm đối xứng (giao hai đường chéo)."),
            ExamMcqQuestion(6, 6, "Phân số nào bằng phân số −3/5?", listOf("−6/15", "9/(−15)", "−9/10", "3/(−10)"), 1, 0.25, "Nhân tử và mẫu với −3 được 9/(−15)."),
            ExamMcqQuestion(7, 7, "Làm tròn số 45,674 đến hàng phần mười được:", listOf("45,6", "45,7", "45,67", "46"), 1, 0.25, "Chữ số phần trăm là 7 ≥ 5 ⇒ 45,7."),
            ExamMcqQuestion(8, 7, "Tỉ số phần trăm của 9 và 25 là:", listOf("36%", "25%", "45%", "18%"), 0, 0.25, "(9 / 25) · 100% = 36%."),
            ExamMcqQuestion(9, 8, "Góc có số đo 120° là:", listOf("Góc nhọn", "Góc vuông", "Góc tù", "Góc bẹt"), 2, 0.25, "90° < 120° < 180° là góc tù."),
            ExamMcqQuestion(10, 8, "Lúc 3 giờ đúng, góc giữa kim giờ và kim phút bằng:", listOf("60°", "90°", "120°", "180°"), 1, 0.25, "Kim giờ chỉ số 3, kim phút chỉ số 12 tạo góc 90°."),
            ExamMcqQuestion(11, 9, "Gieo xúc xắc 6 mặt 1 lần, tập hợp kết quả có thể về số chấm là:", listOf("{1; 2; 3; 4; 5; 6}", "{0; 1; 2; 3; 4; 5; 6}", "{2; 4; 6}", "{6}"), 0, 0.25, "6 mặt từ 1 đến 6 chấm."),
            ExamMcqQuestion(12, 9, "Tung đồng xu 25 lần được 15 lần mặt Ngửa. Xác suất thực nghiệm mặt Ngửa là:", listOf("2/5", "3/5", "3/2", "15/10"), 1, 0.25, "15 / 25 = 3/5 = 0,6.")
        ),
        essayProblems = listOf(
            ExamEssayProblem(
                number = 1, chapterId = 7,
                title = "Bài 1 (1,5 điểm) — Tính hợp lý số thập phân & phân số",
                prompt = "a) (−2,4) + 7,5 + (−7,6) + 2,5\nb) (5/8) · (−4/15) + 1/6",
                maxPoints = 1.5,
                modelSolution = "a) [(−2,4) + (−7,6)] + (7,5 + 2,5) = −10 + 10 = 0.\n\nb) (5/8) · (−4/15) + 1/6 = (−1/6) + 1/6 = 0.",
                rubricSteps = listOf(
                    "Ý a: Nhóm đúng cặp tròn chục −10 và +10 (0,5đ); ra 0 (0,25đ).",
                    "Ý b: Nhân rút gọn đúng ra −1/6 (0,5đ); cộng với 1/6 ra 0 (0,25đ)."
                )
            ),
            ExamEssayProblem(
                number = 2, chapterId = 7,
                title = "Bài 2 (1,5 điểm) — Tìm x",
                prompt = "a) 2,5 · x − 1,5 = 8,5\nb) (3/4) · x + 1/2 = −1/4",
                maxPoints = 1.5,
                modelSolution = "a) 2,5 · x = 8,5 + 1,5 = 10 ⇒ x = 10 : 2,5 = 4.\n\nb) (3/4) · x = −1/4 − 1/2 = −3/4 ⇒ x = (−3/4) : (3/4) = −1.",
                rubricSteps = listOf(
                    "Ý a: 2,5x = 10 (0,5đ); x = 4 (0,25đ).",
                    "Ý b: (3/4)x = −3/4 (0,5đ); x = −1 (0,25đ)."
                )
            ),
            ExamEssayProblem(
                number = 3, chapterId = 9,
                title = "Bài 3 (1,5 điểm) — Toán thực tế Tỉ số phần trăm & Xác suất",
                prompt = "a) Một chiếc xe đạp niêm yết giá 2 400 000 đồng. Nhân dịp hè cửa hàng giảm giá 15%. Hỏi số tiền cần trả khi mua chiếc xe đạp là bao nhiêu?\nb) Tung một đồng xu 40 lần liên tiếp, thấy mặt Sấp xuất hiện 18 lần. Tính xác suất thực nghiệm xuất hiện mặt Ngửa.",
                maxPoints = 1.5,
                modelSolution = "a) Số tiền được giảm là: 2 400 000 · 15% = 360 000 (đồng).\nSố tiền cần trả: 2 400 000 − 360 000 = 2 040 000 (đồng).\n\nb) Số lần xuất hiện mặt Ngửa: 40 − 18 = 22 (lần).\nXác suất thực nghiệm mặt Ngửa: 22 / 40 = 11/20 = 0,55.",
                rubricSteps = listOf(
                    "Ý a: Tính tiền giảm 360 000đ (0,5đ); giá mua 2 040 000đ (0,5đ).",
                    "Ý b: Tính 22 lần mặt Ngửa (0,25đ); XS thực nghiệm 11/20 hay 0,55 (0,25đ)."
                )
            ),
            ExamEssayProblem(
                number = 4, chapterId = 8,
                title = "Bài 4 (2,0 điểm) — Tia đối & Trung điểm đoạn thẳng",
                prompt = "Trên tia Ox lấy hai điểm A và B sao cho OA = 3 cm, OB = 7 cm.\na) Tính độ dài đoạn thẳng AB.\nb) Trên tia đối của tia Ox lấy điểm C sao cho OC = 3 cm. Chứng tỏ O là trung điểm của đoạn thẳng CA và tính độ dài đoạn thẳng CB.",
                maxPoints = 2.0,
                modelSolution = "a) Trên tia Ox có OA < OB (3 cm < 7 cm) ⇒ A nằm giữa O và B.\n⇒ AB = OB − OA = 7 − 3 = 4 (cm).\n\nb) Vì C thuộc tia đối của tia Ox và A thuộc tia Ox nên điểm O nằm giữa C và A (1).\nMặt khác OC = OA = 3 cm (2).\nTừ (1) và (2) suy ra O là trung điểm của đoạn thẳng CA.\nVì O nằm giữa C và B nên CB = CO + OB = 3 + 7 = 10 (cm).",
                rubricSteps = listOf(
                    "Ý a: Lập luận A nằm giữa O, B (0,5đ); tính AB = 4 cm (0,25đ).",
                    "Ý b: Chỉ đủ 2 ý O nằm giữa C, A và OC = OA = 3 cm ⇒ trung điểm (0,75đ); tính CB = 10 cm (0,5đ)."
                ),
                diagramType = GeometryDiagramType.SEGMENT_MIDPOINT,
                diagramCaption = "Tia Ox (OA = 3 cm, OB = 7 cm) và tia đối OC = 3 cm"
            ),
            ExamEssayProblem(
                number = 5, chapterId = 6,
                title = "Bài 5 (0,5 điểm) — Chứng minh phân số tối giản",
                prompt = "Chứng minh rằng với mọi số tự nhiên n, phân số (2n + 1) / (3n + 2) luôn là phân số tối giản.",
                maxPoints = 0.5,
                modelSolution = "Gọi d = ƯCLN(2n + 1, 3n + 2) với d ∈ ℕ*.\nTa có (2n + 1) ⋮ d ⇒ 3(2n + 1) = (6n + 3) ⋮ d.\nVà (3n + 2) ⋮ d ⇒ 2(3n + 2) = (6n + 4) ⋮ d.\nSuy ra [(6n + 4) − (6n + 3)] ⋮ d ⇒ 1 ⋮ d ⇒ d = 1.\nVậy phân số (2n + 1)/(3n + 2) tối giản với mọi n ∈ ℕ.",
                rubricSteps = listOf(
                    "Đặt d = ƯCLN và nhân hệ số khử n thành 6n + 4 và 6n + 3 (0,25đ).",
                    "Trừ vế suy ra 1 ⋮ d ⇒ d = 1 và kết luận (0,25đ)."
                )
            )
        )
    )
}
