/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bettersleep.misc.rate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.bettersleep.misc.fix.iterable.restoreIterablePushActionPatch
import app.morphe.patches.bettersleep.misc.fix.iterable.restoreIterableRequestsPatch
import app.morphe.patches.bettersleep.misc.fix.screenevents.restoreScreenEventsPatch
import app.morphe.patches.bettersleep.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.requireArm
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

@Suppress("unused")
val skipRatingScreensPatch = patch(
    name = "Skip rating screens",
    description = "Skips the screens asking you to rate a SleepTale, meditation or SleepMoves session after it ends.",
) {
    compatibleWith(AppCompatibilities.BETTERSLEEP)

    availability(requireArm)

    dependsOn(removePairipVirtualizationPatch, restoreIterablePushActionPatch, restoreIterableRequestsPatch, restoreScreenEventsPatch, spoofSignaturePatch)

    execute {
        val onCreateMatches = ContentRatingOnCreateFingerprint.instructionMatches
        val (holderField, holderGetter, _, persistedDataCast) = onCreateMatches
        val removeKey = onCreateMatches.last()
        val launchMatch = OpenPendingReviewFingerprint.instructionMatches.last()
        val launch = launchMatch.getInstruction<FiveRegisterInstruction>()
        val persistedData = "v${launch.registerD}"
        val key = "v${launch.registerE}"

        OpenPendingReviewFingerprint.method.addInstructions(
            launchMatch.index,
            """
                sget-object $persistedData, ${holderField.fieldReference}
                invoke-interface { $persistedData }, ${holderGetter.methodReference}
                move-result-object $persistedData
                check-cast $persistedData, ${persistedDataCast.getInstruction<ReferenceInstruction>().reference}
                const-string $key, "$REVIEW_PENDING_KEY"
                invoke-virtual { $persistedData, $key }, ${removeKey.methodReference}
                return-void
            """,
        )
    }
}
