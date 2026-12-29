/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.layout.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.botim.misc.premium.SduiCollectionItemsFingerprint
import app.morphe.patches.botim.misc.settings.markPatchApplied
import app.morphe.patches.botim.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.botimRemoveHomeSectionsExtensionPatch
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/botim/home/HomeSections;"

@Suppress("unused")
val removeHomeSectionsPatch: Patch = patch(
    name = "Remove Home sections",
    description = "Removes the Services grid, Discover more banners and the search bar from Home.",
) {
    dependsOn(botimRemoveHomeSectionsExtensionPatch, patchesSettingsPatch)
    compatibleWith(AppCompatibilities.BOTIM)

    execute {
        markPatchApplied("removeHomeSections", removeHomeSectionsPatch)

        MainUiStateConstructorFingerprint.method.apply {
            val searchBarType = parameterTypes[SEARCH_BAR_PARAMETER_INDEX].toString()
            if (searchBarType != "Z") {
                throw PatchException(
                    "Expected boolean showSearchBar at parameter $SEARCH_BAR_PARAMETER_INDEX, got $searchBarType",
                )
            }
            val searchBar = parameterRegister(SEARCH_BAR_PARAMETER_INDEX)
            addInstructions(
                0,
                """
                    invoke-static/range { $searchBar .. $searchBar }, $EXTENSION_CLASS->showsSearchBar(Z)Z
                    move-result $searchBar
                """,
            )
        }

        SduiCollectionItemsFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
                val listRegister = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructionsAtControlFlowLabel(
                    index,
                    """
                        invoke-static { v$listRegister }, $EXTENSION_CLASS->withoutServicesAndDiscover(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$listRegister
                    """,
                )
            }
        }
    }
}
