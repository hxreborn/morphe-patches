/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.viewonce

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val VIEWER = "Lcom/imo/android/media/viewer/fragment/ImoMediaViewerFragment;"
internal const val MEDIA_ACTIONS = "Lcom/imo/android/media/viewer/data/OpCondition;"

private const val ACTIONS_READ_DISTANCE = 8
private const val SAVE_DISTANCE = 20

internal object ViewerButtonsFingerprint : Fingerprint(
    definingClass = VIEWER,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = VIEWER, returnType = "Z", parameters = emptyList()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        fieldAccess(
            definingClass = MEDIA_ACTIONS,
            type = "Z",
            opcode = Opcode.IGET_BOOLEAN,
            location = MatchAfterWithin(ACTIONS_READ_DISTANCE),
        ),
        methodCall(definingClass = MEDIA_ACTIONS, returnType = "Z", parameters = emptyList()),
        methodCall(definingClass = MEDIA_ACTIONS, returnType = "Z", parameters = emptyList()),
        methodCall(definingClass = MEDIA_ACTIONS, returnType = "Z", parameters = emptyList()),
    ),
)

internal object DownloadTapFingerprint : Fingerprint(
    name = "invoke",
    filters = listOf(
        string("download media item: "),
        methodCall(
            definingClass = VIEWER,
            returnType = "L",
            parameters = emptyList(),
            location = MatchAfterWithin(SAVE_DISTANCE),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            returnType = "V",
            parameters = emptyList(),
            location = MatchAfterImmediately(),
        ),
    ),
)
