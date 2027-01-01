/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hypic.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.hypic.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val TOP_VIP_STATE = "VIP4"
private val PRO_FEATURE_CHECKS = 2..2

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Pro filters, effects, templates and tools. " +
        "AI features that use server credits are not unlocked.",
) {
    compatibleWith(AppCompatibilities.HYPIC)

    dependsOn(spoofSignaturePatch)

    execute {
        AccountVipCheckFingerprint.method.returnEarly(true)
        SubscriptionsEnabledFingerprint.method.returnEarly(true)

        ProFeatureCheckFingerprint.matchAll(PRO_FEATURE_CHECKS).forEach { match ->
            val (_, subscriptionsEnabled) = match.instructionMatches
            val subscriptionsEnabledRegister = subscriptionsEnabled.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstruction(subscriptionsEnabled.index + 1, "const/4 v$subscriptionsEnabledRegister, 0x0")
        }

        VipStateUpdateFingerprint.match().let { match ->
            val (stateWrite) = match.instructionMatches
            val stateRegister = stateWrite.getInstruction<TwoRegisterInstruction>().registerA
            match.method.addInstruction(
                stateWrite.index,
                "sget-object v$stateRegister, $VIP_STATE_CLASS->$TOP_VIP_STATE:$VIP_STATE_CLASS",
            )
        }
    }
}
