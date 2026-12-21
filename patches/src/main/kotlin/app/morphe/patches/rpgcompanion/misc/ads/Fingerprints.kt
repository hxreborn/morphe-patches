/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.rpgcompanion.misc.ads

import app.morphe.patcher.Fingerprint

internal object AppodealInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/appodeal/ads/Appodeal;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "I",
        "Lcom/appodeal/ads/initializing/ApdInitializationCallback;",
    ),
)

internal object ConsentRequestInfoUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/appodeal/consent/ConsentManager;",
    name = "requestConsentInfoUpdate",
    returnType = "V",
    parameters = listOf(
        "Lcom/appodeal/consent/ConsentUpdateRequestParameters;",
        "Lcom/appodeal/consent/ConsentInfoUpdateCallback;",
    ),
)
