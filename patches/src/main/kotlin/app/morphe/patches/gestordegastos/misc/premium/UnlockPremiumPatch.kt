/*
 * Copyright © 2027 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gestordegastos.misc.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.ANY_WORD
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.dart.DART_AOT_LIBRARY
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.readInt
import app.morphe.patches.shared.writeInt

private val EXTRA_LOOKUP = MaskedPattern(
    "user extra lookup",
    "fd 79 bf a9 fd 03 0f aa 50 27 40 f9 ff 01 10 eb $ANY_WORD 20 30 44 b8 00 80 1c 8b e1 03 00 aa $ANY_WORD " +
        "ef 03 1d aa fd 79 c1 a8 c0 03 5f d6 $ANY_WORD $ANY_WORD",
)

private val EXTRA_FROM_JSON = MaskedPattern(
    "user extra parser",
    "$ANY_WORD a0 83 1f f8 $ANY_WORD a1 83 5e f8 01 70 00 f8 a1 03 5f f8 01 f0 00 b8 a1 83 5f f8 01 30 01 b8",
)

private val LIFETIME_EXTRA =
    ("fd79bfa9fd030faaef2100d1a2831ff8" + "00000094" +
        "010080d2017000f8a2835ff802f000b8163001b8ef031daafd79c1a8c0035fd6").hexToByteArray()

private const val ALLOCATION_CALL_OFFSET = 8
private const val LIFETIME_EXTRA_CALL_OFFSET = 16

private fun ByteArray.grantLifetimeExtras() {
    val allocationCall = EXTRA_FROM_JSON.singleIn(this) + ALLOCATION_CALL_OFFSET
    val allocation = readInt(allocationCall)
    if (!Arm64.isBranchLink(allocation)) throw PatchException("Expected the user extra allocation call in $DART_AOT_LIBRARY")
    val allocateExtra = Arm64.branchLinkTarget(allocation, allocationCall)
    val lookup = EXTRA_LOOKUP.singleIn(this)
    val call = lookup + LIFETIME_EXTRA_CALL_OFFSET
    LIFETIME_EXTRA.copyInto(this, lookup)
    writeInt(call, Arm64.branchLink((allocateExtra - call) / Arm64.INSTRUCTION_BYTES))
}

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium as a lifetime subscription.",
) {
    compatibleWith(AppCompatibilities.GESTOR_DE_GASTOS)
    availability(requireArm64)

    execute {
        val library = dartAotLibrary()
        library.writeBytes(library.readBytes().apply { grantLifetimeExtras() })
    }
}
