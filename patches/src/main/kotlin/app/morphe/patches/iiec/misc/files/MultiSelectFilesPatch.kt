/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.iiec.misc.files

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.iiec.misc.fix.signature.bypassSignatureCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.iiecOpenMultipleFilesExtensionPatch
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/iiec/files/MultipleFileOpen;"
private const val ITEM_FILE_READER = "hxItemFile"

private val RESOURCE_ID_STUBS = mapOf(
    "listViewId" to "listView",
    "bottomBarId" to "bottom_bar_ll",
    "fileNameId" to "get_file_name",
    "openButtonId" to "get_file_save",
)

@Suppress("unused")
val multiSelectFilesPatch = patch(
    name = "Multi-select files in Open",
    description = "Adds multi-select to File > Open. Long-press a file to start selecting, tap more files to " +
        "add or remove them, then open them all at once in separate tabs. Select all and Clear appear in the " +
        "toolbar, and Back cancels the selection.",
) {
    compatibleWith(AppCompatibilities.PYDROID)

    dependsOn(bypassSignatureCheckPatch, iiecOpenMultipleFilesExtensionPatch)

    execute {
        val listViewMatch = FileListViewFingerprint.match()
        val (_, _, _, longClickListenerCall) = listViewMatch.instructionMatches
        val listViewRegister = listViewMatch.method
            .getInstruction<FiveRegisterInstruction>(longClickListenerCall.index).registerC
        listViewMatch.method.addInstruction(
            longClickListenerCall.index + 1,
            "invoke-static { v$listViewRegister }, $EXTENSION_CLASS->attach(Landroid/widget/ListView;)V",
        )

        val (itemFileRead, _) = FileItemClickFingerprint.instructionMatches
        val itemFile = itemFileRead.fieldReference!!
        val editorType = EditorActivityResultFingerprint.classDef.type

        val itemFileReader = mutableClassDefBy(listViewMatch.classDef).addStaticMethod(
            ITEM_FILE_READER,
            listOf("Ljava/lang/Object;"),
            "Ljava/io/File;",
            2,
            """
                instance-of v0, p0, ${itemFile.definingClass}
                if-eqz v0, :not_file
                check-cast p0, ${itemFile.definingClass}
                iget-object v0, p0, ${descriptor(itemFile)}
                return-object v0
                :not_file
                const/4 v0, 0x0
                return-object v0
            """,
        )

        mutableClassDefBy(EXTENSION_CLASS).apply {
            replaceResourceIdStubs(ResourceType.ID, RESOURCE_ID_STUBS)
            replaceStub(
                "itemFile",
                1,
                """
                    invoke-static { p0 }, $itemFileReader
                    move-result-object p0
                    return-object p0
                """,
            )
            replaceStub(
                "deliverResult",
                4,
                """
                    check-cast p0, $editorType
                    invoke-virtual { p0, p1, p2, p3 }, $editorType->onActivityResult(IILandroid/content/Intent;)V
                    return-void
                """,
            )
        }

        FilePickerMenuFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION_CLASS->addSelectionActions(Landroid/app/Activity;Landroid/view/Menu;)Z
                move-result t0
                if-eqz t0, :host_menu
                return t0
            """,
            ExternalLabel("host_menu", FilePickerMenuFingerprint.method.getInstruction(0)),
        )

        FilePickerBackFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->clearSelection(Landroid/app/Activity;)Z
                move-result t0
                if-eqz t0, :host_back
                return-void
            """,
            ExternalLabel("host_back", FilePickerBackFingerprint.method.getInstruction(0)),
        )

        EditorActivityResultFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1, p2, p3 }, $EXTENSION_CLASS->openMoreFiles(Landroid/app/Activity;IILandroid/content/Intent;)V",
        )
    }
}
