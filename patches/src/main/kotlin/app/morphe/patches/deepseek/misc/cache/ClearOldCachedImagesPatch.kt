/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.cache

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.ApplicationAttachFingerprint
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekCacheExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode

private const val CACHE_CLEANUP_CLASS = "Lapp/hxreborn/extension/deepseek/cache/CacheCleanup;"

private const val CACHE_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/cache/CacheRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

@Suppress("unused")
val clearOldCachedImagesPatch: Patch = patch(
    name = "Clear old cached images",
    description = "Deletes cached images and chart renders that are older than 3, 7 or 30 days when DeepSeek " +
        "starts. Adds a Storage section with an age row to the patches menu. The cleanup runs at most once a day, " +
        "so a changed age applies after the next daily cleanup. Off until you pick an age.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekCacheExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("clearOldCachedImages", clearOldCachedImagesPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addCacheRow", CACHE_ROW_CLASS)
        val attach = ApplicationAttachFingerprint.method
        attach.addInstruction(
            attach.indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
            "invoke-static { p0 }, $CACHE_CLEANUP_CLASS->run(Landroid/content/Context;)V",
        )
    }
}
