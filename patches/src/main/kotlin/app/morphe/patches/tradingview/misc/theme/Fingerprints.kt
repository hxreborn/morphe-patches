/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.Opcode

internal const val DESIGN_COLORS_CLASS =
    "Lcom/tradingview/lib/design/system/tokens/compose/styles/colors/DsAppColors;"

internal const val DESIGN_FILL_CLASS =
    "Lcom/tradingview/lib/design/system/tokens/compose/styles/colors/DsAppColors\$Fill;"

internal const val APP_COLORS_CLASS = "Lcom/tradingview/tradingviewapp/compose/styles/AppColors;"

internal object PaletteColorIdsFingerprint : Fingerprint(
    definingClass = "Lapp/hxreborn/extension/tradingview/theme/HostColorTable;",
    name = "paletteColorIds",
)

internal object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/component/App;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

internal object DesignPaletteFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(literal(0xFFF9F9F9L)),
)

internal object DesignFillColorsTextFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("Fill(primaryAccent=", ", primaryNeutralExtraHeavy="),
)

internal object DesignContentColorsTextFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("Content(primaryAccent=", ", primaryNeutralExtraHeavy="),
)

internal object LightDesignColorsFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/lib/design/system/tokens/compose/styles/colors/DsAppColorsLightBuilder;",
    returnType = DESIGN_COLORS_CLASS,
)

internal object DarkDesignColorsFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/lib/design/system/tokens/compose/styles/colors/DsAppColorsDarkBuilder;",
    returnType = DESIGN_COLORS_CLASS,
)

internal object LightAppColorsFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/compose/theme/ColorsThemeViewKt;",
    name = "appLightColors-E1ky2n0\$default",
)

internal object DarkAppColorsFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/compose/theme/ColorsThemeViewKt;",
    name = "appDarkColors-E1ky2n0\$default",
)

private const val ORDER_TICKET_VIEWS = "Lcom/tradingview/tradingviewapp/feature/orderticket/impl/view"

internal object OrderSideTextFingerprint : Fingerprint(
    definingClass = "$ORDER_TICKET_VIEWS/primitive/OrderTicketDirectionSegmentViewKt;",
    name = "sideTextColor",
)

internal object OrderSubmitButtonFingerprint : Fingerprint(
    definingClass = "$ORDER_TICKET_VIEWS/bdui/OrderTicketSubmitViewKt;",
    name = "SubmitButton",
)

internal object CompactOrderSideButtonFingerprint : Fingerprint(
    definingClass = "$ORDER_TICKET_VIEWS/compact/CompactOrderTicketPanelViewKt;",
    name = "SideButton",
)

internal object ReplayTradingPanelFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/chart/impl/module/replay/menu/chartpanel/ChartTradingPanelIdleViewKt;",
    name = "Content",
)

internal object TradingActivityBarFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/symbol/curtain/impl/detailsnative/view/compose/items/TwoSegmentsBarWithLabelsItemViewKt;",
    name = "TwoSegmentsProgressBar",
)

internal fun colorFieldWriteFingerprint(className: String, field: String) = Fingerprint(
    definingClass = className,
    filters = listOf(fieldAccess(definingClass = className, name = field, type = "J", opcode = Opcode.IPUT_WIDE)),
)
