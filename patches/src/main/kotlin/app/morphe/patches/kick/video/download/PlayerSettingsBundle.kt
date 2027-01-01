/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.video.download

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.kick.misc.settings.PATCHES_ROW_LINK
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.hermes.FUNCTION_COUNT_OFFSET
import app.morphe.patches.shared.misc.hermes.FUNCTION_HEADER_LENGTH
import app.morphe.patches.shared.misc.hermes.HEADER_LENGTH
import app.morphe.patches.shared.misc.hermes.HermesStringTable
import app.morphe.patches.shared.misc.hermes.SHA1_LENGTH
import app.morphe.patches.shared.readInt
import app.morphe.patches.shared.writeInt
import app.morphe.util.byteArrayOf

internal const val SPEED_LABEL = "player.settings.modal.speed.title.message"
internal const val DOWNLOAD_LABEL = "stream.clipCreatorShare.download.title.message"
internal const val BIND_METHOD = "bind"

private const val FILE_LENGTH_OFFSET = 32
private const val FUNCTION_FLAGS_OFFSET = 11
private const val LARGE_HEADER_FLAG = 0x20
private const val FUNCTION_LENGTH_OFFSET = 12
private const val PLAYER_ID_STORE_OFFSET = 0x12

private const val SKIP_DISTANCE_OFFSET = 13
private const val ELEMENT_REGISTER_OFFSET = 14
private const val JSX_REGISTER_OFFSET = 16
private const val ITEM_REGISTER_OFFSET = 21
private const val PROPS_REGISTER_OFFSET = 27
private const val PROPS_SHAPE_OFFSET = 28
private const val LABEL_REGISTER_OFFSET = 37
private const val TRANSLATE_REGISTER_OFFSET = 42
private const val ON_PRESS_REGISTER_OFFSET = 50
private const val ENVIRONMENT_REGISTER_OFFSET = 51
private const val ON_PRESS_VALUE_OFFSET = 56
private const val RESULT_REGISTER_OFFSET = 59

private val hexBytes = HexFormat { bytes.byteSeparator = " " }

private fun Int.toShortHex() = toIntHex().take(5)

private fun Int.toIntHex() = ByteArray(Int.SIZE_BYTES).also { it.writeInt(0, this) }.toHexString(hexBytes)

private fun speedRow(labelId: Int) = MaskedPattern(
    "Playback speed row",
    """
        5A ?? ?? 00 90 ?? ?? ?? 19 ?? ?? ?? B3 34 ?? 44 ?? ?? ?? ?? 45 ?? ?? ?? ?? ??
        02 ?? ?? ?? ?? ?? ?? ?? ?? ?? 90 ?? ${labelId.toShortHex()} 6E ?? ?? 00 ?? 52 ?? ?? 00
        84 ?? ?? ?? ?? 52 ?? ?? 01 6F ?? ?? 00 ?? ??
    """,
)

internal fun addDownloadRow(bundle: ByteArray): ByteArray {
    val strings = HermesStringTable(bundle)
    val speedRow = speedRow(strings.idOf(SPEED_LABEL))
    val rowStart = speedRow.singleIn(bundle)
    val header = bundle.largeHeaderOfFunctionAt(rowStart)
    val functionStart = bundle.readInt(header)
    val functionEnd = functionStart + bundle.readInt(header + FUNCTION_LENGTH_OFFSET)
    val stock = bundle.copyOfRange(rowStart, rowStart + speedRow.size)

    fun register(offset: Int) = stock[offset].toHexString()
    val element = register(ELEMENT_REGISTER_OFFSET)
    val jsx = register(JSX_REGISTER_OFFSET)
    val item = register(ITEM_REGISTER_OFFSET)
    val props = register(PROPS_REGISTER_OFFSET)
    val propsShape = stock.copyOfRange(PROPS_SHAPE_OFFSET, PROPS_SHAPE_OFFSET + 8).toHexString(hexBytes)
    val speed = register(LABEL_REGISTER_OFFSET)
    val translate = register(TRANSLATE_REGISTER_OFFSET)
    val environment = register(ENVIRONMENT_REGISTER_OFFSET)
    val playerIdStore = MaskedPattern("Player id", "37 $environment 00 ??")
    val storeStart = functionStart + PLAYER_ID_STORE_OFFSET
    if (!playerIdStore.matchesAt(bundle, storeStart)) throw PatchException("No player id stored at $storeStart")
    val playerId = bundle[storeStart + playerIdStore.size - 1].toHexString()

    val downloadRow = byteArrayOf(
        """
            3B $environment $environment 01 90 $element ${strings.idOf(BIND_METHOD).toShortHex()}
            5D $element $environment $element 91 $props ${strings.idOf(PATCHES_ROW_LINK).toIntHex()}
            1E $props $props $playerId 6F $props $element $environment 00 $props
            02 $environment $propsShape 52 $environment $props 01
            90 $props ${strings.idOf(DOWNLOAD_LABEL).toShortHex()} 6E $props $translate 00 $props
            52 $environment $props 00 6F $environment $jsx 00 $item $environment
            09 $element 02 00 5A $element $speed 00 5A $element $environment 01
        """,
    )
    listOf(ON_PRESS_REGISTER_OFFSET, ON_PRESS_VALUE_OFFSET, RESULT_REGISTER_OFFSET)
        .forEach { stock[it] = stock[LABEL_REGISTER_OFFSET] }
    stock[SKIP_DISTANCE_OFFSET] = (stock[SKIP_DISTANCE_OFFSET] + downloadRow.size).toByte()

    val function = bundle.copyOfRange(functionStart, rowStart) + stock + downloadRow +
        bundle.copyOfRange(rowStart + speedRow.size, functionEnd)
    val footerStart = bundle.size - SHA1_LENGTH
    return bundle.copyOf(bundle.size + function.size).apply {
        function.copyInto(this, footerStart)
        writeInt(header, footerStart)
        writeInt(header + FUNCTION_LENGTH_OFFSET, function.size)
        writeInt(FILE_LENGTH_OFFSET, size)
    }
}

private fun ByteArray.largeHeaderOfFunctionAt(position: Int) = (0 until readInt(FUNCTION_COUNT_OFFSET)).asSequence()
    .map { HEADER_LENGTH + it * FUNCTION_HEADER_LENGTH }
    .filter { this[it + FUNCTION_FLAGS_OFFSET].toInt() and LARGE_HEADER_FLAG != 0 }
    .map(::readInt)
    .singleOrNull { position - readInt(it) in 0 until readInt(it + FUNCTION_LENGTH_OFFSET) }
    ?: throw PatchException("No single function holds the playback speed row")
