/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.nextdoor.misc.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object SentryInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L", "L"),
    filters = listOf(string("Fatal error during SentryAndroid.init(...)")),
)

internal val mapboxAccessToken = methodCall(
    definingClass = "Lcom/mapbox/common/MapboxOptions;",
    name = "setAccessToken",
)

internal val datadogEnvironment = string("mobile_production")

internal object ApplicationInitializerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
    filters = listOf(mapboxAccessToken, datadogEnvironment),
)
