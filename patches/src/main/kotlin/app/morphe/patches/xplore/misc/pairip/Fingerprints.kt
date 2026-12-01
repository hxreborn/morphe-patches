/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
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
