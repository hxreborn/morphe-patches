/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.faststlviewer.layout.systembars

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val VIEWER_CLASS = "Lcom/performance/meshview/MeshViewActivity;"
internal const val MENU_CLASS = "Lcom/performance/meshview/MenuView;"

internal object HideSystemBarsFingerprint : Fingerprint(
    definingClass = VIEWER_CLASS,
    name = "EnableFullscreen",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroidx/core/view/WindowInsetsCompat\$Type;", name = "systemBars"),
    ),
)

internal object CreateMenuFingerprint : Fingerprint(
    definingClass = VIEWER_CLASS,
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        string("fsv.dimensions.visible"),
        fieldAccess(definingClass = VIEWER_CLASS, type = MENU_CLASS, opcode = Opcode.IGET_OBJECT),
        string("Shaded", location = MatchAfterImmediately()),
    ),
)

internal object MenuItemClickFingerprint : Fingerprint(
    definingClass = VIEWER_CLASS,
    name = "OnMenuClick",
    returnType = "V",
    parameters = listOf("I"),
    isStatic = false,
)
