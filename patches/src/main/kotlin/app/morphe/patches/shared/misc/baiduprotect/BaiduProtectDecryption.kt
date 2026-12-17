/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.baiduprotect

import app.morphe.patcher.patch.PatchException
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.InflaterInputStream
import java.util.zip.ZipException
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

internal const val BAIDU_PROTECT_METADATA = "assets/baiduprotect.md"

private val KDF_SALT = "83d4e5534f4e330e".toByteArray()
private val KDF_INFO = "97f3a59f2ae61f3a".toByteArray()
private const val KEY_SIZE = 16
private const val COUNTER_SIZE = 12
private const val BLOCK_SIZE = 16

private val METADATA_MAGIC = "md01".toByteArray()
private const val BUNDLE_KEY_OFFSET = 0x14
private const val DEX_COUNT_OFFSET = 0x44
private const val ENCRYPTED_BUNDLE_HEAD = 0x100

private val DEX_MAGIC = "dex\n".toByteArray()

internal fun baiduProtectBundle(index: Int) = "assets/baiduprotect$index.jar"

internal class BaiduProtectMetadata(private val bytes: ByteArray) {
    val bundleKey: ByteArray = bytes.copyOfRange(BUNDLE_KEY_OFFSET, BUNDLE_KEY_OFFSET + KEY_SIZE)

    val dexSizes: List<Int> = run {
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.getInt(DEX_COUNT_OFFSET)
        if (count <= 0 || DEX_COUNT_OFFSET + 4 * (count + 1) > bytes.size) {
            throw PatchException("$BAIDU_PROTECT_METADATA declares an invalid dex count: $count")
        }
        List(count) { buffer.getInt(DEX_COUNT_OFFSET + 4 * (it + 1)) }
    }

    companion object {
        fun decrypt(encrypted: ByteArray): BaiduProtectMetadata {
            val bytes = aesCtr(BAIDU_PROTECT_METADATA.toByteArray(), encrypted)
            if (!bytes.copyOf(METADATA_MAGIC.size).contentEquals(METADATA_MAGIC)) {
                throw PatchException("$BAIDU_PROTECT_METADATA has no md01 magic after decryption")
            }
            return BaiduProtectMetadata(bytes)
        }
    }
}

internal fun BaiduProtectMetadata.decryptBundle(index: Int, encrypted: ByteArray): ByteArray {
    val name = baiduProtectBundle(index)
    val headSize = minOf(ENCRYPTED_BUNDLE_HEAD, encrypted.size)
    aesCtr(bundleKey, encrypted.copyOf(headSize)).copyInto(encrypted)
    val dex = try {
        inflate(encrypted)
    } catch (exception: ZipException) {
        throw PatchException("$name does not inflate after decryption: ${exception.message}")
    }
    if (dex.size != dexSizes[index - 1] || !dex.copyOf(DEX_MAGIC.size).contentEquals(DEX_MAGIC)) {
        throw PatchException("$name decrypted to ${dex.size} bytes, expected a ${dexSizes[index - 1]} byte dex")
    }
    return dex
}

private fun inflate(compressed: ByteArray) = InflaterInputStream(compressed.inputStream()).use { it.readBytes() }

private fun aesCtr(keyMaterial: ByteArray, data: ByteArray): ByteArray {
    val derived = hkdfSha256(keyMaterial, KEY_SIZE + COUNTER_SIZE)
    val counter = derived.copyOfRange(KEY_SIZE, KEY_SIZE + COUNTER_SIZE).copyOf(BLOCK_SIZE)
    val cipher = Cipher.getInstance("AES/CTR/NoPadding")
    cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(derived.copyOf(KEY_SIZE), "AES"), IvParameterSpec(counter))
    return cipher.doFinal(data)
}

private fun hkdfSha256(inputKeyMaterial: ByteArray, length: Int): ByteArray {
    val extract = Mac.getInstance("HmacSHA256")
    extract.init(SecretKeySpec(KDF_SALT, "HmacSHA256"))
    val pseudoRandomKey = extract.doFinal(inputKeyMaterial)

    val expand = Mac.getInstance("HmacSHA256")
    expand.init(SecretKeySpec(pseudoRandomKey, "HmacSHA256"))
    val output = ByteArrayOutputStream(length)
    var block = ByteArray(0)
    var counter = 1
    while (output.size() < length) {
        expand.update(block)
        expand.update(KDF_INFO)
        expand.update(counter++.toByte())
        block = expand.doFinal()
        output.write(block)
    }
    return output.toByteArray().copyOf(length)
}
