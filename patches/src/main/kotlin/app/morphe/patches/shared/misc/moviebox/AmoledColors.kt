/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.moviebox

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.util.Document
import app.morphe.util.childElementsSequence
import app.morphe.util.findElementByAttributeValueOrThrow

private const val PAGE_RGB = "101114"
private const val BLACK_RGB = "000000"
private const val CARD_COLOR = "white_6"
private const val CARD_OVERLAY = "#14ffffff"

private fun Document.blackenPageColors() {
    documentElement.childElementsSequence()
        .filter { it.textContent.endsWith(PAGE_RGB) }
        .ifEmpty { throw PatchException("No color ends with $PAGE_RGB") }
        .forEach { it.textContent = it.textContent.removeSuffix(PAGE_RGB) + BLACK_RGB }
}

internal fun applyAmoledColors() {
    document("res/values-night/colors.xml").use { it.blackenPageColors() }

    document("res/values/colors.xml").use { document ->
        document.blackenPageColors()
        document.getElementsByTagName("color")
            .findElementByAttributeValueOrThrow("name", CARD_COLOR)
            .textContent = CARD_OVERLAY
    }
}
