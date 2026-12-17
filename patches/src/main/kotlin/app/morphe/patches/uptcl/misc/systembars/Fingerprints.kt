/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.uptcl.misc.systembars

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

internal object AppThemeFingerprint : Fingerprint(
    filters = listOf(
        string("work.space.superapp.presentation.base.BaseActivity.CleanArchitectureTheme (", StringComparisonType.STARTS_WITH),
    ),
)

internal object BaseActivityOnCreateFingerprint : Fingerprint(
    classFingerprint = AppThemeFingerprint,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)
