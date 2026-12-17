/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.screenshot

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val preventScreenshotDetectionPatch = patch(
    name = "Prevent screenshot detection",
    description = "Stops chats and calls from reporting screenshots and screen recordings to the other person.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        listOf(
            RegisterCaptureCallbacksFingerprint,
            DispatchScreenshotFingerprint,
            RegisterCaptureObserverFingerprint,
            RegisterImageCaptureObserverFingerprint,
            RegisterCallCaptureObserverFingerprint,
        ).forEach { it.method.returnEarly() }
    }
}
