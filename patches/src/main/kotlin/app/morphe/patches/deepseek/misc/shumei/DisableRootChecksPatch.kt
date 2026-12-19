/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.misc.shumei.nativechecks.disableNativeRootChecks
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekShumeiExtensionPatch
import app.morphe.patches.shared.misc.unselectedArm64StandardInstall
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val DEVICE_CHECK_OPTIONS_CLASS = "Lapp/hxreborn/extension/deepseek/shumei/DeviceCheckOptions;"

@Suppress("unused")
val disableRootChecksPatch: Patch = patch(
    name = "Disable root checks",
    description = "Reports no su, Magisk or root traces to the device check SDK. The native checks are off whatever the menu switch says.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekShumeiExtensionPatch, patchesSettingsPatch)
    availability(unselectedArm64StandardInstall)

    execute {
        markPatchApplied("disableRootChecks", disableRootChecksPatch)
        disableNativeRootChecks()
        NotCollectGetterFingerprint.method.apply {
            addInstructions(
                indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT),
                """
                    invoke-static { p0 }, $DEVICE_CHECK_OPTIONS_CLASS->withSuAndMagiskChecksNotCollected(Ljava/util/Set;)Ljava/util/Set;
                    move-result-object p0
                """,
            )
        }
        SystemPropertyListFingerprint.match().let { match ->
            val literal = match.instructionMatches[1]
            val register = (literal.instruction as OneRegisterInstruction).registerA
            match.method.addInstructions(
                literal.index + 1,
                """
                    invoke-static { v$register }, $DEVICE_CHECK_OPTIONS_CLASS->withDebuggablePropertyNotCollected(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }
    }
}
