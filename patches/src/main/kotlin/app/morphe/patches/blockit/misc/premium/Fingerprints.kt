/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.blockit.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.InstructionLocation.MatchAfterAnywhere
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val AD_REMOVE_KEY_WINDOW = 6
private const val AD_REMOVE_STORE_WINDOW = 2

private fun booleanPreferenceStore(location: InstructionLocation = MatchAfterAnywhere()) = anyInstruction(
    methodCall(definingClass = "Landroid/content/SharedPreferences\$Editor;", name = "putBoolean"),
    methodCall(
        parameters = listOf("Landroid/content/SharedPreferences;", "Ljava/lang/String;", "Z"),
        returnType = "V",
        opcodes = listOf(Opcode.INVOKE_STATIC),
    ),
    location = location,
)

internal object OwnedPurchasesFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Ljava/util/List;"),
    strings = listOf("owned INAPP purchases: ", "bag_six_owned", "sounds_owned"),
    filters = listOf(
        fieldAccess(type = "Z", opcode = Opcode.IPUT_BOOLEAN),
        string("is_ad_remove", location = MatchAfterWithin(AD_REMOVE_KEY_WINDOW)),
        booleanPreferenceStore(MatchAfterWithin(AD_REMOVE_STORE_WINDOW)),
        booleanPreferenceStore(),
        booleanPreferenceStore(),
    ),
)
