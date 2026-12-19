/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.arm64

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val SECTION_HEADER_OFFSET = 0x28
private const val SECTION_HEADER_SIZE = 0x3a
private const val SECTION_HEADER_COUNT = 0x3c
private const val PROGRAM_HEADER_OFFSET = 0x20
private const val PROGRAM_HEADER_SIZE = 0x36
private const val PROGRAM_HEADER_COUNT = 0x38

private const val SECTION_TYPE = 0x04
private const val SECTION_OFFSET = 0x18
private const val SECTION_SIZE = 0x20
private const val SECTION_LINK = 0x28
private const val SECTION_ENTRY_SIZE = 0x38
private const val SECTION_TYPE_DYNSYM = 11
private const val SECTION_TYPE_RELA = 4

private const val RELA_OFFSET = 0x00
private const val RELA_INFO = 0x08
private const val RELA_ADDEND = 0x10
private const val AARCH64_RELATIVE_RELOCATION = 0x403L

private const val SYMBOL_NAME = 0x00
private const val SYMBOL_VALUE = 0x08

private const val PROGRAM_TYPE = 0x00
private const val PROGRAM_FLAGS = 0x04
private const val PROGRAM_OFFSET = 0x08
private const val PROGRAM_VIRTUAL_ADDRESS = 0x10
private const val PROGRAM_FILE_SIZE = 0x20
private const val PROGRAM_TYPE_LOAD = 1
private const val PROGRAM_FLAG_EXECUTE = 0x1

private const val FUNCTION_SCAN_LIMIT = 128

internal class Arm64ElfReader(private val bytes: ByteArray) {

    private val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

    fun executableSegment(): IntRange {
        val programs = buffer.getLong(PROGRAM_HEADER_OFFSET).toInt()
        val segments = (0 until buffer.getShort(PROGRAM_HEADER_COUNT)).mapNotNull { index ->
            val header = programs + index * buffer.getShort(PROGRAM_HEADER_SIZE)
            if (buffer.getInt(header + PROGRAM_TYPE) != PROGRAM_TYPE_LOAD) return@mapNotNull null
            if (buffer.getInt(header + PROGRAM_FLAGS) and PROGRAM_FLAG_EXECUTE == 0) return@mapNotNull null
            val fileOffset = buffer.getLong(header + PROGRAM_OFFSET).toInt()
            fileOffset until fileOffset + buffer.getLong(header + PROGRAM_FILE_SIZE).toInt()
        }
        return segments.singleOrNull()
            ?: throw PatchException("Expected one executable segment, found ${segments.size}")
    }

    fun symbol(name: String): Long {
        val sections = (0 until buffer.getShort(SECTION_HEADER_COUNT).toInt()).map { index ->
            buffer.getLong(SECTION_HEADER_OFFSET).toInt() + index * buffer.getShort(SECTION_HEADER_SIZE)
        }
        val dynsym = sections.firstOrNull { buffer.getInt(it + SECTION_TYPE) == SECTION_TYPE_DYNSYM }
            ?: throw PatchException("No dynamic symbol table")
        val strings = sections[buffer.getInt(dynsym + SECTION_LINK)]
        val stringsOffset = buffer.getLong(strings + SECTION_OFFSET).toInt()
        val entrySize = buffer.getLong(dynsym + SECTION_ENTRY_SIZE).toInt()
        val tableOffset = buffer.getLong(dynsym + SECTION_OFFSET).toInt()
        val count = buffer.getLong(dynsym + SECTION_SIZE).toInt() / entrySize
        for (index in 0 until count) {
            val entry = tableOffset + index * entrySize
            if (cString(stringsOffset + buffer.getInt(entry + SYMBOL_NAME)) == name) {
                return buffer.getLong(entry + SYMBOL_VALUE)
            }
        }
        throw PatchException("Symbol $name is missing")
    }

    fun relativeRelocationAddend(address: Long): Long {
        val sectionHeaders = buffer.getLong(SECTION_HEADER_OFFSET).toInt()
        val sectionHeaderSize = buffer.getShort(SECTION_HEADER_SIZE).toInt()
        val addends = mutableListOf<Long>()
        for (sectionIndex in 0 until buffer.getShort(SECTION_HEADER_COUNT).toInt()) {
            val section = sectionHeaders + sectionIndex * sectionHeaderSize
            if (buffer.getInt(section + SECTION_TYPE) != SECTION_TYPE_RELA) continue
            val tableOffset = buffer.getLong(section + SECTION_OFFSET).toInt()
            val tableSize = buffer.getLong(section + SECTION_SIZE).toInt()
            val entrySize = buffer.getLong(section + SECTION_ENTRY_SIZE).toInt()
            for (entryOffset in tableOffset until tableOffset + tableSize step entrySize) {
                if (buffer.getLong(entryOffset + RELA_OFFSET) != address) continue
                if (buffer.getLong(entryOffset + RELA_INFO) != AARCH64_RELATIVE_RELOCATION) {
                    throw PatchException("Address 0x${address.toString(16)} has a non-relative relocation")
                }
                addends += buffer.getLong(entryOffset + RELA_ADDEND)
            }
        }
        return addends.singleOrNull() ?: throw PatchException(
            "Expected one relative relocation for address 0x${address.toString(16)}, found ${addends.size}",
        )
    }

    fun pageRelativeLoads(function: Long): List<Long> {
        val pages = HashMap<Int, Long>()
        val loads = mutableListOf<Long>()
        for (index in 0 until FUNCTION_SCAN_LIMIT) {
            val address = function + index * Arm64.INSTRUCTION_BYTES
            val instruction = buffer.getInt(fileOffset(address))
            when {
                Arm64.isReturn(instruction) -> break
                Arm64.isAdrp(instruction) -> pages[Arm64.destination(instruction)] = Arm64.adrpPage(instruction, address)
                Arm64.isLoad64(instruction) -> pages[Arm64.baseRegister(instruction)]?.let { page ->
                    loads += page + Arm64.load64Offset(instruction)
                }
            }
        }
        return loads
    }

    fun readQword(address: Long): ULong = buffer.getLong(fileOffset(address)).toULong()

    fun fileOffset(address: Long): Int {
        val programs = buffer.getLong(PROGRAM_HEADER_OFFSET).toInt()
        for (index in 0 until buffer.getShort(PROGRAM_HEADER_COUNT)) {
            val header = programs + index * buffer.getShort(PROGRAM_HEADER_SIZE)
            if (buffer.getInt(header + PROGRAM_TYPE) != PROGRAM_TYPE_LOAD) continue
            val start = buffer.getLong(header + PROGRAM_VIRTUAL_ADDRESS)
            if (address >= start && address < start + buffer.getLong(header + PROGRAM_FILE_SIZE)) {
                return (buffer.getLong(header + PROGRAM_OFFSET) + address - start).toInt()
            }
        }
        throw PatchException("Address 0x${address.toString(16)} is outside every loaded segment")
    }

    private fun cString(offset: Int): String {
        var end = offset
        while (bytes[end] != 0.toByte()) end++
        return String(bytes, offset, end - offset, Charsets.US_ASCII)
    }
}

internal object Arm64 {
    const val INSTRUCTION_BYTES = 4

    private const val REGISTER_MASK = 0x1f
    private const val BASE_REGISTER_SHIFT = 5
    const val RETURN = 0xd65f03c0.toInt()

    private const val ADRP_MASK = 0x9f000000.toInt()
    private const val ADRP = 0x90000000.toInt()
    private const val ADRP_LOW_SHIFT = 29
    private const val ADRP_LOW_MASK = 0x3
    private const val ADRP_HIGH_SHIFT = 5
    private const val ADRP_HIGH_MASK = 0x7ffff
    private const val ADRP_HIGH_BITS = 2
    private const val ADRP_IMMEDIATE_BITS = 21
    private const val PAGE_BITS = 12

    private const val LOAD64_MASK = 0xffc00000.toInt()
    private const val LOAD64 = 0xf9400000.toInt()
    private const val LOAD64_IMMEDIATE_SHIFT = 10
    private const val LOAD64_IMMEDIATE_MASK = 0xfff
    private const val LOAD64_SCALE = 8

    private const val BRANCH_LINK_MASK = 0xfc000000.toInt()
    private const val BRANCH_LINK = 0x94000000.toInt()
    private const val BRANCH = 0x14000000
    private const val BRANCH_IMMEDIATE_BITS = 26
    private const val BRANCH_IMMEDIATE_MASK = (1 shl BRANCH_IMMEDIATE_BITS) - 1

    private const val CONDITIONAL_IMMEDIATE_BITS = 19

    private const val TEST_BRANCH_ZERO_MASK = 0x7f000000
    private const val TEST_BRANCH_ZERO = 0x36000000
    private const val TEST_BIT_HIGH_SHIFT = 31
    private const val TEST_BIT_LOW_SHIFT = 19
    private const val TEST_BIT_LOW_MASK = 0x1f
    private const val TEST_BIT_HIGH_POSITION = 5
    private const val BRANCH_IMMEDIATE_SHIFT = 5
    private const val TEST_IMMEDIATE_BITS = 14

    private const val MOVE_WIDE_MASK = 0xffe00000.toInt()
    private const val MOVE_WIDE_ZERO_W = 0x52800000
    private const val MOVE_WIDE_ZERO_X = 0xd2800000.toInt()
    private const val ADD_IMMEDIATE_X = 0x91000000.toInt()
    private const val ADD_IMMEDIATE_SHIFT = 10
    private const val PAGE_OFFSET_MASK = 0xfffL
    const val NOP = 0xd503201f.toInt()
    private const val MOVE_WIDE_IMMEDIATE_SHIFT = 5
    private const val MOVE_WIDE_IMMEDIATE_MASK = 0xffff
    private const val STORE64 = 0xf9000000.toInt()
    private const val STORE_BYTE = 0x39000000
    private const val STORE_IMMEDIATE_MASK = 0xfff
    private const val MOVE_ZERO_REGISTER_W = 0x2a1f03e0
    private const val MOVE_WIDE_KEEP_X = 0xf2800000.toInt()
    private const val MOVE_WIDE_HALFWORD_SHIFT = 21
    private const val HALFWORD_BITS = 16
    private const val LOAD_BYTE_MASK = 0xffc00000.toInt()
    private const val LOAD_BYTE = 0x39400000
    private const val LOAD64_PRE_INDEX_MASK = 0xffe00c00.toInt()
    private const val LOAD64_PRE_INDEX = 0xf8400c00.toInt()
    private const val PRE_INDEX_SHIFT = 12
    private const val PRE_INDEX_BITS = 9
    private const val MOVE_REGISTER_X = 0xaa0003e0.toInt()
    private const val SOURCE_REGISTER_SHIFT = 16
    private const val COMPARE_BRANCH_ZERO_W = 0x34000000
    private const val COMPARE_BRANCH_ZERO_X = 0xb4000000.toInt()
    private const val CONDITIONAL_BRANCH = 0x54000000
    private const val CONDITION_GREATER = 0xc
    private const val CONDITIONAL_IMMEDIATE_MASK = (1 shl CONDITIONAL_IMMEDIATE_BITS) - 1
    private const val TEST_IMMEDIATE_MASK = (1 shl TEST_IMMEDIATE_BITS) - 1
    const val ZERO_REGISTER = 31

    fun isReturn(instruction: Int) = instruction == RETURN

    fun isAdrp(instruction: Int) = instruction and ADRP_MASK == ADRP

    fun isLoad64(instruction: Int) = instruction and LOAD64_MASK == LOAD64

    fun isBranchLink(instruction: Int) = instruction and BRANCH_LINK_MASK == BRANCH_LINK

    fun isBranch(instruction: Int) = instruction and BRANCH_LINK_MASK == BRANCH

    fun isTestBitZeroBranch(instruction: Int, bit: Int): Boolean {
        val testedBit = ((instruction ushr TEST_BIT_HIGH_SHIFT) shl TEST_BIT_HIGH_POSITION) or
            ((instruction ushr TEST_BIT_LOW_SHIFT) and TEST_BIT_LOW_MASK)
        return instruction and TEST_BRANCH_ZERO_MASK == TEST_BRANCH_ZERO && testedBit == bit
    }

    fun isMoveWideZeroW(instruction: Int, immediate: Int) = instruction and MOVE_WIDE_MASK == MOVE_WIDE_ZERO_W &&
        (instruction ushr MOVE_WIDE_IMMEDIATE_SHIFT) and MOVE_WIDE_IMMEDIATE_MASK == immediate

    fun destination(instruction: Int) = instruction and REGISTER_MASK

    fun baseRegister(instruction: Int) = (instruction ushr BASE_REGISTER_SHIFT) and REGISTER_MASK

    fun page(address: Long) = address shr PAGE_BITS shl PAGE_BITS

    fun adrpPage(instruction: Int, address: Long): Long {
        val low = (instruction ushr ADRP_LOW_SHIFT) and ADRP_LOW_MASK
        val high = (instruction ushr ADRP_HIGH_SHIFT) and ADRP_HIGH_MASK
        val immediate = signExtend((high shl ADRP_HIGH_BITS) or low, ADRP_IMMEDIATE_BITS).toLong()
        return page(address) + (immediate shl PAGE_BITS)
    }

    fun load64Offset(instruction: Int) =
        ((instruction ushr LOAD64_IMMEDIATE_SHIFT) and LOAD64_IMMEDIATE_MASK).toLong() * LOAD64_SCALE

    fun branchOffsetWords(instruction: Int) = signExtend(instruction and BRANCH_IMMEDIATE_MASK, BRANCH_IMMEDIATE_BITS)

    fun branchLinkTarget(instruction: Int, address: Int) = address + branchOffsetWords(instruction) * INSTRUCTION_BYTES

    private fun branchImmediateWords(instruction: Int, bits: Int) =
        signExtend((instruction ushr BRANCH_IMMEDIATE_SHIFT) and ((1 shl bits) - 1), bits)

    fun testBranchOffsetWords(instruction: Int) = branchImmediateWords(instruction, TEST_IMMEDIATE_BITS)

    fun conditionalBranchOffsetWords(instruction: Int) = branchImmediateWords(instruction, CONDITIONAL_IMMEDIATE_BITS)

    fun branch(offsetWords: Int) = BRANCH or (offsetWords and BRANCH_IMMEDIATE_MASK)

    fun adrp(register: Int, address: Long, target: Long): Int {
        val pages = ((target shr PAGE_BITS) - (address shr PAGE_BITS)).toInt()
        return ADRP or ((pages and ADRP_LOW_MASK) shl ADRP_LOW_SHIFT) or
            (((pages shr ADRP_HIGH_BITS) and ADRP_HIGH_MASK) shl ADRP_HIGH_SHIFT) or register
    }

    fun addPageOffset(destination: Int, source: Int, target: Long) =
        ADD_IMMEDIATE_X or ((target and PAGE_OFFSET_MASK).toInt() shl ADD_IMMEDIATE_SHIFT) or
            (source shl BASE_REGISTER_SHIFT) or destination

    fun withTransferRegister(instruction: Int, register: Int) = (instruction and REGISTER_MASK.inv()) or register

    fun moveWideZero(register: Int, immediate: Int): Int {
        require(immediate in 0..MOVE_WIDE_IMMEDIATE_MASK) { "$immediate does not fit a 16-bit move" }
        return MOVE_WIDE_ZERO_X or (immediate shl MOVE_WIDE_IMMEDIATE_SHIFT) or register
    }

    fun moveImmediate32(register: Int, value: Int): IntArray {
        val low = value and MOVE_WIDE_IMMEDIATE_MASK
        val high = value ushr HALFWORD_BITS
        if (high == 0) return intArrayOf(moveWideZero(register, low))
        val moveHigh = MOVE_WIDE_KEEP_X or (1 shl MOVE_WIDE_HALFWORD_SHIFT) or (high shl MOVE_WIDE_IMMEDIATE_SHIFT) or register
        return intArrayOf(moveWideZero(register, low), moveHigh)
    }

    fun loadByteOffset(instruction: Int): Int {
        require(instruction and LOAD_BYTE_MASK == LOAD_BYTE) { "0x${instruction.toUInt().toString(16)} is not ldrb with an offset" }
        return (instruction ushr LOAD64_IMMEDIATE_SHIFT) and LOAD64_IMMEDIATE_MASK
    }

    fun load64PreIndexOffset(instruction: Int): Int {
        require(instruction and LOAD64_PRE_INDEX_MASK == LOAD64_PRE_INDEX) {
            "0x${instruction.toUInt().toString(16)} is not a pre-indexed 64-bit ldr"
        }
        return signExtend((instruction ushr PRE_INDEX_SHIFT) and ((1 shl PRE_INDEX_BITS) - 1), PRE_INDEX_BITS)
    }

    fun store64(value: Int, base: Int, offset: Int) = transfer(STORE64, value, base, offset, LOAD64_SCALE)

    fun storeByte(value: Int, base: Int, offset: Int) = transfer(STORE_BYTE, value, base, offset, Byte.SIZE_BYTES)

    fun load64(value: Int, base: Int, offset: Int) = transfer(LOAD64, value, base, offset, LOAD64_SCALE)

    fun loadByte(value: Int, base: Int, offset: Int) = transfer(LOAD_BYTE, value, base, offset, Byte.SIZE_BYTES)

    fun moveRegister(destination: Int, source: Int) = MOVE_REGISTER_X or (source shl SOURCE_REGISTER_SHIFT) or destination

    fun branchIfZeroW(register: Int, offsetWords: Int) =
        COMPARE_BRANCH_ZERO_W or ((offsetWords and CONDITIONAL_IMMEDIATE_MASK) shl BRANCH_IMMEDIATE_SHIFT) or register

    fun branchIfZeroX(register: Int, offsetWords: Int) =
        COMPARE_BRANCH_ZERO_X or ((offsetWords and CONDITIONAL_IMMEDIATE_MASK) shl BRANCH_IMMEDIATE_SHIFT) or register

    fun branchIfBitZero(register: Int, bit: Int, offsetWords: Int): Int {
        require(bit in 0 until Int.SIZE_BITS) { "bit $bit is outside a 32-bit register" }
        return TEST_BRANCH_ZERO or (bit shl TEST_BIT_LOW_SHIFT) or
            ((offsetWords and TEST_IMMEDIATE_MASK) shl BRANCH_IMMEDIATE_SHIFT) or register
    }

    fun branchIfGreater(offsetWords: Int) =
        CONDITIONAL_BRANCH or ((offsetWords and CONDITIONAL_IMMEDIATE_MASK) shl BRANCH_IMMEDIATE_SHIFT) or CONDITION_GREATER

    fun clearW(register: Int) = MOVE_ZERO_REGISTER_W or register

    private fun transfer(opcode: Int, value: Int, base: Int, offset: Int, scale: Int): Int {
        require(offset % scale == 0 && offset / scale in 0..STORE_IMMEDIATE_MASK) { "$offset is not a valid scaled offset" }
        return opcode or (offset / scale shl LOAD64_IMMEDIATE_SHIFT) or (base shl BASE_REGISTER_SHIFT) or value
    }

    fun branchLink(offsetWords: Int) = BRANCH_LINK or (offsetWords and BRANCH_IMMEDIATE_MASK)

    private fun signExtend(value: Int, bits: Int) = (value shl (Int.SIZE_BITS - bits)) shr (Int.SIZE_BITS - bits)
}
