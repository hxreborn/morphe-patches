/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.etsy.ads

import app.morphe.patcher.Fingerprint

internal object SearchGridBoxFingerprint : Fingerprint(
    strings = listOf("Layout type not supported: "),
)

internal object SearchHeaderFingerprint : Fingerprint(
    parameters = listOf("I", "Lcom/etsy/android/ui/search/model/api/AdsTooltipApiModel;", "Ljava/util/List;"),
)
