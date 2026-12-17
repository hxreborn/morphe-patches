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
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object TrainingSwitchSectionFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;", "L", "L", "L", "I"),
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.settings.subpages.data_controls.TrainingSwitchSection (DataControlsSettingsPage.kt:",
            StringComparisonType.STARTS_WITH,
        ),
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

internal fun requestBoxingFingerprint(coroutineClass: String) = Fingerprint(
    definingClass = coroutineClass,
    filters = listOf(
        opcode(Opcode.NEW_INSTANCE),
        methodCall(smali = "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            name = "<init>",
            parameters = listOf("Ljava/lang/Boolean;"),
            opcode = Opcode.INVOKE_DIRECT,
            location = MatchAfterImmediately(),
        ),
    ),
)
