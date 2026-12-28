/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.calls

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val CALL_BUTTON_WIDTH_DP = 52

internal object BindChatListCallButtonFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "L",
        "Z",
        "Landroidx/recyclerview/widget/RecyclerView;",
    ),
    filters = listOf(
        methodCall(returnType = "V", parameters = listOf("I", "Lkotlin/jvm/functions/Function1;")),
        string("recent_chats"),
        methodCall(definingClass = "this", parameters = emptyList()),
        methodCall(name = "getButton"),
        opcode(Opcode.IF_EQ),
        opcode(Opcode.IF_EQ, MatchAfterImmediately()),
        opcode(Opcode.IGET_BOOLEAN, MatchAfterImmediately()),
    ),
)

internal object ChatRowEndMarginFingerprint : Fingerprint(
    classFingerprint = BindChatListCallButtonFingerprint,
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        literal(CALL_BUTTON_WIDTH_DP),
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "I", parameters = listOf("F")),
        methodCall(name = "getMarginEnd"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)
