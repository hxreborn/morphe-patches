/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.iiec.misc.fix.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object RepositoryPluginLaunchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Landroid/app/Activity;", "Landroid/content/DialogInterface\$OnClickListener;"),
    filters = listOf(
        newInstance("Landroid/content/Intent;"),
        string("ru.iiec.pydroid3.quickinstallrepo.DownloadActivity"),
        string("obb_version_code"),
        methodCall(definingClass = "Landroid/app/Activity;", name = "startActivity"),
    ),
)
