/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.rise.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.newInstance
import com.android.tools.smali.dexlib2.AccessFlags

internal object SentryInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L", "L"),
    strings = listOf("Fatal error during SentryAndroid.init(...)"),
)

internal object UsageEventToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("ApplicationUsageEvent [usageDate="),
)

internal fun usageEventMapFingerprint(eventType: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Ljava/util/List;"),
    filters = listOf(newInstance(eventType)),
)
