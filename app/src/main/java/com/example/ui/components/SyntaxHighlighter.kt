package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

private val ColorKeyword = Color(0xFF38BDF8)    // Electric sky cyan
private val ColorString = Color(0xFF34D399)     // Soft emerald
private val ColorComment = Color(0xFF64748B)    // Muted slate
private val ColorNumber = Color(0xFFFBBF24)     // Warm amber
private val ColorType = Color(0xFFC084FC)       // Crisp violet
private val ColorTag = Color(0xFF22D3EE)        // Studio cyan
private val ColorDefault = Color(0xFFE2E8F0)    // Light slate

private val COMMON_KEYWORDS = setOf(
    "fun", "val", "var", "class", "object", "interface", "data", "sealed", "enum",
    "if", "else", "when", "for", "while", "do", "return", "break", "continue",
    "try", "catch", "finally", "throw", "import", "package", "private", "public",
    "protected", "internal", "override", "suspend", "true", "false", "null", "in",
    "is", "as", "this", "super", "by", "lazy", "companion",
    "def", "async", "await", "from", "elif", "lambda", "pass", "with", "yield",
    "None", "True", "False", "and", "or", "not", "print",
    "function", "const", "let", "export", "default", "new", "typeof", "switch",
    "case", "extends", "implements", "void", "undefined", "console", "document",
    "window", "SELECT", "FROM", "WHERE", "INSERT", "INTO", "VALUES", "UPDATE",
    "DELETE", "CREATE", "TABLE", "JOIN", "ON", "ORDER", "BY", "LIMIT", "AS",
    "docker", "run", "sudo", "npm", "pip", "git", "echo", "cd"
)

private val ANNOTATION_REGEX = Regex("@[A-Za-z_][A-Za-z0-9_]*")
private val HTML_TAG_REGEX = Regex("</?[A-Za-z][A-Za-z0-9\\-]*|/?>")
private val NUMBER_REGEX = Regex("\\b\\d+(?:\\.\\d+)?[fFLl]?\\b")
private val WORD_REGEX = Regex("\\b[A-Za-z_][A-Za-z0-9_]*\\b")
private val DOUBLE_STRING_REGEX = Regex("\"(?:\\\\.|[^\"\\\\])*\"")
private val SINGLE_STRING_REGEX = Regex("'(?:\\\\.|[^'\\\\])*'")
private val BACKTICK_STRING_REGEX = Regex("`(?:\\\\.|[^`\\\\])*`")

fun highlightCodeSyntax(code: String, language: String): AnnotatedString {
    val lang = language.lowercase().trim()
    val useHashComment = lang in setOf("python", "py", "bash", "sh", "yaml", "yml")
    val isMarkup = lang in setOf("html", "xml", "svg")
    val isJson = lang == "json"

    return buildAnnotatedString {
        append(code)
        addStyle(SpanStyle(color = ColorDefault), 0, code.length)

        // Track occupied ranges by comments & strings so keywords inside them stay clean
        val masked = CharArray(code.length) { ' ' }
        fun markRange(start: Int, end: Int) {
            for (i in start.coerceAtLeast(0) until end.coerceAtMost(code.length)) {
                masked[i] = 'X'
            }
        }

        // 1. Block comments /* ... */ and <!-- ... -->
        var idx = 0
        while (idx < code.length) {
            when {
                isMarkup && code.startsWith("<!--", idx) -> {
                    val end = code.indexOf("-->", idx + 4).let { if (it == -1) code.length else it + 3 }
                    addStyle(SpanStyle(color = ColorComment, fontStyle = FontStyle.Italic), idx, end)
                    markRange(idx, end)
                    idx = end
                }
                !isJson && !isMarkup && code.startsWith("/*", idx) -> {
                    val end = code.indexOf("*/", idx + 2).let { if (it == -1) code.length else it + 2 }
                    addStyle(SpanStyle(color = ColorComment, fontStyle = FontStyle.Italic), idx, end)
                    markRange(idx, end)
                    idx = end
                }
                else -> idx++
            }
        }

        // 2. Single-line comments (// or #)
        var lineStart = 0
        code.lines().forEach { line ->
            val commentPos = when {
                useHashComment -> line.indexOf('#')
                !isJson && !isMarkup -> {
                    val pos = line.indexOf("//")
                    // Avoid treating https:// as a comment
                    if (pos > 0 && line[pos - 1] == ':') -1 else pos
                }
                else -> -1
            }
            if (commentPos >= 0 && masked[lineStart + commentPos] != 'X') {
                val start = lineStart + commentPos
                val end = lineStart + line.length
                addStyle(SpanStyle(color = ColorComment, fontStyle = FontStyle.Italic), start, end)
                markRange(start, end)
            }
            lineStart += line.length + 1
        }

        // 3. Strings
        for (regex in listOf(DOUBLE_STRING_REGEX, SINGLE_STRING_REGEX, BACKTICK_STRING_REGEX)) {
            regex.findAll(code).forEach { match ->
                val s = match.range.first
                val e = match.range.last + 1
                if (masked[s] != 'X') {
                    val color = if (isJson && code.substring(e).trimStart().startsWith(":")) ColorTag else ColorString
                    addStyle(SpanStyle(color = color), s, e)
                    markRange(s, e)
                }
            }
        }

        // 4. HTML/XML tags
        if (isMarkup) {
            HTML_TAG_REGEX.findAll(code).forEach { match ->
                val s = match.range.first
                val e = match.range.last + 1
                if (masked[s] != 'X') {
                    addStyle(SpanStyle(color = ColorTag, fontWeight = FontWeight.Medium), s, e)
                }
            }
        }

        // 5. Annotations (@Composable, @app.post)
        ANNOTATION_REGEX.findAll(code).forEach { match ->
            val s = match.range.first
            val e = match.range.last + 1
            if (masked[s] != 'X') {
                addStyle(SpanStyle(color = ColorType), s, e)
            }
        }

        // 6. Numbers
        NUMBER_REGEX.findAll(code).forEach { match ->
            val s = match.range.first
            val e = match.range.last + 1
            if (masked[s] != 'X') {
                addStyle(SpanStyle(color = ColorNumber), s, e)
            }
        }

        // 7. Keywords & PascalCase types
        if (!isJson && !isMarkup) {
            WORD_REGEX.findAll(code).forEach { match ->
                val s = match.range.first
                val e = match.range.last + 1
                if (masked[s] != 'X') {
                    val word = match.value
                    when {
                        word in COMMON_KEYWORDS || word.uppercase() in COMMON_KEYWORDS && lang == "sql" -> {
                            addStyle(SpanStyle(color = ColorKeyword, fontWeight = FontWeight.SemiBold), s, e)
                        }
                        word.first().isUpperCase() && word.length > 1 && word.any { it.isLowerCase() } -> {
                            addStyle(SpanStyle(color = ColorType), s, e)
                        }
                    }
                }
            }
        }
    }
}
