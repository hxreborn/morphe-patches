/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gsmarena.ads

import app.morphe.patcher.Fingerprint

internal object CanLoadAdsFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("Skipping ad load: Mobile Ads SDK not initialized (consent flow not finished)."),
)

internal object SponsorImageFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Lcom/google/android/material/navigation/NavigationView;"),
    strings = listOf("Server_SponsorImage", "Server_SponsorURL"),
)
