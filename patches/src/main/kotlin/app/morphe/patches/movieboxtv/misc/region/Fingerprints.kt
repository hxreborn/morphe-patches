/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.region

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val SELECTED_REGION_KEY = "k_tv_selected_region_iso"

private const val SETTINGS_SCREEN = "Lcom/transsion/subroom/fragment/SettingsFragment;"
private const val KEY_VALUE_STORE = "Lcom/tencent/mmkv/MMKV;"
private const val STRING = "Ljava/lang/String;"

internal object SelectedRegionReadFingerprint : Fingerprint(
    returnType = STRING,
    parameters = listOf(STRING, STRING),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        methodCall(parameters = listOf(), returnType = KEY_VALUE_STORE, location = MatchAfterImmediately()),
        string(SELECTED_REGION_KEY),
        methodCall(definingClass = KEY_VALUE_STORE, name = "getString"),
    ),
)

internal object SelectedRegionSaveFingerprint : Fingerprint(
    definingClass = SETTINGS_SCREEN,
    returnType = "V",
    parameters = listOf(STRING),
    filters = listOf(
        string(SELECTED_REGION_KEY),
        methodCall(definingClass = KEY_VALUE_STORE, name = "putString"),
    ),
)

internal object MainReloadRequestFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("key_need_refresh_main_after_language_switch"),
        methodCall(definingClass = KEY_VALUE_STORE, name = "putBoolean"),
    ),
)
