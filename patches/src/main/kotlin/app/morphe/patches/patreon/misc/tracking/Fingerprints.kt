/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.misc.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val APPS_FLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"

internal object AmplitudeLogEventFingerprint : Fingerprint(
    returnType = "J",
    parameters = listOf("Ljava/lang/String;", "Lorg/json/JSONObject;"),
    filters = listOf(string("\$identify"), string("\$groupidentify")),
)

internal object AppsFlyerInitFingerprint : Fingerprint(
    name = "init",
    returnType = APPS_FLYER_LIB,
    custom = { _, classDef -> classDef.superclass == APPS_FLYER_LIB },
)

internal object AppsFlyerStartFingerprint : Fingerprint(
    name = "start",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "L"),
    custom = { _, classDef -> classDef.superclass == APPS_FLYER_LIB },
)

internal object SentryOptionsFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(methodCall(name = "setDsn", parameters = listOf("Ljava/lang/String;"))),
    custom = { _, classDef ->
        !classDef.type.startsWith("Lio/sentry/") && classDef.methods.none { it.name == "setDsn" }
    },
)

internal object SiftOpenFingerprint : Fingerprint(
    definingClass = "Lsiftscience/android/Sift;",
    name = "open",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lsiftscience/android/Sift\$Config;", "Ljava/lang/String;"),
)

internal object SiftCollectFingerprint : Fingerprint(
    definingClass = "Lsiftscience/android/Sift;",
    name = "collect",
    returnType = "V",
    parameters = listOf(),
)

internal object MuxEventDispatchFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("psqno", "viewinit"),
)
