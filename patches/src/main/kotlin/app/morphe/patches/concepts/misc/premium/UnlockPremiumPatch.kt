/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.concepts.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val STORE_SUBSCRIBER = "Lcom/tophatch/concepts/store/Subscriber\$Store;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all brushes, library objects, unlimited layers, shape guides and every export " +
        "format, and removes upgrade offers, trial offers and automatic rating prompts.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.CONCEPTS)

    execute {
        val subscriberMatch = SubscriberFingerprint.match()
        val (trialCheck, trialSubscriber) = subscriberMatch.instructionMatches
        val register = trialSubscriber.getInstruction<OneRegisterInstruction>().registerA
        subscriberMatch.method.apply {
            replaceInstruction(
                trialSubscriber.index,
                "sget-object v$register, $STORE_SUBSCRIBER->INSTANCE:$STORE_SUBSCRIBER",
            )
            removeInstruction(trialCheck.index)
        }

        TrialOfferFingerprint.method.returnEarly(false)
        RatingPromptDisabledFingerprint.method.returnEarly(true)
    }
}
