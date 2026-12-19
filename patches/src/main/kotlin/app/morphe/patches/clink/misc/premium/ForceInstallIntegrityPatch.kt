/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clink.misc.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.Arm64ElfReader
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val LIBRARY = "lib/arm64-v8a/libClinkAndroid.so"

private const val APK_PATH_HALFWORD_LOW = 0x612e
private const val APK_PATH_HALFWORD_MIDDLE = 0x6b70
private const val APK_PATH_HALFWORD_HIGH = 0x2f21
private const val APK_PATH_BUILD_WINDOW = 10

private const val TRUSTED_INSTALL_CLASS = 1
private const val UNTRUSTED_INSTALL_CLASS = 3
private const val RESULT_REGISTER = 0
private const val FUNCTION_SCAN_LIMIT = 300

private const val MOVE_WIDE_MASK = 0xff800000.toInt()
private const val MOVE_ZERO = 0xd2800000.toInt()
private const val MOVE_KEEP = 0xf2800000.toInt()
private const val MOVE_HALFWORD_SHIFT = 21
private const val MOVE_HALFWORD_MASK = 0x3
private const val MOVE_IMMEDIATE_SHIFT = 5
private const val MOVE_IMMEDIATE_MASK = 0xffff

private const val COMPARE_IMMEDIATE_MASK = 0xffc0001f.toInt()
private const val COMPARE_IMMEDIATE_ZERO = 0x7100001f
private const val COMPARE_VALUE_SHIFT = 10
private const val COMPARE_VALUE_MASK = 0xfff

private const val BRANCH_NOT_EQUAL_MASK = 0xff00001f.toInt()
private const val BRANCH_NOT_EQUAL = 0x54000001

private const val STORE_BYTE_MASK = 0xffc00000.toInt()
private const val STORE_BYTE = 0x39000000

private class Arm64Text(library: ByteArray) {
    private val segment = Arm64ElfReader(library).executableSegment()
    private val code = ByteBuffer.wrap(library).order(ByteOrder.LITTLE_ENDIAN)

    val range = segment step Arm64.INSTRUCTION_BYTES

    fun word(offset: Int) = code.getInt(offset)

    fun put(offset: Int, instruction: Int) = code.putInt(offset, instruction)

    fun branchTarget(offset: Int) = Arm64.branchLinkTarget(word(offset), offset)

    fun contains(offset: Int) = offset in segment

    fun functionBody(start: Int) = generateSequence(start) { it + Arm64.INSTRUCTION_BYTES }
        .take(FUNCTION_SCAN_LIMIT)
        .takeWhile { contains(it) && !Arm64.isReturn(word(it)) }
}

private fun moveZeroHalfword(instruction: Int, halfword: Int, value: Int) =
    instruction and MOVE_WIDE_MASK == MOVE_ZERO &&
        (instruction ushr MOVE_HALFWORD_SHIFT) and MOVE_HALFWORD_MASK == halfword &&
        (instruction ushr MOVE_IMMEDIATE_SHIFT) and MOVE_IMMEDIATE_MASK == value

private fun moveKeepHalfword(instruction: Int, halfword: Int, value: Int, register: Int) =
    instruction and MOVE_WIDE_MASK == MOVE_KEEP &&
        (instruction ushr MOVE_HALFWORD_SHIFT) and MOVE_HALFWORD_MASK == halfword &&
        (instruction ushr MOVE_IMMEDIATE_SHIFT) and MOVE_IMMEDIATE_MASK == value &&
        Arm64.destination(instruction) == register

private fun isCompareWithValue(instruction: Int, value: Int) =
    instruction and COMPARE_IMMEDIATE_MASK == COMPARE_IMMEDIATE_ZERO &&
        (instruction ushr COMPARE_VALUE_SHIFT) and COMPARE_VALUE_MASK == value

private fun isBranchNotEqual(instruction: Int) =
    instruction and BRANCH_NOT_EQUAL_MASK == BRANCH_NOT_EQUAL

private fun isStoreByteFromResult(instruction: Int) =
    instruction and STORE_BYTE_MASK == STORE_BYTE && Arm64.destination(instruction) == RESULT_REGISTER

internal val forceInstallIntegrityPatch = patch {
    execute {
        val library = resourceFile(LIBRARY, true)
        if (!library.exists()) throw PatchException("$LIBRARY is missing")

        val bytes = library.readBytes()
        val text = Arm64Text(bytes)

        val installPathBuilders = text.range.filter { offset ->
            if (!moveZeroHalfword(text.word(offset), 0, APK_PATH_HALFWORD_LOW)) return@filter false
            val register = Arm64.destination(text.word(offset))
            val window = (1..APK_PATH_BUILD_WINDOW)
                .map { offset + it * Arm64.INSTRUCTION_BYTES }
                .filter(text::contains)
                .map(text::word)
            window.any { moveKeepHalfword(it, 1, APK_PATH_HALFWORD_MIDDLE, register) } &&
                window.any { moveKeepHalfword(it, 2, APK_PATH_HALFWORD_HIGH, register) }
        }.toSet()

        if (installPathBuilders.isEmpty()) return@execute

        fun containsInstallPath(function: Int) =
            text.functionBody(function).any { it in installPathBuilders }

        fun reachesInstallPath(function: Int) = text.functionBody(function).any { offset ->
            Arm64.isBranchLink(text.word(offset)) && containsInstallPath(text.branchTarget(offset))
        }

        val resolvers = text.range.mapNotNull { offset ->
            val gate = offset + Arm64.INSTRUCTION_BYTES
            val call = offset + 2 * Arm64.INSTRUCTION_BYTES
            val write = offset + 4 * Arm64.INSTRUCTION_BYTES
            if (!text.contains(write)) return@mapNotNull null
            if (!isCompareWithValue(text.word(offset), UNTRUSTED_INSTALL_CLASS)) return@mapNotNull null
            if (!isBranchNotEqual(text.word(gate))) return@mapNotNull null
            if (!Arm64.isBranchLink(text.word(call))) return@mapNotNull null
            if (!isStoreByteFromResult(text.word(write)) &&
                !isStoreByteFromResult(text.word(write - Arm64.INSTRUCTION_BYTES))
            ) {
                return@mapNotNull null
            }
            text.branchTarget(call)
        }.toSet().filter(::reachesInstallPath)

        val resolver = resolvers.singleOrNull()
            ?: throw PatchException("Expected one install integrity resolver in $LIBRARY, found ${resolvers.size}")

        text.put(resolver, Arm64.moveWideZero(RESULT_REGISTER, TRUSTED_INSTALL_CLASS))
        text.put(resolver + Arm64.INSTRUCTION_BYTES, Arm64.RETURN)
        library.writeBytes(bytes)
    }
}
