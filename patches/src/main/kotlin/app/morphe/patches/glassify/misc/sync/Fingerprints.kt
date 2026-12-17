/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.glassify.misc.sync

import app.morphe.patcher.Fingerprint

internal const val LAYOUT_SYNC_ATTESTED_KEY = "layout_sync_v3"

internal object LayoutSyncAttestedWriterFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("appcheck_throttle_prefs", LAYOUT_SYNC_ATTESTED_KEY, "getAppCheckToken(...)"),
)

internal object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/mahmoudzadah/glassifywidgets/AppClass;",
    name = "onCreate",
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
)
