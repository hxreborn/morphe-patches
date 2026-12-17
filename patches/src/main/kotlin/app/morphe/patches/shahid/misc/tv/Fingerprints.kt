/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shahid.misc.tv

import app.morphe.patcher.Fingerprint

internal object SubscriptionsPageIntentFingerprint : Fingerprint(
    returnType = "Landroid/content/Intent;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("https://play.google.com/store/account/subscriptions?package="),
)

internal object TelevisionDeviceCheckFingerprint : Fingerprint(
    classFingerprint = SubscriptionsPageIntentFingerprint,
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("uimode"),
    isStatic = true,
)
