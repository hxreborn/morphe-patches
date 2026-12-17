/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchBeforeAnywhere
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val STOCK_MINIMUM_HOME_TAB_COUNT = 3L

internal object BuildHomeTabsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/util/ArrayList;", "I", "L"),
            returnType = "Z",
        ),
        string("Home tabs count("),
    ),
)

internal fun homeTabCountRangeFingerprint(tabBuilderType: String) = Fingerprint(
    definingClass = tabBuilderType,
    name = "<clinit>",
    filters = listOf(
        literal(STOCK_MINIMUM_HOME_TAB_COUNT),
        methodCall(definingClass = "Lkotlin/ranges/IntRange;", name = "<init>", parameters = listOf("I", "I")),
    ),
)

internal object InflateHomeTabsFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "view_bottom_navigation_item"),
        literal(STOCK_MINIMUM_HOME_TAB_COUNT, location = MatchBeforeAnywhere()),
        opcode(Opcode.IF_GT, location = MatchAfterImmediately()),
    ),
)

private const val BOTTOM_NAVIGATION_VIEW = "Lcom/viber/voip/ui/bottomnavigation/BottomNavigationView;"

internal object HomeActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/viber/voip/HomeActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(resourceLiteral(ResourceType.LAYOUT, "activity_home")),
)

internal object BindHomeTabsFingerprint : Fingerprint(
    definingClass = BOTTOM_NAVIGATION_VIEW,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/util/ArrayList;", "L"),
)

internal object BottomNavigationMeasureFingerprint : Fingerprint(
    definingClass = BOTTOM_NAVIGATION_VIEW,
    name = "onMeasure",
    returnType = "V",
    parameters = listOf("I", "I"),
)

internal object BottomNavigationItemActiveFingerprint : Fingerprint(
    definingClass = "Lcom/viber/voip/ui/bottomnavigation/BottomNavigationItemView;",
    name = "setActive",
    returnType = "V",
    parameters = listOf("Z"),
)
