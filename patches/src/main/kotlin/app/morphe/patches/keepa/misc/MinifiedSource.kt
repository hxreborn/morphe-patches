/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc

import app.morphe.patcher.patch.PatchException

internal class Edit(val label: String, val anchor: String, val replacement: String)

internal class MinifiedSource(private var text: String, private val file: String) {

    private val bindings = mutableMapOf<String, String>()

    fun bind(name: String, value: String) {
        bindings[name] = value
    }

    fun value(name: String): String =
        bindings[name] ?: throw PatchException("$file: $name was never resolved")

    fun find(label: String, anchor: String): MatchResult {
        val names = mutableListOf<String>()
        val pattern = StringBuilder()
        var last = 0
        for (placeholder in PLACEHOLDER.findAll(anchor)) {
            pattern.append(Regex.escape(anchor.substring(last, placeholder.range.first)))
            val name = placeholder.groupValues[2]
            val bound = bindings[name]
            when {
                bound != null -> pattern.append(Regex.escape(bound))
                name in names -> pattern.append("\\k<").append(name).append('>')
                else -> {
                    names += name
                    val body = if (placeholder.groupValues[1] == "@") IDENTIFIER else NUMBER
                    pattern.append(NOT_AFTER_IDENTIFIER).append("(?<").append(name).append('>').append(body).append(')')
                }
            }
            last = placeholder.range.last + 1
        }
        pattern.append(Regex.escape(anchor.substring(last)))
        val matches = Regex(pattern.toString()).findAll(text).take(2).toList()
        if (matches.size != 1) {
            val found = if (matches.isEmpty()) "no match" else "more than one match"
            throw PatchException("$file: $label found $found for $anchor")
        }
        val match = matches.single()
        names.forEachIndexed { index, name -> bindings[name] = match.groupValues[index + 1] }
        return match
    }

    fun splice(edit: Edit) {
        val match = find(edit.label, edit.anchor)
        val resolved = PLACEHOLDER.replace(edit.replacement) { value(it.groupValues[2]) }
        text = text.replaceRange(match.range, resolved)
    }

    override fun toString() = text

    private companion object {
        val PLACEHOLDER = Regex("""([@#])\{([A-Za-z][A-Za-z0-9]*)\}""")
        const val IDENTIFIER = """[\w$]+"""
        const val NUMBER = """\d+"""
        const val NOT_AFTER_IDENTIFIER = """(?<![\w$])"""
    }
}

internal fun constsCount(source: String, component: String): Int {
    val end = source.indexOf("],template:function ${component}_Template")
    val definition = source.indexOf("type:$component,")
    val start = if (definition < 0) -1 else source.indexOf("consts:[", definition)
    if (end < 0 || start < 0 || start > end) throw PatchException("$component consts array is missing")
    var depth = 0
    var count = 0
    var inString = false
    var index = start + "consts:".length
    while (index <= end) {
        val char = source[index]
        when {
            inString && char == '\\' -> index++
            inString && char == '"' -> inString = false
            inString -> Unit
            char == '"' -> inString = true
            char == '[' -> depth++
            char == ']' -> depth--
            char == ',' && depth == 1 -> count++
        }
        index++
    }
    return count + 1
}
