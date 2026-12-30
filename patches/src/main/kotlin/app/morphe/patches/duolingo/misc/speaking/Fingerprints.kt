/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.speaking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SPEAK_RESULT_CLASS = "Lcom/duolingo/core/session/FragmentGuess\$SpeakCorrectness;"
private const val TRY_COUNT_WINDOW = 2
private const val SCORE_BRANCH_WINDOW = 2

private fun tryCountRead() = fieldAccess(
    opcode = Opcode.IGET,
    definingClass = SPEAK_RESULT_CLASS,
    type = "I",
    location = MatchAfterWithin(TRY_COUNT_WINDOW),
)

internal object GradeSpokenAnswerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(
        "Ljava/lang/Double;",
        "Ljava/lang/String;",
        "Z",
        SPEAK_RESULT_CLASS,
        "Ljava/lang/Integer;",
        "Ljava/lang/Integer;",
        "Z",
    ),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_WIDE, definingClass = SPEAK_RESULT_CLASS, type = "D"),
        tryCountRead(),
        tryCountRead(),
        opcode(Opcode.CMPL_DOUBLE),
        opcode(Opcode.IF_LTZ, MatchAfterWithin(SCORE_BRANCH_WINDOW)),
        opcode(Opcode.IF_GE),
    ),
)
