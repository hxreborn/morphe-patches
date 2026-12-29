/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.blockit.misc.suitcases

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val HOME_ACTIVITY = "Lit/mirko/activities/HomeActivity;"
internal const val SETTINGS_ACTIVITY = "Lit/mirko/activities/SettingsActivity;"
internal const val SHARED_PREFERENCES = "Landroid/content/SharedPreferences;"
internal const val TOGGLE = "Lit/mirko/widget/SledSwitch;"

private const val ROUTINE_SUITCASE_KEY = "routine_bag_linked"
private const val MARGIN_PARAMS = "Landroid/view/ViewGroup\$MarginLayoutParams;"

internal val activeSuitcaseApps = listOf(
    fieldAccess(opcode = Opcode.IGET_OBJECT),
    methodCall(returnType = "Ljava/util/List;", parameters = emptyList(), location = MatchAfterWithin(1)),
    fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(1)),
    checkCast(SHARED_PREFERENCES, MatchAfterImmediately()),
    string("bag_six_owned", location = MatchAfterImmediately()),
    methodCall(definingClass = "Ljava/util/ArrayList;", name = "<init>", parameters = listOf("Ljava/util/Collection;")),
)

internal object AllowedAppFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("com.google.ar.lens"),
    filters = activeSuitcaseApps,
)

internal object BlockedAppRowFingerprint : Fingerprint(
    definingClass = HOME_ACTIVITY,
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("android.intent.action.DIAL"),
    filters = activeSuitcaseApps + listOf(
        fieldAccess(definingClass = HOME_ACTIVITY, type = "Z", opcode = Opcode.IPUT_BOOLEAN),
        fieldAccess(
            definingClass = HOME_ACTIVITY,
            type = "Z",
            opcode = Opcode.IPUT_BOOLEAN,
            location = MatchAfterImmediately(),
        ),
        methodCall(
            definingClass = HOME_ACTIVITY,
            returnType = "V",
            parameters = listOf("Z"),
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object RoutineSuitcaseCardFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY,
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = SETTINGS_ACTIVITY, opcode = Opcode.IGET_OBJECT),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        checkCast(SHARED_PREFERENCES, MatchAfterImmediately()),
        string(ROUTINE_SUITCASE_KEY, location = MatchAfterImmediately()),
        methodCall(definingClass = TOGGLE, returnType = "V", parameters = listOf("Z")),
        methodCall(definingClass = TOGGLE, returnType = "V", parameters = listOf("L")),
        methodCall(
            definingClass = SETTINGS_ACTIVITY,
            returnType = "V",
            parameters = listOf("Landroid/view/View;"),
            opcodes = listOf(Opcode.INVOKE_STATIC),
        ),
    ),
)

internal object SettingsCardGroupFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY,
    name = "onCreate",
    filters = listOf(
        methodCall(name = "<init>", returnType = "V", parameters = listOf("[Landroid/view/View;")),
    ),
)

internal object RoutineSuitcaseToggleFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Z"),
    filters = listOf(
        string(ROUTINE_SUITCASE_KEY),
        methodCall(definingClass = SETTINGS_ACTIVITY, returnType = "V", parameters = listOf("Z")),
    ),
)

internal object SettingsSpacingFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY,
    isStatic = true,
    returnType = "I",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        opcode(Opcode.INSTANCE_OF),
        fieldAccess(definingClass = MARGIN_PARAMS, name = "topMargin", opcode = Opcode.IGET),
        fieldAccess(definingClass = MARGIN_PARAMS, name = "bottomMargin", opcode = Opcode.IGET),
        opcode(Opcode.RETURN),
    ),
)
