/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal

private const val OPAQUE = 0xff000000L
private const val SCRIM = 0xcc000000L
private const val CARD_TINT = 0x66000000L
private const val DARK_PAGE_RGB = 0x131f22L
private const val DARK_CARD_RGB = 0x202f36L
private const val DARK_BORDER_RGB = 0x37464fL
private const val DARK_INACTIVE_RGB = 0x52656dL
private const val DAY_PAGE_ARGB = 0xfffffffdL
private const val PALETTE_NEXT_COLOR_WINDOW = 6
private const val PAGE_PAIR_WINDOW = 3

internal object DarkPaletteFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        literal(OPAQUE or DARK_PAGE_RGB),
        literal(OPAQUE or DARK_CARD_RGB, location = MatchAfterWithin(PALETTE_NEXT_COLOR_WINDOW)),
        literal(OPAQUE or DARK_BORDER_RGB, location = MatchAfterWithin(PALETTE_NEXT_COLOR_WINDOW)),
        literal(OPAQUE or DARK_INACTIVE_RGB, location = MatchAfterWithin(PALETTE_NEXT_COLOR_WINDOW)),
    ),
)

internal object DarkScrimFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        literal(SCRIM or DARK_PAGE_RGB),
        literal(CARD_TINT or DARK_CARD_RGB, location = MatchAfterWithin(PALETTE_NEXT_COLOR_WINDOW)),
    ),
)

internal object DarkOrLightPageFingerprint : Fingerprint(
    filters = listOf(
        literal((OPAQUE or DARK_PAGE_RGB).toInt()),
        literal(DAY_PAGE_ARGB.toInt(), location = MatchAfterWithin(PAGE_PAIR_WINDOW)),
    ),
)
