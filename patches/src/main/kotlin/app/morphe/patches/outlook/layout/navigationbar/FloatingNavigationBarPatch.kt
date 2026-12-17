/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.layout.navigationbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.patches.outlook.layout.navigation.MENU_VIEW_CLASS
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.outlook.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.extension.outlookFloatingNavigationBarExtensionPatch
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_ICONS
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_SETTING_CLASS
import app.morphe.patches.shared.misc.glass.fillFloatingBarSettings
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.shared.misc.smali.toJavaClassName
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/outlook/navigation/FloatingNavigationBar;"
private const val PREVIEW_CLASS = "Lapp/hxreborn/extension/outlook/navigation/NavigationPreview;"
private const val MENU_ROWS_CLASS = "Lapp/hxreborn/extension/outlook/navigation/FloatingBarRows;"
private const val PATCHES_SETTINGS_DIALOG = "Lapp/hxreborn/extension/outlook/settings/PatchesSettingsDialog;"
private const val NAVIGATION_VIEW_CLASS = "Lapp/hxreborn/extension/shared/glass/FloatingNavigationView;"
private val NAVIGATION_VIEW_TAG = NAVIGATION_VIEW_CLASS.toJavaClassName()
private val MENU_VIEW_TAG = MENU_VIEW_CLASS.toJavaClassName()
private const val VIEW = "Landroid/view/View;"
private const val GLASS_BAR_ID = "hx_outlook_glass_bar"
private const val RES_AUTO_NAMESPACE = "http://schemas.android.com/apk/res-auto"
private const val SHEET_HOST_ID = "hx_outlook_sheet_host"
private const val BAR_ID = "nav_drawer_tab_layout"
private const val SURFACE_BORDER_PARAMETER = 4
private const val SURFACE_COLOR_REGISTER = 2
private const val SURFACE_BORDER_REGISTER = 6
private const val SURFACE_ELEVATION_REGISTER = 7
private const val DYNAMIC_BAR_ID = "central_activity_dynamic_action_bar_content"
private const val BLUR_SOURCE_ID = "fragments_holder"
private const val ANDROIDX_SCROLLING_CONTAINERS = "Landroidx/recyclerview/widget/RecyclerView;"
private const val ANDROIDX_NESTED_SCROLL_VIEW = "Landroidx/core/widget/NestedScrollView;"
private val GLASS_LAYOUTS = mapOf(
    "res/layout/activity_central.xml" to "hx_outlook_central_glass",
    "res/layout/activity_central_duo.xml" to "hx_outlook_central_duo_glass",
    "res/layout-sw585dp/activity_central_master_detail.xml" to "hx_outlook_central_master_detail_glass",
)
private val ICON_RESOURCES = (FLOATING_BAR_ICONS + listOf("blur", "opacity", "labels", "tune", "style"))
    .map { "hx_outlook_ic_$it.xml" }
    .toTypedArray()
private val SETTING_STUBS = mapOf(
    "blurStrengthDp" to "$EXTENSION_CLASS->blurStrengthDp(Landroid/content/Context;)I",
    "tintAlpha" to "$EXTENSION_CLASS->tintAlpha(Landroid/content/Context;)I",
    "labelsMode" to "$EXTENSION_CLASS->labelsMode(Landroid/content/Context;)I",
)

@Suppress("unused")
val floatingNavigationBarPatch: Patch = patch(
    name = "Floating navigation bar",
    description = "Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later.",
    default = false,
) {
    compatibleWith(AppCompatibilities.OUTLOOK)
    dependsOn(
        outlookAppliedPatchesExtensionPatch,
        outlookFloatingNavigationBarExtensionPatch,
        fixSignInPatch,
        patchesSettingsPatch,
    )

    execute {
        markPatchApplied("floatingNavigationBar", floatingNavigationBarPatch)
        mutableClassDefBy(FLOATING_BAR_SETTING_CLASS).fillFloatingBarSettings(
            "$EXTENSION_CLASS->preferences(Landroid/content/Context;)Landroid/content/SharedPreferences;",
            "floating_navigation_bar_",
            "hx_outlook_ic_",
            "$EXTENSION_CLASS->isEnabled()Z",
            offersStyle = true,
        )
        copyResources("outlook", ResourceGroup("drawable", *ICON_RESOURCES))

        GLASS_LAYOUTS.forEach { (stockPath, glassName) ->
            val glassPath = stockPath.substringBeforeLast('/') + "/$glassName.xml"
            resourceFile(stockPath).copyTo(resourceFile(glassPath, false), overwrite = true)
            document(glassPath).use { document ->
                val elements = document.getElementsByTagName("*")
                val menu = elements.findElementByAttributeValueOrThrow("android:id", "@id/$BAR_ID")
                menu.removeAttribute("android:fitsSystemWindows")
                menu.removeAttribute("android:divider")
                val glassBar = document.createElement(NAVIGATION_VIEW_TAG)
                glassBar.setAttribute("android:id", "@+id/$GLASS_BAR_ID")
                glassBar.setAttribute("android:layout_width", "match_parent")
                glassBar.setAttribute("android:layout_height", "wrap_content")
                glassBar.setAttribute("android:layout_gravity", "bottom")
                menu.parentNode.replaceChild(glassBar, menu)
                glassBar.appendChild(menu)
                val sheetHost = document.createElement("FrameLayout")
                sheetHost.setAttribute("android:id", "@+id/$SHEET_HOST_ID")
                sheetHost.setAttribute("android:layout_width", "wrap_content")
                sheetHost.setAttribute("android:layout_height", "wrap_content")
                sheetHost.setAttribute("android:layout_gravity", "top|center_horizontal")
                sheetHost.setAttributeNS(RES_AUTO_NAMESPACE, "outlook:layout_anchor", "@id/$GLASS_BAR_ID")
                sheetHost.setAttributeNS(RES_AUTO_NAMESPACE, "outlook:layout_anchorGravity", "top|center_horizontal")
                glassBar.parentNode.insertBefore(sheetHost, glassBar.nextSibling)
            }
        }
        val ids = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            GLASS_LAYOUTS.values.forEach { publicIds.createPublicId("layout", it) }
            publicIds.createPublicId("id", GLASS_BAR_ID)
            publicIds.createPublicId("id", SHEET_HOST_ID)
            publicIds.getDefinedIds()
        }

        mutableClassDefBy(NAVIGATION_VIEW_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf("sourceId" to BLUR_SOURCE_ID, "iconId" to "icon", "labelId" to "label"),
            )
            replaceStub(
                "isEnabled",
                2,
                """
                    invoke-static { }, $EXTENSION_CLASS->isEnabled()Z
                    move-result v0
                    return v0
                """,
            )
            SETTING_STUBS.forEach { (stub, setting) ->
                replaceStub(
                    stub,
                    2,
                    """
                        invoke-static { p0 }, $setting
                        move-result v0
                        return v0
                    """,
                )
            }
        }

        mutableClassDefBy(PREVIEW_CLASS).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf("iconId" to "icon", "labelId" to "label"),
        )
        mutableClassDefBy(EXTENSION_CLASS).apply {
            replaceResourceIdStubs(
                ResourceType.ID,
                mapOf(
                    "navigationBarId" to BAR_ID,
                    "mainViewId" to "menuview_mainview",
                    "actionViewId" to "menuview_actionview",
                    "appsTabId" to "menu_more",
                    "dynamicBarId" to DYNAMIC_BAR_ID,
                    "blurSourceId" to BLUR_SOURCE_ID,
                ),
            )
            replaceFooterButtonStubs()
            replaceStub(
                "isActionViewExpanded",
                2,
                """
                    instance-of v0, p0, $MENU_VIEW_CLASS
                    if-eqz v0, :collapsed
                    check-cast p0, $MENU_VIEW_CLASS
                    invoke-virtual { p0 }, $MENU_VIEW_CLASS->isActionViewExpanded()Z
                    move-result v0
                    :collapsed
                    return v0
                """,
            )
            val behaviorSetter = CoordinatorBehaviorSetterFingerprint.method
            val coordinatorParams = behaviorSetter.definingClass
            val behavior = behaviorSetter.parameterTypes.single().toString()
            val behaviorGetter = mutableClassDefBy(MENU_VIEW_CLASS).methods.single {
                it.parameterTypes.isEmpty() && it.returnType == behavior && AccessFlags.PUBLIC.isSet(it.accessFlags)
            }
            replaceStub(
                "attachScrimBehavior",
                4,
                """
                    invoke-virtual { p0 }, $VIEW->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                    move-result-object v0
                    instance-of v1, v0, $coordinatorParams
                    if-eqz v1, :done
                    instance-of v1, p1, $MENU_VIEW_CLASS
                    if-eqz v1, :done
                    check-cast v0, $coordinatorParams
                    check-cast p1, $MENU_VIEW_CLASS
                    invoke-virtual { p1 }, ${descriptor(behaviorGetter)}
                    move-result-object v1
                    invoke-virtual { v0, v1 }, ${descriptor(behaviorSetter)}
                    :done
                    return-void
                """,
            )
            val mutableStateOf = MutableStateOfFingerprint.method
            val mutableState = mutableStateOf.returnType
            replaceStub(
                "newSnapshotState",
                2,
                """
                    invoke-static { p0 }, ${descriptor(mutableStateOf)}
                    move-result-object v0
                    return-object v0
                """,
            )
            replaceStub(
                "readSnapshotState",
                2,
                """
                    check-cast p0, $mutableState
                    invoke-interface { p0 }, $mutableState->getValue()Ljava/lang/Object;
                    move-result-object v0
                    return-object v0
                """,
            )
            replaceStub(
                "writeSnapshotState",
                2,
                """
                    check-cast p0, $mutableState
                    invoke-interface { p0, p1 }, $mutableState->setValue(Ljava/lang/Object;)V
                    return-void
                """,
            )
            replaceStub(
                "glassBarId",
                1,
                """
                    const v0, ${ids.getValue("id" to GLASS_BAR_ID)}
                    return v0
                """,
            )
            replaceStub(
                "sheetHostId",
                1,
                """
                    const v0, ${ids.getValue("id" to SHEET_HOST_ID)}
                    return v0
                """,
            )
            val layoutMapping = GLASS_LAYOUTS.entries.withIndex().joinToString("\n") { (index, layout) ->
                val stockName = layout.key.substringAfterLast('/').removeSuffix(".xml")
                """
                    const v0, ${resourceId(ResourceType.LAYOUT, stockName)}
                    if-ne p0, v0, :next$index
                    const v0, ${ids.getValue("layout" to layout.value)}
                    return v0
                    :next$index
                """
            }
            replaceStub(
                "glassLayout",
                2,
                """
                    $layoutMapping
                    return p0
                """,
            )
            replaceStub(
                "isAndroidxScrollingContainer",
                2,
                """
                    instance-of v0, p0, $ANDROIDX_SCROLLING_CONTAINERS
                    if-nez v0, :found
                    instance-of v0, p0, $ANDROIDX_NESTED_SCROLL_VIEW
                    :found
                    return v0
                """,
            )
        }

        forwardStub(PATCHES_SETTINGS_DIALOG, "addFloatingBarRows", MENU_ROWS_CLASS)

        CentralScaffoldingFingerprint.match().method.apply {
            val contentViewCalls = implementation!!.instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction.getReference<MethodReference>()
                    ?.let { it.name == "setContentView" && it.parameterTypes.map(CharSequence::toString) == listOf("I") } == true
            }
            contentViewCalls.reversed().forEach { (index, instruction) ->
                val call = instruction as FiveRegisterInstruction
                val layout = call.registerD
                replaceInstruction(index, "invoke-static { v$layout }, $EXTENSION_CLASS->centralLayout(I)I")
                addInstructions(
                    index + 1,
                    """
                        move-result v$layout
                        invoke-virtual { v${call.registerC}, v$layout }, ${descriptor(call.getReference<MethodReference>()!!)}
                    """,
                )
            }
        }

        listOf(BottomViewDependsOnFingerprint, BottomViewChangedFingerprint).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p3 }, $EXTENSION_CLASS->dependency($VIEW)$VIEW
                    move-result-object p3
                """,
            )
        }

        BottomHeightUsedFingerprint.match().let { heightUsed ->
            val (menuViewFilter, dependencyFilter, offsetCall) = heightUsed.instructionMatches
            heightUsed.method.apply {
                val menu = getInstruction<FiveRegisterInstruction>(offsetCall.index).registerD
                val offset = getInstruction<OneRegisterInstruction>(offsetCall.index + 1).registerA
                addInstructions(
                    offsetCall.index + 2,
                    """
                        invoke-static { v$menu, v$offset }, $EXTENSION_CLASS->dependentOffset(${VIEW}I)I
                        move-result v$offset
                    """,
                )
                val dependencyCheck = getInstruction<TwoRegisterInstruction>(dependencyFilter.index)
                val dependencyType = dependencyFilter.getInstruction<ReferenceInstruction>().getReference<TypeReference>()!!.type
                replaceInstruction(dependencyFilter.index, "check-cast v${dependencyCheck.registerB}, $VIEW")
                addInstructions(
                    dependencyFilter.index + 1,
                    """
                        invoke-static { v${dependencyCheck.registerB} }, $EXTENSION_CLASS->dependency($VIEW)$VIEW
                        move-result-object v${dependencyCheck.registerB}
                        instance-of v${dependencyCheck.registerA}, v${dependencyCheck.registerB}, $dependencyType
                    """,
                )
                val candidateRegister = getInstruction<TwoRegisterInstruction>(menuViewFilter.index).registerB
                addInstructions(
                    menuViewFilter.index,
                    """
                        invoke-static { v$candidateRegister }, $EXTENSION_CLASS->dependency($VIEW)$VIEW
                        move-result-object v$candidateRegister
                    """,
                )
            }
        }

        DualPaneBottomHeightUsedFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $EXTENSION_CLASS->contentOffset(${VIEW}I)I
                move-result p2
            """,
        )

        mutableClassDefBy(MENU_SCRIM_BEHAVIOR_CLASS).methods
            .filter { AccessFlags.BRIDGE.isSet(it.accessFlags) && it.parameterTypes.getOrNull(1)?.toString() == VIEW }
            .forEach { bridge ->
                bridge.addInstructions(
                    0,
                    """
                        invoke-static { p2 }, $EXTENSION_CLASS->dependency($VIEW)$VIEW
                        move-result-object p2
                    """,
                )
            }

        MenuViewScrimBoundsFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2, p3 }, $EXTENSION_CLASS->isInSheet(${VIEW}II)Z
                move-result v0
                if-eqz v0, :hx_outside_sheet
                const/4 v0, 0x1
                return v0
                :hx_outside_sheet
            """,
        )

        MenuViewMaxItemsFingerprint.method.apply {
            val widthReads = implementation!!.instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction.getReference<MethodReference>()
                    ?.let { it.name == "getWidth" && it.definingClass == VIEW && it.parameterTypes.isEmpty() } == true
            }
            widthReads.forEach { (index, instruction) ->
                val row = (instruction as FiveRegisterInstruction).registerC
                replaceInstruction(index, "invoke-static { v$row }, $EXTENSION_CLASS->rowWidth($VIEW)I")
            }
        }

        MenuViewElevationFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, $EXTENSION_CLASS->menuElevation(${VIEW}F)V",
        )

        MenuViewAttachedFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->menuAttached($VIEW)V",
        )

        DynamicBarSurfaceFingerprint.match().let { surface ->
            val surfaceCall = surface.instructionMatches.last()
            val first = surface.method.getInstruction<RegisterRangeInstruction>(surfaceCall.index).startRegister
            val borderType = surfaceCall.methodReference.parameterTypes[SURFACE_BORDER_PARAMETER]
            val color = first + SURFACE_COLOR_REGISTER
            val border = first + SURFACE_BORDER_REGISTER
            val elevation = first + SURFACE_ELEVATION_REGISTER
            surface.method.addInstructions(
                surfaceCall.index,
                """
                    invoke-static/range { v$color .. v${color + 1} }, $EXTENSION_CLASS->dynamicBarColor(J)J
                    move-result-wide v$color
                    invoke-static/range { v$border .. v$border }, $EXTENSION_CLASS->dynamicBarBorder(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$border
                    check-cast v$border, $borderType
                    invoke-static/range { v$elevation .. v$elevation }, $EXTENSION_CLASS->dynamicBarElevation(F)F
                    move-result v$elevation
                """,
            )
        }

        hookFooterPadding(EXTENSION_CLASS)
        hookComposeIcon(EXTENSION_CLASS)

        MenuViewItemsFingerprint.match().let { items ->
            val (labelModeCall) = items.instructionMatches
            items.method.apply {
                val call = getInstruction<FiveRegisterInstruction>(labelModeCall.index)
                val mode = call.registerD
                replaceInstruction(
                    labelModeCall.index,
                    "invoke-static { p0, v$mode }, $EXTENSION_CLASS->labelVisibility(Ljava/lang/Object;I)I",
                )
                addInstructions(
                    labelModeCall.index + 1,
                    """
                        move-result v$mode
                        invoke-virtual { v${call.registerC}, v$mode }, ${descriptor(labelModeCall.methodReference)}
                    """,
                )
            }
        }
    }
}
