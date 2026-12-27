/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.training

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patches.deepseek.shared.SerialDescriptorFingerprint
import app.morphe.patches.deepseek.shared.SerializerFingerprint
import app.morphe.patches.deepseek.shared.composableKey
import com.android.tools.smali.dexlib2.Opcode

internal object TrainingSwitchSectionFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;", "L", "L", "L", "I"),
    filters = listOf(
        composableKey(-0x35d93dee),
    ),
)

internal object TrainingToggleClickFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        string("allow_training_toggle", location = MatchAfterImmediately()),
    ),
)

internal object PreferencesUpdateDescriptorFingerprint :
    SerialDescriptorFingerprint("com.deepseek.chat.network.chat.model.users.UpdateUserPreferencesRequest")

internal object PreferencesUpdateSerializerFingerprint : SerializerFingerprint(PreferencesUpdateDescriptorFingerprint)
