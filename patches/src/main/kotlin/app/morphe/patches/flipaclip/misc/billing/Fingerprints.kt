/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.flipaclip.misc.billing

import app.morphe.patcher.Fingerprint

internal object ProductPurchaseFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf(
        "com.vblast.flipaclip.iap.removeads",
        "com.vblast.flipaclip.iap.premium",
        "com.vblast.flipaclip.iap.feature.morelayers",
    ),
)
