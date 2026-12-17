/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.media

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied

@Suppress("unused")
val saveDisappearingMediaPatch: Patch = patch(
    name = "Save disappearing media",
    description = "Shows Save to gallery for disappearing photos and videos.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("saveDisappearingMedia", saveDisappearingMediaPatch)
        val menuStateType = MediaMenuStateFingerprint.match().classDef.type
        mediaMenuStateBuilderFingerprint(menuStateType).match().apply {
            val (_, _, saveDisappearingCheck) = instructionMatches
            method.addFilterCallAfter(saveDisappearingCheck.index + 1, "$VIBER_SETTINGS_CLASS->blocksMediaSave(Z)Z")
        }
    }
}
