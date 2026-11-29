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
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonFloatingNavigationBarExtensionPatch
import app.morphe.patches.shared.misc.proton.FLOATING_NAVIGATION_BAR_CLASS
import app.morphe.patches.shared.misc.proton.GLASS_BACKDROP_CLASS
import app.morphe.patches.shared.misc.proton.GraphicsLayerElementFingerprint
import app.morphe.patches.shared.misc.proton.bindNavigationBarPreview
import app.morphe.patches.shared.misc.proton.injectFloatingNavigationBar
import app.morphe.patches.shared.misc.proton.markFloatingNavigationBarPatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.captureScaffoldPageColor
import app.morphe.patches.shared.misc.proton.paddingElementFingerprint
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import java.util.logging.Logger

private val logger = Logger.getLogger("app.morphe.patches.protonvpn.misc.navigationbar")
private const val SCAFFOLD_BACKGROUND_PARAMETER = 6
private const val SCAFFOLD_BACKGROUND_DEFAULT = 0x40
private const val BOTTOM_INSET_SIDE = 0x20
private const val HEX_RADIX = 16
private const val SETTINGS_CONTENT_ARGUMENT = 6
private const val PADDING_VALUES_ARGUMENT = 1
private const val CALLBACK_ARGUMENT = 1
private const val LIST_CONTENT_PADDING_ARGUMENT = 2
private const val PROFILE_BUTTON_COUNT = 2
private const val CLEAR_DEFAULT_CONTENT_PADDING = -5
private const val SELECTED_ITEM_ARGUMENT = 1

@Suppress("unused")
val floatingNavigationBarPatch: Patch = patch(
    name = "Floating navigation bar",
    description = "Adds an option to show the navigation bar as a floating capsule, with optional frosted glass " +
        "and the content behind it blurred. Glass requires Android 12 or later.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(protonFloatingNavigationBarExtensionPatch)
    dependsOn(patchesSettingsPatch)

    execute {
        bindNavigationBarPreview(
            icons = listOf(
                "ic_proton_house",
                "ic_proton_earth",
                "ic_proton_window_terminal",
                "ic_proton_cog_wheel_filled",
            ),
            labels = listOf(
                "bottom_nav_home",
                "bottom_nav_countries",
                "bottom_nav_profiles",
                "botton_nav_settings",
            ),
            showLabels = true,
        )
        markPatchMetadata("floatingNavigationBar", floatingNavigationBarPatch)
        markFloatingNavigationBarPatched()
        val mainBar = MainBottomBarFingerprint.match()
        captureScaffoldPageColor(
            mainScaffoldFingerprint(mainBar.originalClassDef.type).match(),
            SCAFFOLD_BACKGROUND_PARAMETER, SCAFFOLD_BACKGROUND_DEFAULT,
        )
        val (barCall) = mainBar.instructionMatches
        val bar = barCall.methodReference
        val navigation = navigationBarFingerprint(bar).match()
        val (navigationCall) = navigation.instructionMatches
        val nativeBar = navigationCall.methodReference
        val nativeMethod = classDefBy(nativeBar.definingClass).methods.single {
            it.name == nativeBar.name && it.parameterTypes == nativeBar.parameterTypes
        }
        val insetType = nativeBar.parameterTypes.drop(1).first { it != "J" && it != "F" }.toString()
        val composerType = nativeBar.parameterTypes.dropLastWhile { it == "I" }.last().toString()
        val calls = nativeMethod.implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }.distinctBy(::descriptor)
        val insetConstructor = calls.single {
            it.name == "<init>" && it.parameterTypes == listOf(insetType, "I")
        }
        val insetFactory = calls.single {
            it.parameterTypes == listOf(composerType) &&
                classDefByOrNull(it.returnType)?.interfaces?.contains(insetType) == true
        }
        val holder = calls.single {
            it.name == "<init>" &&
                it.parameterTypes == nativeBar.parameterTypes.dropLastWhile { type -> type == "I" }.dropLast(1)
        }.definingClass
        val content = navigationInsetsContentFingerprint(
            holder, insetType, nativeBar.parameterTypes.first().toString(),
        ).match()
        val contentInstructions = content.method.instructions.toList()
        val padding = contentInstructions.mapNotNull { it.getReference<MethodReference>() }.single {
            it.parameterTypes == listOf(nativeBar.parameterTypes.first().toString(), insetType) &&
                it.returnType == nativeBar.parameterTypes.first().toString()
        }
        val sideMatch = navigationInsetSidesFingerprint(nativeBar, insetConstructor).match()
        val (constructorCall) = sideMatch.instructionMatches
        val sidesLoad = insetSidesLoad(sideMatch.method.instructions.toList(), constructorCall.index)
        mutableClassDefBy(FLOATING_NAVIGATION_BAR_CLASS).replaceStub(
            "outerInsets",
            5,
            """
                check-cast p0, ${nativeBar.parameterTypes.first()}
                check-cast p1, $composerType
                invoke-static { p1 }, ${descriptor(insetFactory)}
                move-result-object v1
                new-instance v0, ${insetConstructor.definingClass}
                $sidesLoad
                or-int/lit8 v2, v2, $BOTTOM_INSET_SIDE
                invoke-direct { v0, v1, v2 }, ${descriptor(insetConstructor)}
                invoke-static { p0, v0 }, ${descriptor(padding)}
                move-result-object p0
                return-object p0
            """,
        )
        val heightIndex = contentInstructions.indexOfFirst {
            it.opcode == Opcode.SGET && it.getReference<FieldReference>()?.let { field ->
                field.definingClass == nativeBar.definingClass && field.type == "F"
            } == true
        }
        check(heightIndex >= 0) { "Missing navigation bar height" }
        val heightRegister = (contentInstructions[heightIndex] as OneRegisterInstruction).registerA
        content.method.addInstructions(
            heightIndex + 1,
            """
                invoke-static { v$heightRegister }, $FLOATING_NAVIGATION_BAR_CLASS->height(F)F
                move-result v$heightRegister
            """,
        )
        injectFloatingNavigationBar(navigation.method, navigationCall.index, fixedHeight = true)
        trackNavigationItems(navigation.method)
        val modifierType = nativeBar.parameterTypes.first().toString()
        val navType = mainBar.originalClassDef.methods.filter { it.name == "<init>" }.flatMap { it.parameterTypes }.map(CharSequence::toString).distinct().single { type ->
            classDefByOrNull(type)?.methods?.any {
                it.parameterTypes == listOf(modifierType, composerType, "I") && it.returnType == "V"
            } == true
        }
        installFloatingContentPadding(navType, modifierType)
        val indicatorMatch = navigationIndicatorFingerprint(bar).match()
        val (_, _, _, indicatorResult) = indicatorMatch.instructionMatches
        val indicatorRegister = indicatorResult.getInstruction<OneRegisterInstruction>().registerA
        val indicator = mutableClassDefBy(FLOATING_NAVIGATION_BAR_CLASS).addStaticMethod(
            "indicator",
            listOf("J"),
            "J",
            3,
            """
                invoke-static {}, $FLOATING_NAVIGATION_BAR_CLASS->isEnabled()Z
                move-result v0
                if-eqz v0, :original
                const-wide/16 p0, 0x0
                :original
                return-wide p0
            """,
        )
        indicatorMatch.method.addInstructions(
            indicatorResult.index + 1,
            """
                invoke-static/range { v$indicatorRegister .. v${indicatorRegister + 1} }, $indicator
                move-result-wide v$indicatorRegister
            """,
        )
    }
}

private fun trackNavigationItems(bar: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val itemsType = bar.instructions.filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { it.getReference<TypeReference>()?.type }
        .distinct()
        .single { type ->
            classDefBy(type).methods.any { method ->
                method.implementation?.instructions?.any {
                    it.getReference<MethodReference>()?.isNavigationItemCall() == true
                } == true
            }
        }
    val items = navigationItemsFingerprint(itemsType).match()
    val (itemCall) = items.instructionMatches
    val item = itemCall.methodReference
    val range = itemCall.instruction as? RegisterRangeInstruction ?: error("Expected a range navigation item call")
    val parameters = item.parameterTypes.map(CharSequence::toString)
    val parameterRegisters = parameters.sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt()
    hideItemRipple(item)
    val bridge = mutableClassDefBy(FLOATING_NAVIGATION_BAR_CLASS).addStaticMethod(
        "navigationItem",
        parameters,
        "V",
        parameterRegisters,
        """
            invoke-static { p$SELECTED_ITEM_ARGUMENT }, $FLOATING_NAVIGATION_BAR_CLASS->addItem(Z)V
            invoke-static/range { p0 .. p${parameterRegisters - 1} }, ${descriptor(item)}
            return-void
        """,
    )
    items.method.replaceInstruction(
        itemCall.index,
        "invoke-static/range { v${range.startRegister} .. v${range.startRegister + range.registerCount - 1} }, $bridge",
    )
    items.method.addInstructions(0, "invoke-static {}, $FLOATING_NAVIGATION_BAR_CLASS->beginItems()V")
}

private fun hideItemRipple(item: MethodReference) {
    val method = mutableClassDefBy(item.definingClass).methods.single { descriptor(it) == descriptor(item) }
    val instructions = method.instructions.toList()
    val constructorIndex = instructions.indices.single { index ->
        val instruction = instructions[index]
        val reference = instruction.getReference<MethodReference>()
        instruction.opcode == Opcode.INVOKE_DIRECT && reference?.name == "<init>" &&
            reference.parameterTypes.map(CharSequence::toString).let { it.size == 2 && it[0].startsWith("L") && it[1] == "J" }
    }
    val constructor = instructions[constructorIndex].getReference<MethodReference>()!!
    val call = instructions[constructorIndex] as FiveRegisterInstruction
    val creationIndex = (constructorIndex - 1 downTo 0).first { index ->
        instructions[index].opcode == Opcode.NEW_INSTANCE &&
            (instructions[index] as OneRegisterInstruction).registerA == call.registerC
    }
    val sourceType = constructor.parameterTypes.first().toString()
    val bridge = mutableClassDefBy(FLOATING_NAVIGATION_BAR_CLASS).addStaticMethod(
        "itemIndicationSource",
        listOf(sourceType, "J"),
        constructor.definingClass,
        4,
        """
            invoke-static {}, $FLOATING_NAVIGATION_BAR_CLASS->hidesItemRipple()Z
            move-result v0
            if-eqz v0, :original
            new-instance p0, $sourceType
            invoke-direct { p0 }, $sourceType-><init>()V
            :original
            new-instance v0, ${constructor.definingClass}
            invoke-direct { v0, p0, p1, p2 }, ${descriptor(constructor)}
            return-object v0
        """,
    )
    method.replaceInstruction(
        constructorIndex,
        "invoke-static { v${call.registerD}, v${call.registerE}, v${call.registerF} }, $bridge",
    )
    method.addInstructions(constructorIndex + 1, "move-result-object v${call.registerC}")
    method.replaceInstruction(creationIndex, "nop")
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
    val extension = mutableClassDefBy(FLOATING_NAVIGATION_BAR_CLASS)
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
            invoke-static {}, $FLOATING_NAVIGATION_BAR_CLASS->isEnabled()Z
            move-result v0
            if-eqz v0, :original
            if-eqz p0, :original
            sput-object p0, ${descriptor(footprint)}
            new-instance v0, $FLOATING_NAVIGATION_BAR_CLASS
            const/4 v1, 0x0
            invoke-direct { v0, p0, v1 }, $FLOATING_NAVIGATION_BAR_CLASS-><init>(${paddingType}Z)V
            return-object v0
            :original
            return-object p0
        """,
    )
    installContentClearance(modifierType, paddingType, footprintHeight)
    val content = mainContentPaddingFingerprint(navType, modifierType, paddingType).matchOrNull()
    if (content == null) {
        logger.warning("Skipped the main content clearance and glass source: no main content padding")
        return
    }
    val (paddingCall, paddingResult) = content.instructionMatches
    val modifierRegister = paddingResult.getInstruction<OneRegisterInstruction>().registerA
    content.method.addInstructions(
        paddingResult.index + 1,
        """
            invoke-static/range { v$modifierRegister .. v$modifierRegister }, $GLASS_BACKDROP_CLASS->source(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$modifierRegister
            check-cast v$modifierRegister, $modifierType
        """,
    )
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
    val extension = mutableClassDefBy(FLOATING_NAVIGATION_BAR_CLASS)
    val values = PaddingValuesFingerprint.match().originalClassDef
    val valuesConstructor = values.methods.single { it.name == "<init>" && it.parameterTypes == List(4) { "F" } }
    val reserve = extension.addStaticMethod("reserveContentPadding", listOf(padding), padding, 3, """
        invoke-static {}, $FLOATING_NAVIGATION_BAR_CLASS->isEnabled()Z
        move-result v0
        if-eqz v0, :original
        if-nez p0, :wrap
        new-instance p0, ${values.type}
        const/4 v0, 0x0
        invoke-direct { p0, v0, v0, v0, v0 }, ${descriptor(valuesConstructor)}
        :wrap
        new-instance v0, $FLOATING_NAVIGATION_BAR_CLASS
        const/4 v1, 0x1
        invoke-direct { v0, p0, v1 }, $FLOATING_NAVIGATION_BAR_CLASS-><init>(${padding}Z)V
        return-object v0
        :original
        return-object p0
    """)
    val layer = GraphicsLayerElementFingerprint.match().originalClassDef
    val element = paddingElementFingerprint(layer.superclass!!).match().originalClassDef
    val constructor = element.methods.single { it.name == "<init>" }
    val then = classDefBy(modifier).methods.single { it.parameterTypes == listOf(modifier) && it.returnType == modifier }
    val append = extension.addStaticMethod("appendContentClearance", listOf(modifier), modifier, 6, """
        invoke-static {}, $FLOATING_NAVIGATION_BAR_CLASS->isEnabled()Z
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
            invoke-static {}, $FLOATING_NAVIGATION_BAR_CLASS->isEnabled()Z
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
