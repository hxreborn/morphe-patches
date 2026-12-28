/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.awake

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.localsend.misc.settings.SwitchHooks
import app.morphe.patches.localsend.misc.settings.markPatchApplied
import app.morphe.patches.localsend.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.dart.NativeMethods
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.readInt

private const val PLATFORM_CHECK_CALL_OFFSET = 8
private const val WAKELOCK_CHECK_HOOK_SLOT = 0
private const val WAKELOCK_CHECK_ORIGINAL_SLOT = 1
private val WAKELOCK_GETTER_TAIL = MaskedPattern(
    "wakelock getter platform check",
    "40 00 80 d2 20 b0 00 b8 ?? ?? ?? 94 ef 03 1d aa fd 79 c1 a8 c0 03 5f d6",
)

private fun ByteArray.keepScreenOn() {
    val methods = NativeMethods(this)
    val call = WAKELOCK_GETTER_TAIL.indicesIn(this).map { it + PLATFORM_CHECK_CALL_OFFSET }.singleOrNull { address ->
        Arm64.isBranchLink(readInt(address)) &&
            Arm64.branchLinkTarget(readInt(address), address) == methods.containing(address).end
    } ?: throw PatchException("Expected one screen wakelock platform check")
    SwitchHooks(this, "keep_screen_on").redirectCall(call, WAKELOCK_CHECK_HOOK_SLOT, WAKELOCK_CHECK_ORIGINAL_SLOT)
}

@Suppress("unused")
val keepScreenOnPatch: Patch = patch(
    name = "Keep screen on during transfers",
    description = "Keeps the screen on while LocalSend sends or receives files.",
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("keepScreenOn", keepScreenOnPatch)
        val library = dartAotLibrary()
        library.writeBytes(library.readBytes().apply { keepScreenOn() })
    }
}
