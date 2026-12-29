/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.polish

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied

@Suppress("unused")
val hidePolishMessagePatch: Patch = patch(
    name = "Hide Polish message",
    description = "Hides the AI Polish message button above the message input.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("hidePolishMessage", hidePolishMessagePatch)
        PolishMessagesFlagFingerprint.match().apply {
            method.addFilterCallAfter(
                instructionMatches.last().index,
                "$VIBER_SETTINGS_CLASS->polishMessageEnabled(Ljava/lang/Object;)Ljava/lang/Object;",
            )
        }
    }
}
