/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.vpnify.misc.fix.signature

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.stockSigningCertificate
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

private const val DIGEST_PREFIX_LENGTH = 10

private const val CMP_W8_1 = 0x7100051f
private const val CSET_NE = 0x1a9f07e0
private const val MOVZ_ZERO = 0x52800000
private const val ARM64_REGISTER_MASK = 0x1f.inv()

private const val SUBS_IMMEDIATE_1_MASK = 0xffc0
private const val SUBS_IMMEDIATE_1 = 0x1e40
private const val IT_NE = 0xbf18
private const val MOVS_IMMEDIATE_1 = 0x2001
private const val MOVS_IMMEDIATE_0 = 0x2000
private const val THUMB_NOP = 0xbf00
private const val THUMB_REGISTER_MASK = 0x7

private val X86_XOR_EAX_EAX = byteArrayOf(0x31, 0xc0.toByte())
private const val X86_NOP = 0x90.toByte()

private val x86CompareOneThenSetNotEqual = Regex(
    "(?:\\x41?\\x80[\\xf8-\\xff]|\\x80[\\x78-\\x7b\\x7d-\\x7f].|\\x80[\\xb8-\\xbb\\xbd-\\xbf]....)\\x01\\x0f\\x95\\xc0",
    RegexOption.DOT_MATCHES_ALL,
)

private class NativeSignatureCheck(
    val path: String,
    val mustMatch: Boolean,
    val findSites: (ByteArray) -> List<IntRange>,
    val disable: (ByteArray, IntRange) -> Unit,
)

private fun ByteArray.littleEndian() = ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN)

private fun ByteBuffer.halfword(offset: Int) = getShort(offset).toInt() and 0xffff

private val arm64Check = NativeSignatureCheck(
    path = "lib/arm64-v8a/libnative-lib.so",
    mustMatch = true,
    findSites = { bytes ->
        val words = bytes.littleEndian()
        (0..bytes.size - 8 step 4)
            .filter { words.getInt(it) == CMP_W8_1 && words.getInt(it + 4) and ARM64_REGISTER_MASK == CSET_NE }
            .map { it..it + 7 }
    },
    disable = { bytes, site ->
        val words = bytes.littleEndian()
        val register = words.getInt(site.first + 4) and ARM64_REGISTER_MASK.inv()
        words.putInt(site.first + 4, MOVZ_ZERO or register)
    },
)

private val arm32Check = NativeSignatureCheck(
    path = "lib/armeabi-v7a/libnative-lib.so",
    mustMatch = true,
    findSites = { bytes ->
        val halfwords = bytes.littleEndian()
        (0..bytes.size - 6 step 2)
            .filter { offset ->
                val subs = halfwords.halfword(offset)
                subs and SUBS_IMMEDIATE_1_MASK == SUBS_IMMEDIATE_1 &&
                    halfwords.halfword(offset + 2) == IT_NE &&
                    halfwords.halfword(offset + 4) == MOVS_IMMEDIATE_1 or (subs and THUMB_REGISTER_MASK shl 8)
            }
            .map { it..it + 5 }
    },
    disable = { bytes, site ->
        val halfwords = bytes.littleEndian()
        val register = halfwords.halfword(site.first) and THUMB_REGISTER_MASK
        halfwords.putShort(site.first, (MOVS_IMMEDIATE_0 or (register shl 8)).toShort())
        halfwords.putShort(site.first + 2, THUMB_NOP.toShort())
        halfwords.putShort(site.first + 4, THUMB_NOP.toShort())
    },
)

private fun x86Check(path: String) = NativeSignatureCheck(
    path = path,
    mustMatch = false,
    findSites = { bytes ->
        x86CompareOneThenSetNotEqual.findAll(String(bytes, Charsets.ISO_8859_1)).map { it.range }.toList()
    },
    disable = { bytes, site ->
        X86_XOR_EAX_EAX.copyInto(bytes, site.first)
        bytes.fill(X86_NOP, site.first + X86_XOR_EAX_EAX.size, site.last + 1)
    },
)

private val nativeSignatureChecks = listOf(
    arm64Check,
    arm32Check,
    x86Check("lib/x86_64/libnative-lib.so"),
    x86Check("lib/x86/libnative-lib.so"),
)

private val disableNativeSignatureCheckPatch = patch {
    execute {
        for (check in nativeSignatureChecks) {
            val library = resourceFile(check.path, true)
            if (!library.exists()) continue

            val bytes = library.readBytes()
            val sites = check.findSites(bytes)
            if (sites.isEmpty() && !check.mustMatch) continue

            val site = sites.singleOrNull()
                ?: throw PatchException("Expected one signature check in ${check.path}, found ${sites.size}")

            check.disable(bytes, site)
            library.writeBytes(bytes)
        }
    }
}

val spoofSignaturePatch = patch {
    compatibleWith(AppCompatibilities.VPNIFY)
    dependsOn(disableNativeSignatureCheckPatch)

    execute {
        val stockDigestPrefix = MessageDigest.getInstance("SHA-1")
            .digest(packageMetadata.stockSigningCertificate().encoded)
            .joinToString("") { "%02x".format(it) }
            .take(DIGEST_PREFIX_LENGTH)

        CertificateDigestFingerprint.method.returnEarly(stockDigestPrefix)
    }
}
