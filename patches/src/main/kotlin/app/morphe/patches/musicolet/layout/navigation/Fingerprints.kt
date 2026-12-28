/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.musicolet.layout.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val TAB_ORDER_KEY = "IA_TABO"
private const val MUSIC_ACTIVITY_CLASS = "Lin/krosbits/musicolet/MusicActivity;"
private const val TAB_LAYOUT_CLASS = "Lcom/google/android/material/tabs/TabLayout;"
internal const val RECYCLER_VIEW_CLASS = "Landroidx/recyclerview/widget/RecyclerView;"
internal const val ARRAY_LIST_CLASS = "Ljava/util/ArrayList;"

internal object TabBarFingerprint : Fingerprint(
    definingClass = MUSIC_ACTIVITY_CLASS,
    isStatic = false,
    returnType = "V",
    filters = listOf(
        string(TAB_ORDER_KEY),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getString"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = TAB_LAYOUT_CLASS, name = "setTabIconTint"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = MUSIC_ACTIVITY_CLASS, location = MatchAfterImmediately()),
    ),
)

internal object TabViewFingerprint : Fingerprint(
    superclass = "Landroid/widget/LinearLayout;",
    name = "performClick",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = TAB_LAYOUT_CLASS),
    ),
)

internal object PageOffsetsFingerprint : Fingerprint(
    superclass = "Landroid/view/ViewGroup;",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        opcode(Opcode.ADD_FLOAT_2ADDR),
        opcode(Opcode.SUB_FLOAT_2ADDR, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IPUT, type = "F", location = MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IPUT, type = "F", location = MatchAfterImmediately()),
    ),
)

internal object PageByKeyboardFingerprint : Fingerprint(
    classFingerprint = PageOffsetsFingerprint,
    isStatic = false,
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/SoundEffectConstants;", name = "getContantForFocusDirection"),
    ),
)

internal object ArrangeTabsDialogFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Lin/krosbits/musicolet/SettingsActivity;"),
    filters = listOf(string(TAB_ORDER_KEY)),
)

internal object MoveTabRowFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(RECYCLER_VIEW_CLASS, "L", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = ARRAY_LIST_CLASS),
        opcode(Opcode.IF_EQZ),
        opcode(Opcode.IF_EQ, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        opcode(Opcode.IF_NE, MatchAfterImmediately()),
        opcode(Opcode.GOTO, MatchAfterImmediately()),
        resourceLiteral(ResourceType.STRING, "playlist_tab_cant_be_hidden"),
    ),
)

internal object DropTabRowFingerprint : Fingerprint(
    classFingerprint = MoveTabRowFingerprint,
    isStatic = false,
    returnType = "V",
    parameters = listOf(RECYCLER_VIEW_CLASS, "L"),
    filters = listOf(
        opcode(Opcode.PACKED_SWITCH),
        opcode(Opcode.INVOKE_SUPER, MatchAfterImmediately()),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately()),
    ),
)

internal fun tabRowTypeFingerprint(tabs: FieldReference, enabledCount: FieldReference) = Fingerprint(
    returnType = "I",
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(enabledCount, Opcode.IGET),
        fieldAccess(tabs, Opcode.IGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Integer;", name = "intValue"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        opcode(Opcode.IF_NE, MatchAfterImmediately()),
    ),
)
