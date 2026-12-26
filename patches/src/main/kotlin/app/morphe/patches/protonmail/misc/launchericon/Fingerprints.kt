/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.launchericon

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val PACKAGE_MANAGER = "Landroid/content/pm/PackageManager;"

internal val currentIconSwitch = methodCall(definingClass = PACKAGE_MANAGER, name = "setComponentEnabledSetting")
internal val desiredIconSwitch = methodCall(definingClass = PACKAGE_MANAGER, name = "setComponentEnabledSetting")

internal object SetNewAppIconFingerprint : Fingerprint(
    filters = listOf(
        string("desiredAppIcon"),
        methodCall(definingClass = "Landroid/app/NotificationManager;", name = "cancelAll"),
        currentIconSwitch,
        desiredIconSwitch,
    ),
)

internal val cachedLaunchIntentRead = fieldAccess(type = "Landroid/content/Intent;", opcode = Opcode.IGET_OBJECT)

internal object CachedLaunchIntentFingerprint : Fingerprint(
    filters = listOf(
        cachedLaunchIntentRead,
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        methodCall(
            definingClass = PACKAGE_MANAGER,
            name = "getLaunchIntentForPackage",
            location = MatchAfterWithin(5),
        ),
    ),
)
