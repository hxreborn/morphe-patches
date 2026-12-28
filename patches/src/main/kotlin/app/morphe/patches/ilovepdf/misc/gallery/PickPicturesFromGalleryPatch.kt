/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ilovepdf.misc.gallery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.iLovePdfGalleryExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub

private const val GALLERY_BUTTON = "Lapp/hxreborn/extension/ilovepdf/gallery/GalleryButton;"

@Suppress("unused")
val pickPicturesFromGalleryPatch = patch(
    name = "Pick pictures from the gallery",
    description = "Adds a Gallery button to tools that take pictures. It opens the Android photo picker.",
) {
    dependsOn(iLovePdfGalleryExtensionPatch)
    compatibleWith(AppCompatibilities.ILOVEPDF)

    execute {
        val selectFile = SelectFileFingerprint.originalMethod
        val convertPath = ConvertPathToFileModelFingerprint.originalMethod
        val converter = convertPath.definingClass
        with(mutableClassDefBy(GALLERY_BUTTON)) {
            replaceResourceIdStubs(ResourceType.STRING, mapOf("titleId" to "gallery", "errorId" to "generic_error"))
            replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("iconId" to "baseline_photo_library_24"))
            replaceResourceIdStubs(ResourceType.COLOR, mapOf("iconColorId" to "toolbar_icon_color"))
            replaceStub(
                "select",
                3,
                """
                    check-cast p0, ${selectFile.definingClass}
                    sget-object v0, $converter->INSTANCE:$converter
                    invoke-virtual { v0, p1 }, ${descriptor(convertPath)}
                    move-result-object v0
                    invoke-virtual { p0, v0 }, ${descriptor(selectFile)}
                    return-void
                """,
            )
        }

        val getSelection = SetupToolTopBarFingerprint.classDef.methods.single { it.name == "getViewModel" }
        SetupToolTopBarFingerprint.addGalleryButton(
            """
                invoke-virtual { p0 }, $FILE_SELECTION_FRAGMENT->requireActivity()Landroidx/fragment/app/FragmentActivity;
                move-result-object v0
                invoke-direct { p0 }, ${descriptor(getSelection)}
                move-result-object v3
                invoke-static { v0, v1, v2, v3 }, $GALLERY_BUTTON->addToTool(Landroid/app/Activity;Landroid/view/Menu;Ljava/util/List;Ljava/lang/Object;)V
            """,
        )
        SetupImageChooserTopBarFingerprint.addGalleryButton(
            "invoke-static { p0, v1, v2 }, " +
                "$GALLERY_BUTTON->addToImageChooser(Landroid/app/Activity;Landroid/view/Menu;Ljava/util/List;)V",
        )
    }
}

private fun Fingerprint.addGalleryButton(addButton: String) {
    val (binding, toolbar) = instructionMatches.map { descriptor(it.fieldReference) }
    val extensions = classDef.fields.single { it.name == "extensions" }
    method.addInstructions(
        method.instructions.lastIndex,
        """
            iget-object v1, p0, $binding
            iget-object v1, v1, $toolbar
            invoke-virtual { v1 }, $MATERIAL_TOOLBAR->getMenu()Landroid/view/Menu;
            move-result-object v1
            iget-object v2, p0, ${descriptor(extensions)}
            $addButton
        """,
    )
}
