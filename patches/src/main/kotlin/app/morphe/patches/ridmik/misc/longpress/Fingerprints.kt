/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.misc.longpress

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.InstructionLocation.MatchAfterAnywhere
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private fun keyComparison(letter: Char, location: InstructionLocation = MatchAfterImmediately()) = listOf(
    literal(letter.code, location = location),
    opcode(Opcode.IF_EQ, MatchAfterImmediately()),
)

internal object KeyLongPressFingerprint : Fingerprint(
    name = "onLongPressed",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
    filters = keyComparison('C', MatchAfterAnywhere()) + "VXcvx".flatMap { keyComparison(it) },
)
