/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.datalake.misc.mocklocation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object DevelopmentSettingsReadFingerprint : Fingerprint(
    parameters = listOf("Lcom/facebook/react/bridge/Promise;"),
    filters = listOf(
        string("development_settings_enabled"),
        methodCall(definingClass = "Landroid/provider/Settings\$Global;", name = "getInt"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

internal object MockLocationCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(string("android.permission.ACCESS_MOCK_LOCATION")),
)

internal object MockedLocationFlagFingerprint : Fingerprint(
    filters = listOf(
        string("mocked"),
        methodCall(definingClass = "Landroid/location/Location;", name = "isFromMockProvider"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)
