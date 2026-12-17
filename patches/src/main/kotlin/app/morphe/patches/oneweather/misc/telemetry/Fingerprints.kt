/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.telemetry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object AppsFlyerStartFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/common/others/AppsFlyerSdk;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/oneweather/common/preference/CommonPrefManager;",
        "Ljava/lang/String;",
        "Z",
        "Lcom/appsflyer/AppsFlyerConversionListener;",
        "Lcom/oneweather/flavour/FlavourManager;",
    ),
)
