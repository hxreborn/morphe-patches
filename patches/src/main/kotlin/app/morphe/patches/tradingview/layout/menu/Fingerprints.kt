/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.layout.menu

import app.morphe.patcher.Fingerprint

private const val MENU_PACKAGE = "Lcom/tradingview/tradingviewapp/feature/menu/impl"
internal const val MENU_ITEM = "$MENU_PACKAGE/state/MenuItem;"
internal const val REFER_FRIEND_ITEM = "$MENU_PACKAGE/state/MenuItem\$ReferFriend;"
internal const val RATE_US_ITEM = "$MENU_PACKAGE/state/MenuItem\$RateUs;"

internal object MenuRowMapperFingerprint : Fingerprint(
    definingClass = "$MENU_PACKAGE/presenter/mapper/MenuSectionStateMapper;",
    name = "mapItem",
    returnType = "$MENU_PACKAGE/presenter/mapper/MenuItemUiState;",
    parameters = listOf(MENU_ITEM),
)

internal object ProfileMenuCardFingerprint : Fingerprint(
    definingClass = "$MENU_PACKAGE/view/components/MenuButtonsViewKt;",
    name = "profileMenuItems",
    returnType = "V",
    parameters = listOf("Landroidx/compose/foundation/lazy/LazyListScope;", "Ljava/util/List;", "Lkotlin/jvm/functions/Function1;"),
)
