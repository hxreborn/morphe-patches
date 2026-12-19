/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Ported from hxreborn/revanced-patches:
 * https://gitlab.com/hxreborn/revanced-patches/-/commit/7cbb1133f9a4328f5df41162c96438cc36527125
 * Commit 7cbb1133f9a4328f5df41162c96438cc36527125 (2026-05-07),
 * patches/src/main/kotlin/app/revanced/patches/showly/misc/premium/Fingerprints.kt
 */
package app.morphe.patches.showly.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

private const val QONVERSION_INTERNAL = "Lcom/qonversion/android/sdk/internal/QonversionInternal;"

internal object PremiumRepoConstructorFingerprint : Fingerprint(
    strings = listOf("KEY_PREMIUM"),
)

internal object QonversionCheckEntitlementsFingerprint : Fingerprint(
    definingClass = QONVERSION_INTERNAL,
    name = "checkEntitlements",
)

internal object TraktLoginPaywallNavigationFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.ID, "actionTraktLoginToPaywall"),
    ),
)

internal object TraktUserVipFingerprint : Fingerprint(
    definingClass = "Lcom/michaldrabik/data_remote/trakt/model/User;",
    name = "getVip",
)
