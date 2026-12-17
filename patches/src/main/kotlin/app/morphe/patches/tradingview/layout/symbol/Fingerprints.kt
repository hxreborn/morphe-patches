/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.symbol

import app.morphe.patcher.Fingerprint

private const val SOCIAL_CONTENT_DELEGATE =
    "Lcom/tradingview/tradingviewapp/symbol/curtain/impl/symbol/view/delegate/SocialContentDelegate;"
internal const val SOCIAL_TAB = "Lcom/tradingview/tradingviewapp/symbol/curtain/api/model/SocialTab;"

internal object SymbolPagesFingerprint : Fingerprint(
    definingClass = SOCIAL_CONTENT_DELEGATE,
    name = "createTabs",
    returnType = "Ljava/util/List;",
    parameters = listOf("Z"),
)

internal object SymbolTabChipsFingerprint : Fingerprint(
    definingClass = SOCIAL_CONTENT_DELEGATE,
    name = "updateTabs",
    returnType = "V",
    parameters = listOf(SOCIAL_TAB),
)
