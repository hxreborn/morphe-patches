/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.what3words.misc.map

import app.morphe.patcher.Fingerprint

internal object GetMapTypeFingerprint : Fingerprint(
    definingClass = "Lcom/what3words/preferences/AppPrefsManager;",
    name = "getMapType",
    returnType = "I",
    parameters = emptyList(),
)
