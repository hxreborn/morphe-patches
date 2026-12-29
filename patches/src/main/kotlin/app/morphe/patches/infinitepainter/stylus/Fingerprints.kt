/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.infinitepainter.stylus

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val PAINTER_LIB = "Lcom/brakefield/painter/PainterLib;"
private const val REDO_BRANCH_WINDOW = 2

internal object UndoRedoToggleFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = PAINTER_LIB, name = "canRedo"),
        methodCall(definingClass = PAINTER_LIB, name = "setRedo", location = MatchAfterWithin(REDO_BRANCH_WINDOW)),
        methodCall(definingClass = PAINTER_LIB, name = "canUndo", location = MatchAfterWithin(REDO_BRANCH_WINDOW)),
    ),
)

internal object DropdownLabelsFingerprint : Fingerprint(
    definingClass = "/SpinnerItemAdapter;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(
        methodCall(smali = "Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)
