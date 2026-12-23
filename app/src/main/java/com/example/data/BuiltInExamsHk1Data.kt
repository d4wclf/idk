package com.example.data

import com.example.model.ExamEssayProblem
import com.example.model.ExamMcqQuestion
import com.example.model.GeometryDiagramType
import com.example.model.MathExam

object BuiltInExamsHk1Data {
    val exam1 = MathExam(
        id = "exam_hk1_standard",
        title = "Đề 1: Đề chuẩn Cuối Học Kì I (KNTT)",
        period = "Cuối HKI",
        provinceStyle = "Chuẩn Bộ GD & Hà Nội",
        durationMinutes = 90,
        levelLabel = "Chắc nền 7–9 điểm",
        mcqQuestions = listOf(
            ExamMcqQuestion(1, 1, "Tập hợp M = {x ∈ ℕ | 2 ≤ x < 6} gồm các phần tử nào?", listOf("{2; 3; 4; 5}", "{3; 4; 5}", "{2; 3; 4; 5; 6}", "{3; 4; 5; 6}"), 0, 0.25, "x lấy từ 2 đến 5."),
            ExamMcqQuestion(2, 1, "Kết quả của phép tính 3⁴ : 3² là:", listOf("3⁶", "9", "3", "6"), 1, 0.25, "3⁴ : 3² = 3² = 9."),
            ExamMcqQuestion(3, 2, "Trong các số sau, số nào chia hết cho cả 3 và 5?", listOf("125", "240", "134", "205"), 1, 0.25, "240 tận cùng 0 và 2 + 4 + 0 = 6 ⋮ 3."),
            ExamMcqQuestion(4, 2, "Phân tích số 60 ra thừa số nguyên tố ta được:", listOf("2 · 3 · 10", "4 · 3 · 5", "2² · 3 · 5", "2 · 3² · 5"), 2, 0.25, "60 = 4 · 15 = 2² · 3 · 5."),
            ExamMcqQuestion(5, 2, "ƯCLN(24, 36) bằng bao nhiêu?", listOf("6", "12", "18", "72"), 1, 0.25, "24 = 2³ · 3, 36 = 2² · 3² ⇒ ƯCLN = 12."),
            ExamMcqQuestion(6, 3, "Nhiệt độ sáng sớm là −3°C, đến trưa tăng thêm 8°C. Nhiệt độ buổi trưa là:", listOf("−11°C", "11°C", "5°C", "−5°C"), 2, 0.25, "(−3) + 8 = 5°C."),
            ExamMcqQuestion(7, 3, "Tích (−7) · (−9) bằng:", listOf("−63", "63", "−16", "16"), 1, 0.25, "Âm nhân âm ra dương: 7 · 9 = 63."),
            ExamMcqQuestion(8, 3, "Tất cả các ước nguyên của 4 là:", listOf("{1; 2; 4}", "{−4; −2; −1; 1; 2; 4}", "{−2; −1; 1; 2}", "{0; 1; 2; 4}"), 1, 0.25, "Ước nguyên gồm cả ước dương và ước âm (không có 0)."),
            ExamMcqQuestion(9, 4, "Hình thoi có độ dài hai đường chéo là 8 cm và 12 cm. Diện tích hình thoi là:", listOf("96 cm²", "48 cm²", "40 cm²", "20 cm²"), 1, 0.25, "S = (8 · 12) / 2 = 48 cm²."),
            ExamMcqQuestion(10, 4, "Hình bình hành có cạnh đáy 9 cm, chiều cao 6 cm có diện tích là:", listOf("27 cm²", "30 cm²", "54 cm²", "15 cm²"), 2, 0.25, "S = 9 · 6 = 54 cm²."),
            ExamMcqQuestion(11, 5, "Hình nào sau đây có đúng 4 trục đối xứng?", listOf("Hình chữ nhật", "Hình thoi", "Hình vuông", "Tam giác đều"), 2, 0.25, "Hình vuông có 4 trục đối xứng."),
            ExamMcqQuestion(12, 5, "Trong các hình sau, hình nào KHÔNG có tâm đối xứng?", listOf("Hình bình hành", "Hình chữ nhật", "Lục giác đều", "Hình thang cân"), 3, 0.25, "Hình thang cân không có tâm đối xứng.")
        ),
        essayProblems = listOf(
            ExamEssayProblem(
                number = 1, chapterId = 3,
                title = "Bài 1 (1,5 điểm) — Thực hiện phép tính (tính hợp lý nếu có thể)",
                prompt = "a) 27 · (−16) + 27 · (−84)\nb) 120 − [30 − (6 − 2)²] + (−14)",
                maxPoints = 1.5,
                modelSolution = "a) 27 · (−16) + 27 · (−84)\n= 27 · [(−16) + (−84)]\n= 27 · (−100) = −2700.\n\nb) 120 − [30 − (6 − 2)²] + (−14)\n= 120 − [30 − 4²] − 14\n= 120 − [30 − 16] − 14\n= 120 − 14 − 14 = 92.",
                rubricSteps = listOf(
                    "Ý a: Đặt thừa số chung 27 (0,25đ); tính tổng −100 (0,25đ); ra −2700 (0,25đ).",
                    "Ý b: Tính đúng (6−2)² = 16 (0,25đ); tính ngoặc vuông = 14 (0,25đ); kết quả đúng 92 (0,25đ)."
                )
            ),
            ExamEssayProblem(
                number = 2, chapterId = 3,
                title = "Bài 2 (1,5 điểm) — Tìm số nguyên x biết",
                prompt = "a) 2 · x − 15 = −27\nb) 45 − 5 · (x + 2) = 20",
                maxPoints = 1.5,
                modelSolution = "a) 2x − 15 = −27\n2x = −27 + 15 = −12\nx = (−12) : 2 = −6.\n\nb) 45 − 5 · (x + 2) = 20\n5 · (x + 2) = 45 − 20 = 25\nx + 2 = 25 : 5 = 5\nx = 5 − 2 = 3.",
                rubricSteps = listOf(
                    "Ý a: Chuyển vế đúng 2x = −12 (0,5đ); tìm đúng x = −6 (0,25đ).",
                    "Ý b: Tìm 5(x + 2) = 25 (0,25đ); x + 2 = 5 (0,25đ); kết luận x = 3 (0,25đ)."
                )
            ),
            ExamEssayProblem(
                number = 3, chapterId = 2,
                title = "Bài 3 (1,5 điểm) — Bài toán thực tế BCNN",
                prompt = "Học sinh khối 6 một trường quyên góp sách giáo khoa. Khi xếp thành từng bó 10 quyển, 12 quyển hoặc 15 quyển đều vừa đủ. Tính số sách quyên góp được, biết số sách nằm trong khoảng từ 200 đến 260 quyển.",
                maxPoints = 1.5,
                modelSolution = "Gọi số sách quyên góp được là x (quyển), điều kiện x ∈ ℕ* và 200 ≤ x ≤ 260.\nTheo đề bài: x ⋮ 10, x ⋮ 12, x ⋮ 15 ⇒ x ∈ BC(10, 12, 15).\nTa có: 10 = 2 · 5; 12 = 2² · 3; 15 = 3 · 5.\n⇒ BCNN(10, 12, 15) = 2² · 3 · 5 = 60.\n⇒ x ∈ B(60) = {0; 60; 120; 180; 240; 300; ...}.\nVì 200 ≤ x ≤ 260 nên x = 240.\nVậy khối 6 đã quyên góp được 240 quyển sách.",
                rubricSteps = listOf(
                    "Gọi ẩn và nêu đúng điều kiện x ∈ ℕ*, 200 ≤ x ≤ 260 (0,25đ).",
                    "Lập luận x ∈ BC(10, 12, 15) (0,25đ).",
                    "Phân tích thừa số nguyên tố & tìm đúng BCNN = 60 (0,5đ).",
                    "Liệt kê bội, đối chiếu điều kiện chọn x = 240 và kết luận (0,5đ)."
                )
            ),
            ExamEssayProblem(
                number = 4, chapterId = 4,
                title = "Bài 4 (2,0 điểm) — Hình phẳng thực tiễn có lối đi",
                prompt = "Một khu vườn hình chữ nhật có chiều dài 20 m và chiều rộng 12 m. Người ta làm một lối đi hình chữ nhật rộng 2 m chạy dọc theo chiều rộng ở giữa khu vườn (như hình vẽ), phần còn lại trồng rau.\na) Tính diện tích lối đi và diện tích phần đất trồng rau.\nb) Người ta lát kín lối đi bằng gạch vuông cạnh 40 cm, giá mỗi viên là 25 000 đồng. Tính tổng tiền mua gạch.",
                maxPoints = 2.0,
                modelSolution = "a) Diện tích cả khu vườn: 20 · 12 = 240 (m²).\nDiện tích lối đi: 12 · 2 = 24 (m²).\nDiện tích phần đất trồng rau: 240 − 24 = 216 (m²).\n\nb) Đổi 24 m² = 240 000 cm².\nDiện tích 1 viên gạch vuông: 40 · 40 = 1600 (cm²).\nSố viên gạch cần dùng: 240 000 : 1600 = 150 (viên).\nTổng tiền mua gạch: 150 · 25 000 = 3 750 000 (đồng).",
                rubricSteps = listOf(
                    "Ý a: S khu vườn = 240 m² (0,25đ); S lối đi = 24 m² (0,5đ); S trồng rau = 216 m² (0,25đ).",
                    "Ý b: Đổi đúng 24 m² = 240 000 cm² (0,25đ); S gạch = 1600 cm² (0,25đ); số viên = 150 (0,25đ); tổng tiền = 3 750 000đ (0,25đ)."
                ),
                diagramType = GeometryDiagramType.RECTANGLE_WALKWAY,
                diagramCaption = "Khu vườn HCN 20 m × 12 m có lối đi rộng 2 m ở giữa"
            ),
            ExamEssayProblem(
                number = 5, chapterId = 3,
                title = "Bài 5 (0,5 điểm) — Phân loại điểm 9–10",
                prompt = "Tìm tất cả các số nguyên n sao cho (n + 5) chia hết cho (n + 2).",
                maxPoints = 0.5,
                modelSolution = "Ta có: n + 5 = (n + 2) + 3.\nVì (n + 2) ⋮ (n + 2) nên để (n + 5) ⋮ (n + 2) thì 3 ⋮ (n + 2).\nSuy ra n + 2 ∈ Ư(3) = {−3; −1; 1; 3}.\nLần lượt giải ta được n ∈ {−5; −3; −1; 1}.",
                rubricSteps = listOf(
                    "Tách n + 5 = (n + 2) + 3 và lập luận 3 ⋮ (n + 2) (0,25đ).",
                    "Tìm đủ cả 4 ước nguyên {−3; −1; 1; 3} và kết luận n ∈ {−5; −3; −1; 1} (0,25đ)."
                )
            )
        )
    )

    val exam2 = MathExam(
        id = "exam_hk1_advanced",
        title = "Đề 2: Đề Cuối HKI Phân Loại (8.5–10đ)",
        period = "Cuối HKI",
        provinceStyle = "Phong cách Thanh Hóa / Nghệ An",
        durationMinutes = 90,
        levelLabel = "Phân loại 8.5–10 điểm",
        mcqQuestions = listOf(
            ExamMcqQuestion(1, 1, "Số tự nhiên x thỏa mãn 5ˣ = 125 là:", listOf("x = 2", "x = 3", "x = 4", "x = 25"), 1, 0.25, "125 = 5³ ⇒ x = 3."),
            ExamMcqQuestion(2, 1, "Giá trị biểu thức 100 − 4 · 5² là:", listOf("0", "2400", "80", "20"), 0, 0.25, "5² = 25; 4 · 25 = 100; 100 − 100 = 0."),
            ExamMcqQuestion(3, 2, "BCNN(15, 20) bằng:", listOf("5", "30", "60", "300"), 2, 0.25, "15 = 3 · 5, 20 = 2² · 5 ⇒ BCNN = 60."),
            ExamMcqQuestion(4, 2, "Tổng 14 + 28 + 35 chia hết cho số nào sau đây?", listOf("2", "3", "5", "7"), 3, 0.25, "Cả 14, 28, 35 đều chia hết cho 7."),
            ExamMcqQuestion(5, 2, "Có bao nhiêu số nguyên tố nhỏ hơn 15?", listOf("5 số", "6 số", "7 số", "4 số"), 1, 0.25, "Gồm 6 số: 2, 3, 5, 7, 11, 13."),
            ExamMcqQuestion(6, 3, "Sắp xếp các số −8; 0; −12; 5 theo thứ tự tăng dần:", listOf("−8; −12; 0; 5", "−12; −8; 0; 5", "0; 5; −8; −12", "5; 0; −8; −12"), 1, 0.25, "Số âm có phần tự nhiên lớn hơn thì nhỏ hơn."),
            ExamMcqQuestion(7, 3, "Giá trị của (−2)³ + (−3)² là:", listOf("1", "−17", "17", "−1"), 0, 0.25, "(−2)³ = −8; (−3)² = 9; −8 + 9 = 1."),
            ExamMcqQuestion(8, 3, "Tổng tất cả các số nguyên x thỏa mãn −4 < x ≤ 3 là:", listOf("0", "−3", "3", "−4"), 0, 0.25, "x ∈ {−3; −2; −1; 0; 1; 2; 3} có các cặp đối nhau nên tổng = 0."),
            ExamMcqQuestion(9, 4, "Hình thang cân có hai đáy 7 cm và 13 cm, chiều cao 5 cm. Diện tích là:", listOf("50 cm²", "100 cm²", "25 cm²", "60 cm²"), 0, 0.25, "S = (7 + 13) · 5 / 2 = 50 cm²."),
            ExamMcqQuestion(10, 4, "Chu vi hình thoi có cạnh 11 cm là:", listOf("22 cm", "44 cm", "121 cm", "33 cm"), 1, 0.25, "C = 4 · 11 = 44 cm."),
            ExamMcqQuestion(11, 5, "Lục giác đều có bao nhiêu trục đối xứng?", listOf("3", "4", "6", "12"), 2, 0.25, "Lục giác đều có 6 trục đối xứng."),
            ExamMcqQuestion(12, 5, "Chữ cái nào sau đây chỉ có tâm đối xứng mà không có trục đối xứng?", listOf("H", "M", "Z", "O"), 2, 0.25, "Chữ Z quay 180° trùng chính nó nhưng không có đường gấp đối xứng.")
        ),
        essayProblems = listOf(
            ExamEssayProblem(
                number = 1, chapterId = 3,
                title = "Bài 1 (1,5 điểm) — Tính hợp lý",
                prompt = "a) (−38) · 63 + (−38) · 37 + 800\nb) 2³ · 15 − [115 − (12 − 5)²]",
                maxPoints = 1.5,
                modelSolution = "a) (−38) · (63 + 37) + 800 = (−38) · 100 + 800 = −3800 + 800 = −3000.\n\nb) 8 · 15 − [115 − 7²] = 120 − [115 − 49] = 120 − 66 = 54.",
                rubricSteps = listOf(
                    "Ý a: Nhóm (−38) · 100 (0,5đ); tính đúng −3000 (0,25đ).",
                    "Ý b: Tính 2³ = 8 và 7² = 49 (0,25đ); 120 − 66 = 54 (0,5đ)."
                )
            ),
            ExamEssayProblem(
                number = 2, chapterId = 1,
                title = "Bài 2 (1,5 điểm) — Tìm x",
                prompt = "a) Tìm x ∈ ℤ biết: 3 · (x − 4) = −18\nb) Tìm x ∈ ℕ biết: 2ˣ⁺¹ − 7 = 25",
                maxPoints = 1.5,
                modelSolution = "a) x − 4 = (−18) : 3 = −6 ⇒ x = −6 + 4 = −2.\n\nb) 2ˣ⁺¹ = 25 + 7 = 32 = 2⁵ ⇒ x + 1 = 5 ⇒ x = 4.",
                rubricSteps = listOf(
                    "Ý a: Tính x − 4 = −6 (0,5đ); x = −2 (0,25đ).",
                    "Ý b: Đưa về 2ˣ⁺¹ = 2⁵ (0,5đ); tìm đúng x = 4 (0,25đ)."
                )
            ),
            ExamEssayProblem(
                number = 3, chapterId = 2,
                title = "Bài 3 (1,5 điểm) — Bài toán thực tế ƯCLN",
                prompt = "Nhân dịp tổng kết học kì, cô giáo có 72 quyển vở và 96 cây bút bi. Cô muốn chia đều số vở và bút bi vào các phần quà sao cho số phần quà là nhiều nhất. Hỏi chia được nhiều nhất bao nhiêu phần quà? Khi đó mỗi phần quà có bao nhiêu vở và bao nhiêu bút bi?",
                maxPoints = 1.5,
                modelSolution = "Gọi số phần quà chia được nhiều nhất là x (x ∈ ℕ*).\nVì chia đều 72 vở và 96 bút thành nhiều phần nhất nên x = ƯCLN(72, 96).\nTa có: 72 = 2³ · 3²; 96 = 2⁵ · 3.\n⇒ ƯCLN(72, 96) = 2³ · 3 = 24.\nVậy chia được nhiều nhất 24 phần quà.\nMỗi phần quà có: 72 : 24 = 3 (quyển vở) và 96 : 24 = 4 (cây bút bi).",
                rubricSteps = listOf(
                    "Gọi ẩn, điều kiện và chỉ ra x = ƯCLN(72, 96) (0,5đ).",
                    "Phân tích thừa số nguyên tố & tính đúng ƯCLN = 24 (0,5đ).",
                    "Tính đúng mỗi phần có 3 vở và 4 bút bi (0,5đ)."
                )
            ),
            ExamEssayProblem(
                number = 4, chapterId = 4,
                title = "Bài 4 (2,0 điểm) — Hình thang cân & Bài toán kinh phí",
                prompt = "Một mảnh đất hình thang cân có đáy nhỏ 10 m, đáy lớn 18 m và chiều cao 8 m. Ở giữa mảnh đất người ta đào một cái ao hình vuông cạnh 4 m, phần đất còn lại trồng cây ăn quả.\na) Tính diện tích mảnh đất hình thang cân.\nb) Tính diện tích phần đất trồng cây và tổng chi phí trồng cây, biết mỗi m² tốn 80 000 đồng.",
                maxPoints = 2.0,
                modelSolution = "a) Diện tích mảnh đất hình thang cân:\nS = (10 + 18) · 8 / 2 = 112 (m²).\n\nb) Diện tích ao hình vuông: 4 · 4 = 16 (m²).\nDiện tích trồng cây: 112 − 16 = 96 (m²).\nTổng chi phí trồng cây: 96 · 80 000 = 7 680 000 (đồng).",
                rubricSteps = listOf(
                    "Ý a: Áp dụng đúng công thức hình thang cân tính ra 112 m² (0,75đ).",
                    "Ý b: S ao = 16 m² (0,5đ); S trồng cây = 96 m² (0,25đ); chi phí = 7 680 000đ (0,5đ)."
                ),
                diagramType = GeometryDiagramType.TRAPEZOID_GARDEN,
                diagramCaption = "Mảnh đất hình thang cân (10 m, 18 m, h = 8 m) có ao vuông cạnh 4 m"
            ),
            ExamEssayProblem(
                number = 5, chapterId = 1,
                title = "Bài 5 (0,5 điểm) — Tổng lũy thừa chia hết",
                prompt = "Chứng minh rằng tổng A = 1 + 2 + 2² + 2³ + ... + 2¹¹ chia hết cho 3.",
                maxPoints = 0.5,
                modelSolution = "Tổng A có 12 số hạng, nhóm thành 6 cặp liên tiếp:\nA = (1 + 2) + (2² + 2³) + ... + (2¹⁰ + 2¹¹)\nA = 3 + 2² · (1 + 2) + ... + 2¹⁰ · (1 + 2)\nA = 3 · (1 + 2² + 2⁴ + 2⁶ + 2⁸ + 2¹⁰).\nVì 3 ⋮ 3 nên A ⋮ 3 (đpcm).",
                rubricSteps = listOf(
                    "Biết nhóm từng cặp 2 số hạng liên tiếp và đặt thừa số chung (0,25đ).",
                    "Rút nhân tử 3 và kết luận A ⋮ 3 (0,25đ)."
                )
            )
        )
    )
}
