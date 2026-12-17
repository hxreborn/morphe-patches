/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bluetoothkeyboard.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object StoredSkuStateFingerprint : Fingerprint(
    isStatic = true,
    returnType = "L",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("SKU_"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getInt",
        ),
    ),
)

internal object SkuStateWriterFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "L"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "edit",
        ),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences${'$'}Editor;",
            name = "apply",
        ),
        methodCall(
            definingClass = "Ljava/util/HashMap;",
            name = "get",
        ),
    ),
)
