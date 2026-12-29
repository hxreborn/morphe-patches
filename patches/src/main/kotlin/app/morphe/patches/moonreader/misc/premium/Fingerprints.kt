/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moonreader.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val READER_ACTIVITY = "Lcom/flyersoft/moonreader/ActivityTxt;"
private const val PRO_PACKAGE = "com.flyersoft.moonreaderp"

internal object RegisterHeadsetFingerprint : Fingerprint(
    definingClass = READER_ACTIVITY,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = emptyList(), returnType = "Z"),
        string("audio"),
        string("android.intent.action.HEADSET_PLUG"),
    ),
)

internal object PdfLicenceInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/util/ArrayList;"),
    filters = listOf(
        methodCall(name = "getPackageName", returnType = "Ljava/lang/String;"),
        string(PRO_PACKAGE),
    ),
)

internal object FreeTextButtonFingerprint : Fingerprint(
    definingClass = READER_ACTIVITY,
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(name = "getPackageName", returnType = "Ljava/lang/String;"),
        string("r"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "endsWith",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)
