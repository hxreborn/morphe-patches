/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.botim.misc.settings.markPatchApplied
import app.morphe.patches.botim.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.botimMainTabsExtensionPatch
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/botim/navigation/MainTabs;"

@Suppress("unused")
val hideAllTabPatch: Patch = patch(
    name = "Hide All tab",
    description = "Hides the All tab from the bottom bar. Turn it on in the patches menu.",
) {
    dependsOn(botimMainTabsExtensionPatch, patchesSettingsPatch)
    compatibleWith(AppCompatibilities.BOTIM)

    execute {
        markPatchApplied("hideAllTab", hideAllTabPatch)

        val (allTabTypeCheck) = AllTabFragmentFactoryFingerprint.match().instructionMatches
        val allTabType = allTabTypeCheck.instruction.getReference<TypeReference>()!!.type

        mutableClassDefBy(EXTENSION_CLASS).replaceStub(
            "allTabType",
            1,
            """
                const-class v0, $allTabType
                return-object v0
            """,
        )

        TabMapFingerprint.method.apply {
            val returnIndex = findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).single()
            val tabsRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            addInstructions(
                returnIndex,
                """
                    invoke-static { v$tabsRegister }, $EXTENSION_CLASS->withoutAllTab(Ljava/util/Map;)Ljava/util/Map;
                    move-result-object v$tabsRegister
                """,
            )
        }
    }
}
