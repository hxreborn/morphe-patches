/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches

import app.morphe.patcher.patch.Patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import kotlin.test.Test
import kotlin.test.assertEquals

internal class FirebaseCertificateTest {
    private val appsWhoseFirebaseKeyNeedsStockCertificate = listOf(
        AppCompatibilities.ALBO,
        AppCompatibilities.ATHAN,
        AppCompatibilities.AUDIOMACK,
        AppCompatibilities.BEREAL,
        AppCompatibilities.BETTERSLEEP,
        AppCompatibilities.CHIPOLO,
        AppCompatibilities.CHOLLOMETRO,
        AppCompatibilities.CLASSDOJO,
        AppCompatibilities.CLEVER_TANKEN,
        AppCompatibilities.CODDY,
        AppCompatibilities.CONCEPTS,
        AppCompatibilities.DEALABS,
        AppCompatibilities.DUOLINGO,
        AppCompatibilities.EXIFTOOL,
        AppCompatibilities.HOTUKDEALS,
        AppCompatibilities.LED_BLINKER,
        AppCompatibilities.MYDEALZ,
        AppCompatibilities.NEXTDOOR,
        AppCompatibilities.PATREON,
        AppCompatibilities.PHOTO_EDITOR_PRO,
        AppCompatibilities.POE,
        AppCompatibilities.PROTON_MAIL,
        AppCompatibilities.RAINDROP,
        AppCompatibilities.ULTIMATE_GUITAR,
        AppCompatibilities.U_DICTIONARY,
        AppCompatibilities.XPLORE,
        AppCompatibilities.YUKA,
    ).map { it.packageName }

    private val appsWhoseSpoofSignaturePatchOffersPush = listOf(
        AppCompatibilities.IMO,
        AppCompatibilities.IMO_HD,
        AppCompatibilities.TRADINGVIEW,
        AppCompatibilities.VIBER,
    ).map { it.packageName }

    private val certificatePatches = BundlePatches.declared
        .filter { it.source.endsWith("/SpoofSignaturePatch.kt") }
        .map { it.patch }
        .toSet() + spoofCertificateHeaderPatch

    private val namedPatches = BundlePatches.declared.map { it.patch }.filter { it.name != null }.distinct()

    @Test
    fun `every patch sends the stock certificate to a Firebase key that needs it`() {
        val patchesWithoutCertificate = appsWhoseFirebaseKeyNeedsStockCertificate.associateWith { packageName ->
            patchesFor(packageName).filterNot { it.sendsStockCertificate() }.map { it.name }
        }.filterValues { it.isNotEmpty() }

        assertEquals(emptyMap(), patchesWithoutCertificate)
    }

    @Test
    fun `apps left out of the certificate check offer push in their Spoof signature description`() {
        val appsWithoutOffer = appsWhoseSpoofSignaturePatchOffersPush.filterNot { packageName ->
            patchesFor(packageName).any { it.name == "Spoof signature" && it.description.orEmpty().contains("push") }
        }

        assertEquals(emptyList(), appsWithoutOffer)
    }

    private fun patchesFor(packageName: String?) = namedPatches.filter { patch ->
        patch.compatibility.orEmpty().any { it.packageName == packageName }
    }

    private fun Patch.sendsStockCertificate(): Boolean =
        this in certificatePatches || dependencies.any { it.sendsStockCertificate() }
}
