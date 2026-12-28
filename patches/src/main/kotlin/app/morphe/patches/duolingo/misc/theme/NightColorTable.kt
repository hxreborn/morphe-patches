/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.theme

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val TABLE_CHUNK = 0x0002
private const val STRING_POOL_CHUNK = 0x0001
private const val PACKAGE_CHUNK = 0x0200
private const val TYPE_CHUNK = 0x0201
private const val TYPE_SPEC_CHUNK = 0x0202
private const val CHUNK_HEADER_SIZE = 8
private const val STRING_POOL_HEADER_SIZE = 28
private const val UTF8_STRINGS = 0x100
private const val PACKAGE_HEADER_SIZE = 288
private const val PACKAGE_NAME_LENGTH = 128
private const val TYPE_SPEC_HEADER_SIZE = 16
private const val CONFIGURATION_SIZE = 64
private const val TYPE_HEADER_SIZE = 20 + CONFIGURATION_SIZE
private const val CONFIGURATION_SDK_VERSION = 24
private const val CONFIGURATION_UI_MODE = 29
private const val UI_MODE_NIGHT_YES: Byte = 0x20
private const val RESOURCES_LOADER_SDK: Short = 30
private const val VARIES_BY_UI_MODE = 0x1000
private const val NO_ENTRY = -1
private const val ENTRY_HEADER_SIZE: Short = 8
private const val VALUE_SIZE: Short = 8
private const val ENTRY_SIZE = 16
private const val ARGB8_COLOR: Byte = 0x1c
private const val ARGB_DIGITS = 8
private const val COLOR_TYPE_NAME = "color"

private val COLOR_VALUE = Regex("#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})")

internal class NightColor(val id: Int, val name: String, val argb: Int) {
    val packageId get() = id ushr 24
    val typeId get() = id ushr 16 and 0xff
    val entry get() = id and 0xffff
}

internal fun parseColor(name: String, value: String): Int {
    if (!COLOR_VALUE.matches(value)) {
        throw PatchException("Color $name has the value \"$value\", expected #RRGGBB or #AARRGGBB")
    }
    return value.removePrefix("#").padStart(ARGB_DIGITS, 'f').toLong(16).toInt()
}

internal fun nightColorTable(packageName: String, colors: List<NightColor>): ByteArray {
    val (packageId, typeId) = colors.map { it.packageId to it.typeId }.distinct().singleOrNull()
        ?: throw PatchException("Night colors do not share one resource type: ${colors.map { it.name }}")
    val sorted = colors.sortedBy { it.entry }
    val entryCount = sorted.last().entry + 1
    val typeNames = stringPool(List(typeId - 1) { "type${it + 1}" } + COLOR_TYPE_NAME)
    val colorNames = stringPool(sorted.map { it.name })

    val packageHeader = littleEndian(PACKAGE_HEADER_SIZE - CHUNK_HEADER_SIZE) {
        putInt(packageId)
        put(packageName.toByteArray(Charsets.UTF_16LE).copyOf(PACKAGE_NAME_LENGTH * Char.SIZE_BYTES))
        putInt(PACKAGE_HEADER_SIZE)
        putInt(0)
        putInt(PACKAGE_HEADER_SIZE + typeNames.size)
    }
    val packageChunk = chunk(
        PACKAGE_CHUNK,
        packageHeader,
        typeNames + colorNames + typeSpec(typeId, entryCount, sorted) + nightType(typeId, entryCount, sorted),
    )
    return chunk(TABLE_CHUNK, littleEndian(Int.SIZE_BYTES) { putInt(1) }, stringPool(emptyList()) + packageChunk)
}

private fun typeSpec(typeId: Int, entryCount: Int, colors: List<NightColor>) = chunk(
    TYPE_SPEC_CHUNK,
    littleEndian(TYPE_SPEC_HEADER_SIZE - CHUNK_HEADER_SIZE) {
        putInt(typeId)
        putInt(entryCount)
    },
    littleEndian(entryCount * Int.SIZE_BYTES) {
        colors.forEach { putInt(it.entry * Int.SIZE_BYTES, VARIES_BY_UI_MODE) }
    },
)

private fun nightType(typeId: Int, entryCount: Int, colors: List<NightColor>): ByteArray {
    val header = littleEndian(TYPE_HEADER_SIZE - CHUNK_HEADER_SIZE) {
        putInt(typeId)
        putInt(entryCount)
        putInt(TYPE_HEADER_SIZE + entryCount * Int.SIZE_BYTES)
        put(nightConfiguration())
    }
    val offsets = IntArray(entryCount) { NO_ENTRY }
    colors.forEachIndexed { index, color -> offsets[color.entry] = index * ENTRY_SIZE }
    val body = littleEndian(entryCount * Int.SIZE_BYTES + colors.size * ENTRY_SIZE) {
        offsets.forEach { putInt(it) }
        colors.forEachIndexed { nameIndex, color ->
            putShort(ENTRY_HEADER_SIZE)
            putShort(0)
            putInt(nameIndex)
            putShort(VALUE_SIZE)
            put(0)
            put(ARGB8_COLOR)
            putInt(color.argb)
        }
    }
    return chunk(TYPE_CHUNK, header, body)
}

private fun nightConfiguration() = littleEndian(CONFIGURATION_SIZE) {
    putInt(0, CONFIGURATION_SIZE)
    putShort(CONFIGURATION_SDK_VERSION, RESOURCES_LOADER_SDK)
    put(CONFIGURATION_UI_MODE, UI_MODE_NIGHT_YES)
}

private fun stringPool(strings: List<String>): ByteArray {
    val encoded = strings.map { string ->
        val bytes = string.toByteArray()
        byteArrayOf(string.length.toByte(), bytes.size.toByte()) + bytes + 0
    }
    val offsets = encoded.runningFold(0) { offset, bytes -> offset + bytes.size }
    val paddedSize = (offsets.last() + Int.SIZE_BYTES - 1) / Int.SIZE_BYTES * Int.SIZE_BYTES
    val header = littleEndian(STRING_POOL_HEADER_SIZE - CHUNK_HEADER_SIZE) {
        putInt(strings.size)
        putInt(0)
        putInt(UTF8_STRINGS)
        putInt(if (strings.isEmpty()) 0 else STRING_POOL_HEADER_SIZE + strings.size * Int.SIZE_BYTES)
    }
    val body = littleEndian(strings.size * Int.SIZE_BYTES + paddedSize) {
        offsets.dropLast(1).forEach { putInt(it) }
        encoded.forEach { put(it) }
    }
    return chunk(STRING_POOL_CHUNK, header, body)
}

private fun chunk(type: Int, header: ByteArray, body: ByteArray): ByteArray {
    val headerSize = CHUNK_HEADER_SIZE + header.size
    return littleEndian(headerSize + body.size) {
        putShort(type.toShort())
        putShort(headerSize.toShort())
        putInt(headerSize + body.size)
        put(header)
        put(body)
    }
}

private fun littleEndian(size: Int, write: ByteBuffer.() -> Unit): ByteArray =
    ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN).apply(write).array()
