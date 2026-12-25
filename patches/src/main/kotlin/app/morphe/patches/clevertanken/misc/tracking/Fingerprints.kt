/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clevertanken.misc.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall

private const val NETCHECK_HELPER = "Lde/ncmq2/NCmqHelper;"
private const val PREFERENCES = "Lde/mobilesoftwareag/clevertanken/base/tools/PreferenceManager;"
private const val SIDE_MENU_PACKAGE = "Lde/mobilesoftwareag/clevertanken/composables/sidemenu"

internal object NetcheckPrepareFingerprint : Fingerprint(
    definingClass = NETCHECK_HELPER,
    name = "prepare",
    returnType = "V",
)

internal object NetcheckStartFingerprint : Fingerprint(
    definingClass = NETCHECK_HELPER,
    name = "start",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object FacebookActivateAppFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLogger;",
    name = "activateApp",
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
)

internal object WasAskedForNetcheckFingerprint : Fingerprint(
    definingClass = PREFERENCES,
    name = "getWasAskedForDSGVOAgreement",
    returnType = "Z",
)

internal object ParticipatesInNetcheckFingerprint : Fingerprint(
    definingClass = PREFERENCES,
    name = "isParticipateDetecon",
    returnType = "Z",
)

internal object ShouldShowConsentFingerprint : Fingerprint(
    definingClass = "Lde/mobilesoftwareag/clevertanken/base/tools/ConsentExtension;",
    name = "shouldShowConsentDialog",
    returnType = "Z",
)

internal object NetcheckToggleFingerprint : Fingerprint(
    definingClass = "$SIDE_MENU_PACKAGE/SideMenuInfoComposableKt;",
    name = "SideMenuInfoComposable",
    filters = listOf(
        fieldAccess(definingClass = "Lde/mobilesoftwareag/clevertanken/R\$string;", name = "Detecon_Opt_in_out"),
        methodCall(
            definingClass = "$SIDE_MENU_PACKAGE/SideMenuComponentsKt;",
            name = "SideMenuEntryListItem-cf5BqRc",
        ),
    ),
)
