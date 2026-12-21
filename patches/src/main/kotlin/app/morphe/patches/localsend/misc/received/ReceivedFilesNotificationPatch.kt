/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.received

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.localsend.misc.settings.markPatchApplied
import app.morphe.patches.localsend.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.localsendReceivedFilesExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.asSequence
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.w3c.dom.Element

private const val ON_FILE_SAVED =
    "Lapp/hxreborn/extension/localsend/received/ReceivedFiles;->onFileSaved(Landroid/content/Context;[Ljava/lang/String;)V"

private const val ON_GALLERY_SAVING =
    "Lapp/hxreborn/extension/localsend/received/ReceivedFiles;->onGallerySaving(Landroid/content/Context;Ljava/lang/String;)V"

private const val ON_GALLERY_SAVED = "Lapp/hxreborn/extension/localsend/received/ReceivedFiles;->onGallerySaved()V"

private const val ACTIVITY_TYPE = "Landroid/app/Activity;"

private const val RECEIVED_FILES = "Lapp/hxreborn/extension/localsend/received/ReceivedFiles;"
private const val FILE_PROVIDER = "com.crazecoder.openfile.FileProvider"

private fun fileProviderAuthority() = document("AndroidManifest.xml").use { manifest ->
    manifest.getElementsByTagName("provider").asSequence().filterIsInstance<Element>()
        .firstOrNull { it.getAttribute("android:name") == FILE_PROVIDER }
        ?.getAttribute("android:authorities")
        .orEmpty()
}

@Suppress("unused")
val receivedFilesNotificationPatch: Patch = patch(
    name = "Notify on received files",
    description = "Shows a notification when a file arrives while LocalSend is closed. " +
        "Tapping it opens the file and Share sends it on. Gallery photos and several files open LocalSend.",
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    dependsOn(localsendReceivedFilesExtensionPatch, addResourcesPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("receivedFilesNotification", receivedFilesNotificationPatch)
        addAppResources("localsend")
        mutableClassDefBy(RECEIVED_FILES).replaceStub(
            "fileProviderAuthority",
            1,
            """
                const-string v0, "${fileProviderAuthority()}"
                return-object v0
            """,
        )
        val scan = ScanFileFingerprint.match()
        val call = scan.method.implementation!!.instructions.elementAt(scan.instructionMatches.single().index)
            as FiveRegisterInstruction
        scan.method.addInstruction(
            scan.instructionMatches.single().index,
            "invoke-static { v${call.registerC}, v${call.registerD} }, $ON_FILE_SAVED",
        )
        val gallery = GallerySaveFingerprint.match()
        val activityField = gallery.classDef.fields.single { it.type == ACTIVITY_TYPE }
        gallery.method.addInstruction(gallery.instructionMatches.single().index, "invoke-static { }, $ON_GALLERY_SAVED")
        gallery.method.addInstructions(
            0,
            """
                iget-object v0, p0, ${descriptor(activityField)}
                invoke-static { v0, p1 }, $ON_GALLERY_SAVING
            """,
        )
    }
}
