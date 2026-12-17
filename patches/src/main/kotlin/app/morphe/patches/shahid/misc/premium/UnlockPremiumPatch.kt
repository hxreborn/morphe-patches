/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shahid.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.shahidUnlockFullHdExtensionPatch

private const val REMOVE_HEIGHT_LIMIT =
    "Lapp/hxreborn/extension/shahid/premium/ManifestFilter;->removeHeightLimit(Ljava/lang/String;)Ljava/lang/String;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Full HD",
    description = "Unlocks Full HD playback. VIP titles require a subscription.",
) {
    dependsOn(shahidUnlockFullHdExtensionPatch)
    compatibleWith(AppCompatibilities.SHAHID)
    execute {
        PlayoutMediaUrlFingerprint.matchAll(2..2).forEach { match ->
            val urlIndex = match.instructionMatches.first().index
            val register = match.method.getInstruction<OneRegisterInstruction>(urlIndex).registerA
            match.method.addInstructions(
                urlIndex + 1,
                """
                    invoke-static { v$register }, $REMOVE_HEIGHT_LIMIT
                    move-result-object v$register
                """,
            )
        }

        ResolutionEligibleFingerprint.matchAll(2..2).forEach { it.method.returnEarly(true) }
        SubscriptionFeatureEnabledFingerprint.method.returnEarly(true)
    }
}
