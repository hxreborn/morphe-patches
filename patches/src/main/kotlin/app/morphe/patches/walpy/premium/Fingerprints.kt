/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.walpy.premium

import app.morphe.patcher.Fingerprint

internal object SubscriptionPurchaseFingerprint : Fingerprint(
    strings = listOf("walpy_pro"),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
)
