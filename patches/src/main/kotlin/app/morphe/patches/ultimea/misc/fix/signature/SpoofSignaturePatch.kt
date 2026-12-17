/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimea.misc.fix.signature

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.SPOOF_SIGNATURE_CLASS
import app.morphe.patches.shared.misc.signature.spoofSignature
import org.w3c.dom.Element
import app.morphe.patches.shared.misc.extension.sharedActivityCallbacksAdapterExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch
import app.morphe.patches.shared.misc.extension.ultimeaSettingsExtensionPatch

private const val APPLICATION_NAME = "app.hxreborn.extension.ultimea.settings.UltimeaApplication"
private const val APPLICATION_CLASS = "Lapp/hxreborn/extension/ultimea/settings/UltimeaApplication;"

internal val spoofSignaturePatch = patch {
    dependsOn(sharedActivityCallbacksAdapterExtensionPatch, sharedSignatureExtensionPatch, ultimeaSettingsExtensionPatch)
    compatibleWith(AppCompatibilities.ULTIMEA)
    dependsOn(patch {
        execute {
            document("AndroidManifest.xml").use { document ->
                val application = document.getElementsByTagName("application").item(0) as Element
                if (application.getAttribute("android:name") != "android.app.Application") {
                    throw PatchException("Expected the framework application in ULTIMEA")
                }
                application.setAttribute("android:name", APPLICATION_NAME)
            }
        }
    })
    execute {
        spoofSignature(APPLICATION_CLASS)
        mutableClassDefBy(APPLICATION_CLASS).methods.single { it.name == "<init>" }.replaceInstruction(
            0,
            "invoke-direct { p0 }, $SPOOF_SIGNATURE_CLASS-><init>()V",
        )
    }
}
