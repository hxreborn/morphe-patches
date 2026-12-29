/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.string

internal const val SETTINGS_ROW_CLASS = "Lcom/oneweather/settingsv2/presentation/main/model/SettingsItem\$NavRow;"

private val addSettingsItem = methodCall(definingClass = "Ljava/util/List;", name = "add")

internal object SettingsRowsFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/settingsv2/presentation/main/SettingsMainFragment;",
    returnType = "V",
    isStatic = false,
    filters = listOf(
        string("lang_units"),
        addSettingsItem,
        addSettingsItem,
        newInstance(SETTINGS_ROW_CLASS, location = MatchAfterImmediately()),
        string("app_theme"),
    ),
)
