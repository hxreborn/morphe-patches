/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.opal.misc.premium

import app.morphe.patcher.Fingerprint

internal object BlockScreenCategoryToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("BlockScreenCategoryUiModel(id="),
)

internal object BlockScreenCategoryConstructorFingerprint : Fingerprint(
    classFingerprint = BlockScreenCategoryToStringFingerprint,
    name = "<init>",
)
