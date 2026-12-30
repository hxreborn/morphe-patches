/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.etsy.layout.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object YouTabEnabledFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        name = "<clinit>",
        strings = listOf("isYouBottomNavRaw()Z", "getYouScreenV4VariantRaw()Ljava/lang/String;"),
    ),
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)

internal object OlderYouPageSettingsFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("isYouBottomNavRaw()Z", "getUseImprovedHelpSupport()Z"),
)

internal object YouPageOpensInTabFingerprint : Fingerprint(
    classFingerprint = OlderYouPageSettingsFingerprint,
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lcom/etsy/android/lib/core/", parameters = emptyList(), returnType = "Z"),
    ),
)
