/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.details

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.chat.menu.ICON_STUB_REGISTERS
import app.morphe.patches.deepseek.chat.menu.MessageTextFingerprint
import app.morphe.patches.deepseek.chat.menu.ROW_ICON_INDEX
import app.morphe.patches.deepseek.chat.menu.messageMenuHookPatch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MENU = "Lapp/hxreborn/extension/deepseek/chat/menu/"

private const val HOST_MESSAGE_CLASS = "${MENU}HostMessage;"

private const val DETAILS_ROW_CLASS = "${MENU}DetailsRow;"



private val GETTER_STUBS = mapOf(
    0 to "id",
    1 to "parent",
    2 to "role",
    3 to "status",
    4 to "insertedAt",
    5 to "tokens",
    8 to "thinking",
)

@Suppress("unused")
val messageDetailsPatch: Patch = patch(
    name = "Show message details",
    description = "Adds a Details row to the long-press menu of a message. " +
        "Opens a dialog with the sent time, message ID, parent ID, role, status, thinking flag and token count, " +
        "with Copy and Close buttons.",
    default = false,
) {
    compatibleWith(AppCompatibilities.DEEPSEEK)
    dependsOn(messageMenuHookPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("messageDetails", messageDetailsPatch)
        val messageType = messageType()
        fillGetterStubs(messageType)
        fillUsageIconStub()
    }
}

private fun messageType(): String {
    val recordType = MessageRecordFingerprint.classDef.type
    val textType = MessageTextFingerprint.classDef.type
    if (recordType != textType) {
        throw PatchException("Message record getters are on $recordType but the message text is on $textType")
    }
    return recordType
}

private fun fillGetterStubs(messageType: String) {
    val matches = MessageRecordFingerprint.instructionMatches
    GETTER_STUBS.forEach { (index, stub) ->
        val getter = matches[index].instruction.getReference<MethodReference>()
            ?: throw PatchException("Message record step $index is not a method call")
        if (getter.definingClass != messageType || getter.parameterTypes.isNotEmpty()) {
            throw PatchException("Message getter ${descriptor(getter)} is not a no-argument member of $messageType")
        }
        val (registers, move, returnOpcode) = when (getter.returnType) {
            "I", "Z" -> Triple(2, "move-result", "return")
            "D" -> Triple(3, "move-result-wide", "return-wide")
            else -> Triple(2, "move-result-object", "return-object")
        }
        mutableClassDefBy(HOST_MESSAGE_CLASS).replaceStub(
            stub,
            registers,
            """
                check-cast p0, $messageType
                invoke-virtual { p0 }, ${descriptor(getter)}
                $move v0
                $returnOpcode v0
            """,
        )
    }
}

private fun fillUsageIconStub() {
    val match = UsageRowFingerprint
    val (_, usageLabel, constructorCall) = match.instructionMatches
    val iconLoad = match.method.getInstruction(usageLabel.index - 1)
    if (iconLoad.opcode != Opcode.SGET_OBJECT) {
        throw PatchException("Usage row label is not preceded by a static icon read: ${iconLoad.opcode}")
    }
    val icon = iconLoad.getReference<FieldReference>()!!
    val constructor = constructorCall.instruction.getReference<MethodReference>()!!
    if (constructor.parameterTypes.getOrNull(ROW_ICON_INDEX) != icon.type) {
        throw PatchException("Usage row icon ${descriptor(icon)} is not the first constructor argument")
    }
    mutableClassDefBy(DETAILS_ROW_CLASS).replaceStub(
        "usageIcon",
        ICON_STUB_REGISTERS,
        """
            sget-object v0, ${descriptor(icon)}
            return-object v0
        """,
    )
}
