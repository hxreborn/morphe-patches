/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.allvideoplayer.subtitles

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val TEXT_SELECTION_FLAGS_EXCEPT_FORCED = -3L

internal object BuildTrackSelectorParametersFingerprint : Fingerprint(
    definingClass = "Lcom/allformatplayer/streamvideoplayer/feature/player/MyPlayerActivity;",
    name = "onStart",
    returnType = "V",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("[Ljava/lang/String;")),
        opcode(Opcode.NEW_INSTANCE, location = MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_DIRECT, name = "<init>", location = MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "V", location = MatchAfterImmediately()),
    ),
)

internal fun ignoredTextSelectionFlagsSetterFingerprint(parametersBuilderType: String) = Fingerprint(
    definingClass = parametersBuilderType,
    returnType = "L",
    parameters = listOf(),
    filters = listOf(
        literal(TEXT_SELECTION_FLAGS_EXCEPT_FORCED),
        fieldAccess(opcode = Opcode.IPUT, type = "I", location = MatchAfterImmediately()),
    ),
)
