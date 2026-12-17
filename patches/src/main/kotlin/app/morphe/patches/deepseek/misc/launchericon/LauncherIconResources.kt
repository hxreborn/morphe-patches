/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.launchericon

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile

private const val HOST_FOREGROUND = "res/drawable-anydpi/ic_launcher_foreground.xml"
private const val WHITE_FOREGROUND = "res/drawable-anydpi/hx_deepseek_ic_launcher_foreground_white.xml"
private const val WHITE = "#ffffffff"

private val fillColor = Regex("""android:fillColor="[^"]*"""")
private val pathElement = Regex("<path\\b")

internal fun withWhiteFill(vector: String): String {
    val fills = fillColor.findAll(vector).count()
    val paths = pathElement.findAll(vector).count()
    if (fills != 1 || paths != 1) {
        throw PatchException("Launcher foreground has $paths paths and $fills fill colors, expected 1 and 1")
    }
    return fillColor.replace(vector, "android:fillColor=\"$WHITE\"")
}

internal fun deriveWhiteForeground() {
    val white = withWhiteFill(resourceFile(HOST_FOREGROUND).readText())
    resourceFile(WHITE_FOREGROUND).writeText(white)
}
