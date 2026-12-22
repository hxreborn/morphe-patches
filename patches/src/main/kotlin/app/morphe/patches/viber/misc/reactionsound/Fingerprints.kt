/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.reactionsound

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val ENUM_CONSTRUCTOR_WINDOW = 3

internal object ReactionSoundFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("INCOMING_FG"),
        string("LIKE"),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, location = MatchAfterWithin(ENUM_CONSTRUCTOR_WINDOW)),
    ),
)

private object RingtonePlayerFingerprint : Fingerprint(
    filters = listOf(string("RingtonePlayer: playRingtone: streamType=")),
)

internal fun playSoundFingerprint(soundType: String) = Fingerprint(
    classFingerprint = RingtonePlayerFingerprint,
    isStatic = false,
    returnType = "V",
    parameters = listOf(soundType),
)
