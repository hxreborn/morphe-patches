/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.ai

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberCompactChatGptRepliesExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.addFilterCall
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val COMPACT_REPLIES_CLASS = "Lapp/hxreborn/extension/viber/chats/CompactChatGptReplies;"
private const val ROOT_PARAMETER_INDEX = 3

@Suppress("unused")
val compactChatGptRepliesPatch: Patch = patch(
    name = "Compact ChatGPT replies",
    description = "Shows ChatGPT text replies in chats as one line with an Expand link that opens the reply, the quoted message and the rating buttons, all in the normal message bubble.",
) {
    dependsOn(viberCompactChatGptRepliesExtensionPatch)
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("compactChatGptReplies", compactChatGptRepliesPatch)
        val binderType = AiReplyBinderRegistrationFingerprint.match().let { registration ->
            val (layout) = registration.instructionMatches
            registration.method.instructions.take(layout.index)
                .last { it.opcode == Opcode.NEW_INSTANCE }
                .getReference<TypeReference>()!!.type
        }
        aiReplyHolderFingerprint(binderType).match().apply {
            val (_, _, gradientBalloonCall, binderFactoryCall) = instructionMatches
            val binderFactory = binderFactoryCall.instruction.getReference<MethodReference>()!!
            val rootType = binderFactory.parameterTypes[ROOT_PARAMETER_INDEX].toString()
            val rootField = descriptor(classDefBy(binderFactory.returnType).fields.single { it.type == rootType })
            binderBindFingerprint(binderFactory.returnType).method.addInstructions(
                0,
                """
                    iget-object t0, p0, $rootField
                    invoke-static { t0 }, $COMPACT_REPLIES_CLASS->bind(Ljava/lang/Object;)V
                """,
            )
            val colors = (gradientBalloonCall.instruction as FiveRegisterInstruction).registerE
            method.addFilterCall(gradientBalloonCall.index, "v$colors", "$COMPACT_REPLIES_CLASS->balloonColors([I)[I")
            method.addInstructions(0, "invoke-static/range { p2 .. p2 }, $COMPACT_REPLIES_CLASS->register(Landroid/view/View;)V")
        }
        mutableClassDefBy(COMPACT_REPLIES_CLASS).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf(
                "bodyId" to "textMessageView",
                "quoteId" to "replyView",
                "ratingId" to "msgAiInsideChatRateView",
                "nameId" to "nameView",
                "timestampId" to "timestampView",
            ),
        )
    }
}
