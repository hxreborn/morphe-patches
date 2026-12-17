/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.narababy.misc.tracking

import app.morphe.patcher.Fingerprint

internal object KlaviyoInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/klaviyo/analytics/Klaviyo;",
    name = "initialize",
    returnType = "Lcom/klaviyo/analytics/Klaviyo;",
    parameters = listOf("Ljava/lang/String;", "Landroid/content/Context;"),
)

internal object KochavaStartFingerprint : Fingerprint(
    definingClass = "Lcom/kochava/reactlibrary/RNKochavaTrackerModule;",
    name = "start",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
)
