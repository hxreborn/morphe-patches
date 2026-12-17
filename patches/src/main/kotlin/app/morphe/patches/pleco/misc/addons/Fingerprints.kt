/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.pleco.misc.addons

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal object PurchaseOwnedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("L", "I"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/pleco/chinesesystem/plecoengine/plecoengineJNI;",
            name = "el",
            parameters = listOf("J", "I"),
            returnType = "Z",
        ),
    ),
)
