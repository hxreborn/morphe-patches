/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.layout.composer

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideModeAndModelButtonsPatch = patch(
    name = "Hide search mode and model buttons",
    description = "Hides the search mode switch and the model picker below the ask box. " +
        "Keeps the plus, microphone, voice mode and Send buttons.",
    default = false,
) {
    compatibleWith(AppCompatibilities.PERPLEXITY)

    execute {
        ModeToggleFingerprint.method.returnEarly()
        ModelSelectorFingerprint.method.returnEarly()
    }
}
