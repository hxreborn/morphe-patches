/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hiddensettings.misc.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.Arm64.INSTRUCTION_BYTES
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.dart.appendNativeCode
import app.morphe.patches.shared.readInt
import app.morphe.patches.shared.writeInt
import kotlin.math.abs

private const val TITLE = "hxreborn patches"

private const val ROW_NAME = "Remove Ads row of the About card"

private val REMOVE_ADS_ROW_PATTERNS = listOf(
    "a2 83 5e f8 43 b0 41 b8 63 80 1c 8b a3 03 1f f8 " +
        "61 ?? ?? 91 21 ?? ?? f9 ?? ?? ?? ?? a2 83 5e f8 " +
        "a0 03 1c f8 41 b0 41 b8 21 80 1c 8b 23 30 45 b8 " +
        "63 80 1c 8b a3 83 1d f8 ?? ?? ?? ?? e1 03 00 aa " +
        "60 ?? ?? 91 00 ?? ?? f9 a1 83 1b f8 20 b0 00 b8 " +
        "62 ?? ?? 91 42 ?? ?? f9 22 f0 00 b8 a3 83 5d f8 " +
        "23 30 02 b8 ?? ?? ?? ?? e3 03 00 aa 60 ?? ?? 91 " +
        "00 ?? ?? f9 a3 83 1d f8 60 f0 00 b8 a1 83 5b f8 " +
        "61 b0 00 b8 a2 83 5e f8 61 ?? ?? 91 21 ?? ?? f9 " +
        "?? ?? ?? ?? e0 01 00 f9 a1 83 5f f8 a3 03 5f f8 " +
        "a5 03 5c f8 a6 83 5d f8 62 ?? ?? 91 42 ?? ?? f9 " +
        "64 ?? ?? 91 84 ?? ?? f9 ?? ?? ?? ??",
    "61 ?? ?? 91 21 ?? ?? f9 64 ?? ?? f9 ?? ?? ?? ?? " +
        "a0 83 1b f8 ?? ?? ?? ?? e1 03 00 aa 60 ?? ?? 91 " +
        "00 ?? ?? f9 a1 83 1a f8 20 b0 00 b8 62 ?? ?? 91 " +
        "42 ?? ?? f9 22 f0 00 b8 a3 03 5e f8 23 30 02 b8 " +
        "?? ?? ?? ?? e2 03 00 aa 60 ?? ?? 91 00 ?? ?? f9 " +
        "a2 03 1a f8 40 f0 00 b8 a1 83 5a f8 41 b0 00 b8 " +
        "a3 83 5e f8 61 ?? ?? 91 21 ?? ?? f9 02 08 80 d2 " +
        "?? ?? ?? ?? e0 01 00 f9 a1 83 5f f8 a3 83 5c f8 " +
        "a5 83 5b f8 a6 03 5a f8 62 ?? ?? 91 42 ?? ?? f9 " +
        "64 ?? ?? 91 84 ?? ?? f9 ?? ?? ?? ??",
).map { MaskedPattern(ROW_NAME, it) }
private val ROW_LABEL_KEY_LOAD = MaskedPattern("row label key load", "61 ?? ?? 91 21 ?? ?? f9")
private const val ROW_ICON_LOAD_AFTER_CLOSURE_CALL = 0x18

private val APP_BAR_ICON = MaskedPattern(
    "app bar title icon",
    "?? ?? ?? ?? e2 03 00 aa 60 ?? ?? 91 00 ?? ?? f9 " +
        "a2 ?? ?? f8 40 b0 00 b8 60 ?? ?? 91 00 ?? ?? f9 " +
        "40 f0 00 b8 a0 ?? ?? f8 40 30 02 b8 61 ?? ?? 91 " +
        "21 ?? ?? f9",
)
private const val APP_BAR_ICON_LOAD = 0x8
private const val MAX_TITLE_ICON_POOL_DISTANCE = 0x100

private val LAUNCH_URL = MaskedPattern(
    "Settings link launcher",
    "fd 79 bf a9 fd 03 0f aa ef 81 00 d1 b6 83 1f f8 " +
        "a1 03 1f f8 50 ?? ?? f9 ff 01 10 eb ?? ?? ?? 54 " +
        "60 ?? ?? f9 ?? ?? ?? ?? e1 03 16 aa ?? ?? ?? d2 " +
        "?? ?? ?? ?? 70 ?? ?? 91 10 ?? ?? f9 10 f0 00 b8 " +
        "a1 03 5f f8 01 30 01 b8 e0 01 00 f9 ?? ?? ?? ?? " +
        "e1 03 00 aa 64 ?? ?? f9 ?? ?? ?? ?? e1 03 00 aa " +
        "64 ?? ?? f9 ?? ?? ?? ??",
)

private val LINK_CALLBACK = MaskedPattern(
    "Contact link callback",
    "fd 79 bf a9 fd 03 0f aa 50 ?? ?? f9 ff 01 10 eb " +
        "?? ?? ?? 54 61 ?? ?? 91 21 ?? ?? f9 ?? ?? ?? ?? " +
        "ef 03 1d aa fd 79 c1 a8 c0 03 5f d6 ?? ?? ?? ?? " +
        "?? ?? ?? ??",
)
private const val LINK_CALLBACK_LAUNCH_CALL = 0x1c

private val STRING_ALLOCATION = MaskedPattern(
    "one-byte string allocation",
    "e2 ?? ?? f9 42 7c 40 93 ?? ?? ?? 37 f1 37 7b b2 " +
        "5f 00 11 6b ?? ?? ?? 54 e6 03 02 aa 42 7c 41 93 " +
        "42 7c 00 91 42 ec 7c 92 40 ?? ?? f9 01 00 02 ab " +
        "?? ?? ?? 54 47 ?? ?? f9 3f 00 07 eb ?? ?? ?? 54 " +
        "41 33 00 f9 00 04 00 91 3f 7c 3f a9 5f c0 03 f1 " +
        "42 ec 7c d3 42 90 9f 9a ?? ?? ?? d2 ?? ?? ?? f2 " +
        "42 00 10 aa 02 f0 1f f8 bf 3a 03 d5 1f 70 00 f8 " +
        "06 70 00 b8 ?? ?? ?? ?? c0 03 5f d6",
)
private const val STRING_HEAP_TOP = 0x28
private const val STRING_HEAP_END = 0x34
private const val STRING_TAGS_LOW = 0x58
private const val STRING_TAGS_HIGH = 0x5c

private val CLOSURE_ALLOCATION = MaskedPattern(
    "closure allocation stub",
    "40 13 46 a9 00 c0 00 91 9f 00 00 eb ?? ?? ?? 54 40 33 00 f9 00 bc 00 d1",
)
private val CLOSURE_ENTRY_POINT_COPY = MaskedPattern(
    "closure entry point copy",
    "24 70 40 f8 04 ?? ?? f8 c0 03 5f d6",
)
private const val CLOSURE_ALLOCATION_WINDOW = 0x50

private const val POOL_OFFSET_FIELDS = 0x007ffc00
private const val ARITHMETIC_IMMEDIATE_MASK = 0xfff
private const val POOL_PAGE_SHIFT = 12
private const val MOVE_WIDE_IMMEDIATE_SHIFT = 5
private const val MOVE_WIDE_IMMEDIATE_MASK = 0xffff
private const val MOVE_WIDE_HALFWORD_SHIFT = 21
private const val MOVE_WIDE_HALFWORD_MASK = 3
private const val UNSCALED_OFFSET_SHIFT = 12
private const val UNSCALED_OFFSET_BITS = 9
private const val UNSCALED_OFFSET_MASK = (1 shl UNSCALED_OFFSET_BITS) - 1
private const val LITERAL_OFFSET_MASK = 0x7ffff
private const val REGISTER_SHIFT = 5
private const val SIZE_TAG_SHIFT = 4

private const val RESULT = 0
private const val STACK = 15
private const val SCRATCH = 16
private const val LIMIT = 17
private const val THREAD = 26
private const val FRAME = 29
private const val HEAP_OBJECT_TAG = 1
private const val STRING_LENGTH_FIELD = 7
private const val STRING_DATA_FIELD = 0xf
private const val STRING_HEADER_BYTES = 0x10
private const val OBJECT_ALIGNMENT = 16

private const val ADR = 0x10000000
private const val ADR_LOW_SHIFT = 29
private const val ADR_LOW_MASK = 3
private const val ADR_HIGH_SHIFT = 5
private const val ADR_HIGH_MASK = 0x7ffff
private const val ADD_IMMEDIATE = 0x91000000.toInt()
private const val SUBTRACT_IMMEDIATE = 0xd1000000.toInt()
private const val ARITHMETIC_IMMEDIATE_SHIFT = 10
private const val STORE64_UNSCALED = 0xf8000000.toInt()
private const val LOAD64_LITERAL = 0x58000000
private const val LITERAL_SHIFT = 5
private const val SKIP_NEXT_IF_LOWER = 0x54000043
private const val COMPARE_SCRATCH_LIMIT = 0xeb11021f.toInt()
private const val STORE_BARRIER = 0xd5033abf.toInt()
private const val ENTER_FRAME = 0xa9bf79fd.toInt()

private const val SMI_SHIFT = 1
private const val POOL_LOAD_INSTRUCTIONS = 2

private val TITLE_BYTES = TITLE.toByteArray(Charsets.ISO_8859_1).also {
    check(it.size % Long.SIZE_BYTES == 0) { "Title length ${it.size} is not a multiple of 8" }
}
private val TITLE_OBJECT_BYTES =
    (STRING_HEADER_BYTES + TITLE_BYTES.size + OBJECT_ALIGNMENT - 1) / OBJECT_ALIGNMENT * OBJECT_ALIGNMENT

private class StringAllocation(val heapTop: Int, val heapEnd: Int, val tags: Int)

private class RowTargets(
    val labelKeyLoad: Int,
    val labelCall: Int,
    val closureStore: Int,
    val rowIconLoad: Int,
    val labelLookup: Int,
    val entryPointOffset: Int,
    val launchCall: Int,
    val titleIconLoad: Int,
)

private class RowCode(
    val bytes: ByteArray,
    val entryStub: Int,
    val titleStub: Int,
    val launchBranch: Int,
    val labelLookupBranch: Int,
)

internal fun ByteArray.addPatchesRow() {
    val targets = rowTargets()
    val code = rowCode(targets, stringAllocation())
    val start = appendNativeCode(code.bytes)
    fun address(slot: Int) = start + slot * INSTRUCTION_BYTES

    writeInt(address(code.launchBranch), branchTo(address(code.launchBranch), targets.launchCall))
    writeInt(address(code.labelLookupBranch), branchTo(address(code.labelLookupBranch), targets.labelLookup))
    writeInt(targets.labelCall, branchLinkTo(targets.labelCall, address(code.titleStub)))
    writeInt(targets.closureStore, branchLinkTo(targets.closureStore, address(code.entryStub)))
    repeat(POOL_LOAD_INSTRUCTIONS) { slot ->
        val iconLoad = readInt(targets.titleIconLoad + slot * INSTRUCTION_BYTES)
        val rowLoad = targets.rowIconLoad + slot * INSTRUCTION_BYTES
        writeInt(rowLoad, (readInt(rowLoad) and POOL_OFFSET_FIELDS.inv()) or (iconLoad and POOL_OFFSET_FIELDS))
    }
}

private fun ByteArray.rowCode(targets: RowTargets, allocation: StringAllocation): RowCode {
    val code = mutableListOf<Int>()
    for (offset in TITLE_BYTES.indices step INSTRUCTION_BYTES) code += TITLE_BYTES.readInt(offset)

    val callbackStub = code.size
    code += ENTER_FRAME
    code += Arm64.moveRegister(FRAME, STACK)
    code += readInt(targets.labelKeyLoad)
    code += readInt(targets.labelKeyLoad + INSTRUCTION_BYTES)
    val launchBranch = code.size
    code += 0

    val entryStub = code.size
    code += addressOf(SCRATCH, callbackStub - code.size)
    code += storeUnscaled(SCRATCH, RESULT, targets.entryPointOffset)
    code += readInt(targets.closureStore)
    code += Arm64.RETURN

    val titleStub = code.size
    code += Arm64.load64(SCRATCH, THREAD, allocation.heapTop)
    code += immediateArithmetic(ADD_IMMEDIATE, SCRATCH, SCRATCH, TITLE_OBJECT_BYTES)
    code += Arm64.load64(LIMIT, THREAD, allocation.heapEnd)
    code += COMPARE_SCRATCH_LIMIT
    code += SKIP_NEXT_IF_LOWER
    val labelLookupBranch = code.size
    code += 0
    code += Arm64.store64(SCRATCH, THREAD, allocation.heapTop)
    code += immediateArithmetic(SUBTRACT_IMMEDIATE, RESULT, SCRATCH, TITLE_OBJECT_BYTES - HEAP_OBJECT_TAG)
    code += Arm64.moveImmediate32(SCRATCH, allocation.tags or (TITLE_OBJECT_BYTES shl SIZE_TAG_SHIFT)).toList()
    code += storeUnscaled(SCRATCH, RESULT, -HEAP_OBJECT_TAG)
    code += STORE_BARRIER
    code += Arm64.moveWideZero(SCRATCH, TITLE_BYTES.size shl SMI_SHIFT)
    code += storeUnscaled(SCRATCH, RESULT, STRING_LENGTH_FIELD)
    for (offset in TITLE_BYTES.indices step Long.SIZE_BYTES) {
        code += loadLiteral(SCRATCH, offset / INSTRUCTION_BYTES - code.size)
        code += storeUnscaled(SCRATCH, RESULT, STRING_DATA_FIELD + offset)
    }
    code += Arm64.RETURN

    val bytes = ByteArray(code.size * INSTRUCTION_BYTES)
    code.forEachIndexed { slot, word -> bytes.writeInt(slot * INSTRUCTION_BYTES, word) }
    return RowCode(bytes, entryStub, titleStub, launchBranch, labelLookupBranch)
}

private fun ByteArray.closureEntryPointOffset(allocation: Int): Int {
    if (!CLOSURE_ALLOCATION.matchesAt(this, allocation)) {
        throw PatchException("$ROW_NAME call 0x${allocation.toString(16)} is not the closure allocation stub")
    }
    val copy = (allocation until allocation + CLOSURE_ALLOCATION_WINDOW step INSTRUCTION_BYTES)
        .firstOrNull { CLOSURE_ENTRY_POINT_COPY.matchesAt(this, it) }
        ?: throw PatchException("The closure allocation stub at 0x${allocation.toString(16)} copies no entry point")
    return unscaledOffset(readInt(copy + INSTRUCTION_BYTES))
}

private fun ByteArray.poolOffset(load: Int): Long {
    val page = (readInt(load) ushr ARITHMETIC_IMMEDIATE_SHIFT) and ARITHMETIC_IMMEDIATE_MASK
    return (page.toLong() shl POOL_PAGE_SHIFT) + Arm64.load64Offset(readInt(load + INSTRUCTION_BYTES))
}

private fun ByteArray.titleIconLoad(iconWidget: Int, rowIconPoolOffset: Long): Int {
    val candidates = APP_BAR_ICON.indicesIn(this)
        .filter { Arm64.isBranchLink(readInt(it)) && callTarget(it) == iconWidget }
        .map { it + APP_BAR_ICON_LOAD }
        .filter { abs(poolOffset(it) - rowIconPoolOffset) <= MAX_TITLE_ICON_POOL_DISTANCE }
        .distinctBy { poolOffset(it) }
    return candidates.singleOrNull() ?: throw PatchException(
        "Expected 1 app bar title icon pooled near the icon of the $ROW_NAME, found ${candidates.size}",
    )
}

private fun ByteArray.rowTargets(): RowTargets {
    val rows = REMOVE_ADS_ROW_PATTERNS.flatMap { pattern -> pattern.indicesIn(this).map { it until it + pattern.size } }
    val row = rows.singleOrNull() ?: throw PatchException("$ROW_NAME: expected 1 match, found ${rows.size}")
    val (labelCall, iconCall, _, closureCall) = (row step INSTRUCTION_BYTES)
        .filter { Arm64.isBranchLink(readInt(it)) }
    val rowIconLoad = closureCall + ROW_ICON_LOAD_AFTER_CLOSURE_CALL
    val launch = LAUNCH_URL.singleIn(this)
    val launchCall = LINK_CALLBACK.indicesIn(this).map { it + LINK_CALLBACK_LAUNCH_CALL }.firstOrNull { callTarget(it) == launch }
        ?: throw PatchException("No Contact link callback calls the link launcher")
    return RowTargets(
        labelKeyLoad = (labelCall downTo row.first step INSTRUCTION_BYTES).first { ROW_LABEL_KEY_LOAD.matchesAt(this, it) },
        labelCall = labelCall,
        closureStore = closureCall + INSTRUCTION_BYTES,
        rowIconLoad = rowIconLoad,
        labelLookup = callTarget(labelCall),
        entryPointOffset = closureEntryPointOffset(callTarget(closureCall)),
        launchCall = launchCall,
        titleIconLoad = titleIconLoad(callTarget(iconCall), poolOffset(rowIconLoad)),
    )
}

private fun ByteArray.stringAllocation(): StringAllocation {
    val start = STRING_ALLOCATION.singleIn(this)
    val high = readInt(start + STRING_TAGS_HIGH)
    if ((high ushr MOVE_WIDE_HALFWORD_SHIFT) and MOVE_WIDE_HALFWORD_MASK != 1) {
        throw PatchException("String allocation tag movk at 0x${(start + STRING_TAGS_HIGH).toString(16)} does not set bits 16-31")
    }
    return StringAllocation(
        Arm64.load64Offset(readInt(start + STRING_HEAP_TOP)).toInt(),
        Arm64.load64Offset(readInt(start + STRING_HEAP_END)).toInt(),
        moveWideImmediate(readInt(start + STRING_TAGS_LOW)) or (moveWideImmediate(high) shl Short.SIZE_BITS),
    )
}

private fun ByteArray.callTarget(address: Int): Int {
    val instruction = readInt(address)
    if (!Arm64.isBranchLink(instruction)) throw PatchException("Expected a bl instruction at 0x${address.toString(16)}")
    return Arm64.branchLinkTarget(instruction, address)
}

private fun storeUnscaled(value: Int, base: Int, offset: Int) =
    STORE64_UNSCALED or ((offset and UNSCALED_OFFSET_MASK) shl UNSCALED_OFFSET_SHIFT) or (base shl REGISTER_SHIFT) or value

private fun unscaledOffset(instruction: Int): Int {
    val offset = (instruction ushr UNSCALED_OFFSET_SHIFT) and UNSCALED_OFFSET_MASK
    return offset shl (Int.SIZE_BITS - UNSCALED_OFFSET_BITS) shr (Int.SIZE_BITS - UNSCALED_OFFSET_BITS)
}

private fun immediateArithmetic(opcode: Int, destination: Int, source: Int, immediate: Int) =
    opcode or (immediate shl ARITHMETIC_IMMEDIATE_SHIFT) or (source shl REGISTER_SHIFT) or destination

private fun addressOf(destination: Int, offsetWords: Int): Int {
    val bytes = offsetWords * INSTRUCTION_BYTES
    return ADR or ((bytes and ADR_LOW_MASK) shl ADR_LOW_SHIFT) or (((bytes shr 2) and ADR_HIGH_MASK) shl ADR_HIGH_SHIFT) or destination
}

private fun loadLiteral(destination: Int, offsetWords: Int) =
    LOAD64_LITERAL or ((offsetWords and LITERAL_OFFSET_MASK) shl LITERAL_SHIFT) or destination

private fun moveWideImmediate(instruction: Int) = (instruction ushr MOVE_WIDE_IMMEDIATE_SHIFT) and MOVE_WIDE_IMMEDIATE_MASK

private fun branchLinkTo(from: Int, to: Int) = Arm64.branchLink((to - from) / INSTRUCTION_BYTES)

private fun branchTo(from: Int, to: Int) = Arm64.branch((to - from) / INSTRUCTION_BYTES)
