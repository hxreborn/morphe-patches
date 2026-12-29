/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moonreader.misc.menubars

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object ReaderOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/flyersoft/moonreader/ActivityTxt;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("fromFoldablePhoneStateChanged"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Landroid/content/Context;"),
            returnType = "V",
        ),
    ),
)

internal object InitDynamicColorsFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/Context;", name = "obtainStyledAttributes"),
        methodCall(definingClass = "Landroid/content/res/TypedArray;", name = "recycle"),
        fieldAccess(opcode = Opcode.SPUT_BOOLEAN),
    ),
)
