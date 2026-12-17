/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.dictionary

import app.morphe.patcher.patch.patch
import app.morphe.patches.readera.shared.DRAWER_DICTIONARY_ITEM
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.readera.shared.showDrawerItem
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64

@Suppress("unused")
val dictionarySectionPatch = patch(
    name = "Dictionary section",
    description = "Adds a side menu page with the words saved from every book.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(patchesSettingsPatch, disableSignatureChecksPatch)

    execute {
        registerReadEraPatch("Dictionary section", "Adds a side menu page with the words saved from every book")
        showDrawerItem(DRAWER_DICTIONARY_ITEM)
    }
}
