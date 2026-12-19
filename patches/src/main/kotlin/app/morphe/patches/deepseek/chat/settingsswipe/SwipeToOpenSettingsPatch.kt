/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.settingsswipe

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekSwipeExtensionPatch
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.registerWidth
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SETTINGS_SWIPE_CLASS = "Lapp/hxreborn/extension/deepseek/swipe/SettingsSwipe;"

private const val SETTINGS_SWIPE_HOST_CLASS = "Lapp/hxreborn/extension/deepseek/swipe/SettingsSwipeHost;"

private const val DISPATCH_TOUCH_EVENT = "dispatchTouchEvent"

private const val DRAWER_STATE_PARAMETER = 0

private const val NAVIGATION_PARAMETER = 3

private const val GRAPH_INSTANCE_MATCH = 3

private const val NAVIGATION_STATE_FIELD_MATCH = 4

private const val CURRENT_ENTRY_MATCH = 5

private const val ENTRY_LIFECYCLE_FIELD_MATCH = 6

private const val LIFECYCLE_STATE_FIELD_MATCH = 7

private const val RESUMED_STATE_MATCH = 8

private const val NAVIGATE_MATCH = 9

private const val SERIALIZER_INSTANCE_MATCH = 0

private const val LOOKUP_ROUTE_CLASS_MATCH = 0

private const val ROUTE_FACTORY_FIELD_MATCH = 1

private const val ROUTE_FACTORY_METHOD_MATCH = 2

private const val BACK_STACK_ENTRY_MATCH = 4

private const val DISPATCH_REGISTERS = 3

private const val ONE_REGISTER = 1

private const val TWO_REGISTERS = 2

private const val THREE_REGISTERS = 3

private data class DrawerOpenReaders(val stateField: FieldReference, val isOpen: MethodReference)

private fun Method.firstParameterRegister(): Int {
    val registerCount = implementation!!.registerCount
    return registerCount - parameterTypes.sumOf { it.registerWidth() }
}

private fun drawerOpenReaders(drawerStateType: String): DrawerOpenReaders {
    val constructor = classDefBy(drawerStateType).methods.firstOrNull { it.name == "<init>" }
        ?: throw PatchException("$drawerStateType has no constructor")
    val stateType = constructor.parameterTypes.firstOrNull()?.toString()
        ?: throw PatchException("$drawerStateType constructor takes no parameters")
    val stateRegister = constructor.firstParameterRegister()
    val instructions = constructor.implementation!!.instructions.toList()
    val stateField = instructions.firstOrNull {
        it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == stateRegister
    }?.getReference<FieldReference>()
        ?: throw PatchException("$drawerStateType constructor does not store its state parameter")
    val isOpen = instructions.firstOrNull {
        it.opcode == Opcode.INVOKE_VIRTUAL && (it as FiveRegisterInstruction).registerC == stateRegister &&
            it.getReference<MethodReference>()?.let { call ->
                call.definingClass == stateType && call.parameterTypes.isEmpty() && call.returnType == "Z"
            } == true
    }?.getReference<MethodReference>()
        ?: throw PatchException("$drawerStateType constructor does not read the open state of $stateType")
    if (stateField.type != stateType) {
        throw PatchException("${descriptor(stateField)} is not of type $stateType")
    }
    return DrawerOpenReaders(stateField, isOpen)
}

@Suppress("unused")
val swipeToOpenSettingsPatch: Patch = patch(
    name = "Swipe to open settings",
    description = "Opens DeepSeek settings when you swipe left from the right side of the chat. " +
        "Ignored while the sidebar or the keyboard is open.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekSwipeExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("swipeToOpenSettings", swipeToOpenSettingsPatch)

        val drawerHost = ChatDrawerHostFingerprint.method
        val tap = ProfileRowTapFingerprint.instructionMatches
        val graph = tap[GRAPH_INSTANCE_MATCH].fieldReference
        val navigationState = tap[NAVIGATION_STATE_FIELD_MATCH].fieldReference
        val currentEntry = tap[CURRENT_ENTRY_MATCH].methodReference
        val entryLifecycle = tap[ENTRY_LIFECYCLE_FIELD_MATCH].fieldReference
        val lifecycleState = tap[LIFECYCLE_STATE_FIELD_MATCH].fieldReference
        val resumedState = tap[RESUMED_STATE_MATCH].fieldReference
        val navigate = tap[NAVIGATE_MATCH].methodReference
        val navigationType = navigate.definingClass
        val entryType = currentEntry.returnType

        if (drawerHost.parameterTypes[NAVIGATION_PARAMETER] != navigationType) {
            throw PatchException(
                "ChatDrawerHost parameter $NAVIGATION_PARAMETER is ${drawerHost.parameterTypes[NAVIGATION_PARAMETER]}, " +
                    "expected the navigation controller $navigationType",
            )
        }
        if (navigationState.definingClass != navigationType || currentEntry.definingClass != navigationState.type ||
            entryLifecycle.definingClass != entryType || lifecycleState.definingClass != entryLifecycle.type ||
            resumedState.type != lifecycleState.type || navigate.definingClass != navigationType
        ) {
            throw PatchException("The settings row tap no longer reads the navigation back stack in the expected shape")
        }

        val routeSerializerMatches = ChatRouteClassFingerprint.instructionMatches
        val routeSerializer = routeSerializerMatches[SERIALIZER_INSTANCE_MATCH].fieldReference
        val lookup = ChatEntryLookupFingerprint.instructionMatches
        val lookupRoute = lookup[LOOKUP_ROUTE_CLASS_MATCH].instruction.getReference<TypeReference>()!!.type
        if (lookupRoute != routeSerializer.definingClass) {
            throw PatchException("The chat entry lookup reads $lookupRoute, expected ${routeSerializer.definingClass}")
        }
        val routeFactory = lookup[ROUTE_FACTORY_FIELD_MATCH].fieldReference
        val routeKClass = lookup[ROUTE_FACTORY_METHOD_MATCH].methodReference
        val backStackEntry = lookup[BACK_STACK_ENTRY_MATCH].methodReference
        if (backStackEntry.definingClass != navigationType || backStackEntry.returnType != entryType) {
            throw PatchException("The chat entry lookup is not a back stack entry call on $navigationType")
        }

        val drawerStateType = drawerHost.parameterTypes[DRAWER_STATE_PARAMETER].toString()
        val drawer = drawerOpenReaders(drawerStateType)

        drawerHost.addInstructions(
            0,
            """
                invoke-static { ${drawerHost.parameterRegister(DRAWER_STATE_PARAMETER)}, ${drawerHost.parameterRegister(NAVIGATION_PARAMETER)} }, $SETTINGS_SWIPE_CLASS->onChatDrawer(Ljava/lang/Object;Ljava/lang/Object;)V
            """,
        )

        mutableClassDefBy(SETTINGS_SWIPE_HOST_CLASS).apply {
            replaceStub(
                "isDrawerOpen",
                ONE_REGISTER,
                """
                    check-cast p0, $drawerStateType
                    iget-object p0, p0, ${descriptor(drawer.stateField)}
                    invoke-virtual { p0 }, ${descriptor(drawer.isOpen)}
                    move-result p0
                    return p0
                """,
            )
            replaceStub(
                "currentEntry",
                ONE_REGISTER,
                """
                    check-cast p0, $navigationType
                    iget-object p0, p0, ${descriptor(navigationState)}
                    invoke-virtual { p0 }, ${descriptor(currentEntry)}
                    move-result-object p0
                    return-object p0
                """,
            )
            replaceStub(
                "chatEntry",
                THREE_REGISTERS,
                """
                    check-cast p0, $navigationType
                    const-class v0, $lookupRoute
                    sget-object v1, ${descriptor(routeFactory)}
                    invoke-virtual { v1, v0 }, ${descriptor(routeKClass)}
                    move-result-object v0
                    invoke-virtual { p0, v0 }, ${descriptor(backStackEntry)}
                    move-result-object p0
                    return-object p0
                """,
            )
            replaceStub(
                "isResumed",
                TWO_REGISTERS,
                """
                    check-cast p0, $entryType
                    iget-object p0, p0, ${descriptor(entryLifecycle)}
                    if-nez p0, :has_lifecycle
                    const/4 p0, 0x0
                    return p0
                    :has_lifecycle
                    iget-object p0, p0, ${descriptor(lifecycleState)}
                    sget-object v0, ${descriptor(resumedState)}
                    if-ne p0, v0, :not_resumed
                    const/4 p0, 0x1
                    return p0
                    :not_resumed
                    const/4 p0, 0x0
                    return p0
                """,
            )
            replaceStub(
                "openSettings",
                TWO_REGISTERS,
                """
                    check-cast p0, $navigationType
                    sget-object v0, ${descriptor(graph)}
                    invoke-virtual { p0, v0 }, ${descriptor(navigate)}
                    return-void
                """,
            )
        }

        val mainActivity = MainActivityFingerprint.classDef
        if (mainActivity.methods.any { it.name == DISPATCH_TOUCH_EVENT }) {
            throw PatchException("${mainActivity.type} already overrides $DISPATCH_TOUCH_EVENT")
        }
        mainActivity.addMethod(
            DISPATCH_TOUCH_EVENT,
            listOf("Landroid/view/MotionEvent;"),
            "Z",
            AccessFlags.PUBLIC.value,
            DISPATCH_REGISTERS,
            """
                invoke-static { p0, p1 }, $SETTINGS_SWIPE_CLASS->observe(Landroid/app/Activity;Landroid/view/MotionEvent;)V
                invoke-super { p0, p1 }, ${mainActivity.superclass}->$DISPATCH_TOUCH_EVENT(Landroid/view/MotionEvent;)Z
                move-result p0
                return p0
            """,
        )
    }
}
