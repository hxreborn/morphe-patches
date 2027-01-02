/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.recents

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata

internal const val RECENTS_TASK_DESCRIPTION_CLASS =
    "Lapp/hxreborn/extension/protonvpn/recents/RecentsTaskDescription;"

@Suppress("unused")
val recentsTaskDescriptionPatch: Patch = patch(
    name = "Fix Recents label and icon",
    description = "Restores the app name and icon in the Recents (Overview) screen, " +
        "matching whichever custom app icon is currently selected.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("fixRecentsLabelAndIcon", recentsTaskDescriptionPatch, withDescription = true)
        markFeaturePatched(RECENTS_TASK_DESCRIPTION_CLASS)
    }
}
