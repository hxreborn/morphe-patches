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
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val SETTINGS_READ_WINDOW = 3

private const val MOCK_FLAG_WINDOW = 4

internal object DevelopmentSettingsReadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/Promise;"),
    filters = listOf(
        string("development_settings_enabled"),
        methodCall(
            definingClass = "Landroid/provider/Settings\$Global;",
            name = "getInt",
            location = MatchAfterWithin(SETTINGS_READ_WINDOW),
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

internal object MockLocationCheckFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/gantix/JailMonkey/MockLocation/MockLocationCheck;",
            name = "isMockLocationOn",
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

internal object MockedLocationFlagFingerprint : Fingerprint(
    returnType = "Lcom/facebook/react/bridge/WritableMap;",
    parameters = listOf("Landroid/location/Location;"),
    filters = listOf(
        string("mocked"),
        methodCall(
            definingClass = "Landroid/location/Location;",
            name = "isFromMockProvider",
            location = MatchAfterWithin(MOCK_FLAG_WINDOW),
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)
