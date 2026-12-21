/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.atlomaps.misc.rating

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findElementByAttributeValueOrThrow

@Suppress("unused")
val removeRatingPromptPatch: Patch = patch(
    name = "Remove rating prompt",
    description = "Removes the \"Rate AtloMaps\" dialog the app opens after a few starts.",
) {
    compatibleWith(AppCompatibilities.ATLOMAPS)

    execute {
        document("res/values/bools.xml").use { document ->
            document.getElementsByTagName("bool")
                .findElementByAttributeValueOrThrow("name", "askForRating")
                .textContent = "false"
        }
    }
}
