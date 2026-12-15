package com.example.shikiflow.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.withLink
import kotlin.sequences.forEach

object StringUtils {
    fun String.stripHtml(): String {
        if (isEmpty()) return this

        val stripped = if (indexOf('<') < 0) this else stripTagsFast(this)

        return if (stripped.indexOf('&') < 0) {
            stripped.trim()
        } else {
            stripped
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .trim()
        }
    }

    private fun stripTagsFast(s: String): String {
        val len = s.length
        val sb = StringBuilder(len)
        var i = 0

        while (i < len) {
            val c = s[i]
            if (c == '<') {
                val close = s.indexOf('>', i + 1)
                if (close < 0) break
                i = close + 1
            } else {
                sb.append(c)
                i++
            }
        }

        return sb.toString()
    }

    fun List<String>.joinWithLast(
        separator: String,
        lastSeparator: String
    ): String = when (size) {
        0 -> ""
        1 -> first()
        else -> dropLast(1).joinToString(separator) + lastSeparator + last()
    }

    private val placeholder = Regex("%(\\d+)\\$[sd]")

    fun AnnotatedString.Builder.appendTemplate(
        template: String,
        vararg args: AnnotatedString.Builder.() -> Unit
    ) {
        var last = 0

        placeholder.findAll(template).forEach { match ->
            append(template.substring(last, match.range.first))
            args[match.groupValues[1].toInt() - 1]()
            last = match.range.last + 1
        }

        append(template.substring(last))
    }

    fun AnnotatedString.Builder.link(
        text: String,
        style: SpanStyle,
        onClick: () -> Unit,
    ) = withLink(
        LinkAnnotation.Clickable(
            tag = text,
            styles = TextLinkStyles(style),
            linkInteractionListener = { onClick() },
        )
    ) { append(text) }
}