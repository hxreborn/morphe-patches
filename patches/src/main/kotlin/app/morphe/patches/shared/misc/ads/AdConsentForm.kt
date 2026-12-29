/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val CONSENT_SDK = "Lcom/google/android/gms/internal/consent_sdk/"

private object ShowConsentFormFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = CONSENT_SDK, parameters = emptyList(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        newInstance(CONSENT_SDK),
        newInstance(CONSENT_SDK),
    ),
)

internal fun skipAdConsentForm() {
    val consentForm = ShowConsentFormFingerprint.match()
    val (_, canRequestAds) = consentForm.instructionMatches
    val register = canRequestAds.getInstruction<OneRegisterInstruction>().registerA
    consentForm.method.addInstruction(canRequestAds.index + 1, "const/4 v$register, 0x1")
}
