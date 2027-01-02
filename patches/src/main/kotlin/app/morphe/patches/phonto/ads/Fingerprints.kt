/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.phonto.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val PHONTO_ACTIVITY = "Lcom/youthhr/phonto/PhontoActivity;"

internal object BannerAdFingerprint : Fingerprint(
    definingClass = PHONTO_ACTIVITY,
    name = "onCreate",
    filters = listOf(
        string("ad_free"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

internal object LoadInterstitialAdFingerprint : Fingerprint(
    definingClass = PHONTO_ACTIVITY,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("loadInterstitialIfPossible... ")),
)
