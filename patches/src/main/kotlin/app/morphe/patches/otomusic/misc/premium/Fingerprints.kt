/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.otomusic.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val SHARED_PREFERENCES_TYPE = "Landroid/content/SharedPreferences;"
private const val PREMIUM_PREFERENCE_KEY = "pref_show_song_duration"

internal object SigningCertificateCheckFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/piyush/taglib/TagLib;", name = "containerTag", opcode = Opcode.INVOKE_STATIC),
        methodCall(definingClass = "Ljava/util/Set;", name = "contains", opcode = Opcode.INVOKE_INTERFACE),
    ),
)

internal object PremiumStateSeedFingerprint : Fingerprint(
    filters = listOf(
        string(PREMIUM_PREFERENCE_KEY),
        opcode(Opcode.CONST_4, MatchAfterImmediately()),
        methodCall(definingClass = SHARED_PREFERENCES_TYPE, name = "getBoolean", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

internal object PremiumStateListenerFingerprint : Fingerprint(
    name = "onSharedPreferenceChanged",
    returnType = "V",
    filters = listOf(
        string(PREMIUM_PREFERENCE_KEY),
        methodCall(definingClass = SHARED_PREFERENCES_TYPE, name = "getBoolean"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)
