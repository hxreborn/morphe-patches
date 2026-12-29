/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.pixlr.misc.doodle

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object DrawDoodleLayerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Lcom/pixlr/shader/tools/Stroke;", name = "getPointsCount"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        literal(2, location = MatchAfterImmediately()),
        opcode(Opcode.IF_GE, MatchAfterImmediately()),
    ),
)
