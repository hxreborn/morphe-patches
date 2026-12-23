/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.newchatswipe

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.chat.touch.mainActivityTouchPatch
import app.morphe.patches.deepseek.chat.touch.observeMainActivityTouches
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.fiveRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val NEW_CHAT_SWIPE_CLASS = "Lapp/hxreborn/extension/deepseek/swipe/NewChatSwipe;"

private const val NEW_CHAT_SWIPE_HOST_CLASS = "Lapp/hxreborn/extension/deepseek/swipe/NewChatSwipeHost;"

private const val LIST_STATE_PARAMETER = 0

private const val ONE_REGISTER = 1

private const val TWO_REGISTERS = 2

private fun Method.hasShape(returnType: String) = parameterTypes.isEmpty() && this.returnType == returnType

private fun canScrollForward(listStateType: String): Method {
    val (_, canScrollForwardState) = applyListLayoutFingerprint(listStateType).instructionMatches
    return booleanStateReaderFingerprint(canScrollForwardState.fieldReference).method
}

internal fun fillMessageListHeight() {
    val (_, fillMaxWidthCall) = MessageListWidthFingerprint.instructionMatches
    val fillMaxSize = fillMaxSizeFingerprint(fillMaxWidthCall.methodReference).method
    MessageListWidthFingerprint.method.apply {
        val arguments = fiveRegisters(fillMaxWidthCall.index)
        replaceInstruction(fillMaxWidthCall.index, "invoke-static { $arguments }, ${descriptor(fillMaxSize)}")
    }
}

@Suppress("unused")
val swipeUpForNewChatPatch: Patch = patch(
    name = "Swipe up to start a new chat",
    description = "Swipe up at the bottom of a chat to start a new one.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(mainActivityTouchPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("swipeUpForNewChat", swipeUpForNewChatPatch)

        val messageList = MessageListFingerprint.method
        val listStateType = messageList.parameterTypes[LIST_STATE_PARAMETER].toString()
        val canScrollForward = canScrollForward(listStateType)
        val (layoutInfoCall, _, _, bottomPaddingCall) =
            distanceToListEndFingerprint(listStateType).instructionMatches
        val layoutInfo = layoutInfoCall.methodReference
        val bottomPadding = bottomPaddingCall.methodReference
        val viewportSize = classDefBy(layoutInfo.returnType).methods.singleOrNull { it.hasShape("J") }
            ?: throw PatchException("${layoutInfo.returnType} has no single viewport size")
        if (bottomPadding.definingClass != layoutInfo.returnType) {
            throw PatchException("${descriptor(bottomPadding)} is not read from ${layoutInfo.returnType}")
        }

        val (_, userInputStore) = ScrollPriorityFingerprint.instructionMatches
        val userInput = userInputStore.fieldReference

        val button = NewChatButtonFingerprint.method
        val (_, _, _, clickCast) = NewChatButtonFingerprint.instructionMatches
        val clickType = clickCast.instruction.getReference<TypeReference>()!!.type
        val click = classDefBy(clickType).methods.singleOrNull { AccessFlags.ABSTRACT.isSet(it.accessFlags) }
        if (click == null || !click.hasShape("Ljava/lang/Object;")) {
            throw PatchException("The new chat button passes $clickType, expected a function without parameters")
        }

        messageList.addInstructions(
            0,
            "invoke-static { ${messageList.parameterRegister(LIST_STATE_PARAMETER)} }, " +
                "$NEW_CHAT_SWIPE_CLASS->onMessageList(Ljava/lang/Object;)V",
        )
        fillMessageListHeight()
        listScrollFingerprint(listStateType, userInput.type).method.addInstructions(
            0,
            """
                sget-object t0, ${descriptor(userInput)}
                invoke-static { p0, p1, t0 }, $NEW_CHAT_SWIPE_CLASS->onListScroll(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
            """,
        )
        SelectionBarFingerprint.method.addInstructions(
            0,
            "invoke-static { }, $NEW_CHAT_SWIPE_CLASS->onSelectionBar()V",
        )
        val clickRegister = button.getInstruction<OneRegisterInstruction>(clickCast.index).registerA
        button.addInstructions(
            clickCast.index + 1,
            "invoke-static { v$clickRegister }, $NEW_CHAT_SWIPE_CLASS->onNewChatButton(Ljava/lang/Object;)V",
        )

        mutableClassDefBy(NEW_CHAT_SWIPE_HOST_CLASS).apply {
            replaceStub(
                "canScrollForward",
                ONE_REGISTER,
                """
                    check-cast p0, $listStateType
                    invoke-virtual { p0 }, ${descriptor(canScrollForward)}
                    move-result p0
                    return p0
                """,
            )
            replaceStub(
                "viewportSize",
                TWO_REGISTERS,
                """
                    check-cast p0, $listStateType
                    invoke-virtual { p0 }, ${descriptor(layoutInfo)}
                    move-result-object p0
                    invoke-interface { p0 }, ${descriptor(viewportSize)}
                    move-result-wide v0
                    return-wide v0
                """,
            )
            replaceStub(
                "bottomPadding",
                ONE_REGISTER,
                """
                    check-cast p0, $listStateType
                    invoke-virtual { p0 }, ${descriptor(layoutInfo)}
                    move-result-object p0
                    invoke-interface { p0 }, ${descriptor(bottomPadding)}
                    move-result p0
                    return p0
                """,
            )
            replaceStub(
                "startNewChat",
                ONE_REGISTER,
                """
                    check-cast p0, $clickType
                    invoke-interface { p0 }, ${descriptor(click)}
                    return-void
                """,
            )
            replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("iconId" to "ic_new_chat_outline_24"))
            replaceResourceIdStubs(ResourceType.STRING, mapOf("labelId" to "session_list_new_chat_button"))
        }
        observeMainActivityTouches(NEW_CHAT_SWIPE_CLASS)
    }
}
