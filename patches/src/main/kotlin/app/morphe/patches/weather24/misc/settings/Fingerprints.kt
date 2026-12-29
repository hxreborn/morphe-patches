/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.weather24.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val SETTINGS_ITEM_CLASS = "Lcom/wetter/shared/ui/SettingsItemKt;"

internal object FunctionsCardRowsFingerprint : Fingerprint(
    definingClass = "Lcom/wetter/androidclient/content/settings/screen/SettingsScreenKt;",
    returnType = "Lkotlin/Unit;",
    isStatic = true,
    filters = listOf(
        string("settings.screen.FunctionsCard.<anonymous>", StringComparisonType.CONTAINS),
        methodCall(definingClass = SETTINGS_ITEM_CLASS, returnType = "V"),
    ),
)
