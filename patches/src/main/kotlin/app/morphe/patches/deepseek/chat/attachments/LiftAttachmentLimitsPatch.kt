/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.attachments

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.deepseek.shared.redirectKeyValueRead
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekAttachmentsExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val ATTACHMENT_LIMITS_CLASS = "Lapp/hxreborn/extension/deepseek/attachments/AttachmentLimits;"

private const val ATTACHMENT_ROWS_CLASS = "Lapp/hxreborn/extension/deepseek/attachments/AttachmentRows;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val FILE_COUNT_CALL = "$ATTACHMENT_LIMITS_CLASS->fileCount(I)I"

private const val FILE_SIZE_CALL = "$ATTACHMENT_LIMITS_CLASS->fileSize(I)I"

private const val FILE_COUNT_WRITE = 2

private const val FILE_SIZE_WRITE = 3

private fun Fingerprint.limitFileFeature() {
    val match = match()
    val method = match.method
    listOf(FILE_SIZE_WRITE to FILE_SIZE_CALL, FILE_COUNT_WRITE to FILE_COUNT_CALL).forEach { (ordinal, call) ->
        val index = match.instructionMatches[ordinal].index
        val register = (method.getInstruction(index) as OneRegisterInstruction).registerA
        method.addInstructions(
            index,
            """
                invoke-static { v$register }, $call
                move-result v$register
            """,
        )
    }
}

@Suppress("unused")
val liftAttachmentLimitsPatch: Patch = patch(
    name = "Lift attachment limits",
    description = "Raises the app limits on attachment count and size and can accept any file type. " +
        "Adds rows in the Message box section for each. A value lower than the server limit keeps the server limit. " +
        "The server may still refuse a file.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekAttachmentsExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("liftAttachmentLimits", liftAttachmentLimitsPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addAttachmentRows", ATTACHMENT_ROWS_CLASS)

        redirectKeyValueRead(
            FileCountGetterFingerprint.match(),
            ATTACHMENT_LIMITS_CLASS,
            "containsFileCount",
            "readFileCount",
        )
        redirectKeyValueRead(
            FileSizeGetterFingerprint.match(),
            ATTACHMENT_LIMITS_CLASS,
            "containsFileSize",
            "readFileSize",
        )
        FileFeatureParsedConstructorFingerprint.limitFileFeature()
        FileFeatureDefaultConstructorFingerprint.limitFileFeature()

        val selection = AttachmentSelectionFingerprint.match()
        val containsIndex = selection.instructionMatches.last().index
        val contains = selection.method.getInstruction<FiveRegisterInstruction>(containsIndex)
        if (contains.opcode != Opcode.INVOKE_INTERFACE) {
            throw PatchException("Attachment selection checks file types with ${contains.opcode}")
        }
        selection.method.replaceInstruction(
            containsIndex,
            "invoke-static { v${contains.registerC}, v${contains.registerD} }, " +
                "$ATTACHMENT_LIMITS_CLASS->acceptsFileType(Ljava/util/Set;Ljava/lang/Object;)Z",
        )
    }
}
