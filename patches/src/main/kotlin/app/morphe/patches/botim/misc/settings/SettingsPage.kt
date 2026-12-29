/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.settings

import app.morphe.patcher.patch.PatchException

internal const val PATCHES_ROW_HANDLER = "hxPatchesHandler"
private const val PATCHES_ROW_TITLE = "hxreborn patches"
private const val PATCHES_ROW_ICON = "magic_wand_02_line"
private const val ABOUT_ROW_HANDLER = "\"@{$ABOUT_HANDLER}\""
private const val ROW_START = "\"viewType\": \"novaListItemScenarios\""

private fun String.matchingBrace(start: Int): Int {
    var depth = 0
    for (index in start until length) {
        when (this[index]) {
            '{' -> depth++
            '}' -> if (--depth == 0) return index
        }
    }
    throw PatchException("The About row in the Settings page never closes")
}

private fun String.withProperty(name: String, value: String): String {
    val property = Regex("\"$name\"\\s*:\\s*\"[^\"]*\"")
    if (property.findAll(this).count() != 1) {
        throw PatchException("Expected one $name in the About row of the Settings page")
    }
    return property.replace(this) { "\"$name\": \"$value\"" }
}

internal fun addPatchesRow(settingsPage: String): String {
    val handler = settingsPage.indexOf(ABOUT_ROW_HANDLER)
    if (handler < 0 || handler != settingsPage.lastIndexOf(ABOUT_ROW_HANDLER)) {
        throw PatchException("Expected one About row in the Settings page")
    }
    val start = settingsPage.lastIndexOf('{', settingsPage.lastIndexOf(ROW_START, handler))
    if (start < 0) throw PatchException("The About row in the Settings page has no $ROW_START")
    val end = settingsPage.matchingBrace(start) + 1
    if (handler > end) throw PatchException("The About row in the Settings page is not a list item")

    val patchesRow = settingsPage.substring(start, end)
        .replace(Regex("\"description\"\\s*:\\s*\"[^\"]*\",\\s*"), "")
        .withProperty("titleText", PATCHES_ROW_TITLE)
        .withProperty("leadingIcon", PATCHES_ROW_ICON)
        .withProperty("handler", "@{$PATCHES_ROW_HANDLER}")
    return settingsPage.substring(0, end) + ",\n" + patchesRow + settingsPage.substring(end)
}
