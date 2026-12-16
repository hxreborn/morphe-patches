/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.readera.misc.logtext

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

private val endsWith = methodCall(definingClass = "Ljava/lang/String;", name = "endsWith")
private val contains = methodCall(definingClass = "Ljava/lang/String;", name = "contains")

internal object LogNamedTextFileFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/String;", name = "toLowerCase", parameters = listOf("Ljava/util/Locale;")),
        endsWith,
        endsWith,
        endsWith,
        endsWith,
        endsWith,
        endsWith,
        contains,
        contains,
        contains,
    ),
)
