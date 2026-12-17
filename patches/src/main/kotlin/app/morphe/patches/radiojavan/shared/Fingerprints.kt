/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.radiojavan.shared

import app.morphe.patcher.Fingerprint

internal object SubscriptionDetailsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("UserSubscriptionDetails(subscription="),
)

internal fun subscriptionGetterFingerprint(getter: String) = Fingerprint(
    definingClass = SubscriptionDetailsToStringFingerprint.match().classDef.type,
    name = getter,
    parameters = emptyList(),
)
