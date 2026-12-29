/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.videomp3converter.ads

import app.morphe.patcher.Fingerprint

internal object AdInitializationFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf("ad.block", "ad_priority", "ad.native_size"),
)

internal object ShowConsentFormFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("No available form can be built."),
)
