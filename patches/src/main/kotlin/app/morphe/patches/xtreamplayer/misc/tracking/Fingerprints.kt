/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.xtreamplayer.misc.tracking

import app.morphe.patcher.Fingerprint

internal object CommonLoggingFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("Failed to covert logging to UTF-8 byte array"),
)

internal object TranslationLoggingClassFingerprint : Fingerprint(
    isStatic = true,
    strings = listOf("Failed to covert logging to UTF-8 byte array"),
)

internal object TranslationLoggingFingerprint : Fingerprint(
    classFingerprint = TranslationLoggingClassFingerprint,
    returnType = "V",
    parameters = listOf("L"),
)
