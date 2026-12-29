/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.echoequalizer.misc.notifications

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val runWithoutNotificationsPatch = patch(
    name = "Run without notifications",
    description = "Runs the equalizer, effects and saved profiles with notifications turned off.",
) {
    dependsOn(removePairipProtectionPatch)
    compatibleWith(AppCompatibilities.ECHO_EQUALIZER_RUN_WITHOUT_NOTIFICATIONS)

    execute {
        val viewModel = StartAllEffectsFingerprint.match().originalClassDef.type
        val notificationChecks = effectNotificationCheckFingerprint(viewModel).matchAll() +
            profileNotificationCheckFingerprint(viewModel).matchAll()

        notificationChecks.forEach { check ->
            val permissionState = check.instructionMatches.single { it.instruction.opcode == Opcode.MOVE_RESULT }
            val register = permissionState.getInstruction<OneRegisterInstruction>().registerA
            check.method.replaceInstruction(permissionState.index, "const/16 v$register, 0x0")
        }
    }
}
