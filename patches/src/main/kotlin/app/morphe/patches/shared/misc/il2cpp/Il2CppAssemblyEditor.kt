/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.il2cpp

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.readInt
import app.morphe.patches.shared.writeInt

private const val NATIVE_LIBRARIES = "lib"
private const val ARM64_ABI = "arm64-v8a"
private const val IL2CPP_LIBRARY_NAME = "libil2cpp.so"
private const val IL2CPP_METADATA = "assets/bin/Data/Managed/Metadata/global-metadata.dat"
private const val CONSTRUCTOR = ".ctor"

internal const val GAME_ASSEMBLY = "Assembly-CSharp.dll"

internal class Il2CppAssemblyEditor(
    private val libraryBytes: ByteArray,
    private val metadata: Il2CppMetadata,
    private val assembly: String,
    private val library: Il2CppLibrary = Il2CppLibrary(libraryBytes, metadata),
) {
    fun inAssembly(name: String) = Il2CppAssemblyEditor(libraryBytes, metadata, name, library)

    fun topLevelType(name: String, namespace: String = "") = metadata.topLevelType(assembly, name, namespace)

    fun topLevelTypeDeclaring(vararg methodNames: String) = metadata.topLevelTypeDeclaring(assembly, methodNames.toSet())

    fun nestedTypeWithField(type: Int, field: String): Int {
        val matches = metadata.nestedTypes(type).filter { field in metadata.fieldNames(it) }
        return matches.singleOrNull()
            ?: throw PatchException("${metadata.typeName(type)} has ${matches.size} nested types with a field named $field")
    }

    fun methodOffset(type: Int, name: String, parameterCount: Int = 0) =
        singleMethodOffset(type, "named $name with $parameterCount parameters") {
            it.name == name && it.parameterCount == parameterCount
        }

    fun instanceMethodOffset(type: Int, parameterCount: Int, bodyPattern: MaskedPattern? = null): Int {
        val description = "an instance method with $parameterCount parameters" +
            (bodyPattern?.let { " whose body matches ${it.name}" } ?: "")
        return singleMethodOffset(type, description) {
            !it.isStatic && !it.isAbstract && it.name != CONSTRUCTOR && it.parameterCount == parameterCount &&
                (bodyPattern == null || bodyPattern.matchesAt(libraryBytes, library.methodOffset(assembly, it)))
        }
    }

    fun patternOffsetInMethod(methodOffset: Int, pattern: MaskedPattern): Int =
        firstOffsetInMethod(methodOffset) { pattern.matchesAt(libraryBytes, it) }
            ?: throw PatchException(
                "${pattern.name} is not in the method at 0x${methodOffset.toString(16)}",
            )

    fun callOffsetInMethod(methodOffset: Int, callee: Int): Int =
        firstOffsetInMethod(methodOffset) {
            val instruction = readInstruction(it)
            Arm64.isBranchLink(instruction) && Arm64.branchLinkTarget(instruction, it) == callee
        }
            ?: throw PatchException(
                "The method at 0x${methodOffset.toString(16)} does not call the one at 0x${callee.toString(16)}",
            )

    fun unusedMethodBody(type: Int, name: String, instructionCount: Int, parameterCount: Int = 0): Int {
        val offset = methodOffset(type, name, parameterCount)
        val available = library.exclusiveBodyBytes(offset)
        val needed = instructionCount * Arm64.INSTRUCTION_BYTES
        if (needed > available) {
            throw PatchException("${metadata.typeName(type)}.$name has $available bytes, $needed are needed")
        }
        return offset
    }

    fun zeroFilledTailAddress(size: Int) = library.zeroFilledTailAddress(size)

    fun loadAddress(register: Int, offset: Int, target: Long): IntArray {
        val address = library.virtualAddress(offset)
        return intArrayOf(Arm64.adrp(register, address, target), Arm64.addPageOffset(register, register, target))
    }

    fun readInstruction(offset: Int, index: Int = 0) = libraryBytes.readInt(offset + index * Arm64.INSTRUCTION_BYTES)

    fun writeInstructions(offset: Int, vararg instructions: Int) {
        instructions.forEachIndexed { index, instruction ->
            libraryBytes.writeInt(offset + index * Arm64.INSTRUCTION_BYTES, instruction)
        }
    }

    fun branch(from: Int, to: Int) = Arm64.branch((to - from) / Arm64.INSTRUCTION_BYTES)

    fun call(from: Int, to: Int) = Arm64.branchLink((to - from) / Arm64.INSTRUCTION_BYTES)

    private fun firstOffsetInMethod(methodOffset: Int, predicate: (Int) -> Boolean): Int? =
        (methodOffset until methodOffset + library.bodyBytes(methodOffset) step Arm64.INSTRUCTION_BYTES)
            .firstOrNull(predicate)

    private fun singleMethodOffset(type: Int, description: String, predicate: (Il2CppMethod) -> Boolean): Int {
        val matches = metadata.methods(type).filter(predicate)
        val method = matches.singleOrNull()
            ?: throw PatchException("${metadata.typeName(type)} has ${matches.size} methods $description")
        return library.methodOffset(assembly, method)
    }
}

internal fun editIl2Cpp(assembly: String = GAME_ASSEMBLY, edit: Il2CppAssemblyEditor.() -> Unit) {
    val library = resourceFile("$NATIVE_LIBRARIES/$ARM64_ABI/$IL2CPP_LIBRARY_NAME")
    if (!library.exists()) {
        val otherAbis = resourceFile(NATIVE_LIBRARIES).listFiles().orEmpty()
            .filter { it.resolve(IL2CPP_LIBRARY_NAME).exists() }
            .map { it.name }
        throw PatchException(
            if (otherAbis.isEmpty()) {
                "The APK has no $IL2CPP_LIBRARY_NAME, so it is not a Unity il2cpp build"
            } else {
                "Only the $ARM64_ABI $IL2CPP_LIBRARY_NAME can be patched, and this APK carries it for " +
                    "${otherAbis.joinToString()} only. Patch the $ARM64_ABI build of the app"
            },
        )
    }
    val metadata = resourceFile(IL2CPP_METADATA)
    if (!metadata.exists()) throw PatchException("The APK has no $IL2CPP_METADATA")

    val bytes = library.readBytes()
    Il2CppAssemblyEditor(bytes, Il2CppMetadata(metadata.readBytes()), assembly).edit()
    library.writeBytes(bytes)
}
