/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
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
