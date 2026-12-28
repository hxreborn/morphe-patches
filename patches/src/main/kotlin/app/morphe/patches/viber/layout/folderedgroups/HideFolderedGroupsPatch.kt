/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.folderedgroups

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberHideFolderedGroupsExtensionPatch
import app.morphe.patches.shared.misc.smali.addFieldReader
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.viber.layout.unfiled.FolderEntityFingerprint
import app.morphe.patches.viber.layout.unfiled.FolderSelectionFingerprint
import app.morphe.patches.viber.layout.unfiled.fieldWrittenFromParameter
import app.morphe.patches.viber.layout.unfiled.folderConstructorFingerprint
import app.morphe.patches.viber.layout.unfiled.folderQueryDispatcher
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/viber/folders/FolderedGroups;"
private const val FOLDER_TYPE_PARAMETER_INDEX = 2

@Suppress("unused")
val hideFolderedGroupsPatch: Patch = patch(
    name = "Hide foldered groups",
    description = "Hides groups and communities in your folders from the All tab. " +
        "Turn it on in the patches menu.",
) {
    dependsOn(viberHideFolderedGroupsExtensionPatch)
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        val folder = FolderEntityFingerprint.match().classDef
        val constructor = folderConstructorFingerprint(folder.type).method
        val readType = mutableClassDefBy(folder)
            .addFieldReader(constructor.fieldWrittenFromParameter(FOLDER_TYPE_PARAMETER_INDEX, "I"))
        val extension = mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR)
        extension.replaceStub("folderType", 1, """
            check-cast p0, ${folder.type}
            invoke-virtual {p0}, $readType
            move-result p0
            return p0
        """)
        val (_, newQuery, _) = MainListQueryFingerprint.match().instructionMatches
        val queryType = newQuery.instruction.getReference<TypeReference>()!!.type
        extension.replaceStub("hasMainListQueryType", 1, """
            instance-of p0, p0, $queryType
            return p0
        """)
        FolderSelectionFingerprint.method.addInstruction(
            0, "invoke-static {p1}, $EXTENSION_CLASS_DESCRIPTOR->selectFolder(Ljava/lang/Object;)V",
        )
        val dispatcher = folderQueryDispatcher()
        dispatcher.findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
            val returned = dispatcher.getInstruction<OneRegisterInstruction>(index).registerA
            dispatcher.addInstructionsAtControlFlowLabel(index, """
                invoke-static {p0, v$returned}, $EXTENSION_CLASS_DESCRIPTOR->filterSelection(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$returned
            """)
        }
        markPatchApplied("hideFolderedGroups", hideFolderedGroupsPatch)
    }
}
