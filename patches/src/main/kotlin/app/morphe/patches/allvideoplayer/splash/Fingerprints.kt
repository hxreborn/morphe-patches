/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.allvideoplayer.splash

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patches.allvideoplayer.offline.StartNextActivityFingerprint

internal object SplashDelayFingerprint : Fingerprint(
    classFingerprint = StartNextActivityFingerprint,
    name = "<init>",
    filters = listOf(literal(10000)),
)
