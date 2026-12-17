/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.xplore.misc.pairip

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object NamedTaskFingerprint : Fingerprint(
    name = "doInBackground",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("[Ljava/lang/Object;"),
    custom = { _, classDef ->
        classDef.superclass == "Landroid/os/AsyncTask;" &&
            AccessFlags.ABSTRACT.isSet(classDef.accessFlags) &&
            classDef.fields.singleOrNull()?.type == "Ljava/lang/String;" &&
            classDef.methods.count {
                AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "V" && it.parameterTypes.isEmpty()
            } == 2
    },
)
