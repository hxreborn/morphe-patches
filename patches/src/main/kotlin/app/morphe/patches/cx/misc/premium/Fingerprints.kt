/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.cx.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

internal object LicenseHolderFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        fieldAccess(
            "Lcom/alphainventor/filemanager/license/datatypes/ProductCatalogImpl;" +
                "->CATEGORY_PREMIUM_BASIC:Ljava/lang/String;",
            Opcode.SGET_OBJECT,
        ),
    ),
)
