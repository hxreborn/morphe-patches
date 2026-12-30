/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moonreader.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val AD_FREE_LAUNCHES = 3L

internal object DisableAdsFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_BOOLEAN),
        methodCall(definingClass = "this", parameters = emptyList(), returnType = "Z"),
        fieldAccess(opcode = Opcode.SGET, type = "I"),
        literal(AD_FREE_LAUNCHES, location = MatchAfterImmediately()),
    ),
)

internal object CanShowAdsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/Context;", name = "getPackageName"),
        string("r"),
        methodCall(definingClass = "Ljava/lang/String;", name = "endsWith"),
    ),
)
