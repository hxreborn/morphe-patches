/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.botim.misc.settings.markPatchApplied
import app.morphe.patches.botim.misc.settings.patchesSettingsPatch
import app.morphe.patches.botim.misc.signin.fixSignInPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.botimUnlockVipExtensionPatch
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/botim/premium/SduiCollections;"

@Suppress("unused")
val unlockVipPatch: Patch = patch(
    name = "Unlock VIP",
    description = "Removes ads and upgrade prompts. Shows the VIP badge in the header.",
) {
    dependsOn(botimUnlockVipExtensionPatch)
    compatibleWith(AppCompatibilities.BOTIM)

    dependsOn(fixSignInPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("unlockVip", unlockVipPatch)

        val mapper = SelfProfileMapperFingerprint.match()
        val moveResultIndex = mapper.instructionMatches.single().index + 1
        val register = mapper.method.getInstruction<OneRegisterInstruction>(moveResultIndex).registerA

        mapper.method.addInstruction(moveResultIndex + 1, "const/4 v$register, 0x1")

        VipUpsellCardFingerprint.method.returnEarly()

        SduiCollectionItemsFingerprint.matchOrNull()?.method?.apply {
            findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
                val listRegister = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructionsAtControlFlowLabel(
                    index,
                    """
                        invoke-static { v$listRegister }, $EXTENSION_CLASS->withoutVipUpsell(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$listRegister
                    """,
                )
            }
        }
    }
}
