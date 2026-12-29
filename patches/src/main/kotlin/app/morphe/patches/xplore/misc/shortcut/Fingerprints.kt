/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.xplore.misc.shortcut

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object OpenShortcutFingerprint : Fingerprint(
    definingClass = "Lcom/lonelycatgames/Xplore/Browser;",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;", "Z"),
    filters = listOf(
        string("shortcut"),
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        opcode(Opcode.MOVE_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/lang/String;", name = "substring", parameters = listOf("I")),
    ),
)
