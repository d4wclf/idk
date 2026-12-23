package com.example.data

data class ChapterWeightItem(
    val chapterLabel: String,
    val chapterId: Int,
    val percent: Int
)

data class YearlyTopicTrend(
    val schoolYear: String,
    val fastCalcPercent: Int,
    val findXPercent: Int,
    val gcdLcmWordPercent: Int,
    val walkwayGeometryPercent: Int,
    val advanced910Percent: Int
)

data class StructureComparisonRow(
    val criterion: String,
    val oldFormat: String,
    val newCompetencyFormat: String
)

data class ClassicExamTrap(
    val chapterId: Int,
    val topicName: String,
    val commonMistake: String,
    val preventionTip: String
)

object ProvincialExamData {
    val provinces = listOf(
        "Tổng hợp toàn quốc",
        "Hà Nội",
        "TP.HCM",
        "Thanh Hóa",
        "Đà Nẵng",
        "Hải Phòng",
        "Nghệ An"
    )

    val examPeriods = listOf(
        "Cuối HKI",
        "Giữa HKI",
        "Giữa HKII",
        "Cuối HKII"
    )

    val schoolYears = listOf(
        "2026–2027 (Xu hướng)",
        "2025–2026",
        "2024–2025",
        "2023–2024",
        "2022–2023"
    )

    fun getChapterWeights(province: String, period: String): List<ChapterWeightItem> {
        return when (period) {
            "Giữa HKI" -> when (province) {
                "Hà Nội" -> listOf(
                    ChapterWeightItem("C.I Tập hợp & Lũy thừa", 1, 45),
                    ChapterWeightItem("C.II Chia hết & Số NT", 2, 30),
                    ChapterWeightItem("C.IV Hình phẳng cơ bản", 4, 25)
                )
                "TP.HCM" -> listOf(
                    ChapterWeightItem("C.I Tập hợp & Lũy thừa", 1, 40),
                    ChapterWeightItem("C.II Chia hết & Thực tế", 2, 35),
                    ChapterWeightItem("C.IV Hình phẳng thực tiễn", 4, 25)
                )
                else -> listOf(
                    ChapterWeightItem("C.I Số tự nhiên", 1, 42),
                    ChapterWeightItem("C.II Tính chia hết", 2, 33),
                    ChapterWeightItem("C.IV Hình phẳng", 4, 25)
                )
            }
            "Cuối HKI" -> when (province) {
                "Hà Nội" -> listOf(
                    ChapterWeightItem("C.I Số tự nhiên", 1, 10),
                    ChapterWeightItem("C.II ƯCLN / BCNN", 2, 22),
                    ChapterWeightItem("C.III Số nguyên", 3, 33),
                    ChapterWeightItem("C.IV Hình phẳng & Lối đi", 4, 25),
                    ChapterWeightItem("C.V Tính đối xứng", 5, 10)
                )
                "TP.HCM" -> listOf(
                    ChapterWeightItem("C.I Số tự nhiên", 1, 12),
                    ChapterWeightItem("C.II ƯCLN / BCNN thực tế", 2, 24),
                    ChapterWeightItem("C.III Số nguyên", 3, 30),
                    ChapterWeightItem("C.IV Hình phẳng lát gạch", 4, 24),
                    ChapterWeightItem("C.V Đối xứng", 5, 10)
                )
                "Thanh Hóa", "Nghệ An" -> listOf(
                    ChapterWeightItem("C.I Lũy thừa & Nâng cao", 1, 15),
                    ChapterWeightItem("C.II ƯCLN / BCNN / Chia hết", 2, 25),
                    ChapterWeightItem("C.III Số nguyên & Tìm x", 3, 30),
                    ChapterWeightItem("C.IV Chu vi & Diện tích", 4, 22),
                    ChapterWeightItem("C.V Đối xứng", 5, 8)
                )
                else -> listOf(
                    ChapterWeightItem("C.I Số tự nhiên", 1, 12),
                    ChapterWeightItem("C.II ƯCLN / BCNN", 2, 23),
                    ChapterWeightItem("C.III Số nguyên", 3, 32),
                    ChapterWeightItem("C.IV Hình phẳng", 4, 23),
                    ChapterWeightItem("C.V Đối xứng", 5, 10)
                )
            }
            "Giữa HKII" -> listOf(
                ChapterWeightItem("C.VI Phân số & Hai bài toán", 6, 55),
                ChapterWeightItem("C.VII Số thập phân mở đầu", 7, 15),
                ChapterWeightItem("C.VIII Điểm, Tia, Trung điểm", 8, 30)
            )
            else -> when (province) {
                "TP.HCM" -> listOf(
                    ChapterWeightItem("C.VI Phân số", 6, 28),
                    ChapterWeightItem("C.VII Thập phân & % thực tế", 7, 27),
                    ChapterWeightItem("C.VIII Hình học cơ bản & Góc", 8, 25),
                    ChapterWeightItem("C.IX Thống kê & Xác suất", 9, 20)
                )
                else -> listOf(
                    ChapterWeightItem("C.VI Phân số", 6, 30),
                    ChapterWeightItem("C.VII Số thập phân & Tỉ số %", 7, 24),
                    ChapterWeightItem("C.VIII Hình học cơ bản", 8, 28),
                    ChapterWeightItem("C.IX Dữ liệu & Xác suất", 9, 18)
                )
            }
        }
    }

    fun getYearlyTrends(province: String): List<YearlyTopicTrend> {
        val boost = when (province) {
            "Hà Nội", "Thanh Hóa", "Nghệ An" -> 5
            "TP.HCM" -> -2
            else -> 0
        }
        return listOf(
            YearlyTopicTrend("22–23", 92, 95, 78, 70, (68 + boost).coerceAtMost(98)),
            YearlyTopicTrend("23–24", 94, 96, 84, 78, (74 + boost).coerceAtMost(98)),
            YearlyTopicTrend("24–25", 95, 94, 88, 84, (80 + boost).coerceAtMost(98)),
            YearlyTopicTrend("25–26", 96, 92, 91, 88, (85 + boost).coerceAtMost(98)),
            YearlyTopicTrend("26–27", 95, 90, 94, 92, (88 + boost).coerceAtMost(98))
        )
    }

    val structureComparison = listOf(
        StructureComparisonRow(
            criterion = "Tỉ trọng Trắc nghiệm / Tự luận",
            oldFormat = "3,0đ Trắc nghiệm (12 câu) + 7,0đ Tự luận (5 bài)",
            newCompetencyFormat = "3,0đ nhiều lựa chọn + 1,0–2,0đ Đúng/Sai + 1,0đ Trả lời ngắn + 4,0–5,0đ Tự luận"
        ),
        StructureComparisonRow(
            criterion = "Bối cảnh thực tế",
            oldFormat = "Chủ yếu thuần số học, ít ngữ cảnh đời sống",
            newCompetencyFormat = "Tăng mạnh bài toán mua sắm giảm giá %, lát gạch có lối đi, chia nhóm thiện nguyện (ƯCLN/BCNN)"
        ),
        StructureComparisonRow(
            criterion = "Mức độ đánh giá",
            oldFormat = "40% Nhận biết · 30% Thông hiểu · 20% VD · 10% VDC",
            newCompetencyFormat = "30% Nhận biết · 35% Thông hiểu · 25% Vận dụng · 10% Vận dụng cao (liên hệ thực tiễn)"
        ),
        StructureComparisonRow(
            criterion = "Câu phân loại 9–10 điểm",
            oldFormat = "Tổng lũy thừa S = 1 + 3 + 3² + ... hoặc chia hết biểu thức n",
            newCompetencyFormat = "Vẫn giữ dạng chia hết chứa n, tổng lũy thừa, phân số rút gọn kèm bài toán tối ưu chi phí"
        )
    )

    val classicTraps = listOf(
        ClassicExamTrap(
            chapterId = 1,
            topicName = "Thứ tự thực hiện phép tính & Lũy thừa",
            commonMistake = "Lấy 35 − 5 · (x − 2) thành 30 · (x − 2), hoặc tính 2³ = 6 thay vì 8.",
            preventionTip = "Nhớ câu thần chú: 'Lũy thừa trước, Nhân chia giữa, Cộng trừ sau cùng; ngoặc tròn → vuông → nhọn'."
        ),
        ClassicExamTrap(
            chapterId = 2,
            topicName = "Toán lời văn ƯCLN / BCNN",
            commonMistake = "Quên điều kiện x ∈ ℕ*, quên kiểm tra khoảng cho trước (ví dụ 200 ≤ x ≤ 300), hoặc nhầm BCNN với ƯCLN.",
            preventionTip = "Chia đều thành nhiều phần nhất → ƯCLN. Xếp hàng vừa đủ / cùng gặp lại → BCNN."
        ),
        ClassicExamTrap(
            chapterId = 3,
            topicName = "Quy tắc dấu ngoặc & Số nguyên âm",
            commonMistake = "Bỏ ngoặc có dấu '−' đằng trước nhưng chỉ đổi dấu số đầu tiên, quên đổi dấu các số sau.",
            preventionTip = "Gặp dấu trừ trước ngoặc: lấy bút khoanh tròn MỌI số hạng bên trong rồi đồng loạt đảo '+' ↔ '−'."
        ),
        ClassicExamTrap(
            chapterId = 4,
            topicName = "Hình phẳng ghép & Bài toán lát gạch / lối đi",
            commonMistake = "Quên đổi đơn vị (cm sang m, m² sang cm²) khi chia diện tích sân cho diện tích 1 viên gạch.",
            preventionTip = "Bước 1 luôn đổi tất cả kích thước về CÙNG đơn vị trước khi nhân; nhớ 1 m² = 10 000 cm²."
        ),
        ClassicExamTrap(
            chapterId = 6,
            topicName = "Hai bài toán cơ bản về phân số",
            commonMistake = "Nhầm phép nhân và phép chia giữa 'Tìm m/n của số a' và 'Tìm số biết m/n của nó là b'.",
            preventionTip = "Của số đã biết → NHÂN (a · m/n). Tìm số ban đầu chưa biết → CHIA (b : m/n)."
        ),
        ClassicExamTrap(
            chapterId = 8,
            topicName = "Trung điểm đoạn thẳng",
            commonMistake = "Chỉ chứng minh MA = MB mà quên chỉ ra M nằm giữa A và B (hoặc dùng OM < ON trên cùng tia Ox).",
            preventionTip = "Trung điểm luôn cần ĐỦ 2 ý: (1) Điểm nằm giữa + (2) Hai đoạn bằng nhau."
        )
    )
}
