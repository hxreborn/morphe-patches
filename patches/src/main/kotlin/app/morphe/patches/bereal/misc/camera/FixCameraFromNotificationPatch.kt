/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.camera

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val fixCameraFromNotificationPatch: Patch = patch(
    name = "Fix camera from notification",
    description = "Opens the camera when you tap the Time to BeReal notification, even if BeReal was closed.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("${BEREAL_EXTENSION_PACKAGE}camera/NotificationCamera;", fixCameraFromNotificationPatch)

        NewMomentCleanupFingerprint.match().apply {
            val (_, _, transaction) = instructionMatches
            val registers = transaction.getInstruction<FiveRegisterInstruction>()
            val suspendBlockType = transaction.methodReference.parameterTypes.first()
            method.replaceInstruction(
                transaction.index,
                "invoke-interface { v${registers.registerD}, v${registers.registerE} }, " +
                    "$suspendBlockType->invoke(Ljava/lang/Object;)Ljava/lang/Object;",
            )
        }
    }
}
