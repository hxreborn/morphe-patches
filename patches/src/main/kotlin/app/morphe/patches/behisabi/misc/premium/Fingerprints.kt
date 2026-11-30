/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.behisabi.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object IntegrityStateFingerprint : Fingerprint(
    isStatic = true,
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("de.robv.android.xposed.XposedBridge"),
)

internal object EntitlementLedgerFingerprint : Fingerprint(
    strings = listOf("LedgerState(playVerified="),
)

internal fun publishEntitlementFingerprint(ledgerType: String) = Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf(ledgerType),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "valueOf"),
        methodCall(definingClass = "Lkotlinx/coroutines/flow/MutableStateFlow;", name = "setValue"),
    ),
)

internal object LifetimeTierFingerprint : Fingerprint(
    filters = listOf(
        string("LIFETIME"),
        fieldAccess(opcode = Opcode.SPUT_OBJECT),
    ),
)
