/*
 * Copyright © 2027 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bubblelevel.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object InitialProStateFingerprint : Fingerprint(
    definingClass = "Lnet/androgames/level/Level;",
    name = "<clinit>",
    filters = listOf(
        fieldAccess(definingClass = "Ljava/lang/Boolean;", name = "FALSE", opcode = Opcode.SGET_OBJECT),
        methodCall(name = "<init>", parameters = listOf("Ljava/lang/Object;"), location = MatchAfterImmediately()),
        fieldAccess(definingClass = "Lnet/androgames/level/Level;", opcode = Opcode.SPUT_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal object SetProStateFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(definingClass = "Lnet/androgames/level/Level;", opcode = Opcode.SGET_OBJECT),
        opcode(Opcode.IGET_BOOLEAN, location = MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "valueOf", location = MatchAfterImmediately()),
    ),
)
