/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.fpsoverlay.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val OBJECT = "Ljava/lang/Object;"

private const val TILE = "Lcom/example/fps_overlay/OverlayQuickSettingsTile;"

private const val WIDGET = "Lcom/example/fps_overlay/OverlayToggleWidget;"

private const val TIER_PREFERENCE = "flutter.purchase_tier"

private val tierCheck = methodCall(definingClass = OBJECT, name = "equals", returnType = "Z", parameters = listOf(OBJECT))

private val tierCheckResult = opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately())

internal object TileRefreshFingerprint : Fingerprint(
    definingClass = TILE,
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
    strings = listOf(TIER_PREFERENCE),
    filters = listOf(tierCheck, tierCheckResult),
)

internal object TileClickFingerprint : Fingerprint(
    definingClass = TILE,
    name = "onClick",
    strings = listOf(TIER_PREFERENCE),
    filters = listOf(tierCheck, tierCheckResult),
)

internal object WidgetReceiveFingerprint : Fingerprint(
    definingClass = WIDGET,
    name = "onReceive",
    strings = listOf(TIER_PREFERENCE),
    filters = listOf(tierCheck, tierCheckResult),
)

internal object WidgetUpdateFingerprint : Fingerprint(
    definingClass = WIDGET,
    name = "onUpdate",
    strings = listOf(TIER_PREFERENCE),
    filters = listOf(tierCheck, tierCheckResult),
)
