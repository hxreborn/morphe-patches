/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.viewmode

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import app.morphe.patches.shared.misc.extension.readeraLibraryViewModesExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/readera/library/LibraryViewMenu;"

@Suppress("unused")
val libraryViewModesPatch = patch(
    name = "Library view modes",
    description = "Adds Full, Brief, Thumbnails and Grid layouts for book lists to the library menu.",
) {
    dependsOn(readeraLibraryViewModesExtensionPatch)
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(patchesSettingsPatch, disableSignatureChecksPatch)

    execute {
        registerReadEraPatch("Library view modes", "Lists books as Full, Brief, Thumbnails or Grid, picked from the library menu")
        val viewModeClass = ViewModeEnumFingerprint.classDef
        val savedViewMode = viewModeClass.fields.single {
            it.type == viewModeClass.type && AccessFlags.STATIC.isSet(it.accessFlags) &&
                !AccessFlags.FINAL.isSet(it.accessFlags)
        }
        val viewModeItemId = viewModeClass.fields.single {
            it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags)
        }

        CurrentViewModeFingerprint.let {
            val (_, _, _, defaultModeRead, _) = it.instructionMatches
            val defaultModeIndex = defaultModeRead.index
            val register = it.method.getInstruction<OneRegisterInstruction>(defaultModeIndex).registerA
            it.method.replaceInstruction(defaultModeIndex, "sget-object v$register, $savedViewMode")
        }

        LibraryOptionsMenuFingerprint.method.apply {
            val (filterItemLiteral, _, _, _, _) = LibraryOptionsMenuFingerprint.instructionMatches
            val filterIndex = filterItemLiteral.index
            val filterItemId = getInstruction<WideLiteralInstruction>(filterIndex).wideLiteral

            findInstructionIndicesReversed(Opcode.RETURN_VOID)
                .filter { it > filterIndex }
                .forEach { returnIndex ->
                    addInstructions(
                        returnIndex,
                        """
                            const t1, $filterItemId
                            invoke-static { }, ${CurrentViewModeFingerprint.method}
                            move-result-object t2
                            iget t2, t2, $viewModeItemId
                            invoke-static { p1, t1, t2 }, $EXTENSION_CLASS_DESCRIPTOR->show(Landroid/view/Menu;II)V
                        """,
                    )
                }
        }
    }
}
