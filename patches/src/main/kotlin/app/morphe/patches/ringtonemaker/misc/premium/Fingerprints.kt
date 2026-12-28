/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ringtonemaker.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object PremiumUserFingerprint : Fingerprint(
    definingClass = "Lapp/better/ringtone/MainApplication;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Lcom/betterapp/googlebilling/SubsState;"),
            returnType = "Z",
        ),
    ),
)

internal object PurchaseScreenBaseFingerprint : Fingerprint(
    interfaces = listOf(
        "Lcom/betterapp/googlebilling/BillingPriceChangeListener;",
        "Lcom/betterapp/googlebilling/BillingResultListener;",
    ),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    custom = { _, classDef -> AccessFlags.ABSTRACT.isSet(classDef.accessFlags) },
)

internal fun purchaseScreenFingerprint(baseType: String) = Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    custom = { _, classDef -> classDef.superclass == baseType },
)

internal object LoadConsentFormFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/google/android/ump/ConsentInformation;", name = "getConsentStatus"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        methodCall(definingClass = "Lcom/google/android/ump/UserMessagingPlatform;", name = "loadConsentForm"),
    ),
)
