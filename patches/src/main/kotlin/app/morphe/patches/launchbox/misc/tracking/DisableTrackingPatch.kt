/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.launchbox.misc.tracking

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.dotnet.RETURN_VOID
import app.morphe.patches.shared.misc.dotnet.editManagedAssembly
import app.morphe.patches.shared.misc.dotnet.returnStaticField

private const val SENTRY_ASSEMBLY = "Sentry.dll"
private const val SENTRY_NAMESPACE = "Sentry"
private const val SENTRY_OPTIONS_TYPE = "SentryOptions"
private const val DSN_GETTER = "get_Dsn"

private const val APP_CENTER_ASSEMBLY = "Microsoft.AppCenter.dll"
private const val APP_CENTER_NAMESPACE = "Microsoft.AppCenter"
private const val APP_CENTER_TYPE = "AppCenter"
private const val START_METHOD = "Start"
private const val START_WITH_SECRET_PARAMETERS = 2

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Sentry and App Center from sending crash reports, usage events and performance traces.",
) {
    compatibleWith(AppCompatibilities.LAUNCHBOX)

    execute {
        editManagedAssembly(SENTRY_ASSEMBLY) {
            val emptyString = fieldReferenceToken("System", "String", "Empty")
            replaceMethodBody(SENTRY_NAMESPACE, SENTRY_OPTIONS_TYPE, DSN_GETTER, returnStaticField(emptyString))
        }
        editManagedAssembly(APP_CENTER_ASSEMBLY) {
            replaceMethodBody(
                APP_CENTER_NAMESPACE,
                APP_CENTER_TYPE,
                START_METHOD,
                RETURN_VOID,
                START_WITH_SECRET_PARAMETERS,
            )
        }
    }
}
