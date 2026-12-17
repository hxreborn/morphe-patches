/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.gallery

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.insertFirst

private val mediaPermissions = listOf(
    "android.permission.READ_MEDIA_IMAGES",
    "android.permission.READ_MEDIA_VISUAL_USER_SELECTED",
)

private val addMediaPermissionsPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            mediaPermissions.forEach { permission ->
                manifest.insertFirst(
                    document.createElement("uses-permission").apply {
                        setAttribute("android:name", permission)
                    },
                )
            }
        }
    }
}

@Suppress("unused")
val galleryPhotosPatch: Patch = patch(
    name = "Post from gallery",
    description = "Adds a gallery button to the camera for picking the back and front photo of your BeReal.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch, cameraScreenStatePatch, addMediaPermissionsPatch)

    execute {
        markFeaturePatched("${BEREAL_EXTENSION_PACKAGE}gallery/GalleryPhotos;", galleryPhotosPatch)
        mutableClassDefBy("${BEREAL_EXTENSION_PACKAGE}gallery/GalleryButton;").replaceResourceIdStubs(
            ResourceType.DRAWABLE,
            mapOf("photoIconId" to "ic_photo"),
        )
        val cameraViewModel = CameraViewModelFingerprint.match().classDef
        cameraBindFingerprint(cameraViewModel.type).method.addInstruction(
            0,
            "invoke-static/range { p0 .. p2 }, ${BEREAL_EXTENSION_PACKAGE}gallery/GalleryPhotos;->cameraOpened(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
        )
        CapturedPhotoTransformFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p2 }, ${BEREAL_EXTENSION_PACKAGE}gallery/GalleryPhotos;->replace(Z)Landroid/graphics/Bitmap;
                    move-result-object v0
                    if-eqz v0, :camera
                    move-object p0, v0
                    const/4 p1, 0x0
                    const/4 p2, 0x0
                """,
                ExternalLabel("camera", getInstruction(0)),
            )
        }
    }
}
