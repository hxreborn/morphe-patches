/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.athan.misc.share

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val CREATE_CHOOSER =
    "Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;"

private val excludedPackages = listOf("Lapp/hxreborn/", "Landroidx/", "Lcom/google/", "Lcom/facebook/", "Lcom/adpushup/")

internal object CreateChooserFingerprint : Fingerprint(
    filters = listOf(methodCall(smali = CREATE_CHOOSER)),
    custom = { _, classDef -> excludedPackages.none { classDef.type.startsWith(it) } },
)
