/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.literal

private const val OPAQUE_ALPHA = 0xFF000000L
private const val SCRIM_ALPHA = 0xB3000000L
private const val COMPOSE_COLOR_SHIFT = 32
private const val SUNKEN = 0x101216L

internal const val BACKGROUND = 0x15171BL
internal const val TINT = 0xDBDEE3L

private const val SCRIM = SCRIM_ALPHA or BACKGROUND

internal val backgroundColors = listOf(OPAQUE_ALPHA or BACKGROUND, SCRIM, OPAQUE_ALPHA or SUNKEN)
internal val tintColors = listOf(0x08L, 0x09L, 0x0FL, 0x12L, 0x1BL, 0x24L, 0x33L).map { (it shl 24) or TINT }

internal fun Long.toComposeColor() = this shl COMPOSE_COLOR_SHIFT

internal object DarkColorSchemeFingerprint : Fingerprint(
    filters = listOf(anyInstruction(literal(SCRIM), literal(SCRIM.toComposeColor()))),
)
