/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.graphmessenger.misc.fix.signature

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.misc.arm64.ANY_WORD
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.signature.digest
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.cert.X509Certificate

private const val V1_CERTIFICATE_LOOKUP_OFFSET = 0x34

private const val MOV_X0_X21 = 0xaa1503e0.toInt()
private const val MOV_X0_X22 = 0xaa1603e0.toInt()
private const val MOV_X1_X22 = 0xaa1603e1.toInt()
private const val MOV_X1_X24 = 0xaa1803e1.toInt()
private const val MOV_X22_X0 = 0xaa0003f6.toInt()
private const val CLEAR_ARCHIVE_SLOT = 0xf90027ff.toInt()
private const val CLEAR_V1_CERTIFICATE_SLOT = 0xf90017ff.toInt()
private const val ADR_X8_DIGEST = 0x100000a8
private const val LDP_Q0_Q1_X8 = 0xad400500.toInt()
private const val STP_Q0_Q1_X0 = 0xad000400.toInt()
private const val STP_Q0_Q1_X19 = 0xad000660.toInt()
private const val STP_Q0_Q1_X22 = 0xad0006c0.toInt()

private const val V2_CERTIFICATE_READER_CALL_OFFSET = 0x0c
private const val V1_SIGNATURE_READER_CALL_OFFSET = 0x38
private const val ALLOCATION_SIZE_OFFSET = 0xc0
private const val ALLOCATION_CALL_OFFSET = 0xc4
private const val DIGEST_SIZE = 0x20

private const val X0 = 0
private const val X1 = 1
private const val X2 = 2
private const val X9 = 9
private const val PUSH_FRAME = 0xa9bf7bfd.toInt()
private const val POP_FRAME = 0xa8c17bfd.toInt()
private const val ADR_X1_CERTIFICATE = 0x10000101
private const val SUBTRACT_ONE_FROM_X2 = 0xf1000442.toInt()
private const val LOAD_BYTE_W3_X1_X2 = 0x38626823
private const val STORE_BYTE_W3_X0_X2 = 0x38226803
private const val REPEAT_COPY_IF_NOT_ZERO = 0x54ffffa1
private const val WORDS_TO_POP_FRAME = 7

private const val V2_CERTIFICATE_DIGEST_PREFIX = "e0 83 01 91 $ANY_WORD e0 83 01 91"
private const val V1_CERTIFICATE_LOOKUP =
    "$ANY_WORD e1 83 01 91 e0 03 13 aa $ANY_WORD e1 43 00 91"

internal object NativeCertificateChecks {
    const val LIBRARY = "lib/arm64-v8a/libtmessages.49.so"

    private val stringTableKeyDerivation = MaskedPattern(
        "stringTableKeyDerivation",
        "$V2_CERTIFICATE_DIGEST_PREFIX e1 03 16 aa e2 03 18 aa $V1_CERTIFICATE_LOOKUP " +
            "e0 03 17 aa f3 23 00 f9 ff ff 00 a9 $ANY_WORD e0 27 00 f9 $ANY_WORD e1 0b 40 f9 e2 23 00 91 " +
            "f8 03 00 aa $ANY_WORD $ANY_WORD f9 03 00 aa e0 17 00 f9 $ANY_WORD $ANY_WORD e0 03 08 aa " +
            "$ANY_WORD $ANY_WORD $ANY_WORD e0 03 1b aa $ANY_WORD $ANY_WORD $ANY_WORD $ANY_WORD $ANY_WORD " +
            "fa 07 40 f9 $ANY_WORD 00 04 80 52 $ANY_WORD $ANY_WORD f6 03 00 aa e0 83 01 91 $ANY_WORD " +
            "e0 83 01 91 e1 03 19 aa e2 03 1a aa $ANY_WORD e1 83 01 91 e0 03 16 aa $ANY_WORD",
    )

    private val certificateComparison = MaskedPattern(
        "certificateComparison",
        "$V2_CERTIFICATE_DIGEST_PREFIX e1 03 15 aa e2 03 16 aa $V1_CERTIFICATE_LOOKUP " +
            "e0 03 14 aa f3 23 00 f9 ff ff 00 a9 $ANY_WORD e0 27 00 f9 $ANY_WORD e1 0b 40 f9 e2 23 00 91 " +
            "$ANY_WORD $ANY_WORD f4 03 00 aa e0 17 00 f9 $ANY_WORD $ANY_WORD e0 03 08 aa " +
            "$ANY_WORD $ANY_WORD $ANY_WORD e0 03 16 aa $ANY_WORD $ANY_WORD $ANY_WORD $ANY_WORD $ANY_WORD " +
            "e1 07 40 f9 $ANY_WORD e0 03 14 aa $ANY_WORD",
    )

    private val saltedCertificateComparison = MaskedPattern(
        "saltedCertificateComparison",
        "c0 e2 00 91 e1 63 00 91 ff 0f 00 f9 $ANY_WORD e0 1f 00 f9 c0 00 00 b4 e1 0f 40 f9 81 00 00 b4 " +
            "$ANY_WORD e0 23 00 f9 $ANY_WORD c0 e2 00 91 e1 43 00 91 ff ff 00 a9 $ANY_WORD e0 27 00 f9 " +
            "$ANY_WORD e1 0b 40 f9 e2 23 00 91 $ANY_WORD",
    )

    fun spoofCertificate(library: ByteArray, stockCertificate: X509Certificate) {
        val saltedComparison = saltedCertificateComparison.indicesIn(library).singleOrNull()
        if (saltedComparison == null) {
            spoofCertificateDigest(library, stockCertificate.digest("SHA-256"))
        } else {
            replaceCertificateReaders(library, saltedComparison, stockCertificate.encoded)
        }
    }

    private fun replaceCertificateReaders(library: ByteArray, comparison: Int, stockCertificate: ByteArray) {
        val code = ByteBuffer.wrap(library).order(ByteOrder.LITTLE_ENDIAN)
        if (!Arm64.isMoveWideZeroW(code.getInt(comparison + ALLOCATION_SIZE_OFFSET), DIGEST_SIZE)) {
            throw PatchException("${saltedCertificateComparison.name}: expected a digest allocation")
        }
        val allocate = code.callTarget(comparison + ALLOCATION_CALL_OFFSET)
        val v1SignatureReader = code.callTarget(comparison + V1_SIGNATURE_READER_CALL_OFFSET)
        val v2CertificateReader = code.callTarget(comparison + V2_CERTIFICATE_READER_CALL_OFFSET)

        code.position(v1SignatureReader)
        code.putInt(Arm64.moveWideZero(X0, 0)).putInt(Arm64.RETURN)

        code.position(v2CertificateReader)
        listOf(
            PUSH_FRAME,
            Arm64.moveWideZero(X9, stockCertificate.size),
            Arm64.store64(X9, X1, 0),
            Arm64.moveWideZero(X0, stockCertificate.size),
        ).forEach(code::putInt)
        code.putInt(Arm64.branchLink((allocate - code.position()) / Arm64.INSTRUCTION_BYTES))
        listOf(
            Arm64.branchIfZeroX(X0, WORDS_TO_POP_FRAME),
            ADR_X1_CERTIFICATE,
            Arm64.moveWideZero(X2, stockCertificate.size),
            SUBTRACT_ONE_FROM_X2,
            LOAD_BYTE_W3_X1_X2,
            STORE_BYTE_W3_X0_X2,
            REPEAT_COPY_IF_NOT_ZERO,
            POP_FRAME,
            Arm64.RETURN,
        ).forEach(code::putInt)
        code.put(stockCertificate)
    }

    private fun ByteBuffer.callTarget(at: Int): Int {
        val instruction = getInt(at)
        if (!Arm64.isBranchLink(instruction)) throw PatchException("Expected a call at 0x${at.toString(16)}")
        return Arm64.branchLinkTarget(instruction, at)
    }

    private fun spoofCertificateDigest(library: ByteArray, stockCertificateDigest: ByteArray) {
        val code = ByteBuffer.wrap(library).order(ByteOrder.LITTLE_ENDIAN)
        val keyDerivation = stringTableKeyDerivation.singleIn(library)
        val comparison = certificateComparison.singleIn(library)

        val digestFunction = code.callTarget(comparison + certificateComparison.size - Arm64.INSTRUCTION_BYTES)

        code.replaceV1CertificateLookup(
            blockStart = keyDerivation,
            resumeAt = keyDerivation + stringTableKeyDerivation.size,
            beforeDigestCall = listOf(MOV_X0_X22, MOV_X1_X24),
            afterDigestCall = listOf(MOV_X22_X0),
            storeV1Digest = STP_Q0_Q1_X22,
            digestFunction = digestFunction,
            stockCertificateDigest = stockCertificateDigest,
        )
        code.replaceV1CertificateLookup(
            blockStart = comparison,
            resumeAt = comparison + certificateComparison.size,
            beforeDigestCall = listOf(CLEAR_ARCHIVE_SLOT, CLEAR_V1_CERTIFICATE_SLOT, MOV_X0_X21, MOV_X1_X22),
            afterDigestCall = emptyList(),
            storeV1Digest = STP_Q0_Q1_X0,
            digestFunction = digestFunction,
            stockCertificateDigest = stockCertificateDigest,
        )
    }

    private fun ByteBuffer.replaceV1CertificateLookup(
        blockStart: Int,
        resumeAt: Int,
        beforeDigestCall: List<Int>,
        afterDigestCall: List<Int>,
        storeV1Digest: Int,
        digestFunction: Int,
        stockCertificateDigest: ByteArray,
    ) {
        var at = blockStart + V1_CERTIFICATE_LOOKUP_OFFSET
        fun emit(instruction: Int) {
            putInt(at, instruction)
            at += Arm64.INSTRUCTION_BYTES
        }

        beforeDigestCall.forEach(::emit)
        emit(Arm64.branchLink((digestFunction - at) / Arm64.INSTRUCTION_BYTES))
        afterDigestCall.forEach(::emit)
        listOf(ADR_X8_DIGEST, LDP_Q0_Q1_X8, storeV1Digest, STP_Q0_Q1_X19).forEach(::emit)
        emit(Arm64.branch((resumeAt - at) / Arm64.INSTRUCTION_BYTES))
        position(at)
        put(stockCertificateDigest)
        if (position() > resumeAt) throw PatchException("V1 certificate lookup replacement overruns its block")
    }
}
