/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.openfile

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.localsend.misc.settings.SwitchHooks
import app.morphe.patches.localsend.misc.settings.markPatchApplied
import app.morphe.patches.localsend.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.readInt

private const val LABEL_HOOK_SLOT = 0
private const val CLOSE_HOOK_SLOT = 1
private const val LABEL_ORIGINAL_SLOT = 2
private const val CLOSE_ORIGINAL_SLOT = 3
private const val TICK_CLOSE_CALL = 0x74
private const val LABEL_COUNTDOWN_LOAD = 12
private const val LABEL_INTERPOLATE_CALL = 52
private const val FIELD_OFFSET_SHIFT = 12
private const val FIELD_OFFSET_MASK = 0x1ff

private val COUNTDOWN_TICK = MaskedPattern(
    "open file countdown tick",
    "01 ?? ?? f8 3f 04 00 f1 ?? ?? ?? 54 ?? ?? ?? 91 ?? ?? ?? f9 ?? ?? ?? 94 a1 83 5f f8 e2 03 00 aa " +
        "?? ?? ?? ?? ?? ?? ?? 14 a1 0b 40 f9 20 f0 5f f8 00 7c 4c d3 ?? ?? ?? d1 be 7a 7e f8 c0 03 3f d6 " +
        "?? ?? ?? f8 ?? ?? ?? b8 ?? ?? 1c 8b ?? ?? ?? b8 ?? ?? 1c 8b 1f 00 16 6b ?? ?? ?? 54 ?? ?? ?? b8 " +
        "?? ?? 1c 8b 3f 00 16 6b ?? ?? ?? 54 e0 59 00 a9 ?? ?? ?? f9 ?? ?? ?? ??",
)
private val COUNTDOWN_LABEL = MaskedPattern(
    "countdown button label",
    "?? ?? ?? f9 50 30 01 b8 ?? ?? ?? f8 03 ?? ?? f8 60 78 7f 93 7f 04 80 eb 60 00 00 54 ?? ?? ?? 94 " +
        "03 70 00 f8 40 70 01 b8 ?? ?? ?? f9 50 b0 01 b8 e2 01 00 f9 ?? ?? ?? ??",
)

private fun fieldOffset(load: Int) = (load ushr FIELD_OFFSET_SHIFT) and FIELD_OFFSET_MASK

private fun ByteArray.keepOpenFilePrompt() {
    val tickStart = COUNTDOWN_TICK.singleIn(this)
    val countdown = fieldOffset(readInt(tickStart))
    val labelStart = COUNTDOWN_LABEL.indicesIn(this).singleOrNull { start ->
        fieldOffset(readInt(start + LABEL_COUNTDOWN_LOAD)) == countdown &&
            Arm64.isBranchLink(readInt(start + LABEL_INTERPOLATE_CALL))
    } ?: throw PatchException("Expected one open file dialog Close label")
    SwitchHooks(this, "open_file_dialog").apply {
        redirectCall(labelStart + LABEL_INTERPOLATE_CALL, LABEL_HOOK_SLOT, LABEL_ORIGINAL_SLOT)
        redirectCall(tickStart + TICK_CLOSE_CALL, CLOSE_HOOK_SLOT, CLOSE_ORIGINAL_SLOT)
    }
}

@Suppress("unused")
val keepOpenFilePromptPatch: Patch = patch(
    name = "Keep received file prompt open",
    description = "Keeps the Open file prompt on screen after a Quick Save until you close it. " +
        "LocalSend closes it after 5 seconds without this patch.",
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    dependsOn(addResourcesPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("keepOpenFilePrompt", keepOpenFilePromptPatch)
        addAppResources("localsend")
        val library = dartAotLibrary()
        library.writeBytes(library.readBytes().apply { keepOpenFilePrompt() })
    }
}
