/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.zfont.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal object NativeStartupFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/htetz/zfontcompose/NativeLib;",
            name = "start",
            parameters = listOf("Landroid/content/Context;"),
            returnType = "V",
        ),
    ),
)

internal object ProEntitlementFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(name = "useSystemFont_", type = "Z", opcode = Opcode.IGET_BOOLEAN),
    ),
)
