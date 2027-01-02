/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.smartvoicerecorder.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patches.smartvoicerecorder.shared.AdFreeEntitlementFingerprint
import com.android.tools.smali.dexlib2.Opcode

internal object ShowsAdsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = { AdFreeEntitlementFingerprint.classDef.type }, opcode = Opcode.SGET_OBJECT),
    ),
)

internal object AdSlotsEnabledFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.BOOL, "ads_enabled"),
        methodCall(smali = "Landroid/content/res/Resources;->getBoolean(I)Z", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)
