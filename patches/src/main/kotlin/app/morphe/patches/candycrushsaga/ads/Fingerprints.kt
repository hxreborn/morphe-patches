/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.ads

import app.morphe.patcher.Fingerprint

internal object AdSdkInitFingerprint : Fingerprint(
    definingClass = "Lcom/king/abm/adprovider/AdProviderSDKAndroid;",
    name = "init",
    returnType = "V",
    parameters = listOf("J", "[Ljava/lang/String;"),
)

internal object AdSdkCollectBidderTokenFingerprint : Fingerprint(
    definingClass = "Lcom/king/abm/adprovider/AdProviderSDKAndroid;",
    name = "collectBidderToken",
    returnType = "V",
    parameters = listOf("I"),
)

internal object AdLoadFingerprint : Fingerprint(
    definingClass = "Lcom/king/abm/adprovider/AdProviderModuleAndroid;",
    name = "load",
    returnType = "V",
    parameters = listOf("J", "[Ljava/lang/String;", "[Ljava/lang/String;"),
)
