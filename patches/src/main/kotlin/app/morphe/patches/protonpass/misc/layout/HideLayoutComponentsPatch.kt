/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.layout

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.returnVoidWhen

private const val LAYOUT_COMPONENTS_CLASS = "Lapp/hxreborn/extension/protonpass/layout/LayoutComponents;"

@Suppress("unused")
val hideLayoutComponentsPatch: Patch = patch(
    name = "Hide layout components",
    description = "Adds settings to hide the Help center, Spread the word and About sections.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("hideLayoutComponents", hideLayoutComponentsPatch)
        markFeaturePatched(LAYOUT_COMPONENTS_CLASS)

        val helpCenter = HelpCenterSectionFingerprint.matchOrNull()?.method
            ?.returnVoidWhen("$LAYOUT_COMPONENTS_CLASS->isHelpCenterHidden()Z")
        val about = AboutSectionFingerprint.matchOrNull()?.method
            ?.returnVoidWhen("$LAYOUT_COMPONENTS_CLASS->isAboutHidden()Z")
        val spreadTheWord = SpreadTheWordSectionFingerprint.matchOrNull()?.method

        if (helpCenter == null && about == null && spreadTheWord == null) {
            throw PatchException("No profile or settings section matched")
        }

        spreadTheWord?.let { section ->
            section.returnVoidWhen("$LAYOUT_COMPONENTS_CLASS->isSpreadTheWordHidden()Z")
            mutableClassDefBy(LAYOUT_COMPONENTS_CLASS).methods
                .single { it.name == "hasSpreadTheWord" }
                .returnEarly(true)
        }
    }
}
