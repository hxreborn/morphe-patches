/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.airbrush.misc.fix.signature

import app.morphe.patcher.patch.patch
import app.morphe.patches.airbrush.misc.models.requireEditorModelsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofSignature

private const val APPLICATION_CLASS = "Lcom/magicv/airbrush/common/AirBrushApplication;"

internal val spoofSignaturePatch = patch {
    dependsOn(requireEditorModelsPatch, sharedSignatureExtensionPatch)
    compatibleWith(AppCompatibilities.AIRBRUSH)

    execute {
        spoofSignature(APPLICATION_CLASS)
    }
}
