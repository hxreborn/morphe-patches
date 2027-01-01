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
import app.morphe.patches.shared.misc.smali.argumentRegister
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val CATALOG_PATH = "/material/"
private const val NOT_A_MEMBER = "0"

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

        val (_, parameterNames, _, requestResult) = VideoRequestParametersFingerprint.instructionMatches
        val parametersRegister = parameterNames.instruction.argumentRegister(0)
        val requestRegister = requestResult.getInstruction<OneRegisterInstruction>().registerA
        VideoRequestParametersFingerprint.method.addInstructions(
            requestResult.index + 1,
            """
                invoke-virtual { v$requestRegister }, Ljava/lang/Object;->toString()Ljava/lang/String;
                move-result-object t0
                const-string t1, "$CATALOG_PATH"
                invoke-virtual { t0, t1 }, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result t0
                if-eqz t0, :keep_member_status
                const-string t0, "$MEMBER_STATUS_PARAMETER"
                const-string t1, "$NOT_A_MEMBER"
                invoke-virtual { v$parametersRegister, t0, t1 }, Ljava/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                :keep_member_status
            """,
        )
    }
}
