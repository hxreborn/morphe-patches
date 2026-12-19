/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.menu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekMessageMenuExtensionPatch
import app.morphe.patches.shared.misc.proton.literalWrittenTo
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterPosition
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val MENU = "Lapp/hxreborn/extension/deepseek/chat/menu/"

private const val MESSAGE_MENU_CLASS = "${MENU}MessageMenu;"

private const val MENU_CLICK_CLASS = "${MENU}MenuClick;"

private const val APPEND_ROWS_SIGNATURE = "(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)V"

private const val ROW_CONSTRUCTOR_PARAMETER_COUNT = 5

private const val ROW_LABEL_INDEX = 0

private const val ROW_ICON_INDEX = 1

private const val ROW_EMPTY_INDEX = 2

private const val ROW_CLICK_INDEX = 3

private const val ROW_DEFAULTS_INDEX = 4

private const val ROW_RECEIVER_REGISTERS = 1

private const val MESSAGE_PARAMETER_INDEX = 0

private const val USER_SESSION_PARAMETER_INDEX = 1

private const val HOST_ITEM_REGISTERS = 9

internal const val ICON_STUB_REGISTERS = 1

private const val MESSAGE_TEXT_STUB_REGISTERS = 2

private const val FRAGMENTS_STUB_REGISTERS = 2

private const val REASONING_STUB_REGISTERS = 2

private data class HostRow(
    val constructor: MethodReference,
    val clickType: String,
    val defaultsMask: Long,
)

internal val messageMenuHookPatch: Patch = patch {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekMessageMenuExtensionPatch, patchesSettingsPatch)

    execute {
        val row = hostRow()
        val messageType = MessageTextFingerprint.classDef.type
        val sessionType = sessionType(messageType)

        fillRowStubs(row, messageType)
        implementHostClickInterface(row.clickType)
        appendRowsBefore(AssistantMenuItemsFingerprint, "appendAssistantRows", messageType, sessionType)
        appendRowsBefore(UserMenuItemsFingerprint, "appendUserRows", messageType, sessionType)
    }
}

private fun hostRow(): HostRow {
    val select = SelectTextActionFingerprint
    val (_, constructorCall) = select.instructionMatches
    val constructor = constructorCall.instruction.getReference<MethodReference>()!!
    val parameters = constructor.parameterTypes.map(CharSequence::toString)
    if (parameters.size != ROW_CONSTRUCTOR_PARAMETER_COUNT || parameters[ROW_LABEL_INDEX] != "I" ||
        parameters[ROW_ICON_INDEX] != "I" || parameters[ROW_DEFAULTS_INDEX] != "I"
    ) {
        throw PatchException("Menu row constructor has unexpected parameters: $parameters")
    }
    val range = constructorCall.instruction as RegisterRangeInstruction
    val defaultsRegister = range.startRegister + rowArgumentRegister(ROW_DEFAULTS_INDEX)
    return HostRow(
        constructor,
        parameters[ROW_CLICK_INDEX],
        select.method.literalWrittenTo(defaultsRegister, constructorCall.index),
    )
}

internal fun userSessionType(): String =
    UserMenuItemsFingerprint.method.parameterTypes[USER_SESSION_PARAMETER_INDEX].toString()

private fun sessionType(messageType: String): String {
    val user = UserMenuItemsFingerprint.method
    val sessionType = user.parameterTypes[USER_SESSION_PARAMETER_INDEX].toString()
    if (user.parameterTypes[MESSAGE_PARAMETER_INDEX] != messageType || sessionType == messageType ||
        !sessionType.startsWith("L")
    ) {
        throw PatchException("User menu builder has unexpected parameters: ${user.parameterTypes}")
    }
    val sessionParameters = AssistantMenuItemsFingerprint.method.parameterTypes.count { it == sessionType }
    if (sessionParameters != 1) {
        throw PatchException("Assistant menu builder has $sessionParameters session parameters, expected 1")
    }
    return sessionType
}

private fun rowArgumentRegister(index: Int) = ROW_RECEIVER_REGISTERS + index

internal fun resourceIconSmali(method: MutableMethod, constructorCall: Int): String {
    val range = method.getInstruction<RegisterRangeInstruction>(constructorCall)
    val resource = method.literalWrittenTo(range.startRegister + rowArgumentRegister(ROW_ICON_INDEX), constructorCall)
    return """
        const v0, $resource
        invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v0
        return-object v0
    """
}

private fun iconStub(stub: String, action: Fingerprint, row: HostRow) {
    val method = action.method
    val constructorCall = method.indexOfFirstInstructionOrThrow {
        opcode == Opcode.INVOKE_DIRECT_RANGE && getReference<MethodReference>() == row.constructor
    }
    mutableClassDefBy(MESSAGE_MENU_CLASS).replaceStub(
        stub,
        ICON_STUB_REGISTERS,
        resourceIconSmali(method, constructorCall),
    )
}

private fun hostItemSmali(row: HostRow) = """
    check-cast p0, Ljava/lang/Integer;
    invoke-virtual { p0 }, Ljava/lang/Integer;->intValue()I
    move-result v${rowArgumentRegister(ROW_ICON_INDEX)}
    check-cast p2, ${row.clickType}
    new-instance v0, ${row.constructor.definingClass}
    const/4 v${rowArgumentRegister(ROW_EMPTY_INDEX)}, 0x0
    move v${rowArgumentRegister(ROW_LABEL_INDEX)}, p1
    move-object v${rowArgumentRegister(ROW_CLICK_INDEX)}, p2
    const v${rowArgumentRegister(ROW_DEFAULTS_INDEX)}, ${row.defaultsMask}
    invoke-direct/range { v0 .. v${ROW_CONSTRUCTOR_PARAMETER_COUNT} }, ${descriptor(row.constructor)}
    return-object v0
"""

private fun fillRowStubs(row: HostRow, messageType: String) {
    val menu = mutableClassDefBy(MESSAGE_MENU_CLASS)
    menu.replaceStub("hostItem", HOST_ITEM_REGISTERS, hostItemSmali(row))
    iconStub("copyIcon", CopyActionFingerprint, row)
    iconStub("shareIcon", ShareActionFingerprint, row)
    menu.replaceStub(
        "messageText",
        MESSAGE_TEXT_STUB_REGISTERS,
        """
            check-cast p0, $messageType
            invoke-virtual { p0 }, ${descriptor(MessageTextFingerprint.originalMethod)}
            move-result-object v0
            return-object v0
        """,
    )
}

internal fun fillReasoningStubs(messageType: String) {
    val (fragmentsCall) = MessageFragmentsFingerprint.instructionMatches
    val fragments = fragmentsCall.instruction.getReference<MethodReference>()!!
    val fragmentsType = classDefBy(fragments.returnType)
    if (fragments.definingClass != messageType || fragments.parameterTypes.isNotEmpty() ||
        fragmentsType.interfaces.none { it == "Ljava/util/List;" }
    ) {
        throw PatchException("Message fragments getter has unexpected shape: ${descriptor(fragments)}")
    }

    val reasoningType = ReasoningFragmentFingerprint.classDef
    if (!AccessFlags.ABSTRACT.isSet(reasoningType.accessFlags)) {
        throw PatchException("Reasoning fragment ${reasoningType.type} is not abstract")
    }
    val (_, _, textCall) = ReasoningFragmentFingerprint.instructionMatches
    val text = textCall.instruction.getReference<MethodReference>()!!
    if (text.definingClass != reasoningType.type) {
        throw PatchException("Reasoning text getter is not on ${reasoningType.type}: ${descriptor(text)}")
    }

    val menu = mutableClassDefBy(MESSAGE_MENU_CLASS)
    menu.replaceStub(
        "fragments",
        FRAGMENTS_STUB_REGISTERS,
        """
            check-cast p0, $messageType
            invoke-virtual { p0 }, ${descriptor(fragments)}
            move-result-object v0
            return-object v0
        """,
    )
    menu.replaceStub(
        "reasoningOf",
        REASONING_STUB_REGISTERS,
        """
            instance-of v0, p0, ${reasoningType.type}
            if-eqz v0, :other
            check-cast p0, ${reasoningType.type}
            invoke-virtual { p0 }, ${descriptor(text)}
            move-result-object v0
            return-object v0
            :other
            const/4 v0, 0x0
            return-object v0
        """,
    )
}

private fun implementHostClickInterface(clickType: String) {
    val clickMethod = classDefBy(clickType).methods.single { AccessFlags.ABSTRACT.isSet(it.accessFlags) }
    mutableClassDefBy(MENU_CLICK_CLASS).addPatchInterface(
        clickType,
        clickMethod.name,
        ImmutableMethodReference(MENU_CLICK_CLASS, "run", emptyList(), "Ljava/lang/Object;"),
    )
}

private fun writesRegister(method: Method, register: Int) = method.implementation!!.instructions.any {
    it.opcode.setsRegister() && it is OneRegisterInstruction && it.registerA == register
}

private fun appendRowsBefore(builder: Fingerprint, entry: String, messageType: String, sessionType: String) {
    val method = builder.method
    val (_, listCall, _) = builder.instructionMatches
    val parameters = method.parameterTypes.map(CharSequence::toString)
    val messageIndex = parameters.indexOf(messageType)
    val sessionIndex = parameters.indexOf(sessionType)
    if (messageIndex < 0 || sessionIndex < 0) {
        throw PatchException("${descriptor(method)} takes no message or session parameter")
    }
    val firstParameterRegister = checkNotNull(method.implementation).registerCount - method.numberOfParameterRegisters
    listOf(messageIndex, sessionIndex).forEach { index ->
        val register = firstParameterRegister + method.parameterPosition(index)
        if (writesRegister(method, register)) {
            throw PatchException("${descriptor(method)} writes its parameter $index")
        }
    }
    val listRegister = (listCall.instruction as FiveRegisterInstruction).registerC
    method.addInstructionsAtControlFlowLabel(
        listCall.index,
        """
            invoke-static { v$listRegister, ${method.parameterRegister(messageIndex)}, ${method.parameterRegister(sessionIndex)} }, $MESSAGE_MENU_CLASS->$entry$APPEND_ROWS_SIGNATURE
        """,
    )
}
