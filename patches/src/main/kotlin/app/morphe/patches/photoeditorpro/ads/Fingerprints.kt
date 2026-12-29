/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.photoeditorpro.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private const val CONSENT_FORM = "Lcom/google/android/ump/ConsentForm;"

internal object ShowConsentFormFingerprint : Fingerprint(
    definingClass = "Lcom/camerasideas/collagemaker/activity/main/MainActivityB;",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(type = CONSENT_FORM, opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = CONSENT_FORM, name = "show"),
    ),
)
