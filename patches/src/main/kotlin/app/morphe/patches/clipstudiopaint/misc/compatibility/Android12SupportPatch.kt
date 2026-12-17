/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clipstudiopaint.misc.compatibility

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.MethodCallFilter
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterPosition
import app.morphe.patches.shared.misc.smali.registerWidth
import app.morphe.util.getNode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val ANDROID_12_SDK = 31
private const val ANDROID_13_SDK = 33

private const val HELPER_CLASS = "Lcom/celsys/pwlegacyandroidhelpers/PWLegacyJniActivityAndroid;"
private const val SDK_INT = "Landroid/os/Build\$VERSION;->SDK_INT:I"
private const val HELPER_LOCALS = 4

private const val PROCESS_NAME_API_33 = "Landroid/os/Process;->myProcessName()Ljava/lang/String;"
private const val PROCESS_NAME_API_28 = "Landroid/app/Application;->getProcessName()Ljava/lang/String;"
private const val PARCELABLE_EXTRA_API_33 =
    "Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;"
private const val PARCELABLE_EXTRA_API_1 =
    "Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;)Landroid/os/Parcelable;"
private const val BACK_DISPATCHER = "Landroid/window/OnBackInvokedDispatcher;"
private const val BACK_CALLBACK = "Landroid/window/OnBackInvokedCallback;"
private const val VIDEO_PROFILE = "Landroid/media/EncoderProfiles\$VideoProfile;"
private const val CAMERA_KEY = "Landroid/hardware/camera2/CameraCharacteristics\$Key;"
private const val CAMERA_CHARACTERISTICS = "Landroid/hardware/camera2/CameraCharacteristics;"
private const val UNREPORTED_CAMERA_KEY_NAME = "android.control.aeMode"
private val cameraKeysSinceAndroid13 = listOf(
    "INFO_DEVICE_STATE_SENSOR_ORIENTATION_MAP",
    "REQUEST_AVAILABLE_DYNAMIC_RANGE_PROFILES",
    "REQUEST_RECOMMENDED_TEN_BIT_DYNAMIC_RANGE_PROFILE",
    "SCALER_AVAILABLE_STREAM_USE_CASES",
)
private val classesSinceAndroid13 = listOf(
    BACK_DISPATCHER,
    BACK_CALLBACK,
    "Landroid/app/LocaleManager;",
    "Landroid/hardware/camera2/params/DynamicRangeProfiles;",
)
private const val KOTLIN_INTRINSICS = "Lkotlin/jvm/internal/Intrinsics;"
private const val OBJECT_GET_CLASS = "Ljava/lang/Object;->getClass()Ljava/lang/Class;"

private const val OUTPUT_CONFIGURATION = "Landroid/hardware/camera2/params/OutputConfiguration;"
private const val DYNAMIC_RANGE_STANDARD = 1
private const val YUV_420 = 1
private const val BIT_DEPTH_8 = 8

private val IS_BLANK_BEFORE_ANDROID_13 = """
    const/4 v0, 0x0
    invoke-virtual {p0}, Ljava/lang/String;->length()I
    move-result v1
    :next
    if-ge v0, v1, :blank
    invoke-virtual {p0, v0}, Ljava/lang/String;->codePointAt(I)I
    move-result v2
    invoke-static {v2}, Ljava/lang/Character;->isWhitespace(I)Z
    move-result v3
    if-eqz v3, :not_blank
    invoke-static {v2}, Ljava/lang/Character;->charCount(I)I
    move-result v2
    add-int/2addr v0, v2
    goto :next
    :not_blank
    const/4 v0, 0x0
    return v0
    :blank
    const/4 v0, 0x1
    return v0
"""

private class GuardedCall(val call: MethodCallFilter, val beforeAndroid13: String? = null)

private val guardedCalls = listOf(
    GuardedCall(methodCall(definingClass = "Ljava/lang/invoke/VarHandle;", name = "storeStoreFence")),
    GuardedCall(methodCall(definingClass = "Ljava/lang/String;", name = "isBlank"), IS_BLANK_BEFORE_ANDROID_13),
    GuardedCall(methodCall(name = "getOnBackInvokedDispatcher", parameters = emptyList(), returnType = BACK_DISPATCHER)),
    GuardedCall(methodCall(name = "findOnBackInvokedDispatcher", parameters = emptyList(), returnType = BACK_DISPATCHER)),
    GuardedCall(methodCall(returnType = BACK_CALLBACK)),
    GuardedCall(methodCall(definingClass = "Landroid/widget/AbsListView;", name = "isSelectedChildViewEnabled")),
    GuardedCall(methodCall(definingClass = "Landroid/widget/AbsListView;", name = "setSelectedChildViewEnabled")),
    GuardedCall(methodCall(definingClass = VIDEO_PROFILE, name = "getBitDepth"), "const/16 v0, $BIT_DEPTH_8\nreturn v0"),
    GuardedCall(methodCall(definingClass = VIDEO_PROFILE, name = "getChromaSubsampling"), "const/4 v0, $YUV_420\nreturn v0"),
    GuardedCall(methodCall(definingClass = VIDEO_PROFILE, name = "getHdrFormat")),
    GuardedCall(methodCall(definingClass = OUTPUT_CONFIGURATION, name = "setDynamicRangeProfile")),
    GuardedCall(methodCall(definingClass = OUTPUT_CONFIGURATION, name = "getDynamicRangeProfile"), "const-wide/16 v0, $DYNAMIC_RANGE_STANDARD\nreturn-wide v0"),
    GuardedCall(methodCall(definingClass = OUTPUT_CONFIGURATION, name = "setStreamUseCase")),
    GuardedCall(methodCall(definingClass = OUTPUT_CONFIGURATION, name = "getStreamUseCase")),
    GuardedCall(methodCall(definingClass = OUTPUT_CONFIGURATION, name = "setMirrorMode")),
    GuardedCall(methodCall(definingClass = OUTPUT_CONFIGURATION, name = "getMirrorMode")),
    GuardedCall(methodCall(definingClass = "Landroid/media/MediaActionSound;", name = "mustPlayShutterSound")),
)

private class FlagsCall(val flagsClass: String, val method: String, val returnType: String) {
    val flagsOf = "Landroid/content/pm/PackageManager\$$flagsClass;->of(J)Landroid/content/pm/PackageManager\$$flagsClass;"
    val api33 = "Landroid/content/pm/PackageManager;->$method(Ljava/lang/String;Landroid/content/pm/PackageManager\$$flagsClass;)$returnType"
    val api1 = "Landroid/content/pm/PackageManager;->$method(Ljava/lang/String;I)$returnType"
}

private val flagsCalls = listOf(
    FlagsCall("PackageInfoFlags", "getPackageInfo", "Landroid/content/pm/PackageInfo;"),
    FlagsCall("ApplicationInfoFlags", "getApplicationInfo", "Landroid/content/pm/ApplicationInfo;"),
    FlagsCall("ComponentInfoFlags", "resolveContentProvider", "Landroid/content/pm/ProviderInfo;"),
)

private fun defaultReturn(returnType: String) = when (returnType) {
    "V" -> "return-void"
    "J", "D" -> "const-wide/16 v0, 0x0\nreturn-wide v0"
    "Z", "B", "S", "C", "I", "F" -> "const/4 v0, 0x0\nreturn v0"
    else -> "const/4 v0, 0x0\nreturn-object v0"
}

private fun moveResult(returnType: String) = when (returnType) {
    "V" -> "return-void"
    "J", "D" -> "move-result-wide v0\nreturn-wide v0"
    "Z", "B", "S", "C", "I", "F" -> "move-result v0\nreturn v0"
    else -> "move-result-object v0\nreturn-object v0"
}

private fun MethodReference.helperParameters(opcode: Opcode) =
    (if (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) emptyList() else listOf(definingClass)) +
        parameterTypes.map(CharSequence::toString)

private fun addAndroid13Helper(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    onAndroid13: String,
    beforeAndroid13: String,
) = mutableClassDefBy(HELPER_CLASS).addStaticMethod(
    name = name,
    parameters = parameters,
    returnType = returnType,
    registers = registers,
    smali = """
        sget v0, $SDK_INT
        const/16 v1, $ANDROID_13_SDK
        if-lt v0, v1, :before_android_13
        $onAndroid13
        :before_android_13
        $beforeAndroid13
    """,
)

private fun addGuardedHelper(reference: MethodReference, opcode: Opcode, beforeAndroid13: String?): String {
    val parameters = reference.helperParameters(opcode)
    val parameterRegisters = parameters.sumOf { it.registerWidth() }
    val arguments = if (parameterRegisters == 0) "" else "p0 .. p${parameterRegisters - 1}"
    val invoke = opcode.name.lowercase().replace('_', '-').removeSuffix("-range").removeSuffix("/range") + "/range"
    return addAndroid13Helper(
        name = "hx${reference.name.replaceFirstChar(Char::uppercaseChar)}",
        parameters = parameters,
        returnType = reference.returnType,
        registers = HELPER_LOCALS + parameterRegisters,
        onAndroid13 = "$invoke {$arguments}, ${descriptor(reference)}\n${moveResult(reference.returnType)}",
        beforeAndroid13 = beforeAndroid13 ?: defaultReturn(reference.returnType),
    )
}

private fun Instruction.isNullCheckOf(register: Int): Boolean {
    if (this !is FiveRegisterInstruction || registerCount == 0 || registerC != register) return false
    val call = descriptor((this as ReferenceInstruction).reference as MethodReference)
    return call == OBJECT_GET_CLASS || call.startsWith("$KOTLIN_INTRINSICS->checkNotNull")
}

private fun MutableMethod.dispatcherParameterRegisters() =
    parameterTypes.indices.filter { parameterTypes[it].toString() == BACK_DISPATCHER }
        .mapTo(mutableSetOf()) { p0Register + parameterPosition(it) }

private fun MutableMethod.staticCall(index: Int, helper: String) = when (val invoke = getInstruction<Instruction>(index)) {
    is RegisterRangeInstruction ->
        "invoke-static/range {v${invoke.startRegister} .. v${invoke.startRegister + invoke.registerCount - 1}}, $helper"
    is FiveRegisterInstruction -> listOf(invoke.registerC, invoke.registerD, invoke.registerE, invoke.registerF, invoke.registerG)
        .take(invoke.registerCount).joinToString(prefix = "invoke-static {", postfix = "}, $helper") { "v$it" }
    else -> throw PatchException("Unexpected call ${invoke.opcode} in $this")
}

@Suppress("unused")
val clipStudioPaintAndroid12SupportPatch = patch(
    name = "Lower Android requirement",
    description = "Lowers the minimum Android version to Android 12.",
) {
    compatibleWith(AppCompatibilities.CLIP_STUDIO_PAINT)
    availability(requireStandardInstall)

    execute {
        methodCall(smali = PROCESS_NAME_API_33).matchAllMethodIndicesForEach { index ->
            replaceInstruction(index, "invoke-static {}, $PROCESS_NAME_API_28")
        }

        flagsCalls.forEach { call ->
            methodCall(smali = call.flagsOf).matchAllMethodIndicesForEach(requireMatches = false) { index ->
                val flags = getInstruction<Instruction35c>(index).registerC
                val moveResult = getInstruction<Instruction>(index + 1)
                if (moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("${call.flagsOf} is not followed by move-result-object in $this")
                val result = (moveResult as OneRegisterInstruction).registerA
                replaceInstruction(index, "long-to-int v$flags, v$flags")
                replaceInstruction(index + 1, if (result == flags) "nop" else "move/from16 v$result, v$flags")
            }
            methodCall(smali = call.api33).matchAllMethodIndicesForEach(requireMatches = false) { index ->
                val invoke = getInstruction<Instruction35c>(index)
                replaceInstruction(
                    index,
                    "invoke-virtual {v${invoke.registerC}, v${invoke.registerD}, v${invoke.registerE}}, ${call.api1}",
                )
            }
        }

        methodCall(smali = PARCELABLE_EXTRA_API_33).matchAllMethodIndicesForEach(requireMatches = false) { index ->
            val invoke = getInstruction<Instruction35c>(index)
            replaceInstruction(index, "invoke-virtual {v${invoke.registerC}, v${invoke.registerD}}, $PARCELABLE_EXTRA_API_1")
        }

        val sites = guardedCalls.flatMap { guarded ->
            buildList {
                guarded.call.matchAllMethodIndicesForEach(requireMatches = false) { index ->
                    add(Triple(this, index, guarded))
                }
            }
        }
        val helperByCall = mutableMapOf<String, String>()
        sites.forEach { (method, index, guarded) ->
            val call = method.getInstruction<ReferenceInstruction>(index)
            val reference = call.reference as MethodReference
            val helper = helperByCall.getOrPut(descriptor(reference)) {
                addGuardedHelper(reference, call.opcode, guarded.beforeAndroid13)
            }
            method.replaceInstruction(index, method.staticCall(index, helper))
        }

        cameraKeysSinceAndroid13.forEach { key ->
            val field = "$CAMERA_CHARACTERISTICS->$key:$CAMERA_KEY"
            val keyReader = addAndroid13Helper(
                name = "hx${key.lowercase().split('_').joinToString("") { it.replaceFirstChar(Char::uppercaseChar) }}",
                parameters = emptyList(),
                returnType = CAMERA_KEY,
                registers = 3,
                onAndroid13 = "sget-object v0, $field\nreturn-object v0",
                beforeAndroid13 = """
                    new-instance v0, $CAMERA_KEY
                    const-string v1, "$UNREPORTED_CAMERA_KEY_NAME"
                    const-class v2, Ljava/lang/Object;
                    invoke-direct {v0, v1, v2}, $CAMERA_KEY-><init>(Ljava/lang/String;Ljava/lang/Class;)V
                    return-object v0
                """,
            )
            fieldAccess(definingClass = CAMERA_CHARACTERISTICS, name = key, type = CAMERA_KEY)
                .matchAllMethodIndicesForEach(requireMatches = false) { index ->
                    if (definingClass == HELPER_CLASS) return@matchAllMethodIndicesForEach
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    replaceInstruction(index, "invoke-static {}, $keyReader")
                    addInstruction(index + 1, "move-result-object v$register")
                }
        }

        methodCall(returnType = BACK_DISPATCHER).matchAllMethodIndicesForEach(requireMatches = false) { index ->
            val moveResult = getInstruction<Instruction>(index + 1)
            if (moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) return@matchAllMethodIndicesForEach
            val dispatcher = (moveResult as OneRegisterInstruction).registerA
            val instructions = implementation!!.instructions
            (index + 2..index + 3).firstOrNull { instructions.elementAtOrNull(it)?.isNullCheckOf(dispatcher) == true }
                ?.let { replaceInstruction(it, "nop") }
        }

        Fingerprint(
            filters = listOf(methodCall(definingClass = KOTLIN_INTRINSICS, name = "checkNotNullParameter")),
            custom = { method, _ -> method.parameterTypes.any { it.toString() == BACK_DISPATCHER } },
        ).matchAllMethodIndicesForEach(requireMatches = false) { index ->
            val checked = getInstruction<FiveRegisterInstruction>(index).registerC
            if (dispatcherParameterRegisters().contains(checked)) replaceInstruction(index, "nop")
        }

        classesSinceAndroid13.forEach { type ->
            val cast = addAndroid13Helper(
                name = "hxCastTo${type.substringAfterLast('/').removeSuffix(";")}",
                parameters = listOf("Ljava/lang/Object;"),
                returnType = type,
                registers = 3,
                onAndroid13 = "check-cast p0, $type\nreturn-object p0",
                beforeAndroid13 = defaultReturn(type),
            )
            checkCast(type).matchAllMethodIndicesForEach(requireMatches = false) { index ->
                if (definingClass == HELPER_CLASS) return@matchAllMethodIndicesForEach
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                replaceInstruction(index, "invoke-static {v$register}, $cast")
                addInstruction(index + 1, "move-result-object v$register")
            }
        }

        val table = resourceFile("resources.arsc")
        denseResourceTable(table.readBytes())?.let(table::writeBytes)

        document("AndroidManifest.xml").use { manifest ->
            val usesSdk = manifest.getNode("uses-sdk") as? Element
                ?: throw PatchException("AndroidManifest.xml is missing uses-sdk")

            usesSdk.setAttribute("android:minSdkVersion", ANDROID_12_SDK.toString())
        }
    }
}
