/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.layout.navigationbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.registerWidth
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NOT_SELECTION_CONTRIBUTION =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/contribution/MessageListNotSelectionModeDynamicActionBarContribution;"
private const val CALENDAR_CONTRIBUTION =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/contribution/CalendarDynamicActionBarContribution;"
private const val CONTACTS_CONTRIBUTION =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/contribution/ContactsDynamicActionBarContribution;"
private const val DRAWABLE_IMAGE = "Lcom/microsoft/office/outlook/platform/sdk/DrawableImage;"
private const val NO_IMAGE = "Lcom/microsoft/office/outlook/platform/sdk/Image${'$'}None;"
private const val COMPOSE_GLYPH = "ic_fluent_compose_28_regular"
private const val CALENDAR_GLYPH = "ic_fluent_calendar_add_28_regular"
private const val CONTACTS_GLYPH = "ic_fluent_add_28_filled"
private const val OBJECT = "Ljava/lang/Object;"
private const val SCRATCH_REGISTERS = 5

internal fun MutableClass.replaceFooterButtonStubs() {
    replaceResourceIdStubs(
        ResourceType.ID,
        mapOf(
            "conversationListId" to "conversation_list",
            "dabPlaceholderId" to "dab_view_placeholder",
            "floatingBarContentId" to "floating_bar_content",
            "calendarContentId" to "two_mode_calendar_view",
            "contactsContentId" to "people_list_layout",
        ),
    )
    replaceResourceIdStubs(
        ResourceType.DRAWABLE,
        mapOf(
            "composeGlyphId" to COMPOSE_GLYPH,
            "calendarGlyphId" to CALENDAR_GLYPH,
            "contactsGlyphId" to CONTACTS_GLYPH,
        ),
    )
    val composeGlyphId = resourceId(ResourceType.DRAWABLE, COMPOSE_GLYPH)
    val calendarGlyphId = resourceId(ResourceType.DRAWABLE, CALENDAR_GLYPH)
    val contactsGlyphId = resourceId(ResourceType.DRAWABLE, CONTACTS_GLYPH)
    replaceStub(
        "footerGlyphId",
        3,
        """
            instance-of v0, p0, $DYNAMIC_BAR_TARGET
            if-eqz v0, :other
            check-cast p0, $DYNAMIC_BAR_TARGET
            invoke-virtual { p0 }, $DYNAMIC_BAR_TARGET->getTargetContributionInterface()Ljava/lang/Class;
            move-result-object v0
            const-class v1, $NOT_SELECTION_CONTRIBUTION
            if-ne v0, v1, :calendar
            const v0, $composeGlyphId
            return v0
            :calendar
            const-class v1, $CALENDAR_CONTRIBUTION
            if-ne v0, v1, :contacts
            const v0, $calendarGlyphId
            return v0
            :contacts
            const-class v1, $CONTACTS_CONTRIBUTION
            if-ne v0, v1, :other
            const v0, $contactsGlyphId
            return v0
            :other
            const/4 v0, 0x0
            return v0
        """,
    )
    replaceStub(
        "drawableImageId",
        2,
        """
            instance-of v0, p0, $DRAWABLE_IMAGE
            if-eqz v0, :other
            check-cast p0, $DRAWABLE_IMAGE
            invoke-virtual { p0 }, $DRAWABLE_IMAGE->getId()I
            move-result v0
            return v0
            :other
            const/4 v0, 0x0
            return v0
        """,
    )
    replaceStub(
        "noImage",
        1,
        """
            sget-object v0, $NO_IMAGE->INSTANCE:$NO_IMAGE
            return-object v0
        """,
    )
}

internal fun hookFooterPadding(extensionClass: String) {
    val padding = DynamicBarPaddingFingerprint.match()
    val method = padding.method
    val initIndex = padding.instructionMatches[2].index
    val init = method.getInstruction<FiveRegisterInstruction>(initIndex)
    val initReference = method.getInstruction<ReferenceInstruction>(initIndex).getReference<MethodReference>()!!
    val target = method.parameterRegister(method.parameterTypes.indexOfFirst { it.toString() == DYNAMIC_BAR_TARGET })
    val first = method.scratchRegisters(initIndex, SCRATCH_REGISTERS)
    val (receiver, start, top, end, bottom) = List(SCRATCH_REGISTERS) { "v${first + it}" }
    method.addInstructions(
        initIndex + 1,
        """
            move-object/from16 $receiver, $target
            move/from16 $start, v${init.registerF}
            invoke-static/range { $receiver .. $start }, $extensionClass->footerPaddingEnd(${OBJECT}F)F
            move-result $end
            move-object/from16 $receiver, $target
            move/from16 $start, v${init.registerG}
            invoke-static/range { $receiver .. $start }, $extensionClass->footerPaddingBottom(${OBJECT}F)F
            move-result $bottom
            new-instance $receiver, ${initReference.definingClass}
            move/from16 $start, v${init.registerD}
            move/from16 $top, v${init.registerE}
            invoke-direct/range { $receiver .. $bottom }, ${descriptor(initReference)}
            move-object/from16 v${init.registerC}, $receiver
        """,
    )
}

internal fun hookComposeIcon(extensionClass: String) {
    val icon = DynamicBarIconFingerprint.match()
    val call = icon.instructionMatches.single()
    val image = icon.method.getInstruction<RegisterRangeInstruction>(call.index).startRegister
    val imageType = call.methodReference.parameterTypes.first().toString()
    icon.method.addInstructions(
        call.index,
        """
            invoke-static/range { v$image .. v$image }, $extensionClass->dabIcon($OBJECT)$OBJECT
            move-result-object v$image
            check-cast v$image, $imageType
        """,
    )
}

private fun MutableMethod.scratchRegisters(beforeIndex: Int, count: Int): Int {
    val parameterRegisters = parameterTypes.sumOf { it.registerWidth() }
    val first = implementation!!.registerCount - parameterRegisters - count
    val scratch = first until first + count
    val touched = implementation!!.instructions.take(beforeIndex + 1).flatMap { registersOf(it) }
    if (touched.any { it in scratch || it + 1 in scratch }) {
        throw PatchException("Registers v$first..v${first + count - 1} are used before the padding is built in ${this.name}")
    }
    return first
}

private fun registersOf(instruction: Instruction): List<Int> = when (instruction) {
    is RegisterRangeInstruction -> (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
    is FiveRegisterInstruction -> listOf(
        instruction.registerC,
        instruction.registerD,
        instruction.registerE,
        instruction.registerF,
        instruction.registerG,
    ).take(instruction.registerCount)
    is ThreeRegisterInstruction -> listOf(instruction.registerA, instruction.registerB, instruction.registerC)
    is TwoRegisterInstruction -> listOf(instruction.registerA, instruction.registerB)
    is OneRegisterInstruction -> listOf(instruction.registerA)
    else -> emptyList()
}
