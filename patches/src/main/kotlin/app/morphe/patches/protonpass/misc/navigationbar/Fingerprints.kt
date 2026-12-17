/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.navigationbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patches.shared.misc.proton.OffsetElementFingerprint
import app.morphe.patches.shared.misc.proton.indexOfLastWriteOrNull
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference


internal val scaffoldBottomPaddingCall = methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = emptyList(), returnType = "F")
internal val contentPaddingCall = methodCall(
    opcode = Opcode.INVOKE_STATIC_RANGE,
    parameters = listOf("L", "F", "F", "F", "F", "I"),
    returnType = "L",
)
internal val contentPaddingResult = opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately())
internal val contentSizeAnimationCall = methodCall(
    opcode = Opcode.INVOKE_STATIC,
    parameters = listOf("L"),
    returnType = "L",
    location = MatchAfterWithin(2),
)
internal val contentSizeAnimationResult = opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately())

internal object AppContentPaddingFingerprint : Fingerprint(
    strings = listOf("PassAppContent-OfflineIndicator"),
    filters = listOf(
        scaffoldBottomPaddingCall,
        contentPaddingCall,
        contentPaddingResult,
        contentSizeAnimationCall,
        contentSizeAnimationResult,
    ),
)

private object HomeBottomBarFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("BottomBarPadding"),
    filters = listOf(
        anyInstruction(
            methodCall(parameters = listOf("L", "J", "J", "F", "L", "L", "I"), returnType = "V"),
            methodCall(parameters = listOf("L", "J", "J", "F", "L", "L", "I", "I"), returnType = "V"),
        ),
    ),
)

internal const val DEFAULT_NAVIGATION_FADE_MS = 700

internal object NavHostTransitionFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("null cannot be cast to non-null type androidx.navigation.compose.ComposeNavigator.Destination"),
    filters = listOf(literal(DEFAULT_NAVIGATION_FADE_MS.toLong())),
)

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lproton/android/pass/ui/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal fun matchHomeBottomBar(): Match {
    HomeBottomBarFingerprint.clearMatch()
    return HomeBottomBarFingerprint.match()
}

private object BottomBarSelectionFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("Home", "Profile", "SecurityCenter", "ItemCreate", "None"),
)

internal fun bottomBarSelections(): Map<String, FieldReference> {
    val match = BottomBarSelectionFingerprint.match()
    val type = match.classDef.type
    val strings = mutableMapOf<Int, String>()
    val named = mutableMapOf<Int, String>()
    val fields = mutableMapOf<String, FieldReference>()
    match.method.instructions.forEach { instruction ->
        when (instruction.opcode) {
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> strings[(instruction as OneRegisterInstruction).registerA] =
                ((instruction as ReferenceInstruction).reference as StringReference).string
            Opcode.INVOKE_DIRECT -> {
                val constructor = instruction.getReference<MethodReference>()
                if (constructor?.name == "<init>" && constructor.definingClass in setOf(type, "Ljava/lang/Enum;")) {
                    val call = instruction as FiveRegisterInstruction
                    strings[call.registerD]?.let { named[call.registerC] = it }
                }
            }
            Opcode.SPUT_OBJECT -> {
                val field = instruction.getReference<FieldReference>()
                if (field?.type == type) {
                    named[(instruction as OneRegisterInstruction).registerA]?.let { fields[it] = field }
                }
            }
            else -> {}
        }
    }
    return fields
}

internal object AppSnackbarHostFingerprint : Fingerprint(
    filters = listOf(
        methodCall(parameters = listOf("L", "Z", "L", "L"), returnType = "L"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "L", "L", "I", "I"),
            returnType = "V",
            location = MatchAfterWithin(1),
        ),
    ),
)

private const val SCROLL_PARAMETERS = 2
private const val SCROLL_WITH_SOURCE_PARAMETERS = 3

private fun isNestedScrollConnection(type: String): Boolean {
    val methods = classDefByOrNull(type)?.methods?.map { method ->
        method.parameterTypes.map(CharSequence::toString) to method.returnType
    } ?: return false
    fun count(parameters: Int, returnType: String, matches: (List<String>) -> Boolean) =
        methods.count { (types, type) -> types.size == parameters && type == returnType && matches(types) }
    return count(SCROLL_PARAMETERS, "J") { it.sorted() == listOf("I", "J") } == 1 &&
        count(SCROLL_WITH_SOURCE_PARAMETERS, "J") { it.sorted() == listOf("I", "J", "J") } == 1 &&
        count(SCROLL_PARAMETERS, "Ljava/lang/Object;") { it.first() == "J" } == 1 &&
        count(SCROLL_WITH_SOURCE_PARAMETERS, "Ljava/lang/Object;") { it.take(2) == listOf("J", "J") } == 1
}

internal object NestedScrollModifierFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L", "L", "L"),
    custom = { method, _ -> isNestedScrollConnection(method.parameterTypes[1].toString()) },
)

internal fun offsetModifierFingerprint(element: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L", "F", "F"),
    filters = listOf(newInstance(element)),
)

internal fun offsetElementType() = OffsetElementFingerprint.match().classDef.type

private object HomeDrawerStateFingerprint : Fingerprint(
    strings = listOf(", canOrganiseVaults="),
)

internal fun homeDrawerStateType() = HomeDrawerStateFingerprint.match().classDef.type

internal fun homeDrawerContentFingerprint(state: String) = Fingerprint(
    filters = listOf(contentPaddingCall, contentPaddingResult),
    custom = { method, _ -> method.parameterTypes.any { it.toString() == state } },
)

internal object VelocityFingerprint : Fingerprint(
    strings = listOf(") px/sec"),
)

internal object FloatStateConstructorFingerprint : Fingerprint(
    name = "<init>",
    interfaces = listOf("Landroid/os/Parcelable;"),
    parameters = listOf("F"),
)

internal fun scrollContentFingerprint(resourceName: String, modifier: String) = Fingerprint(
    filters = listOf(
        anyInstruction(
            methodCall(parameters = listOf(modifier, "L", "Z", "Z"), returnType = modifier),
            methodCall(parameters = listOf(modifier, "L", "I"), returnType = modifier),
            methodCall(parameters = listOf(modifier, "L", "Z"), returnType = modifier),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        resourceLiteral(ResourceType.STRING, resourceName),
    ),
)

internal val bannerContainerCall = methodCall(
    opcode = Opcode.INVOKE_STATIC_RANGE,
    parameters = listOf(
        "L", "Ljava/util/List;", "Ljava/lang/String;", "F", "L", "L", "L", "L", "L", "L", "L", "L", "I",
    ),
    returnType = "V",
)

internal val lazyItemsColumnCall = anyInstruction(
    methodCall(
        opcode = Opcode.INVOKE_STATIC_RANGE,
        parameters = listOf("L", "L", "L", "L", "L", "L", "Z", "L", "L", "L", "I", "I"),
        returnType = "V",
    ),
    methodCall(
        opcode = Opcode.INVOKE_STATIC_RANGE,
        parameters = listOf("L", "L", "L", "L", "L", "L", "Z", "L", "L", "I", "I"),
        returnType = "V",
    ),
)

private const val HOME_ITEMS_CONSTRUCTOR_PARAMETERS = 12
internal const val LIST_STATE_PARAMETER = 1

internal object HomeItemsContentFingerprint : Fingerprint(
    strings = listOf("\$this\$AnimatedVisibility"),
    filters = listOf(lazyItemsColumnCall),
    custom = { method, classDef ->
        val listType = method.implementation?.instructions
            ?.firstOrNull { lazyItemsColumnCall.matches(method, it) }
            ?.getReference<MethodReference>()?.parameterTypes?.get(LIST_STATE_PARAMETER)?.toString()
        classDef.methods.any { constructor ->
            constructor.name == "<init>" && constructor.parameterTypes.size >= HOME_ITEMS_CONSTRUCTOR_PARAMETERS &&
                constructor.parameterTypes.first().toString() == listType
        }
    },
)

internal fun homeListStateType() =
    HomePagedItemsContentFingerprint.match().itemsColumnCall().methodReference.parameterTypes[LIST_STATE_PARAMETER].toString()

internal object HomePagedItemsContentFingerprint : Fingerprint(
    strings = listOf("homeLoading"),
    filters = listOf(lazyItemsColumnCall),
)

internal class ItemsColumnCall(val index: Int, val instruction: RegisterRangeInstruction) {
    val methodReference: MethodReference get() = instruction.getReference<MethodReference>()!!
}

internal fun Match.itemsColumnCall(): ItemsColumnCall {
    val instructions = method.instructions.toList()
    return instructions.withIndex().mapNotNull { (index, instruction) ->
        if (!lazyItemsColumnCall.matches(method, instruction)) return@mapNotNull null
        val call = ItemsColumnCall(index, instruction as RegisterRangeInstruction)
        val stateWrite = method.indexOfLastWriteOrNull(call.instruction.startRegister + LIST_STATE_PARAMETER, index)
            ?.let { instructions[it] }
        call.takeIf { stateWrite != null && stateWrite !is NarrowLiteralInstruction }
    }.singleOrNull() ?: throw PatchException("Expected one list call with a list state in ${descriptor(method)}")
}

internal object PaddingValuesImplFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("PaddingValues(start="),
)

private const val BOOLEAN_STATE_WRITES = 2

internal fun isBooleanValueOf(instruction: Instruction): Boolean {
    val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return call.definingClass == "Ljava/lang/Boolean;" && call.name == "valueOf" &&
        call.parameterTypes.map(CharSequence::toString) == listOf("Z")
}

internal fun listStateMeasureFingerprint(listType: String) = Fingerprint(
    definingClass = listType,
    isStatic = false,
    returnType = "V",
    parameters = listOf("L", "Z", "Z"),
    custom = { method, _ ->
        method.implementation?.instructions?.count(::isBooleanValueOf) == BOOLEAN_STATE_WRITES
    },
)
