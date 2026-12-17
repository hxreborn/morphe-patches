/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.navigationbar

import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.indexOfLastWriteOrNull
import app.morphe.patches.shared.misc.proton.literalWrittenTo
import app.morphe.patches.shared.misc.proton.PASS_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NAVIGATION_BAR_CLASS = "Lapp/hxreborn/extension/protonpass/navigationbar/NavigationBarAutoHide;"
private const val FIRST_PARAMETER_STABILITY_BITS = 0b1110L
private const val LAST_FIVE_REGISTER_INVOKE_REGISTER = 15
private const val PADDING_BOTTOM_ARGUMENT = 4

@Suppress("unused")
val hideNavigationBarOnScrollPatch: Patch = patch(
    name = "Hide navigation bar on scroll",
    description = "Hides the bottom navigation bar on scroll down and shows it on scroll up.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata(
            "hideNavigationBarOnScroll",
            hideNavigationBarOnScrollPatch,
            withDescription = true,
            settingsClass = PASS_SETTINGS_CLASS,
        )
        markFeaturePatched(NAVIGATION_BAR_CLASS)
        bindHostMembers()

        val nestedScrollMethod = NestedScrollModifierFingerprint.originalMethod
        val nestedScroll = descriptor(nestedScrollMethod)
        val connectionType = nestedScrollMethod.parameterTypes[1].toString()
        val offset = descriptor(offsetModifierFingerprint(offsetElementType()).originalMethod)

        matchHomeBottomBar().let { match ->
            val (bottomNavigationCall) = match.instructionMatches
            match.method.offsetModifierArgument(
                bottomNavigationCall.index,
                offset,
                "$NAVIGATION_BAR_CLASS->barOffsetDp()F",
            )
        }
        AppSnackbarHostFingerprint.matchOrNull()?.let { match ->
            val (_, _, snackbarHostCall) = match.instructionMatches
            match.method.offsetModifierArgument(
                snackbarHostCall.index,
                offset,
                "$NAVIGATION_BAR_CLASS->snackbarOffsetDp()F",
            )
        }
        AppContentPaddingFingerprint.match().let { match ->
            match.method.hookContentPadding(match, nestedScroll, connectionType)
        }
        hookListMeasurement()
    }
}

private fun hookListMeasurement() {
    val measure = listStateMeasureFingerprint(homeListStateType()).match()
    val list = measure.classDef
    val backwardState = measure.method.canScrollBackwardState(list.type)
    val getters = list.methods.filter { it.name != "<init>" && it.returnType == "Z" && it.parameterTypes.isEmpty() }
    val canScrollBackward = getters.singleOrNull { getter ->
        getter.implementation?.instructions?.any { it.getReference<FieldReference>() == backwardState } == true
    } ?: throw PatchException("Expected one getter reading ${descriptor(backwardState)}")
    val scrollInProgress = getters.filter { it != canScrollBackward }.singleOrNull { getter ->
        getter.implementation?.instructions?.none(::isBooleanValueOf) == true &&
            getter.implementation?.instructions?.none { it.getReference<MethodReference>()?.name == "booleanValue" } == true
    } ?: throw PatchException("Expected one scroll-in-progress getter in ${list.type}")
    val extension = mutableClassDefBy(NAVIGATION_BAR_CLASS)
    listOf("isScrollInProgress" to scrollInProgress, "canScrollBackward" to canScrollBackward).forEach { (stub, getter) ->
        extension.replaceStub(
            stub,
            1,
            """
                check-cast p0, ${list.type}
                invoke-virtual { p0 }, ${descriptor(getter)}
                move-result p0
                return p0
            """,
        )
    }
    measure.method.reportMeasuredList()
}

private fun Method.canScrollBackwardState(listType: String): FieldReference {
    val instructions = implementation!!.instructions.toList()
    val computedFlag = instructions.indices.filter { isBooleanValueOf(instructions[it]) }.singleOrNull { valueOf ->
        val flag = (instructions[valueOf] as FiveRegisterInstruction).registerC
        indexOfLastWriteOrNull(flag, valueOf)?.let { instructions[it].opcode != Opcode.IGET_BOOLEAN } == true
    } ?: throw PatchException("Expected one computed boolean state write in ${descriptor(this)}")
    val boxed = (instructions[computedFlag + 1] as OneRegisterInstruction).registerA
    val store = (computedFlag + 2 until instructions.size).firstOrNull { index ->
        (instructions[index] as? FiveRegisterInstruction)?.let { it.registerCount == 2 && it.registerD == boxed } == true
    } ?: throw PatchException("No state store after instruction $computedFlag in ${descriptor(this)}")
    return indexOfLastWriteOrNull((instructions[store] as FiveRegisterInstruction).registerC, store)
        ?.let { instructions[it] }
        ?.takeIf { it.opcode == Opcode.IGET_OBJECT }
        ?.getReference<FieldReference>()
        ?.takeIf { it.definingClass == listType }
        ?: throw PatchException("No state field stored at instruction $store in ${descriptor(this)}")
}

private fun MutableMethod.reportMeasuredList() {
    val list = implementation!!.registerCount - 1 - parameterTypes.sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt()
    val overwritesList = instructions.any {
        it is OneRegisterInstruction && it.opcode.setsRegister() &&
            (it.registerA == list || (it.opcode.setsWideRegister() && it.registerA + 1 == list))
    }
    if (overwritesList) {
        throw PatchException("${descriptor(this)} overwrites its receiver register")
    }
    instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }.reversed().forEach {
        replaceInstruction(it, "invoke-static { v$list }, $NAVIGATION_BAR_CLASS->onListMeasured(Ljava/lang/Object;)V")
        addInstruction(it + 1, "return-void")
    }
}

private fun bindHostMembers() {
    val extension = mutableClassDefBy(NAVIGATION_BAR_CLASS)
    extension.replaceStub("velocityType", 1, "const-class v0, ${VelocityFingerprint.match().classDef.type}\nreturn-object v0")
    val state = FloatStateConstructorFingerprint.match().classDef
    val getter = state.methods.single { it.parameterTypes.isEmpty() && it.returnType == "F" && it.name != "<init>" }
    val setter = state.methods.single { it.parameterTypes.map(CharSequence::toString) == listOf("F") && it.returnType == "V" && it.name != "<init>" }
    extension.replaceStub(
        "newFloatState",
        2,
        """
            new-instance v0, ${state.type}
            const/4 v1, 0x0
            invoke-direct { v0, v1 }, ${state.type}-><init>(F)V
            return-object v0
        """,
    )
    extension.replaceStub(
        "floatValue",
        1,
        """
            check-cast p0, ${state.type}
            invoke-virtual { p0 }, ${descriptor(getter)}
            move-result p0
            return p0
        """,
    )
    extension.replaceStub(
        "setFloatValue",
        2,
        """
            check-cast p0, ${state.type}
            invoke-virtual { p0, p1 }, ${descriptor(setter)}
            return-void
        """,
    )
}

private fun MutableMethod.hookContentPadding(match: Match, nestedScroll: String, connectionType: String) {
    fun indexOf(filter: InstructionFilter) = match.instructionMatches.single { it.filter === filter }.index
    fun resultRegister(filter: InstructionFilter) = getInstruction<OneRegisterInstruction>(indexOf(filter)).registerA

    val paddingCallIndex = indexOf(contentPaddingCall)
    val paddingResultIndex = indexOf(contentPaddingResult)
    val sizeAnimationResultIndex = indexOf(contentSizeAnimationResult)
    val padded = resultRegister(contentPaddingResult)
    val sizeAnimated = resultRegister(contentSizeAnimationResult)

    val paddingCall = getInstruction(paddingCallIndex)
    val modifier = paddingCall.getReference<MethodReference>()!!.returnType
    val paddingParameters = paddingCall.getReference<MethodReference>()!!.parameterTypes.map(CharSequence::toString)
    if (paddingParameters != listOf(modifier, "F", "F", "F", "F", "I")) {
        throw PatchException("Unexpected content padding parameters $paddingParameters")
    }
    val bottom = argumentRegisters(paddingCall)[PADDING_BOTTOM_ARGUMENT]

    val touchedBeforeSizeAnimation = (paddingResultIndex + 1..sizeAnimationResultIndex)
        .flatMap { registersOf(getInstruction(it)) }
    val (scrolling, connection, dispatcher) = lowFreeRegisters(
        paddingResultIndex + 1,
        3,
        *(touchedBeforeSizeAnimation + padded + sizeAnimated).toIntArray(),
    )

    addInstructions(
        sizeAnimationResultIndex + 1,
        """
            move-object/16 v$connection, v$sizeAnimated
            invoke-static { v$scrolling, v$connection }, $NAVIGATION_BAR_CLASS->contentModifier(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$sizeAnimated
            check-cast v$sizeAnimated, $modifier
        """,
    )
    addInstructions(
        paddingResultIndex + 1,
        """
            const-class v$connection, $connectionType
            invoke-static { v$connection }, $NAVIGATION_BAR_CLASS->scrollConnection(Ljava/lang/Class;)Ljava/lang/Object;
            move-result-object v$connection
            check-cast v$connection, $connectionType
            const/4 v$dispatcher, 0x0
            move-object/16 v$scrolling, v$padded
            invoke-static { v$scrolling, v$connection, v$dispatcher }, $nestedScroll
            move-result-object v$scrolling
            move-object/16 v$padded, v$scrolling
        """,
    )
    addInstructions(
        paddingCallIndex,
        """
            invoke-static { v$bottom }, $NAVIGATION_BAR_CLASS->contentBottomPadding(F)F
            move-result v$bottom
        """,
    )
}

private fun MutableMethod.offsetModifierArgument(callIndex: Int, offset: String, distanceGetter: String) {
    val call = getInstruction(callIndex)
    val arguments = argumentRegisters(call)
    val modifier = arguments.first()
    val changed = changedArgumentRegister(call, arguments)
    val ownsChanged = arguments.count { it == changed } == 1
    if (!ownsChanged && literalWrittenTo(changed, callIndex) and FIRST_PARAMETER_STABILITY_BITS != 0L) {
        throw PatchException("Shared \$changed argument marks the modifier stable at $callIndex in ${descriptor(this)}")
    }
    val (moved, zero, distance) = lowFreeRegisters(callIndex, 3, *arguments.toIntArray())

    addInstructions(
        callIndex + 1,
        "move-object/16 v$modifier, v$zero\n" + if (ownsChanged) "move/16 v$changed, v$distance" else "",
    )
    addInstructions(
        callIndex,
        """
            invoke-static { }, $distanceGetter
            move-result v$distance
            const/4 v$zero, 0x0
            move-object/16 v$moved, v$modifier
            invoke-static { v$moved, v$zero, v$distance }, $offset
            move-result-object v$moved
            move-object/16 v$zero, v$modifier
            move-object/16 v$modifier, v$moved
        """ + if (ownsChanged) {
            """
                move/16 v$distance, v$changed
                and-int/lit8 v$changed, v$changed, ${FIRST_PARAMETER_STABILITY_BITS.inv()}
            """
        } else {
            ""
        },
    )
}

private fun changedArgumentRegister(call: Instruction, arguments: List<Int>): Int {
    val parameters = call.getReference<MethodReference>()!!.parameterTypes.map(CharSequence::toString)
    val composer = parameters.dropLastWhile { it == "I" }.lastIndex
    if (composer < 0 || composer == parameters.lastIndex) {
        throw PatchException("Expected a composable call, found ${descriptor(call.getReference<MethodReference>()!!)}")
    }
    return arguments[parameters.take(composer + 1).sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt()]
}

private fun registersOf(instruction: Instruction): List<Int> = when (instruction) {
    is RegisterRangeInstruction, is FiveRegisterInstruction -> argumentRegisters(instruction)
    is TwoRegisterInstruction -> listOf(instruction.registerA, instruction.registerB)
    is OneRegisterInstruction -> listOf(instruction.registerA)
    else -> emptyList()
}

private fun argumentRegisters(call: Instruction): List<Int> = when (call) {
    is RegisterRangeInstruction -> List(call.registerCount) { call.startRegister + it }
    is FiveRegisterInstruction -> listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)
        .take(call.registerCount)
    else -> throw PatchException("Expected an invoke, found ${call.opcode}")
}

private fun MutableMethod.lowFreeRegisters(index: Int, count: Int, vararg excluded: Int): List<Int> {
    val provider = getFreeRegisterProvider(index, count, *excluded)
    val registers = generateSequence { runCatching { provider.getFreeRegister() }.getOrNull() }
        .filter { it <= LAST_FIVE_REGISTER_INVOKE_REGISTER }
        .take(count)
        .toList()
    if (registers.size < count) {
        throw PatchException("Found ${registers.size} of $count free registers below v16 at index $index in ${descriptor(this)}")
    }
    return registers
}
