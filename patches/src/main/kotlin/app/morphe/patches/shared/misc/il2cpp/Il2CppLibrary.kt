/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.il2cpp

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Arrays

private const val ELF_MAGIC = 0x464c457f
private const val ELF_CLASS_OFFSET = 4
private const val ELF_CLASS_64 = 2
private const val ELF_MACHINE_OFFSET = 0x12
private const val MACHINE_AARCH64 = 0xb7

private const val SECTION_HEADER_OFFSET = 0x28
private const val SECTION_HEADER_SIZE = 0x3a
private const val SECTION_HEADER_COUNT = 0x3c
private const val SECTION_TYPE_OFFSET = 0x04
private const val SECTION_OFFSET = 0x18
private const val SECTION_SIZE = 0x20
private const val SECTION_TYPE_RELA = 4

private const val PROGRAM_HEADER_OFFSET = 0x20
private const val PROGRAM_HEADER_SIZE = 0x36
private const val PROGRAM_HEADER_COUNT = 0x38
private const val PROGRAM_TYPE_OFFSET = 0x00
private const val PROGRAM_FLAGS_OFFSET = 0x04
private const val PROGRAM_OFFSET = 0x08
private const val PROGRAM_VIRTUAL_ADDRESS = 0x10
private const val PROGRAM_FILE_SIZE = 0x20
private const val PROGRAM_MEMORY_SIZE = 0x28
private const val PROGRAM_TYPE_LOAD = 1
private const val PROGRAM_FLAG_WRITE = 2
private const val SMALLEST_PAGE_BYTES = 0x1000L
private const val SHARED_SLOT_ALIGNMENT = 16L

private const val RELOCATION_SIZE = 24
private const val RELOCATION_INFO = 8
private const val RELOCATION_ADDEND = 16
private const val RELOCATION_TYPE_MASK = 0xffffffffL
private const val RELOCATION_RELATIVE = 1027L

private const val POINTER_SIZE = 8
private const val MODULE_METHOD_COUNT = 8
private const val MODULE_METHOD_POINTERS = 16

internal class Il2CppLibrary(private val bytes: ByteArray, private val metadata: Il2CppMetadata) {
    private val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    private val relocationOffsets: LongArray
    private val relocationAddends: LongArray
    private val modules = HashMap<String, Long>()

    init {
        if (bytes.size < ELF_CLASS_OFFSET || buffer.getInt(0) != ELF_MAGIC || bytes[ELF_CLASS_OFFSET].toInt() != ELF_CLASS_64) {
            throw PatchException("libil2cpp.so is not a 64-bit ELF library, only arm64-v8a builds can be patched")
        }
        if (buffer.getShort(ELF_MACHINE_OFFSET).toInt() != MACHINE_AARCH64) {
            throw PatchException("libil2cpp.so is not an arm64 library, only arm64-v8a builds can be patched")
        }
        val ranges = relocationSections().map { buffer.getLong(it + SECTION_OFFSET).toInt() to buffer.getLong(it + SECTION_SIZE).toInt() }
        val relative = ranges.flatMap { (start, size) ->
            (start until start + size step RELOCATION_SIZE).filter { buffer.getLong(it + RELOCATION_INFO) and RELOCATION_TYPE_MASK == RELOCATION_RELATIVE }
        }
        if (relative.isEmpty()) {
            throw PatchException("libil2cpp.so has no plain RELA relative relocations, packed or RELR relocations are not supported")
        }
        relocationOffsets = LongArray(relative.size) { buffer.getLong(relative[it]) }
        relocationAddends = LongArray(relative.size) { buffer.getLong(relative[it] + RELOCATION_ADDEND) }
        if (relocationOffsets.indices.any { it > 0 && relocationOffsets[it] < relocationOffsets[it - 1] }) {
            throw PatchException("libil2cpp.so relocations are not sorted by address")
        }
    }

    fun methodAddress(assembly: String, typeName: String, methodName: String, parameterCount: Int = 0, namespace: String = "") =
        methodAddress(assembly, metadata.methodRow(assembly, typeName, namespace, methodName, parameterCount), "$typeName.$methodName")

    fun methodOffset(assembly: String, method: Il2CppMethod) = fileOffset(methodAddress(assembly, method.row, method.name))

    private fun methodAddress(assembly: String, row: Int, label: String): Long {
        val module = moduleAddress(assembly)
        val methodCount = buffer.getInt(fileOffset(module + MODULE_METHOD_COUNT))
        if (row < 1 || row > methodCount) throw PatchException("$label row $row is outside the $methodCount methods of $assembly")
        val table = pointerAt(module + MODULE_METHOD_POINTERS)
        return pointerAtOrNull(table + (row - 1) * POINTER_SIZE)
            ?: throw PatchException("$label in $assembly has no native body (abstract, generic or stripped)")
    }

    fun fileOffset(address: Long): Int {
        val programs = buffer.getLong(PROGRAM_HEADER_OFFSET).toInt()
        for (index in 0 until buffer.getShort(PROGRAM_HEADER_COUNT)) {
            val header = programs + index * buffer.getShort(PROGRAM_HEADER_SIZE)
            if (buffer.getInt(header + PROGRAM_TYPE_OFFSET) != PROGRAM_TYPE_LOAD) continue
            val start = buffer.getLong(header + PROGRAM_VIRTUAL_ADDRESS)
            if (address >= start && address < start + buffer.getLong(header + PROGRAM_FILE_SIZE)) {
                return (buffer.getLong(header + PROGRAM_OFFSET) + address - start).toInt()
            }
        }
        throw PatchException("Address 0x${address.toString(16)} is outside every loaded segment")
    }

    fun exclusiveBodyBytes(offset: Int): Int {
        val address = virtualAddress(offset)
        val references = relocationAddends.count { it == address }
        if (references != 1) {
            throw PatchException("The method at 0x${offset.toString(16)} is named by $references pointers instead of 1")
        }
        return bodyBytes(offset)
    }

    fun bodyBytes(offset: Int): Int {
        val address = virtualAddress(offset)
        val next = relocationAddends.filter { it > address }.minOrNull()
            ?: throw PatchException("No code pointer follows the method at 0x${offset.toString(16)}")
        return (next - address).toInt()
    }

    fun zeroFilledTailAddress(size: Int): Long {
        val programs = buffer.getLong(PROGRAM_HEADER_OFFSET).toInt()
        val segmentEnd = (0 until buffer.getShort(PROGRAM_HEADER_COUNT))
            .map { programs + it * buffer.getShort(PROGRAM_HEADER_SIZE) }
            .filter {
                buffer.getInt(it + PROGRAM_TYPE_OFFSET) == PROGRAM_TYPE_LOAD &&
                    buffer.getInt(it + PROGRAM_FLAGS_OFFSET) and PROGRAM_FLAG_WRITE != 0
            }
            .maxOfOrNull { buffer.getLong(it + PROGRAM_VIRTUAL_ADDRESS) + buffer.getLong(it + PROGRAM_MEMORY_SIZE) }
            ?: throw PatchException("libil2cpp.so has no writable segment")
        val address = alignUp(segmentEnd, SHARED_SLOT_ALIGNMENT)
        val available = alignUp(segmentEnd, SMALLEST_PAGE_BYTES) - address
        if (available < size) {
            throw PatchException("libil2cpp.so has $available zero-filled bytes after its last writable segment, $size are needed")
        }
        return address
    }

    fun readInstruction(address: Long) = buffer.getInt(fileOffset(address))

    fun writeInstruction(address: Long, instruction: Int) {
        buffer.putInt(fileOffset(address), instruction)
    }

    fun toByteArray() = bytes

    private fun moduleAddress(assembly: String) = modules.getOrPut(assembly) {
        val nameAddress = virtualAddress(cStringOffset(assembly))
        val slots = relocationAddends.indices.filter { relocationAddends[it] == nameAddress }
        val slot = slots.singleOrNull() ?: throw PatchException("$assembly is named by ${slots.size} relocations in libil2cpp.so")
        relocationOffsets[slot]
    }

    private fun pointerAt(address: Long) =
        pointerAtOrNull(address) ?: throw PatchException("No relocation writes the pointer at 0x${address.toString(16)}")

    private fun pointerAtOrNull(address: Long): Long? {
        val index = Arrays.binarySearch(relocationOffsets, address)
        return if (index < 0) null else relocationAddends[index]
    }

    private fun cStringOffset(value: String): Int {
        val needle = value.toByteArray(Charsets.UTF_8) + 0
        val matches = (1..bytes.size - needle.size).filter { start ->
            bytes[start - 1] == 0.toByte() && needle.indices.all { bytes[start + it] == needle[it] }
        }
        return matches.singleOrNull() ?: throw PatchException("libil2cpp.so holds ${matches.size} strings equal to $value")
    }

    fun virtualAddress(offset: Int): Long {
        val programs = buffer.getLong(PROGRAM_HEADER_OFFSET).toInt()
        for (index in 0 until buffer.getShort(PROGRAM_HEADER_COUNT)) {
            val header = programs + index * buffer.getShort(PROGRAM_HEADER_SIZE)
            if (buffer.getInt(header + PROGRAM_TYPE_OFFSET) != PROGRAM_TYPE_LOAD) continue
            val start = buffer.getLong(header + PROGRAM_OFFSET)
            if (offset >= start && offset < start + buffer.getLong(header + PROGRAM_FILE_SIZE)) {
                return buffer.getLong(header + PROGRAM_VIRTUAL_ADDRESS) + offset - start
            }
        }
        throw PatchException("Offset 0x${offset.toString(16)} is outside every loaded segment")
    }

    private fun alignUp(value: Long, alignment: Long) = (value + alignment - 1) and (alignment - 1).inv()

    private fun relocationSections(): List<Int> {
        val table = buffer.getLong(SECTION_HEADER_OFFSET).toInt()
        val entrySize = buffer.getShort(SECTION_HEADER_SIZE).toInt()
        return (0 until buffer.getShort(SECTION_HEADER_COUNT).toInt())
            .map { table + it * entrySize }
            .filter { buffer.getInt(it + SECTION_TYPE_OFFSET) == SECTION_TYPE_RELA }
    }
}
