/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.layout.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val MAIN_ACTIVITY = "Lcom/alibaba/aliexpresshd/home/ui/MainActivity;"
private const val WINDOW_INSETS = "Landroidx/core/view/WindowInsetsCompat;"
internal const val BOTTOM_NAVIGATION_VIEW = "Lcom/alibaba/aliexpresshd/home/manager/AEBottomNavigationView;"
internal const val NAVIGATION_BAR_VIEW = "Lcom/aliexpress/global/arch/material/enhanced/navigation/NavigationBarView;"

private val contentBottomMargin = fieldAccess(
    definingClass = "Landroid/widget/FrameLayout\$LayoutParams;",
    name = "bottomMargin",
    opcode = Opcode.IPUT,
)

internal object MainLayoutFingerprint : Fingerprint(
    definingClass = "Lcom/alibaba/aliexpresshd/home/ui/view/ActivityTabMainNew;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "bottom_container"),
        newInstance(BOTTOM_NAVIGATION_VIEW),
        resourceLiteral(ResourceType.ID, "navigation"),
        methodCall(smali = "Landroid/view/ViewGroup;->addView(Landroid/view/View;)V"),
    ),
)

internal object NavigationInsetsFingerprint : Fingerprint(
    returnType = WINDOW_INSETS,
    filters = listOf(
        string("windowInsets.getInsets(W…Compat.Type.systemBars())"),
        fieldAccess(definingClass = MAIN_ACTIVITY, type = "I", opcode = Opcode.IPUT),
        resourceLiteral(ResourceType.ID, "navigation_choice"),
        contentBottomMargin,
    ),
)

internal object SelectTabFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "navigation_choice"),
        contentBottomMargin,
    ),
)

internal object LabelVisibilityModeFingerprint : Fingerprint(
    definingClass = NAVIGATION_BAR_VIEW,
    name = "setLabelVisibilityMode",
    returnType = "V",
    parameters = listOf("I"),
)

internal object BuildMenuViewFingerprint : Fingerprint(
    definingClass = "Lcom/alibaba/aliexpresshd/home/manager/AEBottomNavigationMenuView;",
    name = "buildMenuView",
    returnType = "V",
    parameters = listOf(),
)
