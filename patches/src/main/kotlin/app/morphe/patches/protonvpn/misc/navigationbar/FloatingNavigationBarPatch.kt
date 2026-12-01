/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonvpn.misc.navigationbar

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonVpnFloatingNavigationBarExtensionPatch
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_ICONS
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_SETTING_CLASS
import app.morphe.patches.shared.misc.glass.fillFloatingBarSettings
import app.morphe.patches.shared.misc.proton.GraphicsLayerElementFingerprint
import app.morphe.patches.shared.misc.proton.markFloatingNavigationBarRows
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.resolveBackdropHooks
import app.morphe.patches.shared.misc.proton.resolveRoundedLayer
import app.morphe.patches.shared.misc.proton.resolveSizeElement
import app.morphe.patches.shared.misc.proton.paddingElementFingerprint
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.makePublic
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import java.util.logging.Logger

private val logger = Logger.getLogger("app.morphe.patches.protonvpn.misc.navigationbar")
private const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/protonvpn/navigationbar/"
private const val BAR_CLASS = "${EXTENSION_PACKAGE}FloatingNavigationBar;"
private const val CONTENT_PADDING_CLASS = "${EXTENSION_PACKAGE}ContentPadding;"
private const val PROBE_CLASS = "${EXTENSION_PACKAGE}PlaceholderProbe;"
private const val TAB_ROW_CLASS = "${EXTENSION_PACKAGE}NavigationTabRow;"
private const val OVERLAY_CLASS = "${EXTENSION_PACKAGE}NavigationOverlay;"
private const val ROWS_CLASS = "${EXTENSION_PACKAGE}NavigationBarRows;"
private const val NAVIGATION_VIEW_CLASS = "Lapp/hxreborn/extension/shared/glass/FloatingNavigationView;"
private const val CONTEXT = "Landroid/content/Context;"
private const val OBJECT = "Ljava/lang/Object;"
private const val BAR_LAYOUT = "hx_protonvpn_navigation_bar"
private const val ICON_PREFIX = "hx_protonvpn_ic_"
private val SETTING_ICONS = FLOATING_BAR_ICONS + listOf("blur", "opacity", "labels", "reset")
private const val SCAFFOLD_BOTTOM_BAR_ARGUMENT = 3
private const val NAVIGATE_ARGUMENT = 5
private const val BOTTOM_INSET_SIDE = 0x20
private const val HEX_RADIX = 16
private const val PADDING_VALUES_ARGUMENT = 1
private const val SETTINGS_CONTENT_ARGUMENT = 6
private const val CALLBACK_ARGUMENT = 1
private const val LIST_CONTENT_PADDING_ARGUMENT = 2
private const val PROFILE_BUTTON_COUNT = 2
private const val CLEAR_DEFAULT_CONTENT_PADDING = -5
private const val PLACEHOLDER_REGISTERS = 18
private const val MAX_NARROW_REGISTER = 15

private class NavigationTab(val target: String, val icon: String, val selectedIcon: String, val label: String)

private val TABS = listOf(
    NavigationTab("Home", "ic_proton_house", "ic_proton_house_filled", "bottom_nav_home"),
    NavigationTab("Countries", "ic_proton_earth", "ic_proton_earth_filled", "bottom_nav_countries"),
    NavigationTab("Gateways", "ic_proton_servers", "ic_proton_servers_filled", "bottom_nav_gateways"),
    NavigationTab("Profiles", "ic_proton_window_terminal", "ic_proton_window_terminal_filled", "bottom_nav_profiles"),
    NavigationTab("Settings", "ic_proton_cog_wheel", "ic_proton_cog_wheel_filled", "botton_nav_settings"),
)

private val SETTING_STUBS = mapOf(
    "blurStrengthDp" to "$BAR_CLASS->blurStrengthDp($CONTEXT)I",
    "tintAlpha" to "$BAR_CLASS->tintAlpha($CONTEXT)I",
    "labelsMode" to "$BAR_CLASS->labelsMode($CONTEXT)I",
)

private val ID_STUBS = mapOf(
    "sourceId" to "$BAR_CLASS->sourceId()I",
    "iconId" to "$BAR_CLASS->iconId()I",
    "labelId" to "$BAR_CLASS->labelId()I",
)

@Suppress("unused")
val floatingNavigationBarPatch: Patch = patch(
    name = "Floating navigation bar",
    description = "Shows the bottom tabs in a floating glass bar over the page. Uses translucency on Android 13 and earlier.",
    default = false,
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(protonVpnFloatingNavigationBarExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchMetadata("floatingNavigationBar", floatingNavigationBarPatch)
        markFloatingNavigationBarRows(ROWS_CLASS)
        installSettings()
        val mainBar = MainBottomBarFingerprint.match()
        val (barCall) = mainBar.instructionMatches
        val bar = barCall.methodReference
        val navigation = navigationBarFingerprint(bar).match()
        val (navigationCall) = navigation.instructionMatches
        val nativeBar = navigationCall.methodReference
        val nativeMethod = classDefBy(nativeBar.definingClass).methods.single {
            it.name == nativeBar.name && it.parameterTypes == nativeBar.parameterTypes
        }
        val modifierType = nativeBar.parameterTypes.first().toString()
        val insetType = nativeBar.parameterTypes.drop(1).first { it != "J" && it != "F" }.toString()
        val composerType = nativeBar.parameterTypes.dropLastWhile { it == "I" }.last().toString()
        val calls = nativeMethod.implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }
            .distinctBy(::descriptor)
        val insetConstructor = calls.single { it.name == "<init>" && it.parameterTypes == listOf(insetType, "I") }
        val insetFactory = calls.single {
            it.parameterTypes == listOf(composerType) &&
                classDefByOrNull(it.returnType)?.interfaces?.contains(insetType) == true
        }
        val holder = calls.single {
            it.name == "<init>" &&
                it.parameterTypes == nativeBar.parameterTypes.dropLastWhile { type -> type == "I" }.dropLast(1)
        }.definingClass
        val content = navigationInsetsContentFingerprint(holder, insetType, modifierType).match()
        val padding = content.method.instructions.mapNotNull { it.getReference<MethodReference>() }.single {
            it.parameterTypes == listOf(modifierType, insetType) && it.returnType == modifierType
        }
        val sideMatch = navigationInsetSidesFingerprint(nativeBar, insetConstructor).match()
        val (constructorCall) = sideMatch.instructionMatches
        val sidesLoad = insetSidesLoad(sideMatch.method.instructions.toList(), constructorCall.index)
        val insets = """
            move-object/from16 v1, p1
            check-cast v1, $composerType
            invoke-static { v1 }, ${descriptor(insetFactory)}
            move-result-object v1
            new-instance v0, ${insetConstructor.definingClass}
            $sidesLoad
            or-int/lit8 v2, v2, $BOTTOM_INSET_SIDE
            invoke-direct { v0, v1, v2 }, ${descriptor(insetConstructor)}
            invoke-static { v14, v0 }, ${descriptor(padding)}
            move-result-object v14
        """
        installPlaceholder(modifierType, insets)
        bridgeBottomBar(mainBar, bar)
        attachToMainActivity()
        val navType = mainBar.originalClassDef.methods.filter { it.name == "<init>" }.flatMap { it.parameterTypes }
            .map(CharSequence::toString).distinct().single { type ->
                classDefByOrNull(type)?.methods?.any {
                    it.parameterTypes == listOf(modifierType, composerType, "I") && it.returnType == "V"
                } == true
            }
        installFloatingContentPadding(navType, modifierType)
    }
}

private fun installSettings() {
    copyResources(
        "protonvpn",
        ResourceGroup("drawable", *SETTING_ICONS.map { "$ICON_PREFIX$it.xml" }.toTypedArray()),
        ResourceGroup("layout", "$BAR_LAYOUT.xml"),
    )
    val layoutIds = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
        publicIds.createPublicId("layout", BAR_LAYOUT)
        publicIds.getDefinedIds()
    }
    mutableClassDefBy(OVERLAY_CLASS).replaceStub(
        "layoutId",
        1,
        """
            const v0, ${layoutIds.getValue("layout" to BAR_LAYOUT)}
            return v0
        """,
    )
    mutableClassDefBy(FLOATING_BAR_SETTING_CLASS).fillFloatingBarSettings(
        "$BAR_CLASS->preferences($CONTEXT)Landroid/content/SharedPreferences;",
        "floating_navigation_bar_",
        ICON_PREFIX,
    )
    mutableClassDefBy(NAVIGATION_VIEW_CLASS).apply {
        replaceStub(
            "isEnabled",
            2,
            """
                invoke-static { }, $BAR_CLASS->isEnabled()Z
                move-result v0
                return v0
            """,
        )
        ID_STUBS.forEach { (stub, source) ->
            replaceStub(
                stub,
                1,
                """
                    invoke-static { }, $source
                    move-result v0
                    return v0
                """,
            )
        }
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
    val resources = TABS.flatMap { tab ->
        listOf(
            resourceId(ResourceType.DRAWABLE, tab.icon),
            resourceId(ResourceType.DRAWABLE, tab.selectedIcon),
            resourceId(ResourceType.STRING, tab.label),
        )
    }
    mutableClassDefBy(TAB_ROW_CLASS).apply {
        replaceStub(
            "resourceIds",
            3,
            buildString {
                appendLine("const/16 v0, ${resources.size}")
                appendLine("new-array v0, v0, [I")
                resources.forEachIndexed { index, id ->
                    appendLine("const v1, $id")
                    appendLine("const/16 v2, $index")
                    appendLine("aput v1, v0, v2")
                }
                appendLine("return-object v0")
            },
        )
        replaceResourceIdStubs(
            ResourceType.ATTR,
            mapOf("accentAttribute" to "proton_text_accent", "dotAttribute" to "proton_notification_error"),
        )
    }
}

private fun installPlaceholder(modifierType: String, insets: String) {
    val then = classDefBy(modifierType).methods.single {
        it.parameterTypes == listOf(modifierType) && it.returnType == modifierType
    }
    val layer = resolveRoundedLayer()
    val size = resolveSizeElement(layer.elementSuperclass)
    val probe = resolveBackdropHooks()
    with(probe) {
        mutableClassDefBy(PROBE_CLASS).apply {
            fillCoordinateStubs()
            acceptDrawCallbacks()
        }
    }
    mutableClassDefBy(BAR_CLASS).replaceStub(
        "placeholderModifier",
        PLACEHOLDER_REGISTERS,
        """
            move-object/from16 v14, p0
            check-cast v14, $modifierType
            sget-object v1, $PROBE_CLASS->INSTANCE:$PROBE_CLASS
            ${probe.newElement(0, 1)}
            invoke-interface { v14, v0 }, ${descriptor(then)}
            move-result-object v14
            $insets
            ${size.newHeight("move/from16 v2, p2")}
            invoke-interface { v14, v0 }, ${descriptor(then)}
            move-result-object v14
            ${layer.newLayer(cornerRadiusDp = 0f, alpha = 0f, clip = false)}
            invoke-interface { v14, v0 }, ${descriptor(then)}
            move-result-object v14
            return-object v14
        """,
    )
}

private fun bridgeBottomBar(mainBar: Match, bar: MethodReference) {
    val (barCall) = mainBar.instructionMatches
    val call = barCall.instruction as? RegisterRangeInstruction
        ?: throw PatchException("Expected a range call to the bottom bar in ${descriptor(mainBar.method)}")
    val parameters = bar.parameterTypes.map(CharSequence::toString)
    if (parameters.any { it == "J" || it == "D" }) {
        throw PatchException("Unexpected wide bottom bar parameter in ${descriptor(bar)}")
    }
    val composerRegister = parameters.dropLastWhile { it == "I" }.lastIndex
    val bridge = mutableClassDefBy(BAR_CLASS).addStaticMethod(
        "bottomBar",
        parameters,
        "V",
        parameters.size,
        """
            invoke-static { p1, p2, p3, p4, p5 }, $BAR_CLASS->showTabs(ZZ${OBJECT}Ljava/util/Set;$OBJECT)V
            invoke-static { p0, p$composerRegister }, $BAR_CLASS->placeholder($OBJECT$OBJECT)$OBJECT
            move-result-object p0
            check-cast p0, ${parameters.first()}
            invoke-static/range { p0 .. p${parameters.lastIndex} }, ${descriptor(bar)}
            return-void
        """,
    )
    mainBar.method.replaceInstruction(
        barCall.index,
        "invoke-static/range { v${call.startRegister} .. v${call.startRegister + call.registerCount - 1} }, $bridge",
    )
    installTargets(parameters[SCAFFOLD_BOTTOM_BAR_ARGUMENT], parameters[NAVIGATE_ARGUMENT])
}

private fun installTargets(targetType: String, navigateType: String) {
    val clinit = classDefBy(targetType).methods.single { it.name == "<clinit>" }
    val strings = mutableMapOf<Int, String>()
    val named = mutableMapOf<Int, String>()
    val fields = mutableMapOf<String, FieldReference>()
    clinit.implementation!!.instructions.forEach { instruction ->
        when (instruction.opcode) {
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> strings[(instruction as OneRegisterInstruction).registerA] =
                (instruction as ReferenceInstruction).reference.let { (it as StringReference).string }
            Opcode.INVOKE_DIRECT -> {
                val reference = instruction.getReference<MethodReference>()
                if (reference?.name == "<init>" && reference.definingClass in setOf(targetType, "Ljava/lang/Enum;")) {
                    val constructorCall = instruction as FiveRegisterInstruction
                    strings[constructorCall.registerD]?.let { named[constructorCall.registerC] = it }
                }
            }
            Opcode.SPUT_OBJECT -> {
                val field = instruction.getReference<FieldReference>()
                if (field?.type == targetType) {
                    named[(instruction as OneRegisterInstruction).registerA]?.let { fields[it] = field }
                }
            }
            else -> {}
        }
    }
    mutableClassDefBy(BAR_CLASS).replaceStub(
        "targets",
        3,
        buildString {
            appendLine("const/16 v0, ${TABS.size}")
            appendLine("new-array v0, v0, [$OBJECT")
            TABS.forEachIndexed { index, tab ->
                val field = fields[tab.target] ?: throw PatchException("No ${tab.target} navigation target in $targetType")
                appendLine("sget-object v1, ${descriptor(field)}")
                appendLine("const/16 v2, $index")
                appendLine("aput-object v1, v0, v2")
            }
            appendLine("return-object v0")
        },
    )
    val invoke = classDefBy(navigateType).methods.single {
        it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT) && it.returnType == OBJECT
    }
    mutableClassDefBy(BAR_CLASS).replaceStub(
        "invokeNavigate",
        2,
        """
            check-cast p0, $navigateType
            invoke-interface { p0, p1 }, ${descriptor(invoke)}
            return-void
        """,
    )
}

private fun attachToMainActivity() {
    val onCreate = MainActivityOnCreateFingerprint.method
    val activityRegister = onCreate.implementation!!.registerCount - onCreate.parameters.size - 1
    onCreate.instructions.forEach { instruction ->
        if (instruction.opcode.setsRegister() && (instruction as? OneRegisterInstruction)?.registerA == activityRegister) {
            throw PatchException("MainActivity.onCreate reuses its activity register")
        }
    }
    onCreate.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }.reversed()
        .forEach { index ->
            onCreate.addInstructionsAtControlFlowLabel(
                index,
                "invoke-static { p0 }, $BAR_CLASS->attach(Landroid/app/Activity;)V",
            )
        }
}

private fun installFloatingContentPadding(navType: String, modifierType: String) {
    val values = PaddingValuesFingerprint.match().originalClassDef
    val paddingType = values.interfaces.single()
    val constructor = values.methods.single { it.name == "<init>" && it.parameterTypes == List(4) { "F" } }
    val bottomParameter = constructor.implementation!!.registerCount - 1
    val bottomField = constructor.implementation!!.instructions.single {
        it.opcode == Opcode.IPUT && (it as TwoRegisterInstruction).registerA == bottomParameter
    }.getReference<FieldReference>()!!
    val bottom = values.methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "F" &&
            method.implementation?.instructions?.any { it.getReference<FieldReference>() == bottomField } == true
    }
    val extension = mutableClassDefBy(CONTENT_PADDING_CLASS)
    val original = ImmutableField(extension.type, "originalPadding", paddingType, AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, null, null, null)
    extension.fields.add(original.toMutable())
    val reserve = ImmutableField(extension.type, "reservePadding", "Z", AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, null, null, null)
    val footprint = ImmutableField(extension.type, "scaffoldPadding", paddingType, AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null, null)
    extension.fields.add(reserve.toMutable())
    extension.fields.add(footprint.toMutable())
    val footprintHeight = extension.addStaticMethod("bottomFootprint", emptyList(), "F", 1, """
        sget-object v0, ${descriptor(footprint)}
        if-eqz v0, :empty
        invoke-interface { v0 }, $paddingType->${bottom.name}()F
        move-result v0
        return v0
        :empty
        const/4 v0, 0x0
        return v0
    """)
    extension.addMethod(
        "<init>", listOf(paddingType, "Z"), "V", AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value, 3,
        """
            invoke-direct { p0 }, Ljava/lang/Object;-><init>()V
            iput-object p1, p0, ${descriptor(original)}
            iput-boolean p2, p0, ${descriptor(reserve)}
            return-void
        """,
    )
    classDefBy(paddingType).methods.forEach { method ->
        val parameters = method.parameterTypes.map(CharSequence::toString)
        check(method.returnType == "F" && parameters.size <= 1) { "Unexpected padding interface method ${descriptor(method)}" }
        val arguments = if (parameters.isEmpty()) "v0" else "v0, p1"
        val body = if (method.name == bottom.name && parameters == bottom.parameterTypes) {
            """
                iget-boolean v0, p0, ${descriptor(reserve)}
                if-eqz v0, :overlay
                iget-object v0, p0, ${descriptor(original)}
                invoke-interface { v0 }, ${descriptor(method)}
                move-result v0
                invoke-static {}, $footprintHeight
                move-result v1
                add-float/2addr v0, v1
                return v0
                :overlay
                const/4 v0, 0x0
            """
        } else {
            """
                iget-object v0, p0, ${descriptor(original)}
                invoke-interface { $arguments }, ${descriptor(method)}
                move-result v0
            """
        }
        extension.addPatchInterface(paddingType, method.name, "$body\nreturn v0", parameters)
    }
    val wrapper = extension.addStaticMethod(
        "floatingContentPadding", listOf(paddingType), paddingType, 3,
        """
            invoke-static {}, $BAR_CLASS->isEnabled()Z
            move-result v0
            if-eqz v0, :original
            if-eqz p0, :original
            sput-object p0, ${descriptor(footprint)}
            new-instance v0, $CONTENT_PADDING_CLASS
            const/4 v1, 0x0
            invoke-direct { v0, p0, v1 }, $CONTENT_PADDING_CLASS-><init>(${paddingType}Z)V
            return-object v0
            :original
            return-object p0
        """,
    )
    installContentClearance(modifierType, paddingType, footprintHeight)
    val content = mainContentPaddingFingerprint(navType, modifierType, paddingType).matchOrNull()
    if (content == null) {
        logger.warning("Skipped the main content clearance: no main content padding")
        return
    }
    val (paddingCall) = content.instructionMatches
    val register = paddingCall.instruction.argumentRegister(PADDING_VALUES_ARGUMENT)
    content.method.addInstructionsAtControlFlowLabel(
        paddingCall.index,
        """
            invoke-static/range { v$register .. v$register }, $wrapper
            move-result-object v$register
        """.trimIndent(),
    )
}

private fun installContentClearance(modifier: String, padding: String, footprintHeight: String) {
    val extension = mutableClassDefBy(CONTENT_PADDING_CLASS)
    val values = PaddingValuesFingerprint.match().originalClassDef
    val valuesConstructor = values.methods.single { it.name == "<init>" && it.parameterTypes == List(4) { "F" } }
    val reserve = extension.addStaticMethod("reserveContentPadding", listOf(padding), padding, 3, """
        invoke-static {}, $BAR_CLASS->isEnabled()Z
        move-result v0
        if-eqz v0, :original
        if-nez p0, :wrap
        new-instance p0, ${values.type}
        const/4 v0, 0x0
        invoke-direct { p0, v0, v0, v0, v0 }, ${descriptor(valuesConstructor)}
        :wrap
        new-instance v0, $CONTENT_PADDING_CLASS
        const/4 v1, 0x1
        invoke-direct { v0, p0, v1 }, $CONTENT_PADDING_CLASS-><init>(${padding}Z)V
        return-object v0
        :original
        return-object p0
    """)
    val layer = GraphicsLayerElementFingerprint.match().originalClassDef
    val element = paddingElementFingerprint(layer.superclass!!).match().originalClassDef
    val constructor = element.methods.single { it.name == "<init>" }
    listOf(values.type, element.type).forEach { mutableClassDefBy(it).makePublic() }
    val then = classDefBy(modifier).methods.single { it.parameterTypes == listOf(modifier) && it.returnType == modifier }
    val append = extension.addStaticMethod("appendContentClearance", listOf(modifier), modifier, 6, """
        invoke-static {}, $BAR_CLASS->isEnabled()Z
        move-result v0
        if-eqz v0, :original
        new-instance v0, ${element.type}
        const/4 v1, 0x0
        const/4 v2, 0x0
        const/4 v3, 0x0
        invoke-static {}, $footprintHeight
        move-result v4
        invoke-direct { v0, v1, v2, v3, v4 }, ${descriptor(constructor)}
        invoke-interface { p0, v0 }, ${descriptor(then)}
        move-result-object p0
        :original
        return-object p0
    """)
    fun transformArgument(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, index: Int, register: Int, bridge: String) {
        method.addInstructions(index, """
            invoke-static/range { v$register .. v$register }, $bridge
            move-result-object v$register
        """)
    }
    val lambdaType = settingsScreenFingerprint(modifier).matchOrNull()?.let(::settingsContentLambdaType)
    val scrolling = lambdaType?.let { settingsScrollFingerprint(it, modifier, padding).matchOrNull() }
    if (scrolling == null) {
        logger.warning("Skipped the settings list clearance: no settings scroll")
    } else {
        val (_, _, stateCall, _, scrollCall) = scrolling.instructionMatches
        val scrollResult = scrolling.instructionMatches.last()
        if (stateCall.methodReference.returnType == scrollCall.methodReference.parameterTypes[1]) {
            transformArgument(scrolling.method, scrollResult.index + 1, scrollResult.getInstruction<OneRegisterInstruction>().registerA, append)
        } else {
            logger.warning("Skipped the settings list clearance: unexpected scroll state")
        }
    }
    val profileButtons = profileButtonPaddingFingerprint(modifier).matchAll().toList()
    if (profileButtons.size == PROFILE_BUTTON_COUNT) {
        profileButtons.forEach { match ->
            val (_, _, result) = match.instructionMatches
            transformArgument(match.method, result.index + 1, result.getInstruction<OneRegisterInstruction>().registerA, append)
        }
    } else {
        logger.warning("Skipped the profile button clearance: found ${profileButtons.size} buttons")
    }
    val countries = countriesListFingerprint(modifier, padding).matchOrNull()
    if (countries == null) {
        logger.warning("Skipped the countries list clearance: no countries list")
        return
    }
    val (_, listCall) = countries.instructionMatches
    val list = listCall.methodReference
    val listRegister = (listCall.instruction as RegisterRangeInstruction).startRegister
    transformArgument(countries.method, listCall.index, listRegister + LIST_CONTENT_PADDING_ARGUMENT, reserve)
    val recents = recentsListFingerprint(list).matchOrNull()
    if (recents == null) {
        logger.warning("Skipped the recents list clearance: no recents list")
        return
    }
    val (recentsCall) = recents.instructionMatches
    val recentsRange = recentsCall.instruction as? RegisterRangeInstruction
    if (recentsRange == null || recentsCall.instruction.opcode != Opcode.INVOKE_STATIC_RANGE) {
        logger.warning("Skipped the recents list clearance: no static range call")
        return
    }
    val listParameters = list.parameterTypes.map(CharSequence::toString)
    val recentsBridge = extension.addStaticMethod(
        "recentsList",
        listParameters,
        "V",
        listParameters.size + 1,
        """
            invoke-static {}, $BAR_CLASS->isEnabled()Z
            move-result v0
            if-eqz v0, :original
            invoke-static/range { p$LIST_CONTENT_PADDING_ARGUMENT .. p$LIST_CONTENT_PADDING_ARGUMENT }, $reserve
            move-result-object p$LIST_CONTENT_PADDING_ARGUMENT
            and-int/lit8 p${listParameters.lastIndex}, p${listParameters.lastIndex}, $CLEAR_DEFAULT_CONTENT_PADDING
            :original
            invoke-static/range { p0 .. p${listParameters.lastIndex} }, ${descriptor(list)}
            return-void
        """,
    )
    recents.method.replaceInstruction(
        recentsCall.index,
        "invoke-static/range { v${recentsRange.startRegister} .. v${recentsRange.startRegister + recentsRange.registerCount - 1} }, $recentsBridge",
    )
    reserveRecentsHeight(recents.method, footprintHeight)
}

private fun reserveRecentsHeight(recentsList: MethodReference, footprintHeight: String) {
    val home = recentsMaxHeightFingerprint(recentsList).matchOrNull()
    if (home == null) {
        logger.warning("Skipped the home card clearance: no recents height")
        return
    }
    val (toPx, _, _, rounded) = home.instructionMatches
    val density = toPx.instruction as FiveRegisterInstruction
    val height = rounded.getInstruction<OneRegisterInstruction>().registerA
    if (density.registerC > MAX_NARROW_REGISTER || height > MAX_NARROW_REGISTER) {
        logger.warning("Skipped the home card clearance: wide registers")
        return
    }
    val toPxCall = toPx.methodReference
    val invoke = if (toPx.instruction.opcode == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"
    val reserveHeight = mutableClassDefBy(CONTENT_PADDING_CLASS).addStaticMethod(
        "reserveMaxHeight",
        listOf("I", OBJECT),
        "I",
        3,
        """
            invoke-static {}, $BAR_CLASS->isEnabled()Z
            move-result v0
            if-eqz v0, :original
            invoke-static {}, $footprintHeight
            move-result v0
            check-cast p1, ${toPxCall.definingClass}
            $invoke { p1, v0 }, ${descriptor(toPxCall)}
            move-result v0
            float-to-int v0, v0
            sub-int/2addr p0, v0
            :original
            return p0
        """,
    )
    home.method.addInstructions(
        rounded.index + 1,
        """
            invoke-static { v$height, v${density.registerC} }, $reserveHeight
            move-result v$height
        """,
    )
}

private fun insetSidesLoad(instructions: List<Instruction>, constructorIndex: Int): String {
    val window = instructions.subList(maxOf(0, constructorIndex - INSET_CONSTRUCTOR_WINDOW), constructorIndex)
    val field = window.firstNotNullOfOrNull { instruction ->
        instruction.getReference<FieldReference>()?.takeIf { instruction.opcode == Opcode.SGET && it.type == "I" }
    }
    if (field != null) return "sget v2, ${descriptor(field)}"
    val literal = window.firstOrNull { it.opcode == Opcode.CONST_16 } as? NarrowLiteralInstruction
        ?: throw PatchException("No inset sides before the constructor call at $constructorIndex")
    return "const/16 v2, 0x${literal.narrowLiteral.toString(HEX_RADIX)}"
}

private fun settingsContentLambdaType(settings: Match): String? {
    val (_, scaffoldCall) = settings.instructionMatches
    val callbackRegister = (scaffoldCall.instruction as RegisterRangeInstruction).startRegister + SETTINGS_CONTENT_ARGUMENT
    val instructions = settings.method.instructions.toList()
    val callbackResult = instructions.take(scaffoldCall.index).indexOfLast {
        it.opcode == Opcode.MOVE_RESULT_OBJECT && (it as OneRegisterInstruction).registerA == callbackRegister
    }
    if (callbackResult <= 0) return null
    val callbackFactory = instructions[callbackResult - 1]
    val callbackReference = callbackFactory.getReference<MethodReference>() ?: return null
    if (callbackReference.parameterTypes.first() != "I" || callbackReference.parameterTypes.size != 3) return null
    val lambdaRegister = callbackFactory.argumentRegister(CALLBACK_ARGUMENT)
    val allocation = instructions.take(callbackResult - 1).lastOrNull {
        it.opcode == Opcode.NEW_INSTANCE && (it as OneRegisterInstruction).registerA == lambdaRegister
    } ?: return null
    return allocation.getReference<TypeReference>()?.type
}

private fun Instruction.argumentRegister(index: Int): Int = when (this) {
    is RegisterRangeInstruction -> startRegister + index
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG)[index]
    else -> error("Expected method invocation")
}
