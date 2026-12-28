/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ledblinker.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object LifetimeLicenseStateFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("LIFE_TIME_LICENSE", "NO_LIFE_TIME_LICENSE"),
)

internal object SetupFullVersionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z"),
    strings = listOf("Billing setupFullVersion setupAllFunctionsAndRemoveAds "),
)

internal object ShowConsentFormFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "Z"),
    filters = listOf(
        checkCast("Lcom/ledblinker/LEDBlinker;"),
        fieldAccess(definingClass = "Lcom/ledblinker/LEDBlinker;", opcode = Opcode.IPUT_OBJECT),
    ),
)
