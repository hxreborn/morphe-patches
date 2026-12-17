/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.toralabsapkextractor.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string

internal const val SETTINGS_ACTIVITY = "Lcom/toralabs/apkextractor/activities/SettingsActivity;"
private const val APPLICATION = "Lcom/toralabs/apkextractor/MyApplication;"
private const val VIEW = "Landroid/view/View;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val NIGHT_MODE_PREFERENCE = "mode"

internal object ThemeDialogFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY,
    name = "onClick",
    parameters = listOf(VIEW),
    filters = listOf(resourceLiteral(ResourceType.ID, "radio2")),
)

internal object SettingsCreateFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY,
    name = "onCreate",
    isStatic = false,
    parameters = listOf(BUNDLE),
)

internal object ThemeChoiceFingerprint : Fingerprint(
    name = "onClick",
    parameters = listOf(VIEW),
    filters = listOf(
        string(NIGHT_MODE_PREFERENCE),
        methodCall(definingClass = "Landroid/app/Activity;", name = "recreate"),
    ),
)

internal object StartupNightModeFingerprint : Fingerprint(
    definingClass = APPLICATION,
    name = "onCreate",
    strings = listOf(NIGHT_MODE_PREFERENCE),
)
