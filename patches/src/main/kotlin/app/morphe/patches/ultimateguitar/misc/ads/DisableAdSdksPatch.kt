/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimateguitar.misc.ads

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.removeMobileAdsInitProviderPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.ultimateguitar.misc.pairip.restoreVirtualizedMethodsPatch
import app.morphe.util.asSequence
import app.morphe.util.removeFromParent
import org.w3c.dom.Element

private val AD_NETWORK_PROVIDERS = listOf(
    "com.applovin.sdk.AppLovinInitProvider",
    "com.vungle.ads.VungleProvider",
    "com.facebook.ads.AudienceNetworkContentProvider",
)

private const val UNITY_ADS_INITIALIZER = "com.unity3d.services.core.configuration.AdsSdkInitializer"

@Suppress("unused")
val disableAdSdksPatch = patch(
    name = "Disable ad SDKs",
    description = "Stops AdMob, AppLovin, Unity Ads, Vungle and Facebook Audience Network from starting with the app.",
) {
    compatibleWith(AppCompatibilities.ULTIMATE_GUITAR)
    dependsOn(
        restoreVirtualizedMethodsPatch,
        removePairipProtectionPatch,
        removeMobileAdsInitProviderPatch,
        spoofCertificateHeaderPatch,
    )

    execute {
        document("AndroidManifest.xml").use { document ->
            fun elements(tag: String) = document.getElementsByTagName(tag).asSequence().filterIsInstance<Element>().toList()

            val providers = elements("provider")
            AD_NETWORK_PROVIDERS.forEach { name ->
                providers.singleOrNull { it.getAttribute("android:name") == name }?.removeFromParent()
                    ?: throw PatchException("Expected exactly one $name in the manifest")
            }
            elements("meta-data").singleOrNull { it.getAttribute("android:name") == UNITY_ADS_INITIALIZER }?.removeFromParent()
                ?: throw PatchException("Expected exactly one $UNITY_ADS_INITIALIZER in the manifest")
        }

        MobileAdsInitializeFingerprint.match().let { match ->
            match.method.removeInstruction(match.instructionMatches.single().index)
        }
    }
}
