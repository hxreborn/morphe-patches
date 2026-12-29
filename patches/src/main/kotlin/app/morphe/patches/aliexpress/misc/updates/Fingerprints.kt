/*
 * Copyright (C) 2026 Quantro100
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from Quantro100/Morphe-patches:
 * https://github.com/Quantro100/Morphe-patches/commit/f384d233384d2bc3d63d9f5011507f774d586b6f
 * Commit f384d233384d2bc3d63d9f5011507f774d586b6f (2026-06-02),
 * patches/src/main/kotlin/app/morphe/patches/aliexpress/updates/DisableForcedUpdatesPatch.kt
 */
package app.morphe.patches.aliexpress.misc.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

internal object UpdateDialogFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = "Lcom/aliexpress/module/update/service/pojo/UpdateInfoResult;",
            name = "newVersionInfo",
            opcode = Opcode.IGET_OBJECT,
        ),
        resourceLiteral(ResourceType.ID, "update_dialog_content_layout"),
    ),
)
