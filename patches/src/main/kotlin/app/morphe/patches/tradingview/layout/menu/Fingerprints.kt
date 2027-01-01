/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.menu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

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

internal object MenuMainRowsFingerprint : Fingerprint(
    definingClass = "$MENU_PACKAGE/presenter/mapper/MenuSectionStateMapper;",
    returnType = "Ljava/util/List;",
    filters = listOf(
        fieldAccess(definingClass = REFER_FRIEND_ITEM, name = "INSTANCE", opcode = Opcode.SGET_OBJECT),
        methodCall(name = "add", returnType = "Z"),
        fieldAccess(definingClass = RATE_US_ITEM, name = "INSTANCE", opcode = Opcode.SGET_OBJECT),
        methodCall(name = "add", returnType = "Z"),
    ),
)

internal object ProfileMenuCardFingerprint : Fingerprint(
    definingClass = "$MENU_PACKAGE/view/components/MenuButtonsViewKt;",
    name = "profileMenuItems",
    returnType = "V",
    parameters = listOf("Landroidx/compose/foundation/lazy/LazyListScope;", "Ljava/util/List;", "Lkotlin/jvm/functions/Function1;"),
)
