/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal object LegacyTabsConfigFingerprint : Fingerprint(
    filters = listOf(string("legacyTabsConfig")),
)

internal object HomeTabIdsFingerprint : Fingerprint(
    classFingerprint = LegacyTabsConfigFingerprint,
    returnType = "Ljava/util/List;",
)
