/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.features

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.snapseed.shared.forceServerFlags

@Suppress("unused")
val unlockHiddenFeaturesPatch = patch(
    name = "Unlock hidden features",
    description = "Adds color palettes, separate export and save settings, last edits for several photos at once " +
        "and full photo data from HEIC files.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)

    execute {
        forceServerFlags(
            enabled = true,
            "isAlternativeUiThemesEnabled",
            "isApplyLastEditsEnabled",
            "isConfigurableSaveSettingsEnabled",
            "isHeifFullExifEnabled",
        )
    }
}
