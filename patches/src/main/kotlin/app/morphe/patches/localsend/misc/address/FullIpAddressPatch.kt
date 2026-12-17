/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.address

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.localsend.misc.settings.markPatchApplied
import app.morphe.patches.localsend.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.Arm64.INSTRUCTION_BYTES
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.dart.DartSnapshot
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.readInt
import app.morphe.patches.shared.writeInt

private const val VISUAL_ID_CALL_OFFSET = 4
private const val MOVE_X0_FROM_X1 = 0xaa0103e0.toInt()
private const val MOVE_DART_STACK_FROM_FP = 0xaa1d03ef.toInt()
private const val EPILOGUE_BEFORE_RETURN = 8
private const val EPILOGUE_SEARCH_INSTRUCTIONS = 32
private const val ADDRESS_SEPARATOR = " "
private const val LINE_SEPARATOR = "\n"
private const val POOL_REGISTER = 27
private const val SEPARATOR_REGISTER = 16
private const val MAX_POOL_LOAD_OFFSET = 0xfff * Long.SIZE_BYTES
private const val SEPARATOR_LOAD_TO_JOIN_CALL = 16
private val ADDRESS_LABEL_CALL = MaskedPattern(
    "receive address label call",
    "a1 0b 40 f9 ?? ?? ?? 94 a1 83 5f f8 39 4c 00 91 20 03 00 b9",
)
private val LAST_OCTET_GETTER = MaskedPattern(
    "last octet getter",
    "fd 79 bf a9 fd 03 0f aa 50 27 40 f9 ff 01 10 eb ?? ?? ?? 54 20 f0 5f f8 00 7c 4c d3",
)
private val ADDRESS_LIST_JOIN = MaskedPattern(
    "receive address list join",
    "?? ?? ?? f9 f0 01 00 f9 e1 03 00 aa ?? ?? ?? f9 ?? ?? ?? ?? e5 03 00 aa",
)

private fun ByteArray.returnFullAddress() {
    val call = ADDRESS_LABEL_CALL.indicesIn(this).map { it + VISUAL_ID_CALL_OFFSET }.singleOrNull { address ->
        Arm64.isBranchLink(readInt(address)) &&
            LAST_OCTET_GETTER.matchesAt(this, Arm64.branchLinkTarget(readInt(address), address))
    } ?: throw PatchException("Expected one Receive tab address label")
    val epilogue = (1..EPILOGUE_SEARCH_INSTRUCTIONS).map { call + it * INSTRUCTION_BYTES }
        .firstOrNull { Arm64.isReturn(readInt(it)) }?.minus(EPILOGUE_BEFORE_RETURN)
        ?.takeIf { readInt(it) == MOVE_DART_STACK_FROM_FP }
        ?: throw PatchException("Expected an epilogue after the Receive tab address label call")
    writeInt(call, MOVE_X0_FROM_X1)
    writeInt(call + INSTRUCTION_BYTES, Arm64.branch((epilogue - call - INSTRUCTION_BYTES) / INSTRUCTION_BYTES))
}

private fun ByteArray.putAddressesOnSeparateLines(stringsByPoolOffset: Map<Int, String>) {
    val newline = stringsByPoolOffset.filterValues { it == LINE_SEPARATOR }.keys
        .filter { it <= MAX_POOL_LOAD_OFFSET }.minOrNull()
        ?: throw PatchException("Expected a newline string in the Dart object pool")
    val load = ADDRESS_LIST_JOIN.indicesIn(this).singleOrNull { address ->
        val instruction = readInt(address)
        address % INSTRUCTION_BYTES == 0 && Arm64.isLoad64(instruction) &&
            Arm64.destination(instruction) == SEPARATOR_REGISTER && Arm64.baseRegister(instruction) == POOL_REGISTER &&
            stringsByPoolOffset[Arm64.load64Offset(instruction).toInt()] == ADDRESS_SEPARATOR &&
            Arm64.isBranchLink(readInt(address + SEPARATOR_LOAD_TO_JOIN_CALL))
    } ?: throw PatchException("Expected one Receive tab address list join")
    writeInt(load, Arm64.load64(SEPARATOR_REGISTER, POOL_REGISTER, newline))
}

@Suppress("unused")
val fullIpAddressPatch: Patch = patch(
    name = "Show full IP addresses",
    description = "Shows each IP address of this device in full on the Receive tab with one address per line.",
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("fullIpAddress", fullIpAddressPatch)
        val library = dartAotLibrary()
        val bytes = library.readBytes()
        val stringsByPoolOffset = DartSnapshot(bytes).baseStringsByPoolOffset
        bytes.returnFullAddress()
        bytes.putAddressesOnSeparateLines(stringsByPoolOffset)
        library.writeBytes(bytes)
    }
}
