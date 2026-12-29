/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.joyn.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object AdsDisabledLogMessageFingerprint : Fingerprint(
    filters = listOf(string("Ads are disabled; skipping Ad SDK setup on the player")),
)

internal fun enableAdsCheckFingerprint(adsDisabledLogMessageType: String) = Fingerprint(
    filters = listOf(
        methodCall(name = "<init>", parameters = listOf("Landroid/content/Context;", "L")),
        methodCall(name = "invoke", returnType = "Ljava/lang/Object;", location = MatchAfterWithin(2)),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue", location = MatchAfterWithin(2)),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterWithin(1)),
        newInstance(adsDisabledLogMessageType),
    ),
)
