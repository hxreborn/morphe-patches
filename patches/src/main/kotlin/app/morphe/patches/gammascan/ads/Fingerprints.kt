/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gammascan.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val ADD_ROW_WINDOW = 12

internal object BannerAdCreationFingerprint : Fingerprint(
    filters = listOf(
        opcode(Opcode.NEW_INSTANCE),
        resourceLiteral(ResourceType.STRING, "key_banner", location = MatchAfterImmediately()),
    ),
)

internal fun bannerAdLoadFingerprint(bannerAdType: String) = Fingerprint(
    definingClass = bannerAdType,
    returnType = "V",
    parameters = listOf("Z"),
)

internal object NativeAdLoadFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("load_native_ads")),
)

internal object RemoveAdsRowFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "remove_ads"),
        methodCall(
            definingClass = "Ljava/util/ArrayList;",
            name = "add",
            location = MatchAfterWithin(ADD_ROW_WINDOW),
        ),
    ),
)

private object CanRequestAdsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("is_pub_misconfigured", "consent_status"),
)

internal object ShowConsentFormFingerprint : Fingerprint(
    classFingerprint = CanRequestAdsFingerprint,
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Z", "L"),
    isStatic = false,
)
