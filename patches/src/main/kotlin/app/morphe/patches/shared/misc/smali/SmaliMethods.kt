/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.smali

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.formatter.DexFormatter
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.util.StringUtils.escapeString
import java.nio.ByteBuffer

internal fun descriptor(method: MethodReference): String = DexFormatter.INSTANCE.getMethodDescriptor(method)

internal fun descriptor(field: FieldReference): String = DexFormatter.INSTANCE.getFieldDescriptor(field)

internal fun String.toJavaClassName() = removePrefix("L").removeSuffix(";").replace('/', '.')

internal fun CharSequence.registerWidth() = if (this == "J" || this == "D") 2 else 1

internal fun Method.parameterPosition(index: Int): Int {
    val receiver = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return receiver + parameterTypes.take(index).sumOf { it.registerWidth() }
}

internal fun Method.parameterRegister(index: Int): String = "p${parameterPosition(index)}"

internal fun Method.parameterRegisterNumber(index: Int): Int =
    implementation!!.registerCount - numberOfParameterRegisters + parameterPosition(index)

private fun MutableClass.compileMethod(
    name: String,
    parameters: List<ImmutableMethodParameter>,
    returnType: String,
    accessFlags: Int,
    registers: Int,
    smali: String,
): MutableMethod {
    val hasTryBlocks = ".catch" in smali
    val implementation = if (hasTryBlocks) {
        assembleImplementation(name, parameters, returnType, accessFlags, registers, smali)
    } else {
        MutableMethodImplementation(registers)
    }
    return ImmutableMethod(type, name, parameters, returnType, accessFlags, null, null, implementation)
        .toMutable().apply { if (!hasTryBlocks) addInstructions(0, smali) }
}

private fun MutableClass.assembleImplementation(
    name: String,
    parameters: List<ImmutableMethodParameter>,
    returnType: String,
    accessFlags: Int,
    registers: Int,
    smali: String,
): MutableMethodImplementation {
    val signature = "$name(${parameters.joinToString("") { it.type }})$returnType"
    val source = """
        .class public $type
        .super Ljava/lang/Object;
        .method ${AccessFlags.formatAccessFlagsForMethod(accessFlags)} $signature
            .registers $registers
            $smali
        .end method
    """.trimIndent()
    val method = DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(assembleDex(listOf(source))))
        .classes.single().methods.single()
    return MutableMethodImplementation(checkNotNull(method.implementation) { "$type->$signature has no body" })
}

internal fun MutableClass.addMethod(
    name: String,
    parameters: List<String>,
    returnType: String,
    accessFlags: Int,
    registers: Int,
    smali: String,
): MutableMethod = compileMethod(
    name,
    parameters.map { ImmutableMethodParameter(it, null, null) },
    returnType,
    accessFlags,
    registers,
    smali,
).also(methods::add)

internal fun MutableClass.addOverride(
    name: String,
    parameters: List<String>,
    returnType: String,
    access: AccessFlags,
    registers: Int,
    smali: String,
) {
    if (methods.any { it.name == name }) throw PatchException("$type already declares $name")
    addMethod(name, parameters, returnType, access.value, registers, smali)
}

internal fun MutableClass.addPublicField(name: String, fieldType: String): String = descriptor(
    ImmutableField(type, name, fieldType, AccessFlags.PUBLIC.value, null, null, null).toMutable().also(fields::add),
)

internal fun MutableClass.addStaticMethod(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    smali: String,
): String = descriptor(
    addMethod(name, parameters, returnType, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, registers, smali),
)

internal fun MutableClass.replaceStub(name: String, registers: Int, smali: String) {
    val stub = methods.single { it.name == name }
    methods.remove(stub)
    addStaticMethod(name, stub.parameterTypes.map(CharSequence::toString), stub.returnType, registers, smali)
}

internal fun forwardStub(stubClass: String, stubName: String, targetClass: String, targetName: String = "add") =
    mutableClassDefBy(stubClass).forwardStub(stubName, targetClass, targetName)

internal fun MutableClass.forwardStub(stubName: String, targetClass: String, targetName: String = "add") {
    val parameterTypes = methods.single { it.name == stubName }.parameterTypes
    val registers = parameterTypes.indices.joinToString { "p$it" }
    replaceStub(
        stubName,
        parameterTypes.size,
        """
            invoke-static { $registers }, $targetClass->$targetName(${parameterTypes.joinToString("")})V
            return-void
        """,
    )
}

internal fun MutableClass.addFieldReader(field: FieldReference): String {
    val (read, returnInstruction) = when {
        field.type == "Z" -> "iget-boolean" to "return"
        field.type == "I" -> "iget" to "return"
        field.type.startsWith("L") || field.type.startsWith("[") -> "iget-object" to "return-object"
        else -> throw PatchException("${descriptor(field)} has type ${field.type}, expected Z, I, an object or an array")
    }
    return descriptor(
        addMethod(
            "hxRead${field.name.replaceFirstChar(Char::uppercaseChar)}",
            emptyList(),
            field.type,
            AccessFlags.PUBLIC.value,
            2,
            """
                $read v0, p0, ${descriptor(field)}
                $returnInstruction v0
            """,
        ),
    )
}

internal fun MutableClass.replaceIntStub(name: String, value: Number) = replaceStub(
    name,
    1,
    """
        const v0, $value
        return v0
    """,
)

internal fun MutableClass.replaceResourceIdStubs(type: ResourceType, stubs: Map<String, String>) =
    stubs.forEach { (stub, resourceName) -> replaceIntStub(stub, resourceId(type, resourceName)) }

internal fun MutableClass.replaceMethod(name: String, registers: Int, smali: String) =
    replaceMethod(methods.single { it.name == name }, registers, smali)

internal fun MutableClass.replaceMethod(original: Method, registers: Int, smali: String) {
    methods.remove(original)
    methods.add(
        compileMethod(
            original.name,
            original.parameters.map { ImmutableMethodParameter.of(it) },
            original.returnType,
            original.accessFlags,
            registers,
            smali,
        ),
    )
}

internal fun MutableMethod.returnString(value: String) = addInstructions(
    0,
    """
        const-string v0, "${escapeString(value)}"
        return-object v0
    """,
)

internal fun MutableClass.replaceArrayStub(name: String, elementType: String, width: Int, literals: List<String>) =
    replaceStub(name, 1, buildString {
        appendLine("const/16 v0, ${literals.size}")
        appendLine("new-array v0, v0, [$elementType")
        appendLine("fill-array-data v0, :values")
        appendLine("return-object v0")
        appendLine(":values")
        appendLine(".array-data $width")
        literals.forEach { appendLine(it) }
        appendLine(".end array-data")
    })

internal fun MutableClass.makePublic() {
    accessFlags = accessFlags or AccessFlags.PUBLIC.value
}

internal fun MutableField.makePublic() {
    accessFlags = accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv() or AccessFlags.PUBLIC.value
}

internal fun MutableClass.addDefaultConstructor() {
    if (methods.any { it.name == "<init>" && it.parameterTypes.isEmpty() }) return
    methods.add(
        compileMethod(
            "<init>",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            1,
            "invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nreturn-void",
        ),
    )
}

internal fun Instruction.argumentRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> List(registerCount) { startRegister + it }
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> throw PatchException("Expected an invoke, found $opcode")
}

internal fun Instruction.argumentRegister(position: Int): Int = argumentRegisters()[position]
