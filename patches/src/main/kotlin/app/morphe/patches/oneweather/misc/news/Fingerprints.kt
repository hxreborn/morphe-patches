/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.news

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object AddNewsTabFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/home/home/bottomNavigation/BottomNavManager;",
    returnType = "V",
    filters = listOf(string("Content feed tab hidden", StringComparisonType.STARTS_WITH)),
)

internal object OpenHomeTabFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/home/home_declutter/home/presentation/DeClutterHomeActivity;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("I", "Z", "Ljava/lang/String;"),
)
