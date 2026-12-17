/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.longpaste

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object ReceiveContentListenerBodyFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/view/ContentInfo;",
    parameters = listOf("L", "Landroid/view/ContentInfo;"),
    filters = listOf(
        opcode(Opcode.IF_NEZ),
        opcode(Opcode.RETURN_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroid/view/ContentInfo;",
            name = "getClip",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object ModelConfigDecoderFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_DIRECT_RANGE,
            name = "<init>",
            returnType = "V",
            parameters = listOf(
                "I",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Z",
                "Z",
                "Z",
                "Z",
                "Ljava/lang/Integer;",
                "L",
                "L",
                "L",
                "L",
                "L",
                "Ljava/lang/String;",
                "Ljava/util/List;",
                "Ljava/util/List;",
                "L",
                "Ljava/lang/Integer;",
                "Ljava/lang/Integer;",
            ),
        ),
    ),
)
