/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val OBJECT = "Ljava/lang/Object;"

internal object NewMomentCleanupFingerprint : Fingerprint(
    returnType = OBJECT,
    parameters = listOf("L", "L"),
    filters = listOf(
        methodCall(name = "<init>", parameters = listOf(OBJECT, OBJECT, OBJECT, "L", "I")),
        opcode(Opcode.CHECK_CAST, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("L", "L"),
            returnType = OBJECT,
            location = MatchAfterImmediately(),
        ),
        methodCall(definingClass = "Ljava/util/concurrent/ConcurrentHashMap;", name = "clear"),
    ),
)
