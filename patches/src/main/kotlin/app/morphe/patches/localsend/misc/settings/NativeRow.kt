/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.Arm64.INSTRUCTION_BYTES
import app.morphe.patches.shared.misc.arm64.Arm64.NOP
import app.morphe.patches.shared.misc.dart.NativeFunction
import app.morphe.patches.shared.misc.dart.NativeMethods
import app.morphe.patches.shared.misc.dart.appendNativeCode
import app.morphe.patches.shared.readInt
import app.morphe.patches.shared.writeInt

private const val SETTINGS_PAGE_STRING = " Tien Do Nam"
private const val IOS_PLATFORM = "iOS"
private const val MACOS_PLATFORM = "macOS"
private const val PLATFORM_LOAD_GAP = 8
private const val PLATFORM_CALLS_WINDOW = 64
private const val LABEL_WINDOW = 512
private const val LABEL_GETTER_COUNT = 3
private const val TEST_BIT_BRANCH_NOT_ZERO_MASK = 0xff000000.toInt()
private const val TEST_BIT_BRANCH_NOT_ZERO = 0x37000000
private const val TEST_BIT_SHIFT = 19
private const val TEST_BIT_MASK = 31
private const val BOOLEAN_TEST_BIT = 4
private const val DISPATCH_TABLE_LOAD = 0xf87e7abe.toInt()
private const val CALL_REGISTER_30 = 0xd63f03c0.toInt()
private const val RESUME_BRANCH = 68
private const val SLOW_BRANCH = 72
private const val DATA_OFFSET = 80
private const val TITLE = "hxreborn patches"
private val LABEL_ALLOCATION = intArrayOf(
    DISPATCH_TABLE_LOAD,
    0xf9403349.toInt(),
    0xf940374b.toInt(),
    0xb100812a.toInt(),
    0x540001c2,
    0xeb0b015f.toInt(),
    0x54000182,
    0xf900334a.toInt(),
    0xd29c4b90.toInt(),
    0xf2a000b0.toInt(),
    0xf9000130.toInt(),
    0xd2800410.toInt(),
    0xf9000530.toInt(),
    0x580000f0,
    0x58000111,
    0xa9014530.toInt(),
    0x91000520.toInt(),
    0,
    0,
)

internal fun ByteArray.addPatchesRow() {
    val methods = NativeMethods(this)
    val iosLoads = methods.references(methods.snapshot.instancePoolOffsetsContaining(IOS_PLATFORM).single())
    val settings = methods.matching(SETTINGS_PAGE_STRING).singleOrNull { function ->
        iosLoads.count { it in function.start until function.end } == 1
    } ?: throw PatchException("Expected one Dart Settings tab build function")
    val ios = iosLoads.single { it in settings.start until settings.end }
    val macosOffset = methods.snapshot.instancePoolOffsetsContaining(MACOS_PLATFORM).single()
    if (methods.references(macosOffset).none { it == ios + PLATFORM_LOAD_GAP }) {
        throw PatchException("Expected adjacent iOS and macOS platform loads in the Settings tab")
    }
    val calls = (ios until ios + PLATFORM_CALLS_WINDOW step INSTRUCTION_BYTES).filter {
        Arm64.isBranchLink(readInt(it))
    }
    if (calls.size < 2) throw PatchException("Expected a platform list call and a platform check call")
    val platformBranch = calls[1] + INSTRUCTION_BYTES
    val branch = readInt(platformBranch)
    if (branch and TEST_BIT_BRANCH_NOT_ZERO_MASK != TEST_BIT_BRANCH_NOT_ZERO ||
        branch ushr TEST_BIT_SHIFT and TEST_BIT_MASK != BOOLEAN_TEST_BIT) {
        throw PatchException("Expected a boolean test after the iOS and macOS platform check")
    }
    val labelLoad = termsOfUseLabelLoad(settings, platformBranch)
    writeInt(platformBranch, NOP)
    val stub = appendNativeCode(labelAllocation())
    writeInt(stub + RESUME_BRANCH, branch(stub + RESUME_BRANCH, labelLoad + 2 * INSTRUCTION_BYTES))
    writeInt(stub + SLOW_BRANCH, branch(stub + SLOW_BRANCH, labelLoad + INSTRUCTION_BYTES))
    writeInt(labelLoad, branch(labelLoad, stub))
}

private fun ByteArray.termsOfUseLabelLoad(settings: NativeFunction, from: Int): Int {
    val end = minOf(from + LABEL_WINDOW, settings.end)
    val getters = (from until end step INSTRUCTION_BYTES).filter {
        readInt(it) == DISPATCH_TABLE_LOAD && readInt(it + INSTRUCTION_BYTES) == CALL_REGISTER_30
    }
    return getters.getOrNull(LABEL_GETTER_COUNT - 1)
        ?: throw PatchException("Expected the Terms of Use label getter chain")
}

private fun labelAllocation(): ByteArray {
    val code = ByteArray(DATA_OFFSET + TITLE.length)
    LABEL_ALLOCATION.forEachIndexed { slot, instruction ->
        for (byte in 0 until INSTRUCTION_BYTES) {
            code[slot * INSTRUCTION_BYTES + byte] = (instruction ushr Byte.SIZE_BITS * byte).toByte()
        }
    }
    TITLE.toByteArray(Charsets.ISO_8859_1).copyInto(code, DATA_OFFSET)
    return code
}

private fun branch(from: Int, to: Int) = Arm64.branch((to - from) / INSTRUCTION_BYTES)
