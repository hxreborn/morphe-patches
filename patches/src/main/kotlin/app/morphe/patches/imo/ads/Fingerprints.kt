/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object ShouldShowAdFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("shouldShowAd, supportPreviewAd"),
)

internal object ConsentSdkAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/proxy/ad/cmp/GoogleCmpHelper;",
    name = "hasCmpSDK",
    returnType = "Z",
)

internal object AdSdkStartFingerprint : Fingerprint(
    definingClass = "Lcom/proxy/ad/adsdk/AdSDK;",
    name = "start",
    parameters = listOf("Landroid/app/Application;", "Lcom/proxy/ad/adsdk/InitParam;", "L"),
    returnType = "Z",
)
