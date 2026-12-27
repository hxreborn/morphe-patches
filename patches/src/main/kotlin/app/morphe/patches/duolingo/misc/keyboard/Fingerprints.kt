/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.keyboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val CHALLENGE_DISPLAY_SETTINGS_CLASS = "Lcom/duolingo/core/challenges/ChallengeDisplaySettings;"
private const val EXERCISE_FRAGMENT_CLASS = "Lcom/duolingo/data/challenges/ElementFragment;"

internal object WordBankTranslationToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("Tap(base="),
        string(", gradingData="),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(1)),
        string(", challengeDisplaySettings="),
    ),
)

internal object WordBankTranslationDisplaySettingsFingerprint : Fingerprint(
    classFingerprint = WordBankTranslationToStringFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = CHALLENGE_DISPLAY_SETTINGS_CLASS,
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = CHALLENGE_DISPLAY_SETTINGS_CLASS),
    ),
)

internal object ExerciseFragmentCreationFingerprint : Fingerprint(
    returnType = EXERCISE_FRAGMENT_CLASS,
    filters = listOf(
        string("dictationSupported"),
        methodCall(name = "setArguments", parameters = listOf("Landroid/os/Bundle;"), returnType = "V"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL_RANGE, parameters = listOf(), location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = EXERCISE_FRAGMENT_CLASS,
            location = MatchAfterWithin(1),
        ),
    ),
)

internal object ChallengeDisplaySettingsConstructorFingerprint : Fingerprint(
    definingClass = CHALLENGE_DISPLAY_SETTINGS_CLASS,
    name = "<init>",
    parameters = listOf("I", "Z", "Z"),
)

internal object ChallengeDisplaySettingsToStringFingerprint : Fingerprint(
    definingClass = CHALLENGE_DISPLAY_SETTINGS_CLASS,
    name = "toString",
    filters = listOf(
        string("ChallengeDisplaySettings(canRequireUserToType="),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, location = MatchAfterImmediately()),
    ),
)
