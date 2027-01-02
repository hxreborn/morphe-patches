/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.clone

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patches.bereal.misc.fix.signature.PackageCertificateHashFingerprint
import app.morphe.patches.bereal.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.filterRegisterAfter
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.clone.cloneOptions
import app.morphe.patches.shared.misc.clone.renameCloneManifest
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.signature.spoofPackageHeader

private const val DEEP_LINK_SCHEME_STRING = "deeplink_internal_scheme"

private val APP_LABELS = setOf("BeReal.", "@string/app_name")

@Suppress("unused")
val cloneAppPatch: Patch = patch(
    name = "Clone app",
    description = "Installs BeReal as a separate app alongside the original, with its own account. " +
        "Sign in by email, with an address already linked to your account. " +
        "Each copy needs a different package name.",
    default = false,
) {
    compatibleWith(AppCompatibilities.BEREAL)
    availability(requireStandardInstall)
    dependsOn(settingsPatch, spoofSignaturePatch)

    val clone = cloneOptions(AppCompatibilities.BEREAL)

    execute {
        markFeaturePatched("${BEREAL_EXTENSION_PACKAGE}clone/CloneApp;", cloneAppPatch)

        document("AndroidManifest.xml").use { it.renameCloneManifest(clone, APP_LABELS) }
        resourceXml("res/values/strings.xml").use { it.resource(DEEP_LINK_SCHEME_STRING).text = clone.clonePackageName }

        PackageCertificateHashFingerprint.method.addInstruction(0, "const-string p1, \"${clone.originalPackageName}\"")

        spoofPackageHeader(clone.originalPackageName)

        RecaptchaRequestPackageNameFingerprint.matchAll(RECAPTCHA_REQUEST_BUILDERS..RECAPTCHA_REQUEST_BUILDERS).forEach { match ->
            match.method.filterRegisterAfter(match.instructionMatches.last().index) { register ->
                "const-string v$register, \"${clone.originalPackageName}\""
            }
        }
    }
}
