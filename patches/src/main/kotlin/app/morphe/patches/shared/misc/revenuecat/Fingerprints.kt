/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.revenuecat

import app.morphe.patcher.Fingerprint

internal object BuildCustomerInfoFingerprint : Fingerprint(
    strings = listOf("non_subscriptions", "original_app_user_id", "first_seen"),
    custom = { method, _ -> method.parameterTypes.firstOrNull() == "Lorg/json/JSONObject;" },
)

internal object InvalidateCustomerInfoCacheFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/CommonKt;",
    name = "invalidateCustomerInfoCache",
    isStatic = true,
    parameters = emptyList(),
    returnType = "V",
)
