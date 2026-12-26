/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.keywordrain

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.misc.settings.ApplicationAttachFingerprint
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.ChatRequestSerializerFingerprint
import app.morphe.patches.deepseek.shared.chatRequestRegister
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekKeywordRainExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val KEYWORD_RAIN_CLASS = "Lapp/hxreborn/extension/deepseek/keywordrain/KeywordRain;"

private const val KEYWORD_RAIN_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/keywordrain/KeywordRainRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

@Suppress("unused")
val emojiRainOnKeywordsPatch: Patch = patch(
    name = "Emoji rain on keywords",
    description = "Rains your emoji over the chat when a message you send contains one of your keywords, " +
        "matched anywhere in the text and ignoring case. Does nothing until you add a keyword in the patches menu.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekKeywordRainExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("keywordRain", emojiRainOnKeywordsPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addKeywordRainRow", KEYWORD_RAIN_ROW_CLASS)

        val (superCall) = ApplicationAttachFingerprint.instructionMatches
        ApplicationAttachFingerprint.method.addInstruction(
            superCall.index + 1,
            "invoke-static { p0 }, $KEYWORD_RAIN_CLASS->install(Landroid/app/Application;)V",
        )

        val request = ChatRequestSerializerFingerprint.serializedTypeConstructor()
        val first = request.getInstruction(0)
        if (first.opcode != Opcode.INVOKE_DIRECT || first.getReference<MethodReference>()?.name != "<init>") {
            throw PatchException("Chat completion request constructor does not start with its super constructor call")
        }
        val prompt = request.chatRequestRegister("prompt")
        val action = request.chatRequestRegister("action")
        request.addInstructions(
            0,
            "invoke-static { $prompt, $action }, $KEYWORD_RAIN_CLASS->onSend(Ljava/lang/String;Ljava/lang/String;)V",
        )
    }
}
