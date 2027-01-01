/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.font

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

internal object MenuFontFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(resourceLiteral(ResourceType.FONT, "geist_mono")),
)

internal object SliderFontFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(resourceLiteral(ResourceType.FONT, "geist_mono")),
)
