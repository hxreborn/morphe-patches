/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.guest

private const val HUMAN_VERIFICATION_KEYS_CLASS =
    "Lapp/hxreborn/extension/protonvpn/guest/verification/TvHumanVerificationKeys;"

internal fun moveTvPuzzlePieceWithArrowKeys() =
    ProtonDialogFingerprint.classDef.addKeyEventHandler(HUMAN_VERIFICATION_KEYS_CLASS, "Landroid/app/Dialog;")
