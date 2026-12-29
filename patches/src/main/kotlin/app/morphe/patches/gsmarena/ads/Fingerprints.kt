/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gsmarena.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object CanLoadAdsFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("Skipping ad load: Mobile Ads SDK not initialized (consent flow not finished)."),
)

internal object SponsorImageFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Lcom/google/android/material/navigation/NavigationView;"),
    strings = listOf("Server_SponsorImage", "Server_SponsorURL"),
)

internal object StartupConsentFingerprint : Fingerprint(
    definingClass = "Lcom/gsmarena/android/utility/AdsConsentController;",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/Runnable;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/google/android/ump/ConsentInformation;", name = "getConsentStatus"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        fieldAccess(name = "STARTUP_REQUIRED_FORM_SHOWN", opcode = Opcode.SGET_OBJECT),
    ),
)

internal object EnforceConsentPolicyFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;"),
    strings = listOf("Strict CMP: UMP blocked in regulated state -> enforce"),
)
