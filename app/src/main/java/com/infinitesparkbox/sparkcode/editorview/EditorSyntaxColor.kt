package com.infinitesparkbox.sparkcode.editorview

import android.graphics.Canvas
import android.graphics.Paint
import com.infinitesparkbox.sparkcode.editorview.blockcode.BlockCode

data class SyntaxRule(
    val regex: Regex,
    val color: Int? = null,
    val isSpecial: Boolean = false
)

val htmlRules = listOf(

    SyntaxRule("<!--.*?-->".toRegex(), 0xFF888888.toInt()),

    SyntaxRule("(\\b\\w+)(=)(\"[^\"]*\")".toRegex(), isSpecial = true),

    SyntaxRule("</?\\w+".toRegex(), 0xFFFFA500.toInt()),

    SyntaxRule(">".toRegex(), 0xFFFFA500.toInt()),

    SyntaxRule("\"[^\"]*\"".toRegex(), 0xFF00AA00.toInt())
)


// --- CSS ---
val cssRules = listOf(

    SyntaxRule("/\\*.*?\\*/".toRegex(), 0xFF888888.toInt()),

    SyntaxRule("(\\.|#)?[a-zA-Z_][a-zA-Z0-9_-]*(?=\\s*\\{)".toRegex(), 0xFFFFA500.toInt()),

    SyntaxRule("\\b(margin|padding|width|height|max-width|min-width|background|color|display|flex|justify-content|align-items|position|top|left|right|bottom|font-family|font-size|border|border-radius|box-sizing)\\b".toRegex(), 0xFF569CD6.toInt()),

    SyntaxRule("\\b\\d+(px|em|rem|%|vh|vw)?\\b".toRegex(), 0xFFB5CEA8.toInt()),

    SyntaxRule("#[0-9a-fA-F]{3,6}".toRegex(), 0xFFD19A66.toInt()),

    SyntaxRule("\\b(auto|none|solid|relative|absolute|fixed|center|block|inline|flex)\\b".toRegex(), 0xFF4EC9B0.toInt()),

    SyntaxRule("@[a-zA-Z-]+".toRegex(), 0xFFC586C0.toInt()),

    SyntaxRule("[{}:;(),]".toRegex(), 0xFFD4D4D4.toInt())
)


// --- JavaScript ---
val jsRules = listOf(

    SyntaxRule("\\b(var|let|const|function|if|else|for|while|return)\\b".toRegex(), 0xFF3366FF.toInt()),

    SyntaxRule("\"[^\"]*\"".toRegex(), 0xFF00AA00.toInt()),

    SyntaxRule("'[^']*'".toRegex(), 0xFF00AA00.toInt()),

    SyntaxRule("//.*".toRegex(), 0xFF888888.toInt())
)


// --- JSON ---
val jsonRules = listOf(

    SyntaxRule("\"[^\"]*\"(?=\\s*:)".toRegex(), 0xFF9CDCFE.toInt()),

    SyntaxRule(":\\s*\"[^\"]*\"".toRegex(), 0xFFCE9178.toInt()),

    SyntaxRule("\\b\\d+(\\.\\d+)?\\b".toRegex(), 0xFFB5CEA8.toInt()),

    SyntaxRule("\\b(true|false|null)\\b".toRegex(), 0xFF569CD6.toInt()),

    SyntaxRule("[{}\\[\\]:,]".toRegex(), 0xFFD4D4D4.toInt())
)


// --- TypeScript ---
val tsRules = listOf(

    SyntaxRule("\\b(let|const|var|function|return|if|else|for|while|class|extends|implements|new|this|super|async|await|interface|type|public|private|protected|readonly|static)\\b".toRegex(), 0xFF569CD6.toInt()),

    SyntaxRule("\\b(string|number|boolean|any|void|null|undefined|never|unknown|object|Promise)\\b".toRegex(), 0xFF4EC9B0.toInt()),

    SyntaxRule("\"[^\"]*\"".toRegex(), 0xFFCE9178.toInt()),

    SyntaxRule("'[^']*'".toRegex(), 0xFFCE9178.toInt()),

    SyntaxRule("`[^`]*`".toRegex(), 0xFFCE9178.toInt()),

    SyntaxRule("\\b\\d+(\\.\\d+)?\\b".toRegex(), 0xFFB5CEA8.toInt()),

    SyntaxRule("//.*".toRegex(), 0xFF888888.toInt()),

    SyntaxRule("@[a-zA-Z_]\\w*".toRegex(), 0xFFC586C0.toInt()),

    SyntaxRule("[+\\-*/=<>!]+".toRegex(), 0xFFD4D4D4.toInt()),

    SyntaxRule("[{}()\\[\\];:,.]".toRegex(), 0xFFD4D4D4.toInt())
)

fun BlockCode.drawSyntaxLine(
    canvas: Canvas,
    line: String,
    y: Float,
    rules: List<SyntaxRule>,
    startX: Float
) {

    var xOffset = startX
    var index = 0

    while (index < line.length) {

        var matched = false

        for (rule in rules) {

            val match = rule.regex.find(line, index)

            if (match != null && match.range.first == index) {

                val token = match.value

                if (!rule.isSpecial) {

                    val paint = Paint(textPaint)

                    rule.color?.let { paint.color = it }

                    canvas.drawText(token, xOffset, y, paint)

                    xOffset += textPaint.measureText(token)

                } else {

                    val attrName = match.groupValues[1]
                    val equalSign = match.groupValues[2]
                    val attrValue = match.groupValues[3]

                    val paintName = Paint(textPaint).apply { color = 0xFF6699FF.toInt() }

                    canvas.drawText(attrName, xOffset, y, paintName)
                    xOffset += textPaint.measureText(attrName)

                    val paintEqual = Paint(textPaint)

                    canvas.drawText(equalSign, xOffset, y, paintEqual)
                    xOffset += textPaint.measureText(equalSign)

                    val paintValue = Paint(textPaint).apply { color = 0xFF00AA00.toInt() }

                    canvas.drawText(attrValue, xOffset, y, paintValue)
                    xOffset += textPaint.measureText(attrValue)
                }

                index += token.length
                matched = true
                break
            }
        }

        if (!matched) {

            val ch = line[index].toString()

            canvas.drawText(ch, xOffset, y, textPaint)

            xOffset += textPaint.measureText(ch)

            index++
        }
    }
}