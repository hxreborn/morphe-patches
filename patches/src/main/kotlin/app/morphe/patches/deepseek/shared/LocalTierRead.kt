/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private const val MMKV = "Lcom/tencent/mmkv/MMKV;"

private const val STRING = "Ljava/lang/String;"

private const val CONTAINS_WINDOW = 2

private const val TYPED_READ_WINDOW = 6

internal fun localTierRead(
    key: String,
    readType: String,
    returnType: String? = null,
    parameters: List<String>? = null,
    accessFlags: List<AccessFlags>? = null,
) = Fingerprint(
    accessFlags = accessFlags,
    returnType = returnType,
    parameters = parameters,
    filters = listOf(
        string("kv_settings_$key"),
        methodCall(
            definingClass = MMKV,
            name = "contains",
            parameters = listOf(STRING),
            returnType = "Z",
            location = MatchAfterWithin(CONTAINS_WINDOW),
        ),
        methodCall(
            definingClass = MMKV,
            parameters = listOf(STRING),
            returnType = readType,
            location = MatchAfterWithin(TYPED_READ_WINDOW),
        ),
    ),
)
