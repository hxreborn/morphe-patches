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

private const val TAB_NAVIGATOR_CLASS = "Lcom/tradingview/tradingviewapp/main/router/TabViewNavigatorImpl;"
internal const val BOTTOM_TABS_CLASS = "Lcom/tradingview/tradingviewapp/core/base/model/BottomTabs;"

internal object TabNavigatorConstructorFingerprint : Fingerprint(
    definingClass = TAB_NAVIGATOR_CLASS,
    name = "<init>",
    returnType = "V",
    filters = listOf(
        methodCall(name = "default", parameters = listOf(), returnType = BOTTOM_TABS_CLASS),
        methodCall(name = "MutableStateFlow", location = InstructionLocation.MatchAfterWithin(1)),
    ),
)

internal object CurrentTabFragmentFingerprint : Fingerprint(
    definingClass = TAB_NAVIGATOR_CLASS,
    name = "curTabFragment",
    returnType = "Landroidx/fragment/app/Fragment;",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "getCurrentItem", parameters = listOf(), returnType = "I"),
        methodCall(definingClass = "Ljava/util/List;", name = "size"),
        methodCall(definingClass = "Landroidx/fragment/app/FragmentManager;", name = "getFragments"),
        methodCall(
            definingClass = "Ljava/util/List;",
            name = "get",
            location = InstructionLocation.MatchAfterWithin(1),
        ),
    ),
)
