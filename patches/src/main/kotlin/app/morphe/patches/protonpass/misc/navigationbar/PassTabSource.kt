/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.navigationbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.registerWidth
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val PASS_NAVIGATION_BAR_CLASS = "Lapp/hxreborn/extension/protonpass/navigationbar/PassNavigationBar;"
private const val OBJECT = "Ljava/lang/Object;"

private const val PASS_TAB_ICONS_CLASS = "Lapp/hxreborn/extension/protonpass/navigationbar/PassTabIcons;"

private class HostTab(
    val selection: String,
    val event: String,
    val icon: String,
    val label: String,
    val required: Boolean = true,
)

private val HOST_TABS = listOf(
    HostTab("Home", "OnHomeSelected", "ic_proton_list_bullets", "bottom_bar_list_items_icon_content_description"),
    HostTab(
        "SecurityCenter",
        "OnSecurityCenterSelected",
        "ic_shield_monitor_ok",
        "bottom_bar_security_center_icon_content_description",
    ),
    HostTab("ItemCreate", "OnNewItemSelected", "ic_proton_plus", "bottom_bar_add_item_icon_content_description"),
    HostTab(
        "Explore",
        "OnExploreSelected",
        "ic_proton_grid_2",
        "bottom_bar_explore_icon_content_description",
        required = false,
    ),
    HostTab("Profile", "OnProfileSelected", "ic_proton_user", "bottom_bar_profile_icon_content_description"),
)

private fun arrayStub(elementType: String, loads: List<String?>) = buildString {
    val put = if (elementType == "I") "aput" else "aput-object"
    appendLine("const/16 v0, ${loads.size}")
    appendLine("new-array v0, v0, [$elementType")
    loads.forEachIndexed { index, load ->
        if (load == null) return@forEachIndexed
        appendLine(load)
        appendLine("const/16 v2, $index")
        appendLine("$put v1, v0, v2")
    }
    appendLine("return-object v0")
}

private fun homeBottomBarEventFingerprint(name: String) = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(name),
)

private object SecurityCenterIconFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.DRAWABLE, "ic_shield_monitor_ok"),
        resourceLiteral(ResourceType.DRAWABLE, "ic_shield_monitor_badge"),
        methodCall(parameters = listOf("I", "L", "I"), returnType = "L", location = MatchAfterImmediately()),
    ),
)

private fun profileIconFingerprint(painter: MethodReference) = Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.DRAWABLE, "account_unlimited_indicator"),
        methodCall(painter, MatchAfterImmediately()),
        methodCall(painter),
    ),
)

internal fun installPassTabSource(homeBottomBar: Match) {
    val method = homeBottomBar.method
    val parameters = method.parameterTypes.map(CharSequence::toString)
    val selections = bottomBarSelections()
    val selectionType = selections.values.first().definingClass
    val selection = parameters.indexOf(selectionType)
    val onEvent = parameters.indices.singleOrNull { invokeMethodOf(parameters[it]) != null }
        ?: throw PatchException("No single event callback among ${parameters} in ${descriptor(method)}")
    val explore = parameters.indices.filter { parameters[it] == "Z" }.also {
        if (it.size > 1) throw PatchException("Several boolean parameters in ${descriptor(method)}")
    }.singleOrNull()
    if (selection < 0) throw PatchException("No $selectionType parameter in ${descriptor(method)}")
    val bridgeRegisters = 1 + parameters.sumOf { it.registerWidth() }
    val bridge = mutableClassDefBy(PASS_NAVIGATION_BAR_CLASS).addStaticMethod(
        "showHostTabs",
        parameters,
        "V",
        bridgeRegisters,
        """
            ${if (explore == null) "const/4 v0, 0x0" else "move v0, ${method.parameterRegister(explore)}"}
            invoke-static { ${method.parameterRegister(selection)}, v0, ${method.parameterRegister(onEvent)} }, $PASS_NAVIGATION_BAR_CLASS->showTabs(${OBJECT}Z$OBJECT)V
            return-void
        """,
    )
    val parameterRegisters = parameters.sumOf { it.registerWidth() }
    method.addInstructionsAtControlFlowLabel(0, "invoke-static/range { p0 .. p${parameterRegisters - 1} }, $bridge")
    installHostTargets(selections, invokeMethodOf(parameters[onEvent])!!)
}

private fun installHostTargets(selections: Map<String, FieldReference>, invoke: MethodReference) {
    val bar = mutableClassDefBy(PASS_NAVIGATION_BAR_CLASS)
    val events = HOST_TABS.map { tab ->
        val event = homeBottomBarEventFingerprint(tab.event).let { if (tab.required) it.match() else it.matchOrNull() }
            ?: return@map null
        event.classDef.fields.singleOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == event.classDef.type }
            ?: throw PatchException("No singleton field in ${event.classDef.type}")
    }
    fun array(fields: List<String?>) = arrayStub(OBJECT, fields.map { field -> field?.let { "sget-object v1, $it" } })
    bar.replaceStub(
        "selections",
        3,
        array(HOST_TABS.map { tab ->
            selections[tab.selection]?.let(::descriptor)
                ?: if (tab.required) throw PatchException("No ${tab.selection} bottom bar selection") else null
        }),
    )
    bar.replaceStub("events", 3, array(events.map { it?.let(::descriptor) }))
    bar.replaceStub(
        "invokeEvent",
        2,
        """
            check-cast p0, ${invoke.definingClass}
            invoke-interface { p0, p1 }, ${descriptor(invoke)}
            return-void
        """,
    )
}

private fun invokeMethodOf(type: String): MethodReference? {
    val classDef = classDefByOrNull(type) ?: return null
    if (!AccessFlags.INTERFACE.isSet(classDef.accessFlags)) return null
    return classDef.methods.singleOrNull {
        it.name == "invoke" && it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT) && it.returnType == OBJECT
    }
}

internal fun installPassIconRecorders() {
    val security = SecurityCenterIconFingerprint.match()
    val (_, badge, badgePainter) = security.instructionMatches
    val painter = badgePainter.methodReference
    val instructions = security.method.instructions.toList()
    val iconCall = instructions.indexOfFirst { it.getReference<MethodReference>()?.let(::descriptor) == descriptor(painter) }
    if (iconCall < 0 || iconCall >= badge.index) {
        throw PatchException("No security center icon before its badge in ${descriptor(security.method)}")
    }
    val iconRegister = (instructions[iconCall] as FiveRegisterInstruction).registerC
    security.method.addInstructionsAtControlFlowLabel(
        badge.index,
        "invoke-static {}, $PASS_NAVIGATION_BAR_CLASS->showSecurityBadge()V",
    )
    security.method.addInstructionsAtControlFlowLabel(
        iconCall,
        "invoke-static { v$iconRegister }, $PASS_NAVIGATION_BAR_CLASS->showSecurityIcon(I)V",
    )
    val profile = profileIconFingerprint(painter).match()
    val (indicator, _, user) = profile.instructionMatches
    profile.method.addInstructionsAtControlFlowLabel(
        user.index,
        "invoke-static {}, $PASS_NAVIGATION_BAR_CLASS->showProfileIcon()V",
    )
    profile.method.addInstructionsAtControlFlowLabel(
        indicator.index,
        "invoke-static {}, $PASS_NAVIGATION_BAR_CLASS->markPlanIndicator()V",
    )
}

internal fun installPassTabIcons() {
    fun ids(type: ResourceType, names: List<String>) = arrayStub(
        "I",
        names.map { name -> if (hasResourceId(type, name)) "const v1, ${resourceId(type, name)}" else null },
    )
    mutableClassDefBy(PASS_TAB_ICONS_CLASS).apply {
        replaceStub("iconIds", 3, ids(ResourceType.DRAWABLE, HOST_TABS.map(HostTab::icon)))
        replaceStub("labelIds", 3, ids(ResourceType.STRING, HOST_TABS.map(HostTab::label)))
        replaceResourceIdStubs(
            ResourceType.DRAWABLE,
            mapOf("securityBadgeIcon" to "ic_shield_monitor_badge", "planIndicatorIcon" to "account_unlimited_indicator"),
        )
    }
}
