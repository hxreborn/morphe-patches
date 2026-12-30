/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.albo.misc.imports

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.albo.misc.LibraryEdit
import app.morphe.patches.albo.misc.applyFirstMatchingEdits
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.indexOfMasked
import app.morphe.patches.shared.misc.dart.DART_AOT_LIBRARY
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.shared.readInt
import app.morphe.patches.shared.writeInt
import java.io.File

private val NOP = "1f2003d5".hexToByteArray()

private val SET_IS_FROM_BULK_IMPORT = "c082009120b001b8".hexToByteArray()

private val BULK_IMPORT_CREDITS_ENTITLEMENT = (
    "017040b821801c8b3f00166b01000054e10300aa0000009470034091100240f9" +
    "e04101a970034091100240f97e034091de0340f9fe4100a9640340f900000094" +
    "a1835ff8a0031ff80000009470034091100240f9e04101a970034091100240f9" +
    "7e034091de0340f9fe4100a9640340f900000094a1835ff8a0831ef800000094" +
    "70034091100240f9e04101a970034091100240f97e034091de0340f9fe4100a9" +
    "640340f900000094a0031ef800000094a2035ff8027000b8a2835ef802b000b8" +
    "a2035ef802f000b8e20300aa00000014"
).hexToByteArray()

private val BULK_IMPORT_CREDITS_ENTITLEMENT_MASK = (
    "ffffffffffffffffffffffff1f0000ffffffffff000000fcff03c0ffff03c0ff" +
    "ffffffffff03c0ffff03c0ffff03c0ffff03c0ffffffffffff03c0ff000000fc" +
    "ffffffffffffffff000000fcff03c0ffff03c0ffffffffffff03c0ffff03c0ff" +
    "ff03c0ffff03c0ffffffffffff03c0ff000000fcffffffffffffffff000000fc" +
    "ff03c0ffff03c0ffffffffffff03c0ffff03c0ffff03c0ffff03c0ffffffffff" +
    "ff03c0ff000000fcffffffff000000fcffffffffffffffffffffffffffffffff" +
    "ffffffffffffffffffffffff000000fc"
).hexToByteArray()

private val ENTITLEMENT_RANK = (
    "70034091100240f93f00106b01000054410080d20000001470034091100240f9" +
    "3f00106b01000054210080d200000014010080d2"
).hexToByteArray()

private val ENTITLEMENT_RANK_MASK = (
    "ff03c0ffff03c0ffffffffff1f0000ffffffffff000000fcff03c0ffff03c0ff" +
    "ffffffff1f0000ffffffffff000000fcffffffff"
).hexToByteArray()

private const val ENTITLEMENT_GETTER_CALL_OFFSET = 124

private const val ENTITLEMENT_PAGE_OFFSET = 128

private const val ENTITLEMENT_TYPE_ARGUMENTS_OFFSET = 132

private const val ENTITLEMENT_NAME_PAGE_OFFSET = 148

private const val ENTITLEMENT_NAME_OFFSET = 152

private const val POOL_IMMEDIATE_SHIFT = 10

private const val POOL_IMMEDIATE_MASK = 0xfff

private const val POOL_PAGE_SHIFT = 12

private const val POOL_SLOT_SHIFT = 3

private const val RANK_MAX_PAGE_OFFSET = 0

private const val RANK_MAX_SLOT_OFFSET = 4

private const val LOAD_POOL_INTO_X0 = 0xf9400200.toInt()

private val BULK_IMPORT_CREDIT_DEDUCTION = LibraryEdit(
    pattern = "227c419341000036227040f85f0000f16c000054e00316aade0e9c14".hexToByteArray(),
    mask = "ffffffff1f00f8ffff0fe0ffffffffff1f0000ffffffffff000000fc".hexToByteArray(),
    replacementOffset = 16,
    replacement = NOP,
)

private val SHARED_LINK_IMPORT_REQUEST = LibraryEdit(
    pattern = ("1f4fff97a10b40f9e20316aa044fff97a10b40f9e20316aa07000094" +
        "a00b40f9ef031daafd79c1a8c0035fd6").hexToByteArray(),
    mask = ("000000fcffffffffffffffff000000fcffffffffffffffff000000fc" +
        "ffffffffffffffffffffffffffffffff").hexToByteArray(),
    replacementOffset = 8,
    replacement = SET_IS_FROM_BULK_IMPORT,
)

private val SHARED_LINK_IMPORT_REQUEST_WITH_INLINED_NOTES = LibraryEdit(
    pattern = ("15ffff97163002b8a10b40f9e20316aa37000094" +
        "a00b40f9ef031daafd79c1a8c0035fd6").hexToByteArray(),
    mask = ("000000fcffffffffffffffffffffffff000000fc" +
        "ffffffffffffffffffffffffffffffff").hexToByteArray(),
    replacementOffset = 12,
    replacement = SET_IS_FROM_BULK_IMPORT,
)

private val LINK_IMPORT_REQUEST = LibraryEdit(
    pattern = ("77000094a10b40f9e20316aa5c000094a0035ff8027041b842801c8b" +
        "a10b40f946000094a0035ff802b041b8").hexToByteArray(),
    mask = ("000000fcffffffffffffffff000000fcff0fe0ffffffffffffffffff" +
        "ffffffff000000fcff0fe0ffffffffff").hexToByteArray(),
    replacementOffset = 8,
    replacement = SET_IS_FROM_BULK_IMPORT,
)

private val IMPORT_LIMIT_SITES = mapOf(
    "bulk import credit deduction" to listOf(BULK_IMPORT_CREDIT_DEDUCTION),
    "shared link import request" to listOf(
        SHARED_LINK_IMPORT_REQUEST,
        SHARED_LINK_IMPORT_REQUEST_WITH_INLINED_NOTES,
    ),
    "link import request" to listOf(LINK_IMPORT_REQUEST),
)

@Suppress("unused")
val removeBulkImportLimitPatch = patch(
    name = "Remove bulk import limit",
    description = "Removes the credit limit on bulk imports and the weekly limit on link imports.",
) {
    compatibleWith(AppCompatibilities.ALBO)
    availability(requireArm64)
    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        val library = dartAotLibrary()

        library.loadMaxEntitlement()
        library.applyFirstMatchingEdits(IMPORT_LIMIT_SITES)
    }
}

private fun File.loadMaxEntitlement() {
    val bytes = readBytes()
    val sites = mutableListOf<Int>()
    var index = bytes.indexOfMasked(BULK_IMPORT_CREDITS_ENTITLEMENT, BULK_IMPORT_CREDITS_ENTITLEMENT_MASK)
    while (index >= 0) {
        if (bytes.namesEntitlementType(index)) sites += index
        index = bytes.indexOfMasked(BULK_IMPORT_CREDITS_ENTITLEMENT, BULK_IMPORT_CREDITS_ENTITLEMENT_MASK, index + 1)
    }
    val site = sites.singleOrNull()
        ?: throw PatchException("Found ${sites.size} bulk import credits entitlement sites in $DART_AOT_LIBRARY")

    val rank = bytes.indexOfMasked(ENTITLEMENT_RANK, ENTITLEMENT_RANK_MASK)
    if (rank < 0 || bytes.indexOfMasked(ENTITLEMENT_RANK, ENTITLEMENT_RANK_MASK, rank + 1) >= 0) {
        throw PatchException("Could not find the entitlement rank exactly once in $DART_AOT_LIBRARY")
    }
    val page = bytes.poolImmediate(site + ENTITLEMENT_PAGE_OFFSET)
    val maxEntitlement = (bytes.poolImmediate(rank + RANK_MAX_PAGE_OFFSET) shl POOL_PAGE_SHIFT) +
        (bytes.poolImmediate(rank + RANK_MAX_SLOT_OFFSET) shl POOL_SLOT_SHIFT)
    if (maxEntitlement ushr POOL_PAGE_SHIFT != page) {
        throw PatchException("The max entitlement is not on the pool page of the entitlement type in $DART_AOT_LIBRARY")
    }

    bytes.writeInt(site + ENTITLEMENT_GETTER_CALL_OFFSET, bytes.readInt(site + ENTITLEMENT_PAGE_OFFSET))
    bytes.writeInt(
        site + ENTITLEMENT_PAGE_OFFSET,
        LOAD_POOL_INTO_X0 or (((maxEntitlement and POOL_IMMEDIATE_MASK) ushr POOL_SLOT_SHIFT) shl POOL_IMMEDIATE_SHIFT),
    )
    writeBytes(bytes)
}

private fun ByteArray.poolImmediate(offset: Int) = (readInt(offset) ushr POOL_IMMEDIATE_SHIFT) and POOL_IMMEDIATE_MASK

private fun ByteArray.namesEntitlementType(site: Int): Boolean =
    poolImmediate(site + ENTITLEMENT_PAGE_OFFSET) == poolImmediate(site + ENTITLEMENT_NAME_PAGE_OFFSET) &&
        poolImmediate(site + ENTITLEMENT_NAME_OFFSET) == poolImmediate(site + ENTITLEMENT_TYPE_ARGUMENTS_OFFSET) + 1
