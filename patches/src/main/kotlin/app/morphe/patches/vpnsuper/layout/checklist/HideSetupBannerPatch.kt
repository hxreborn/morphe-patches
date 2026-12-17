/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.vpnsuper.layout.checklist

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.vpnsuperAppliedPatchesExtensionPatch
import app.morphe.patches.vpnsuper.misc.settings.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hideSetupBannerPatch: Patch = patch(
    name = "Hide setup banner",
    description = "Hides the Finish your setup banner on the home screen.",
) {
    compatibleWith(AppCompatibilities.VPN_SUPER)
    dependsOn(vpnsuperAppliedPatchesExtensionPatch)

    execute {
        markPatchApplied("hideSetupBanner", hideSetupBannerPatch)
        val homeStateType = HomeStateToStringFingerprint.matchOrNull()?.classDef?.type ?: return@execute
        val readers = checklistBannerArmReaderFingerprint(homeStateType).matchAll()
        val reader = readers.singleOrNull()
            ?: throw PatchException("Expected one checklist banner arm reader, found ${readers.size}")

        val (armRead) = reader.instructionMatches
        val register = reader.method.getInstruction<OneRegisterInstruction>(armRead.index).registerA
        reader.method.replaceInstruction(
            armRead.index,
            "sget-object v$register, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;",
        )
    }
}
