/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.layout.starttab

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val TAB_NAVIGATOR_CLASS = "Lcom/tradingview/tradingviewapp/main/router/TabViewNavigatorImpl;"
internal const val CHART_OVERLAY_STATE = "Lcom/tradingview/tradingviewapp/main/state/ChartOverlayState;"
internal const val CHART_OVERLAY_SAVED_STATE = "Lcom/tradingview/tradingviewapp/main/state/ChartOverlaySavedState;"
internal const val BOTTOM_TABS_CLASS = "Lcom/tradingview/tradingviewapp/core/base/model/BottomTabs;"

internal object TabNavigatorConstructorFingerprint : Fingerprint(
    definingClass = TAB_NAVIGATOR_CLASS,
    name = "<init>",
    returnType = "V",
    filters = listOf(
        methodCall(name = "default", parameters = listOf(), returnType = BOTTOM_TABS_CLASS),
        opcode(Opcode.MOVE_RESULT_OBJECT, InstructionLocation.MatchAfterImmediately()),
    ),
)

internal object CurrentTabFragmentFingerprint : Fingerprint(
    definingClass = TAB_NAVIGATOR_CLASS,
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "getCurrentItem", parameters = listOf(), returnType = "I"),
        methodCall(definingClass = "Ljava/util/List;", name = "size"),
        methodCall(name = "getChildFragmentManager"),
        opcode(Opcode.MOVE_RESULT_OBJECT, InstructionLocation.MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/util/List;", name = "get"),
    ),
)

internal object PagerFragmentFingerprint : Fingerprint(
    definingClass = TAB_NAVIGATOR_CLASS,
    name = "pagerFragment",
    filters = listOf(
        methodCall(name = "pageTag"),
        methodCall(parameters = listOf("Ljava/lang/String;")),
    ),
)

internal object ChartOverlayStateFingerprint : Fingerprint(
    definingClass = CHART_OVERLAY_STATE,
    name = "<init>",
    parameters = listOf(),
)
