/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.sqcom.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes splash, banner, native, interstitial and rewarded ads, " +
        "and the ad consent prompt.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.SQCOM)

    execute {
        val adListResponse = AdListResponseFingerprint.match()
        val (_, _, adListResult) = adListResponse.instructionMatches
        val adListRegister = adListResult.getInstruction<OneRegisterInstruction>().registerA
        adListResponse.method.addInstruction(adListResult.index + 1, "const/4 v$adListRegister, 0x0")

        val consentRequest = ConsentRequestFingerprint.method
        val listenerType = consentRequest.parameterTypes.last().toString()
        val listenerMethod = consentListenerFingerprint(listenerType).method
        val listenerCall = "$listenerType->${listenerMethod.name}($FORM_ERROR_TYPE)V"
        val listenerRegister = consentRequest.implementation!!.registerCount - 1
        consentRequest.addInstructions(
            0,
            """
                const/4 t0, 0x0
                invoke-interface { v$listenerRegister, t0 }, $listenerCall
                return-void
            """,
        )
    }
}
