/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.misc.settings

import app.morphe.patcher.Fingerprint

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
