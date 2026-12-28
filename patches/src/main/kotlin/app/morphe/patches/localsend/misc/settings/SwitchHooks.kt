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
import app.morphe.patches.shared.misc.dart.appendNativeCode
import app.morphe.patches.shared.readInt
import app.morphe.patches.shared.writeInt

internal class SwitchHooks(private val library: ByteArray, name: String) {
    private val code = SwitchHooks::class.java.getResourceAsStream("/localsend/$name.bin")
        ?.use { it.readBytes() } ?: throw PatchException("Could not read the $name hooks")
    private val start = library.appendNativeCode(code)

    private fun address(slot: Int) = start + code.readInt(slot * Int.SIZE_BYTES)

    fun branch(from: Int, slot: Int) =
        library.writeInt(from, Arm64.branch((address(slot) - from) / INSTRUCTION_BYTES))

    fun fillBranch(slot: Int, target: Int) =
        library.writeInt(address(slot), Arm64.branch((target - address(slot)) / INSTRUCTION_BYTES))

    fun redirectCall(site: Int, hookSlot: Int, originalSlot: Int) {
        val call = library.readInt(site)
        if (!Arm64.isBranchLink(call)) throw PatchException("Expected a call at 0x${site.toString(16)}")
        fillBranch(originalSlot, Arm64.branchLinkTarget(call, site))
        library.writeInt(site, Arm64.branchLink((address(hookSlot) - site) / INSTRUCTION_BYTES))
    }
}
