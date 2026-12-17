/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.layout.avatar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekAvatarExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ASSISTANT_AVATAR_CLASS = "Lapp/hxreborn/extension/deepseek/avatar/AssistantAvatar;"

private const val AVATAR_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/avatar/AvatarRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val SIZE_CALL_REGISTER_COUNT = 2

private const val IMAGE_ARGUMENT_COUNT = 8

private const val IMAGE_CHANGED_FLAGS = "0x180030"

private const val IMAGE_DEFAULT_FLAGS = "0x6a8"

@Suppress("unused")
val customAssistantAvatarPatch: Patch = patch(
    name = "Custom assistant avatar",
    description = "Shows the DeepSeek whale or your own picture beside assistant replies, with rows to choose " +
        "and remove the picture. Off keeps the stock look.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekAvatarExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("customAssistantAvatar", customAssistantAvatarPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addCustomAssistantAvatarRow", AVATAR_ROW_CLASS)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "deleteAssistantAvatarPicture", AVATAR_ROW_CLASS, "deleteSavedPicture")

        val cell = AssistantMessageCellFingerprint.match()
        val flagRead = cell.instructionMatches.last()
        if (flagRead.instruction.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("The assistant avatar flag is not read into a register")
        }
        val flagRegister = (flagRead.instruction as OneRegisterInstruction).registerA
        cell.method.addInstructions(
            flagRead.index + 1,
            """
                invoke-static { v$flagRegister }, $ASSISTANT_AVATAR_CLASS->applyMode(Z)Z
                move-result v$flagRegister
            """,
        )

        val icon = AssistantIconFingerprint.match()
        val (_, resourceRead, sizeCall, iconCall) = icon.instructionMatches
        val size = sizeCall.instruction as? FiveRegisterInstruction
        if (size == null || size.registerCount != SIZE_CALL_REGISTER_COUNT) {
            throw PatchException("The assistant avatar size call does not take a modifier and a size")
        }
        val sizeMethod = sizeCall.instruction.getReference<MethodReference>()
            ?: throw PatchException("The assistant avatar size call has no method reference")
        val coil = CoilAsyncImageFingerprint.match().method
        val (_, _, cropWrite) = ContentScaleCropFingerprint.match().instructionMatches
        val cropField = cropWrite.instruction.getReference<FieldReference>()
            ?: throw PatchException("The content scale constant has no field reference")
        val iconArguments = iconCall.instruction as? RegisterRangeInstruction
        if (iconArguments == null || iconArguments.registerCount != IMAGE_ARGUMENT_COUNT) {
            throw PatchException("The assistant avatar icon call does not take $IMAGE_ARGUMENT_COUNT registers")
        }
        val first = iconArguments.startRegister
        if (size.registerC in first + 1..first + 2 || size.registerD in first + 1..first + 2) {
            throw PatchException("The assistant avatar size call reads a register the image call needs")
        }
        val last = first + IMAGE_ARGUMENT_COUNT - 1
        val done = icon.method.getInstruction(iconCall.index + 1)
        icon.method.addInstructions(
            resourceRead.index,
            """
                invoke-static { }, $ASSISTANT_AVATAR_CLASS->imageModel()Ljava/lang/String;
                move-result-object v${first + 1}
                if-eqz v${first + 1}, :stock_avatar
                invoke-static { v${size.registerC}, v${size.registerD} }, ${descriptor(sizeMethod)}
                move-result-object v${first + 2}
                move-object v$first, v${first + 1}
                move-object v${first + 1}, v${first + 2}
                const/4 v${first + 2}, 0x0
                sget-object v${first + 3}, ${descriptor(cropField)}
                const/4 v${first + 4}, 0x0
                move-object v${first + 5}, p1
                const v${first + 6}, $IMAGE_CHANGED_FLAGS
                const v${first + 7}, $IMAGE_DEFAULT_FLAGS
                invoke-static/range { v$first .. v$last }, ${descriptor(coil)}
                goto :avatar_done
                :stock_avatar
                nop
            """,
            ExternalLabel("avatar_done", done),
        )
    }
}
