/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patches.deepseek.shared.composableKey
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val VISIBILITY_BRANCH_WINDOW = 4

internal object ModelSwitchSuggestionTipFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/String;", "Z", "L", "L", "L", "I"),
    filters = listOf(
        composableKey(-0x30926786),
    ),
)

internal object AssistantThinkingItemFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "I", "L", "L", "L", "L", "L", "L", "I"),
    filters = listOf(
        composableKey(0x198dc119),
    ),
)

internal object PromptTemplateSectionFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "L", "L", "Ljava/lang/String;", "L", "L", "Z", "J", "L", "L", "I", "I"),
    filters = listOf(
        composableKey(0x7f75efcb),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        literal(0, listOf(Opcode.CONST_4), MatchAfterWithin(VISIBILITY_BRANCH_WINDOW)),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = emptyList(),
            returnType = "Ljava/lang/Object;",
            location = MatchAfterImmediately(),
        ),
    ),
)
