package com.example.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

/**
 * Cleans and converts any raw LaTeX/ASCII math notation into crisp Unicode & styled superscripts
 * so raw strings like `\frac`, `\cdot`, `^2`, `\mathbb{N}` NEVER leak onto the UI.
 */
object MathFormatter {
    private val fracRegex = Regex("""\\frac\{([^{}]+)\}\{([^{}]+)\}""")
    private val bracedPowerRegex = Regex("""\^\{([^{}]+)\}""")
    private val simplePowerRegex = Regex("""\^([0-9nxy+\-]+)""")
    private val sqrtRegex = Regex("""\\sqrt\{([^{}]+)\}""")
    private val textRegex = Regex("""\\text\{([^{}]+)\}""")
    private val dollarRegex = Regex("""\$\$?""")

    private val superscriptMap = mapOf(
        '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
        '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
        '+' to '⁺', '-' to '⁻', 'n' to 'ⁿ', 'x' to 'ˣ', 'y' to 'ʸ',
        '(' to '⁽', ')' to '⁾', '*' to '*'
    )

    fun formatToUnicode(raw: String): String {
        var result = raw.replace(dollarRegex, "")
        // Handle nested \frac up to 2 passes
        repeat(2) {
            result = fracRegex.replace(result) { match ->
                val num = match.groupValues[1].trim()
                val den = match.groupValues[2].trim()
                val numWrapped = if (num.any { it == '+' || it == '-' || it == ' ' }) "($num)" else num
                val denWrapped = if (den.any { it == '+' || it == '-' || it == ' ' }) "($den)" else den
                "$numWrapped/$denWrapped"
            }
        }
        result = sqrtRegex.replace(result) { "√(${it.groupValues[1].trim()})" }
        result = textRegex.replace(result) { it.groupValues[1] }

        // Common LaTeX commands -> crisp Unicode math symbols
        result = result
            .replace("""\mathbb{N}^*""", "ℕ*")
            .replace("""\mathbb{N}*""", "ℕ*")
            .replace("""\mathbb{N}""", "ℕ")
            .replace("""\mathbb{Z}""", "ℤ")
            .replace("""\mathbb{Q}""", "ℚ")
            .replace("""\in""", "∈")
            .replace("""\notin""", "∉")
            .replace("""\subset""", "⊂")
            .replace("""\subseteq""", "⊆")
            .replace("""\emptyset""", "∅")
            .replace("""\cdot""", " · ")
            .replace("""\times""", " × ")
            .replace("""\div""", " : ")
            .replace("""\le""", " ≤ ")
            .replace("""\leq""", " ≤ ")
            .replace("""\ge""", " ≥ ")
            .replace("""\geq""", " ≥ ")
            .replace("""\ne""", " ≠ ")
            .replace("""\neq""", " ≠ ")
            .replace("""\approx""", " ≈ ")
            .replace("""\pm""", "±")
            .replace("""\Rightarrow""", " ⇒ ")
            .replace("""\Leftrightarrow""", " ⇔ ")
            .replace("""\rightarrow""", " → ")
            .replace("""\vdots""", " ⋮ ")
            .replace("""\not\vdots""", " ⋮̸ ")
            .replace("""\angle""", "∠")
            .replace("""\widehat""", "∠")
            .replace("""\triangle""", "△")
            .replace("""\perp""", " ⊥ ")
            .replace("""\parallel""", " ∥ ")
            .replace("""^\circ""", "°")
            .replace("""\circ""", "°")
            .replace("""\left""", "")
            .replace("""\right""", "")
            .replace("""\{""", "{")
            .replace("""\}""", "}")
            .replace("""\, """, " ")
            .replace("""\;""", " ")
            .replace("""\quad""", "  ")

        // Convert ^{...} and ^2 etc. into crisp Unicode superscripts
        result = bracedPowerRegex.replace(result) { match ->
            toSuperscript(match.groupValues[1])
        }
        result = simplePowerRegex.replace(result) { match ->
            toSuperscript(match.groupValues[1])
        }

        // Collapse accidental double spaces
        return result.replace(Regex(" {2,}"), " ").trim()
    }

    private fun toSuperscript(exp: String): String {
        val trimmed = exp.trim()
        if (trimmed == "*") return "*"
        return trimmed.map { superscriptMap[it] ?: it }.joinToString("")
    }

    fun toAnnotatedString(raw: String): AnnotatedString {
        val clean = formatToUnicode(raw)
        return buildAnnotatedString {
            // Bold segments wrapped in **...** (e.g., from AI tutoring replies)
            val boldPattern = Regex("""\*\*(.+?)\*\*""")
            var lastIndex = 0
            for (match in boldPattern.findAll(clean)) {
                if (match.range.first > lastIndex) {
                    append(clean.substring(lastIndex, match.range.first))
                }
                pushStyle(SpanStyle(fontWeight = FontWeight.SemiBold))
                append(match.groupValues[1])
                pop()
                lastIndex = match.range.last + 1
            }
            if (lastIndex < clean.length) {
                append(clean.substring(lastIndex))
            }
        }
    }
}

@Composable
fun MathText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val formatted = remember(text) { MathFormatter.toAnnotatedString(text) }
    Text(
        text = formatted,
        modifier = modifier,
        style = style,
        color = color,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = overflow
    )
}
