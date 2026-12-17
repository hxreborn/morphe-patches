/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shahid.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shahid.shared.PlayoutMediaToStringFingerprint
import app.morphe.patches.shahid.shared.PlayoutToStringFingerprint
import app.morphe.patches.shahid.shared.fieldGetterFingerprint

internal val PlayoutAdvertisementsFingerprint = fieldGetterFingerprint(PlayoutToStringFingerprint, "advertisements")

internal val PlayoutNativeAdvertisementsFingerprint =
    fieldGetterFingerprint(PlayoutToStringFingerprint, "nativeAdvertisements")

internal val PlayoutMediaSsaiFingerprint = fieldGetterFingerprint(PlayoutMediaToStringFingerprint, "ssai")

internal object AdLoaderLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("Failed to load ad."),
)
