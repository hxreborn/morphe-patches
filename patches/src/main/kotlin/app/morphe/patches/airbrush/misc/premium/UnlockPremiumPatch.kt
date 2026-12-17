/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.airbrush.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.airbrush.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Premium video filters and removes ads, upgrade prompts and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.AIRBRUSH)
    dependsOn(spoofSignaturePatch)

    execute {
        VipPermissionFingerprint.method.returnEarly(true)

        PurchaseStateConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p2, 0x1
            """,
        )

        val (_, euCheck, _) = AdConsentFormFingerprint.instructionMatches
        val euRegister = euCheck.getInstruction<OneRegisterInstruction>().registerA
        AdConsentFormFingerprint.method.addInstruction(euCheck.index, "const/4 v$euRegister, 0x0")
    }
}
