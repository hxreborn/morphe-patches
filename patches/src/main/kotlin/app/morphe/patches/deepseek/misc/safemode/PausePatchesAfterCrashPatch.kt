/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.safemode

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.ApplicationAttachFingerprint
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.DEEPSEEK_SETTINGS_CLASS
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekSafeModeExtensionPatch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CRASH_SAFE_MODE_CLASS = "Lapp/hxreborn/extension/deepseek/safemode/CrashSafeMode;"

@Suppress("unused")
val pausePatchesAfterCrashPatch: Patch = patch(
    name = "Pause patches after a crash",
    description = "Turns the patch switches off for one launch after DeepSeek crashes or stops responding in the " +
        "last five minutes, then shows a Patches paused notice. Needs Android 11 or later.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekSafeModeExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("pausePatchesAfterCrash", pausePatchesAfterCrashPatch)

        val method = ApplicationAttachFingerprint.method
        val initialize = method.indexOfFirstInstructionOrThrow {
            ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == DEEPSEEK_SETTINGS_CLASS && it.name == "initialize"
            } == true
        }
        method.addInstruction(
            initialize + 1,
            "invoke-static { p0 }, $CRASH_SAFE_MODE_CLASS->check(Landroid/content/Context;)V",
        )
    }
}
