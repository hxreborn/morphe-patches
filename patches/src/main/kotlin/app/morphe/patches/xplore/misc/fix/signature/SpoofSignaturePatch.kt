/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.xplore.misc.fix.signature

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofSignature

private const val APPLICATION_CLASS = "Lcom/pairip/application/Application;"

internal val spoofSignaturePatch = patch {
    compatibleWith(AppCompatibilities.XPLORE)
    dependsOn(sharedSignatureExtensionPatch)

    execute {
        spoofSignature(APPLICATION_CLASS)
    }
}
