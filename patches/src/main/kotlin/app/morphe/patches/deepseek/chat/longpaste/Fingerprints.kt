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
import com.android.tools.smali.dexlib2.Opcode

internal object ReceiveContentListenerBodyFingerprint : Fingerprint(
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
