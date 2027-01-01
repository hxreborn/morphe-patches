/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess

private const val SETTINGS_PACKAGE = "Lcom/tradingview/tradingviewapp/feature/settings/impl"
internal const val SETTINGS_ISLAND = "$SETTINGS_PACKAGE/state/SettingsIsland;"
internal const val SETTINGS_ROW = "$SETTINGS_PACKAGE/state/SettingsRow;"
internal const val SETTINGS_ROW_TYPE = "$SETTINGS_PACKAGE/state/SettingsRowType;"
internal const val SETTINGS_ROW_CHEVRON = "$SETTINGS_PACKAGE/state/SettingsRowTrailing\$Chevron;"
internal const val BADGE_STATUS = "Lcom/tradingview/tradingviewapp/core/base/model/BadgeStatus;"

internal object SettingsIslandConstructorFingerprint : Fingerprint(
    definingClass = SETTINGS_ISLAND,
    name = "<init>",
    parameters = listOf("Ljava/util/List;"),
)

internal object SettingsRowConstructorFingerprint : Fingerprint(
    definingClass = SETTINGS_ROW,
    name = "<init>",
    parameters = listOf(
        SETTINGS_ROW_TYPE,
        "I",
        "Ljava/lang/Integer;",
        "Ljava/lang/Integer;",
        "L",
        "Z",
        "Z",
        BADGE_STATUS,
    ),
)

internal object SettingsRowClickFingerprint : Fingerprint(
    definingClass = "$SETTINGS_PACKAGE/view/SettingsScreenViewKt;",
    returnType = "L",
    parameters = listOf(SETTINGS_ROW, "L", "L", "L"),
    filters = listOf(fieldAccess(definingClass = SETTINGS_ROW_TYPE, name = "KEEP_SCREEN_ON")),
)

internal object SettingsScreenCreateViewFingerprint : Fingerprint(
    definingClass = "$SETTINGS_PACKAGE/view/SettingsFragment;",
    name = "onCreateView",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
)

internal object SettingsMenuSelectionFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/settings/impl/view/menu/SettingsMenuDelegate;",
    name = "onOptionsItemSelected",
    returnType = "Z",
    parameters = listOf("Landroid/view/MenuItem;"),
)

internal object SettingsMenuForwardableFingerprint : Fingerprint(
    classFingerprint = SettingsMenuSelectionFingerprint,
    name = "setMenuItemForwardable",
    returnType = "V",
    parameters = listOf("[I"),
    isStatic = false,
)
