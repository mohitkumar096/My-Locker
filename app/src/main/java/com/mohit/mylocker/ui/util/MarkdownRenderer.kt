package com.mohit.mylocker.ui.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration

// Represents a found markdown token in raw text
private data class MarkdownSpan(
    val rawStart: Int,      // start in raw text including markers
    val rawEnd: Int,        // end in raw text including markers
    val contentStart: Int,  // start of actual content
    val contentEnd: Int,    // end of actual content
    val markerLen: Int,     // length of each marker (1 or 2)
    val style: SpanStyle
)

// Parse raw text and find all markdown spans
// Supports: **bold**, _italic_, __underline__
private fun parseMarkdown(text: String): List<MarkdownSpan> {
    val spans = mutableListOf<MarkdownSpan>()
    var i = 0
    while (i < text.length) {
        when {
            // Check __underline__ first (before single _)
            i + 1 < text.length && text[i] == '_' && text[i + 1] == '_' -> {
                val closeIdx = text.indexOf("__", i + 2)
                if (closeIdx != -1) {
                    spans.add(
                        MarkdownSpan(
                            rawStart = i,
                            rawEnd = closeIdx + 2,
                            contentStart = i + 2,
                            contentEnd = closeIdx,
                            markerLen = 2,
                            style = SpanStyle(textDecoration = TextDecoration.Underline)
                        )
                    )
                    i = closeIdx + 2
                } else i++
            }
            // Check **bold**
            i + 1 < text.length && text[i] == '*' && text[i + 1] == '*' -> {
                val closeIdx = text.indexOf("**", i + 2)
                if (closeIdx != -1) {
                    spans.add(
                        MarkdownSpan(
                            rawStart = i,
                            rawEnd = closeIdx + 2,
                            contentStart = i + 2,
                            contentEnd = closeIdx,
                            markerLen = 2,
                            style = SpanStyle(fontWeight = FontWeight.Bold)
                        )
                    )
                    i = closeIdx + 2
                } else i++
            }
            // Check _italic_
            text[i] == '_' && text.getOrNull(i - 1)?.isLetterOrDigit() != true -> {
                val closeIdx = text.indexOf('_', i + 1)
            if (closeIdx != -1 && text.getOrNull(closeIdx + 1)?.isLetterOrDigit() != true) {
                    spans.add(
                        MarkdownSpan(
                            rawStart = i,
                            rawEnd = closeIdx + 1,
                            contentStart = i + 1,
                            contentEnd = closeIdx,
                            markerLen = 1,
                            style = SpanStyle(fontStyle = FontStyle.Italic)
                        )
                    )
                    i = closeIdx + 1
                } else i++
            }
            else -> i++
        }
    }
    return spans
}

// Build transformed text (markers hidden) + AnnotatedString with styles
private fun buildTransformed(
    raw: String,
    spans: List<MarkdownSpan>
): Pair<AnnotatedString, List<Int>> {
    // rawToTransformed[i] = position in transformed string for raw position i
    val rawToTransformed = IntArray(raw.length + 1)
    val transformedToRaw = mutableListOf<Int>()
    var transformedPos = 0

    val annotated = buildAnnotatedString {
        var rawPos = 0

        for (span in spans) {
            // Append text before this span
            if (rawPos < span.rawStart) {
                val before = raw.substring(rawPos, span.rawStart)
                for (k in before.indices) {
                    rawToTransformed[rawPos + k] = transformedPos + k
                    transformedToRaw.add(rawPos + k)
                }
                append(before)
                transformedPos += before.length
                rawPos = span.rawStart
            }

            // Map opening markers to same transformed position (they disappear)
            for (k in 0 until span.markerLen) {
                rawToTransformed[rawPos + k] = transformedPos
            }
            rawPos += span.markerLen

            // Append styled content
            val content = raw.substring(span.contentStart, span.contentEnd)
            pushStyle(span.style)
            for (k in content.indices) {
                rawToTransformed[rawPos + k] = transformedPos + k
                transformedToRaw.add(rawPos + k)
            }
            append(content)
            pop()
            transformedPos += content.length
            rawPos = span.contentEnd

            // Map closing markers to same transformed position
            for (k in 0 until span.markerLen) {
                rawToTransformed[rawPos + k] = transformedPos
            }
            rawPos += span.markerLen
        }

        // Append remaining text after all spans
        if (rawPos < raw.length) {
            val tail = raw.substring(rawPos)
            for (k in tail.indices) {
                rawToTransformed[rawPos + k] = transformedPos + k
                transformedToRaw.add(rawPos + k)
            }
            append(tail)
            transformedPos += tail.length
            rawPos += tail.length
        }

        // Sentinel
        rawToTransformed[raw.length] = transformedPos
        transformedToRaw.add(raw.length)
    }

    return Pair(annotated, transformedToRaw)
}

// The VisualTransformation that hides markers and applies real-time styles
class MarkdownVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isBlank()) return TransformedText(text, OffsetMapping.Identity)

        val spans = parseMarkdown(raw)

        // No markdown found — use identity mapping (fast path)
        if (spans.isEmpty()) return TransformedText(text, OffsetMapping.Identity)

        val (transformed, transformedToRaw) = buildTransformed(raw, spans)

        // Build rawToTransformed map
        val rawToTransformedMap = IntArray(raw.length + 1)
        var tPos = 0
        var rPos = 0
        for (span in spans) {
            while (rPos < span.rawStart) {
                rawToTransformedMap[rPos] = tPos
                rPos++
                tPos++
            }
            // Opening marker chars
            repeat(span.markerLen) {
                rawToTransformedMap[rPos] = tPos
                rPos++
            }
            // Content chars
            val contentLen = span.contentEnd - span.contentStart
            repeat(contentLen) {
                rawToTransformedMap[rPos] = tPos
                rPos++
                tPos++
            }
            // Closing marker chars
            repeat(span.markerLen) {
                rawToTransformedMap[rPos] = tPos
                rPos++
            }
        }
        // Remaining
        while (rPos <= raw.length) {
            rawToTransformedMap[rPos] = tPos
            rPos++
            tPos++
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, raw.length)
                return rawToTransformedMap[clamped]
            }
            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, transformedToRaw.size - 1)
                return transformedToRaw[clamped]
            }
        }

        return TransformedText(transformed, offsetMapping)
    }
}

// For read-only preview rendering (NotesScreen cards, HomeScreen)
fun renderMarkdown(text: String): AnnotatedString {
    if (text.isBlank()) return AnnotatedString(text)
    val spans = parseMarkdown(text)
    if (spans.isEmpty()) return AnnotatedString(text)
    val (transformed, _) = buildTransformed(text, spans)
    return transformed
}