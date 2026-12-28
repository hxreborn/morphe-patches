/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.video.quality

import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.util.byteArrayOf

private const val STRING_ID_LENGTH = 2
private val spacedHex = HexFormat { bytes.byteSeparator = " " }

private val setDefaultMaxResolution = MaskedPattern(
    "setDefaultMaxResolution",
    """
        34 03 00 3B 04 03 01 93 00 6C 04 04 00 45 05 04 00 ?? ?? B1 05 05 76 00 45 09 05 01 ?? ?? 94 01
        16 02 09 01 93 04 B1 20 02 44 08 09 02 ?? 02 07 ?? ?? ?? ?? ?? ?? ?? ?? 34 06 02 84 06 06 ?? ??
        6F 04 08 09 06 07 16 02 04 01 93 06 B1 08 02 44 06 04 03 ?? B3 14 06 16 01 04 01 93 06 B1 08 01
        44 06 04 04 ?? B1 05 06 76 00 4B 05 04 00 ?? ??
    """,
)
private const val WIDTH_NULL_CHECK_OFFSET = 87
private const val MAX_RESOLUTION_ID_OFFSET = 110
private val clearMaxResolution = byteArrayOf("4B 05 01 00")
private val skipWidthNullCheck = byteArrayOf("10 06 04")

private val setUserSelectedMaxResolution = MaskedPattern(
    "setUserSelectedMaxResolution",
    """
        34 01 00 3B 02 01 01 93 00 6C 03 02 00 45 02 03 00 ?? ?? 45 04 03 01 ?? ?? B1 05 02 76 00 89 03 01
        B3 13 03 44 05 03 02 ?? B3 0B 05 44 05 03 03 ?? B1 09 05 6C 04 04 00 AF 08 4B 02 03 00 ?? ??
    """,
)
private const val SET_DEFAULT_ID_OFFSET = 23

private const val SELECTOR_ID_OFFSET = 7
private const val SET_USER_SELECTED_ID_OFFSET = 15

private val sourceLoadListener = MaskedPattern(
    "sourceLoad listener",
    """
        34 02 00 3B 03 02 ?? 95 00 93 01 6E 03 03 01 00 3B 03 02 ?? 6E 03 03 01 00 3B 03 02 ?? 45 04 03 00
        ?? ?? 94 00 16 00 04 00 93 03 B1 08 00 44 03 04 01 ?? B1 0B 03 3B 02 02 ?? 6C 02 02 01 76 01
    """,
)
private const val HEIGHT_CHECK_OFFSET = 51
private const val LOAD_SETTER_OFFSET = 54
private const val LOAD_SETTER_LENGTH = 4
private val callSetterWithMaxResolution = byteArrayOf("6E 02 02 01 04 76 01 76 01")

internal fun restoreQualityOnSourceLoad(bundle: ByteArray) {
    val setDefault = setDefaultMaxResolution.singleIn(bundle)
    val setUserSelected = setUserSelectedMaxResolution.singleIn(bundle)
    val listener = sourceLoadListener.singleIn(bundle)

    val setDefaultId = bundle.stringId(setUserSelected + SET_DEFAULT_ID_OFFSET).toHexString(spacedHex)
    val selector = MaskedPattern("setDefaultMaxResolution selector", "89 00 01 45 00 00 00 $setDefaultId 76 00")
        .singleIn(bundle)
    val setters = MaskedPattern("quality setters", "56 01 03 ?? $setDefaultId 84 03 02 ?? ?? 56 01 03 ?? ?? ??")
        .singleIn(bundle)

    val clearBeforeDefault = clearMaxResolution +
        bundle.stringId(setDefault + MAX_RESOLUTION_ID_OFFSET) +
        skipWidthNullCheck
    val loadSetter = listener + LOAD_SETTER_OFFSET
    val passMaxResolutionToSetter =
        bundle.copyOfRange(loadSetter, loadSetter + LOAD_SETTER_LENGTH) + callSetterWithMaxResolution

    clearBeforeDefault.copyInto(bundle, setDefault + WIDTH_NULL_CHECK_OFFSET)
    bundle.stringId(setters + SET_USER_SELECTED_ID_OFFSET).copyInto(bundle, selector + SELECTOR_ID_OFFSET)
    passMaxResolutionToSetter.copyInto(bundle, listener + HEIGHT_CHECK_OFFSET)
}

private fun ByteArray.stringId(offset: Int) = copyOfRange(offset, offset + STRING_ID_LENGTH)
