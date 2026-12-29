/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moonreader.misc.menubars

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal object ReaderOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/flyersoft/moonreader/ActivityTxt;",
    name = "onCreate",
    accessFlags = listOf(AccessFlags.PROTECTED),
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/flyersoft/tools/A;",
            name = "checkIfLoadedOptions",
            parameters = listOf("Landroid/content/Context;"),
            returnType = "V",
        ),
    ),
)
