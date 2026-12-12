/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.viber.layout.polish

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val FLAG_LOOKUP_WINDOW = 6
private const val FLAG_VALUE_READ_WINDOW = 2

internal object PolishMessagesFlagFingerprint : Fingerprint(
    filters = listOf(
        string("core_chats_aipolishmessages"),
        methodCall(
            parameters = listOf("Ljava/lang/Object;", "Ljava/lang/String;", "Lkotlin/jvm/functions/Function1;"),
            location = MatchAfterWithin(FLAG_LOOKUP_WINDOW),
        ),
        methodCall(
            parameters = listOf("Z"),
            returnType = "Ljava/lang/Object;",
            location = MatchAfterWithin(FLAG_VALUE_READ_WINDOW),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)
