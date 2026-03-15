package com.infinitesparkbox.sparkcode.editorview

class IndentationManager(private val tabSize: Int = 4) {

    enum class Language { C, Python, JavaScript, TypeScript }

    fun getIndentForNextLine(
        lines: List<String>,
        lineIndex: Int,
        cursorOffset: Int,
        language: Language
    ): String {
        val prevLine = lines.getOrNull(lineIndex) ?: ""
        val baseIndent = prevLine.takeWhile { it == ' ' || it == '\t' }

        val trimmedPrev = prevLine.trimEnd()
        val opensBlock = when (language) {
            Language.C, Language.JavaScript, Language.TypeScript -> trimmedPrev.endsWith("{")
            Language.Python -> trimmedPrev.endsWith(":")
        }

        var indent = baseIndent
        if (opensBlock) {
            indent += " ".repeat(tabSize)
        } else {
            for (i in lineIndex downTo 0) {
                val line = lines[i]
                if (language == Language.Python) {
                    if (line.trimEnd().endsWith(":")) {
                        val parentIndent = line.takeWhile { it == ' ' || it == '\t' }
                        indent = parentIndent + " ".repeat(tabSize)
                        break
                    }
                } else { // C/JS/TS
                    if (line.contains("{")) {
                        val parentIndent = line.takeWhile { it == ' ' || it == '\t' }
                        indent = parentIndent + " ".repeat(tabSize)
                        break
                    }
                }
            }
        }

        return indent
    }
}