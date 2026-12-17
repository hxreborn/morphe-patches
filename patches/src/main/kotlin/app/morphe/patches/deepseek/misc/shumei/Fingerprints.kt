/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object NotCollectGetterFingerprint : Fingerprint(
    definingClass = "Lcom/ishumei/smantifraud/SmAntiFraud\$SmOption;",
    name = "getNotCollect",
    parameters = emptyList(),
    returnType = "Ljava/util/Set;",
)

internal object SystemPropertyListFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/util/HashMap;",
    parameters = listOf("Z"),
    filters = listOf(
        string("android.os.SystemProperties"),
        string("ro.debuggable"),
        string("sys.usb.state"),
    ),
)
