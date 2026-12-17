/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.layout.navigationbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.newInstance
import app.morphe.patcher.instanceOf
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patches.outlook.layout.navigation.MENU_VIEW_CLASS

internal const val MENU_SCRIM_BEHAVIOR_CLASS = "Lcom/microsoft/office/outlook/uikit/widget/MenuViewScrimBehavior;"
private const val VIEWS_PACKAGE = "Lcom/acompli/acompli/views"
private const val COORDINATOR_LAYOUT = "Landroidx/coordinatorlayout/widget/CoordinatorLayout;"
private const val VIEW = "Landroid/view/View;"
private const val CENTRAL_BOTTOM_BEHAVIOR = "$VIEWS_PACKAGE/CentralBottomViewDependentBehavior;"
private const val DUAL_FRAGMENT_CONTAINER = "$VIEWS_PACKAGE/AcompliDualFragmentContainer;"
private const val DYNAMIC_BAR_ELEMENTS =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/composable/DynamicActionBarElementsKt;"
private const val DYNAMIC_BAR_RESIZE_STATE =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/composable/DabResizeAnimationState;"
private const val DYNAMIC_BAR_FROM_CONTRIBUTIONS =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/composable/DynamicActionBarFromContributionsKt;"
private const val DYNAMIC_BAR_ICON_BUTTON =
    "Lcom/microsoft/office/outlook/ui/dynamicactionbar/composable/DynamicActionBarIconButtonKt;"
internal const val DYNAMIC_BAR_TARGET = "Lcom/microsoft/office/outlook/ui/dynamicactionbar/manager/DynamicActionBarTarget;"
private const val LAYOUT_PACKAGE = "Landroidx/compose/foundation/layout/"

internal object CentralScaffoldingFingerprint : Fingerprint(
    definingClass = "Lcom/acompli/acompli/CentralActivity;",
    name = "initializeLegacyScaffolding",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(methodCall(name = "setContentView", parameters = listOf("I"), returnType = "V")),
)

internal object BottomViewDependsOnFingerprint : Fingerprint(
    definingClass = CENTRAL_BOTTOM_BEHAVIOR,
    name = "layoutDependsOn",
    returnType = "Z",
    parameters = listOf(COORDINATOR_LAYOUT, VIEW, VIEW),
)

internal object BottomViewChangedFingerprint : Fingerprint(
    definingClass = CENTRAL_BOTTOM_BEHAVIOR,
    name = "onDependentViewChanged",
    returnType = "Z",
    parameters = listOf(COORDINATOR_LAYOUT, VIEW, VIEW),
)

internal object BottomHeightUsedFingerprint : Fingerprint(
    definingClass = CENTRAL_BOTTOM_BEHAVIOR,
    name = "setBottomHeightUsed",
    returnType = "V",
    parameters = listOf(COORDINATOR_LAYOUT, VIEW),
    filters = listOf(
        instanceOf(MENU_VIEW_CLASS),
        instanceOf(MENU_VIEW_CLASS),
        methodCall(name = "getDependentOffset", parameters = listOf(MENU_VIEW_CLASS), returnType = "I"),
    ),
)

internal object DualPaneBottomHeightUsedFingerprint : Fingerprint(
    definingClass = "$VIEWS_PACKAGE/DualPaneViewBehavior;",
    name = "setBottomHeightUsed",
    returnType = "V",
    parameters = listOf(DUAL_FRAGMENT_CONTAINER, "I"),
)

internal object MenuViewAttachedFingerprint : Fingerprint(
    definingClass = MENU_VIEW_CLASS,
    name = "onAttachedToWindow",
    returnType = "V",
    parameters = emptyList(),
)

internal object MenuViewElevationFingerprint : Fingerprint(
    definingClass = MENU_VIEW_CLASS,
    name = "setElevation",
    returnType = "V",
    parameters = listOf("F"),
)

internal object MenuViewMaxItemsFingerprint : Fingerprint(
    definingClass = MENU_VIEW_CLASS,
    name = "getMaxItemCount",
    returnType = "I",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = VIEW, name = "getWidth", parameters = listOf(), returnType = "I")),
)

internal object MenuViewScrimBoundsFingerprint : Fingerprint(
    definingClass = MENU_SCRIM_BEHAVIOR_CLASS,
    name = "isInBounds",
    returnType = "Z",
    parameters = listOf(VIEW, "I", "I"),
)

internal object CoordinatorBehaviorSetterFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.superclass == "Landroid/view/ViewGroup\$MarginLayoutParams;" && method.parameterTypes.size == 1
    },
    filters = listOf(
        methodCall(name = "onDetachedFromLayoutParams"),
        methodCall(name = "onAttachedToLayoutParams"),
    ),
)

internal object MenuViewItemsFingerprint : Fingerprint(
    definingClass = MENU_VIEW_CLASS,
    name = "inflateItemsFromMenu",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(methodCall(name = "setLabelVisibilityMode", parameters = listOf("I"))),
)

internal object DynamicBarSurfaceFingerprint : Fingerprint(
    definingClass = DYNAMIC_BAR_ELEMENTS,
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.any { it.toString() == DYNAMIC_BAR_RESIZE_STATE } },
    filters = listOf(
        string("dabTabletStaticBackgroundColor"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf("L", "L", "J", "J", "L", "F", "L", "L", "I", "I"),
            returnType = "V",
        ),
    ),
)

internal object MutableStateOfFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        newInstance("Landroidx/compose/runtime/ParcelableSnapshotMutableState;"),
        opcode(Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.INVOKE_DIRECT, location = MatchAfterImmediately()),
    ),
)

internal object DynamicBarPaddingFingerprint : Fingerprint(
    definingClass = DYNAMIC_BAR_FROM_CONTRIBUTIONS,
    custom = { method, _ ->
        method.name.startsWith("DynamicActionBarFromContributions\$lambda\$") &&
            method.name.count { it == '$' } == 2 &&
            method.parameterTypes.any { it.toString() == DYNAMIC_BAR_TARGET }
    },
    filters = listOf(
        methodCall(name = "canForceGleam"),
        methodCall(name = "getLocalContentPadding"),
        methodCall(
            definingClass = LAYOUT_PACKAGE,
            name = "<init>",
            parameters = listOf("F", "F", "F", "F"),
            returnType = "V",
        ),
        methodCall(name = "DynamicActionBarContainerWithExpandedView"),
    ),
)

internal object DynamicBarIconFingerprint : Fingerprint(
    definingClass = DYNAMIC_BAR_ICON_BUTTON,
    name = "DynamicActionBarIcon",
    returnType = "V",
    filters = listOf(
        methodCall(name = "PlatformIcon-PIknLig", opcode = Opcode.INVOKE_STATIC_RANGE),
    ),
)
