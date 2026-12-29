/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.header

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Element

private const val PATH_DATA = "android:pathData"
private const val VIEWPORT_WIDTH = "android:viewportWidth"
private const val VIEWPORT_HEIGHT = "android:viewportHeight"

private val pathCommand = Regex("([A-Za-z])([^A-Za-z]*)")
private val pathNumber = Regex("""-?\d*\.?\d+""")

internal fun Element.cropToLastWord(heightDp: Int) {
    val paths = getElementsByTagName("path").let { nodes -> List(nodes.length) { nodes.item(it) as Element } }
    val extents = paths.associateWith { horizontalExtent(it.getAttribute(PATH_DATA)) }
    val wordStart = lastWordStart(extents.values)
    val wordWidth = getAttribute(VIEWPORT_WIDTH).toFloat() - wordStart
    val word = ownerDocument.createElement("group")
    word.setAttribute("android:translateX", "${-wordStart}")
    extents.forEach { (path, extent) ->
        removeChild(path)
        if (extent.start >= wordStart) word.appendChild(path)
    }
    appendChild(word)
    setAttribute("android:height", "${heightDp}dp")
    setAttribute("android:width", "${wordWidth * heightDp / getAttribute(VIEWPORT_HEIGHT).toFloat()}dp")
    setAttribute(VIEWPORT_WIDTH, "$wordWidth")
}

internal fun lastWordStart(extents: Collection<ClosedFloatingPointRange<Float>>): Float {
    val firstLetterStart = extents.minOf { it.start }
    return extents.filter { it.start > firstLetterStart }.maxBy { letter ->
        letter.start - extents.filter { it.start < letter.start }.maxOf { it.endInclusive }
    }.start
}

internal fun horizontalExtent(pathData: String): ClosedFloatingPointRange<Float> {
    val positions = pathCommand.findAll(pathData).flatMap { match ->
        val (command, arguments) = match.destructured
        val numbers = pathNumber.findAll(arguments).map { it.value.toFloat() }.toList()
        when (command) {
            "M", "L", "C" -> numbers.filterIndexed { index, _ -> index % 2 == 0 }
            "H" -> numbers
            "V", "Z" -> emptyList()
            else -> throw PatchException("Unsupported path command $command in the Viber wordmark")
        }
    }.toList()
    return positions.min()..positions.max()
}
