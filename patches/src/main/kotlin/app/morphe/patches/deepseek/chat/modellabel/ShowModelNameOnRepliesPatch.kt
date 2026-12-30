/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.modellabel

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.ModelConfigDecoderFingerprint
import app.morphe.patches.deepseek.shared.fieldAssignedFrom
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.deepseek.shared.modelConfigParameter
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekModelLabelExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val LABEL_CLASS = "Lapp/hxreborn/extension/deepseek/modellabel/ReplyModelLabel;"

private const val STATUS_TEXT_COMPOSER_PARAMETER = 2

@Suppress("unused")
val showModelNameOnRepliesPatch: Patch = patch(
    name = "Show model name on replies",
    description = "Shows below a reply which model wrote it. " +
        "Names the model only on replies this app receives after patching, except in voice calls.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekModelLabelExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("showModelNameOnReplies", showModelNameOnRepliesPatch)
        collectModelConfigs()
        recordReplyModels()
        drawLabels()
    }
}

private fun collectModelConfigs() {
    val (constructorCall) = ModelConfigDecoderFingerprint.instructionMatches
    val constructor = constructorCall.getMethodCalled()
    val modelType = descriptor(constructor.fieldAssignedFrom(modelConfigParameter("model_type")))
    constructor.addInstructions(
        constructor.indexOfFirstInstructionOrThrow(Opcode.RETURN_VOID),
        """
            iget-object t0, p0, $modelType
            invoke-static { p0, t0 }, $LABEL_CLASS->onModelConfig(Ljava/lang/Object;Ljava/lang/String;)V
        """,
    )
}

private fun recordReplyModels() {
    val (constructorCall) = ReplyStartedDecoderFingerprint.instructionMatches
    val constructor = constructorCall.getMethodCalled()
    val replyStarted = ReplyStartedFingerprint(
        replyId = constructor.fieldAssignedFrom(ReplyStartedDescriptorFingerprint.decodedParameter("response_message_id")),
        modelType = constructor.fieldAssignedFrom(ReplyStartedDescriptorFingerprint.decodedParameter("model_type")),
        chatType = ReplyContentFingerprint.instructionMatches.first().fieldReference.type,
    )
    val (replyIdRead, modelTypeRead, chatRead) = replyStarted.instructionMatches
    val replyId = replyIdRead.getInstruction<TwoRegisterInstruction>().registerA
    val modelType = modelTypeRead.getInstruction<TwoRegisterInstruction>().registerA
    val chat = chatRead.getInstruction<TwoRegisterInstruction>().registerA
    replyStarted.method.addInstructions(
        chatRead.index + 1,
        "invoke-static { v$chat, v$replyId, v$modelType }, " +
            "$LABEL_CLASS->onReplyStarted(Ljava/lang/Object;Ljava/lang/Integer;Ljava/lang/String;)V",
    )
}

private fun drawLabels() {
    val matches = ReplyContentFingerprint.instructionMatches
    val (chatRead, chatIdRead, replyIdCall, _, contentLambdaCall) = matches
    val contentCall = matches.last()
    val chat = chatRead.fieldReference
    val chatId = chatIdRead.fieldReference
    val replyId = replyIdCall.methodReference
    val composer = contentLambdaCall.getInstruction<FiveRegisterInstruction>().registerE
    val composerType = contentLambdaCall.methodReference.parameterTypes.last()
    val reply = ReplyContentFingerprint.classDef.fields.single { it.type == replyId.definingClass }
    ReplyContentFingerprint.method.addInstructions(
        contentCall.index + 1,
        """
            iget-object t0, p0, ${descriptor(chat)}
            iget-object t1, p0, ${descriptor(reply)}
            invoke-static { t0, t1, v$composer }, $LABEL_CLASS->draw(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
        """,
    )

    mutableClassDefBy(LABEL_CLASS).apply {
        replaceStub(
            "chatId",
            1,
            """
                check-cast p0, ${chat.type}
                iget-object p0, p0, ${descriptor(chatId)}
                return-object p0
            """,
        )
        replaceStub(
            "replyId",
            1,
            """
                check-cast p0, ${reply.type}
                invoke-virtual { p0 }, ${descriptor(replyId)}
                move-result p0
                return p0
            """,
        )
    }
    fillComposerStubs(composerType.toString())
}

private fun fillComposerStubs(composerType: String) {
    val (_, startGroupCall, _, endGroupCall) = ModelDisplayNameFingerprint.instructionMatches
    val startGroup = startGroupCall.methodReference
    val endGroup = endGroupCall.methodReference
    val displayName = ModelDisplayNameFingerprint.originalMethod
    val statusText = ToolStatusTextFingerprint.originalMethod
    val composerTypes = listOf(
        startGroup.definingClass,
        endGroup.definingClass,
        displayName.parameterTypes.last().toString(),
        statusText.parameterTypes[STATUS_TEXT_COMPOSER_PARAMETER].toString(),
    )
    if (composerTypes.any { it != composerType }) {
        throw PatchException("Label helpers use the composers $composerTypes, expected $composerType")
    }
    mutableClassDefBy(LABEL_CLASS).apply {
        replaceStub(
            "displayName",
            2,
            """
                check-cast p0, ${displayName.parameterTypes.first()}
                check-cast p1, $composerType
                invoke-static { p0, p1 }, ${descriptor(displayName)}
                move-result-object p0
                return-object p0
            """,
        )
        replaceStub(
            "drawCaption",
            3,
            """
                const/4 v0, 0x0
                check-cast p1, $composerType
                invoke-static { p0, v0, p1, v0 }, ${descriptor(statusText)}
                return-void
            """,
        )
        replaceStub(
            "startGroup",
            2,
            """
                check-cast p0, $composerType
                invoke-virtual { p0, p1 }, ${descriptor(startGroup)}
                return-void
            """,
        )
        replaceStub(
            "endGroup",
            2,
            """
                const/4 v0, 0x0
                check-cast p0, $composerType
                invoke-virtual { p0, v0 }, ${descriptor(endGroup)}
                return-void
            """,
        )
    }
}
