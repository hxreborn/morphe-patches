/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.badge

import app.morphe.patcher.Fingerprint

internal const val BADGE_MODEL_PACKAGE = "Lcom/tradingview/tradingviewapp/feature/profile/model/user"

internal object OwnBadgeFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/profile/api/user/CurrentUser;",
    name = "getUserBadgeType",
    returnType = "$BADGE_MODEL_PACKAGE/UserBadgeType;",
    parameters = listOf(),
    isStatic = false,
)
