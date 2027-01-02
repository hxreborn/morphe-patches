/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.athan.misc.share

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.athan.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.hostedcomponents.TRANSLUCENT_THEME
import app.morphe.patches.shared.misc.hostedcomponents.googleSignInActivityHost
import app.morphe.patches.shared.misc.manifest.addPrivateActivity
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import app.morphe.patches.shared.misc.extension.athanSaveImagesToGalleryExtensionPatch

private const val SAVE_IMAGE_ACTIVITY = "app.hxreborn.extension.athan.share.SaveImageActivity"

private val hostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)

private val saveImageActivityPatch = patch {
    dependsOn(athanSaveImagesToGalleryExtensionPatch, hostedComponents.patch)
    execute {
        hostedComponents.host(SAVE_IMAGE_ACTIVITY, googleSignInActivityHost)
        document("AndroidManifest.xml").use { document ->
            document.addPrivateActivity(SAVE_IMAGE_ACTIVITY, TRANSLUCENT_THEME, excludeFromRecents = true)
        }
    }
}

@Suppress("unused")
val saveImagesToGalleryPatch = patch(
    name = "Save images to gallery",
    description = "Adds a Save to gallery option to the share sheet of verse, dua and greeting card images. " +
        "Requires Android 10 or newer.",
) {
    compatibleWith(AppCompatibilities.ATHAN)
    dependsOn(spoofSignaturePatch, saveImageActivityPatch)

    execute {
        val extensionChooser = "L${SAVE_IMAGE_ACTIVITY.replace('.', '/')};->createChooser" +
            "(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;"

        CreateChooserFingerprint.matchAll(8..8).forEach { match ->
            val method = match.method
            method.findInstructionIndicesReversedOrThrow(methodCall(CREATE_CHOOSER)).forEach { index ->
                val invoke = method.getInstruction<FiveRegisterInstruction>(index)
                method.replaceInstruction(
                    index,
                    "invoke-static { v${invoke.registerC}, v${invoke.registerD} }, $extensionChooser",
                )
            }
        }
    }
}
