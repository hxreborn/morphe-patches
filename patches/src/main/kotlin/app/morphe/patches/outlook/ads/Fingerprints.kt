/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal object AdsEligibilityCheckFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(name = "<init>", parameters = emptyList(), returnType = "V", opcode = Opcode.INVOKE_DIRECT),
        fieldAccess(
            definingClass = "Lcom/microsoft/office/outlook/feature/FeatureManager\$Feature;",
            name = "NATIVE_ADS_MAIN",
            opcode = Opcode.SGET_OBJECT,
        ),
        methodCall(
            definingClass = "Lcom/microsoft/office/outlook/feature/FeatureSnapshot;",
            name = "isFeatureOn",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object AccountOfferCheckFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/office/outlook/iap/IAPChecker;",
    name = "isM365UpsellInAccountInfoAllowed",
    isStatic = false,
    returnType = "Z",
    parameters = listOf("Lcom/microsoft/office/outlook/olmcore/model/interfaces/accounts/OMAccount;"),
)

internal object SettingsOfferCheckFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/office/outlook/ui/settings/hosts/UpsellCardHost;",
    name = "shouldShowUpsellBanner",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)
