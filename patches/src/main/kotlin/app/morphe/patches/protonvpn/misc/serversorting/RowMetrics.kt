/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.serversorting

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.argumentRegisters
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceIntStub
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.cloneMutable
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ROW_METRICS = "${SERVER_SORTING_PACKAGE}RowMetrics;"
private const val LATENCY_TEXT = "$ROW_METRICS->latencyText(I)I"
private const val COMPOSER_PARAMETER = 3
private const val SIGNAL_ICONS = 5
private const val WIDEST_LATENCY_MS = 999
private const val TAG_RADIUS_DP = 8f
private const val CLICKABLE_DEFAULTS = 0xd
private const val OVERFLOW_ELLIPSIS = 2
private const val TEXT_DEFAULTS = 0x1aff8

private val Match.InstructionMatch.register
    get() = getInstruction<OneRegisterInstruction>().registerA

private val Match.InstructionMatch.arguments
    get() = instruction.argumentRegisters().joinToString { "v$it" }

private fun Match.copyComposable(
    name: String,
    startGroup: String,
    endGroup: String,
    edit: MutableMethod.() -> Unit,
): String {
    val (start, shouldCompose) = instructionMatches
    val end = instructionMatches.last()
    val copy = originalMethod.cloneMutable(name = name).apply {
        val composer = getInstruction<OneRegisterInstruction>(end.index + 1).registerA
        val isNode = if (composer == 0) 1 else 0
        removeInstructions(end.index + 1, instructions.size - end.index - 1)
        replaceInstruction(end.index, "move-object/from16 v$composer, v${end.instruction.argumentRegister(0)}")
        addInstructions(
            end.index + 1,
            """
                const/4 v$isNode, 0x0
                invoke-virtual { v$composer, v$isNode }, $endGroup
                return-void
            """,
        )
        edit()
        val composes = getInstruction<OneRegisterInstruction>(shouldCompose.index + 1).registerA
        replaceInstruction(shouldCompose.index + 1, "nop")
        replaceInstruction(shouldCompose.index, "const/4 v$composes, 0x1")
        replaceInstruction(start.index, "invoke-virtual { ${start.arguments} }, $startGroup")
        addInstruction(start.index, "const v${start.instruction.argumentRegister(1)}, ${name.hashCode()}")
    }
    classDef.methods.add(copy)
    return descriptor(copy)
}

private fun MutableMethod.showLatencyText(label: Match.InstructionMatch, latency: String) {
    replaceInstruction(label.index, "invoke-static/range { $latency .. $latency }, $LATENCY_TEXT")
    addInstructions(label.index + 1, "move-result v${label.register}")
}

private fun MutableMethod.replaceRangeCall(call: Match.InstructionMatch, target: String) = call.instruction.argumentRegisters().run {
    replaceInstruction(call.index, "invoke-static/range { v${first()} .. v${last()} }, $target")
}

private fun Match.copyLoadAsLatency(startGroup: String, endGroup: String): String {
    val percent = loadPercentFingerprint(classDef.type).match()
    val (_, _, value, label) = percent.instructionMatches
    val latencyText = percent.copyComposable("hxLatencyText", startGroup, endGroup) {
        showLatencyText(label, "v${value.instruction.argumentRegister(0)}")
    }
    val (padding, fraction, bar, widest, widestText) = instructionMatches.drop(2)
    val (description, text) = instructionMatches.drop(7)
    val latency = fraction.getInstruction<TwoRegisterInstruction>().registerB
    return copyComposable("hxLatency", startGroup, endGroup) {
        replaceRangeCall(text, latencyText)
        showLatencyText(description, "p0")
        replaceRangeCall(widestText, latencyText)
        replaceInstruction(widest.index, "const/16 v${widest.register}, $WIDEST_LATENCY_MS")
        replaceInstruction(
            bar.index,
            "invoke-static { v$latency, v${bar.instruction.argumentRegister(2)} }, $ROW_METRICS->showSignal(ILjava/lang/Object;)V",
        )
        replaceInstruction(padding.index, "const/16 v${padding.register}, 0x0")
    }
}

private fun Match.copyLoad(
    name: String,
    startGroup: String,
    endGroup: String,
    edit: MutableMethod.() -> Unit = {},
): String {
    val padding = instructionMatches[2]
    return copyComposable(name, startGroup, endGroup) {
        replaceInstruction(padding.index, "const/16 v${padding.register}, 0x0")
        edit()
    }
}

private fun Match.copyFeaturesAndLoadAsTagRow(startGroup: String, endGroup: String): String {
    val (features, _, _, loadCall) = instructionMatches.drop(2)
    return copyComposable("hxTagRow", startGroup, endGroup) {
        replaceInstruction(
            loadCall.index,
            "invoke-static { p0, p$COMPOSER_PARAMETER }, $SERVER_SORTING->fillTagRow(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
        removeInstructions(features.index, loadCall.index - features.index)
    }
}

private fun Match.showServerMetrics() {
    val (load, loadCall) = instructionMatches.drop(4)
    method.addInstructionsWithLabels(
        load.index,
        """
            invoke-static { p0, p$COMPOSER_PARAMETER }, $SERVER_SORTING->showServerMetrics(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v${load.register}
            if-nez v${load.register}, :metrics_shown
        """,
        ExternalLabel("metrics_shown", method.getInstruction(loadCall.index + 1)),
    )
}

private fun Match.showTagsAndPlaceMetrics() {
    val (endName, afterName, afterNameColumn) = instructionMatches.drop(3)
    val rowItem = afterName.getInstruction<TwoRegisterInstruction>().registerB
    val composer = endName.instruction.argumentRegister(0)
    listOf(afterNameColumn to "showPlaceMetrics", afterName to "showTags").forEach { (position, show) ->
        method.addInstructionsAtControlFlowLabel(
            position.index,
            "invoke-static { v$rowItem, v$composer }, $SERVER_SORTING->$show(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}

private fun Match.showTitles() {
    val info = instructionMatches[3]
    val composer = instructionMatches[5].instruction.argumentRegister(0)
    val register = info.getInstruction<TwoRegisterInstruction>().registerA
    method.addInstructions(
        info.index + 1,
        """
            move-object/from16 v$register, p0
            move-object/from16 t0, p1
            invoke-static { v$register, t0, v$composer }, $SERVER_SORTING->showTitles(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$register
        """,
    )
}

private fun replaceHostUiStubs(
    header: Match,
    latency: String,
    load: String,
    loadWithoutBar: String,
    tagRow: String,
) {
    val info = InfoButtonFingerprint.match().instructionMatches
    val (clickable, _, typography, readLocal, titleStyle) = info
    val colors = info[5]
    val (text, infoIcon, size) = info.drop(7)
    val (_, badgeStyle, background) = labelBadgeFingerprint(text.methodReference).match().instructionMatches
    val (_, painter, icon) = rowIconFingerprint().match().instructionMatches
    val (modifier, padding, _, headerInfo) = header.instructionMatches
    val (headerType, onOpenInfo, modifierType, composerType) = header.originalMethod.parameterTypes.map(CharSequence::toString)
    val typographyType = titleStyle.fieldReference.definingClass
    val weakColor = info[6].methodReference
    val colorsType = weakColor.definingClass
    val isDark = classDefBy(colorsType).methods.single { it.returnType == "Z" && it.parameterTypes.isEmpty() }
    val openInfo = classDefBy(onOpenInfo).methods.single()
    val serverLoad = ServerLoadInfoFingerprint.originalClassDef.run { fields.single { it.type == type } }
    val shape = ThemeShapesFingerprint.match().instructionMatches.single().methodReference
    val composer = readLocal.methodReference.definingClass

    mutableClassDefBy("${SERVER_SORTING_PACKAGE}HostUi;").apply {
        replaceStub("clickType", 1, "const-class v0, ${clickable.methodReference.parameterTypes[4]}\nreturn-object v0")
        replaceStub("modifier", 1, "sget-object v0, ${descriptor(modifier.fieldReference)}\nreturn-object v0")
        replaceIntStub("infoIcon", infoIcon.getInstruction<WideLiteralInstruction>().wideLiteral)
        replaceResourceIdStubs(ResourceType.STRING, mapOf("infoLabel" to "country_filter_info_label"))
        replaceStub(
            "isDark",
            2,
            """
                ${readColors(composer, colors.fieldReference, readLocal.methodReference, colorsType)}
                invoke-virtual { v0 }, ${descriptor(isDark)}
                move-result v0
                return v0
            """,
        )
        replaceStub(
            "weakColor",
            3,
            """
                ${readColors(composer, colors.fieldReference, readLocal.methodReference, colorsType)}
                invoke-virtual { v0 }, ${descriptor(weakColor)}
                move-result-wide v0
                return-wide v0
            """,
        )
        replaceStub(
            "padding",
            11,
            """
                move-object v0, p0
                check-cast v0, $modifierType
                move v1, p1
                move v2, p2
                move v3, p3
                move v4, p4
                const/4 v5, 0x0
                invoke-static/range { v0 .. v5 }, ${descriptor(padding.methodReference)}
                move-result-object v0
                return-object v0
            """,
        )
        replaceStub(
            "size",
            2,
            """
                check-cast p0, $modifierType
                invoke-static { p0, p1 }, ${descriptor(size.methodReference)}
                move-result-object p0
                return-object p0
            """,
        )
        replaceStub(
            "background",
            4,
            """
                check-cast p0, $modifierType
                const/high16 v0, ${TAG_RADIUS_DP.toRawBits()}
                invoke-static { v0 }, ${descriptor(shape)}
                move-result-object v0
                invoke-static { p0, p1, p2, v0 }, ${descriptor(background.methodReference)}
                move-result-object p0
                return-object p0
            """,
        )
        replaceStub(
            "clickable",
            9,
            """
                move-object v0, p0
                check-cast v0, $modifierType
                const/4 v1, 0x0
                move-object v2, p1
                const/4 v3, 0x0
                move-object v4, p2
                check-cast v4, ${clickable.methodReference.parameterTypes[4]}
                const/16 v5, $CLICKABLE_DEFAULTS
                invoke-static/range { v0 .. v5 }, ${descriptor(clickable.methodReference)}
                move-result-object v0
                return-object v0
            """,
        )
        replaceStub(
            "text",
            26,
            """
                move-object/from16 v0, p5
                check-cast v0, $composer
                sget-object v1, ${descriptor(typography.fieldReference)}
                invoke-virtual { v0, v1 }, ${descriptor(readLocal.methodReference)}
                move-result-object v1
                check-cast v1, $typographyType
                move/from16 v2, p4
                if-eqz v2, :title
                iget-object v15, v1, ${descriptor(badgeStyle.fieldReference)}
                goto :styled
                :title
                iget-object v15, v1, ${descriptor(titleStyle.fieldReference)}
                :styled
                move-object/from16 v16, v0
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                check-cast v1, $modifierType
                move-wide/from16 v2, p2
                const-wide/16 v4, 0x0
                const-wide/16 v6, 0x0
                const/4 v8, 0x0
                const-wide/16 v9, 0x0
                const/4 v11, $OVERFLOW_ELLIPSIS
                const/4 v12, 0x0
                const/4 v13, 0x1
                const/4 v14, 0x0
                const/16 v17, 0x0
                const/16 v18, 0x0
                const v19, $TEXT_DEFAULTS
                invoke-static/range { v0 .. v19 }, ${descriptor(text.methodReference)}
                return-void
            """,
        )
        replaceStub(
            "icon",
            14,
            """
                move-object v5, p5
                check-cast v5, $composerType
                const/4 v0, 0x0
                invoke-static { p0, v0, v5 }, ${descriptor(painter.methodReference)}
                move-result-object v0
                move-object v1, p1
                move-object v2, p2
                check-cast v2, $modifierType
                move-wide v3, p3
                move-object/from16 v5, p5
                check-cast v5, $composerType
                const/4 v6, 0x0
                const/4 v7, 0x0
                invoke-static/range { v0 .. v7 }, ${descriptor(icon.methodReference)}
                return-void
            """,
        )
        replaceStub("latency", 4, showNumber(latency, modifierType, composerType))
        replaceStub("load", 4, showNumber(load, modifierType, composerType))
        replaceStub("loadWithoutBar", 4, showNumber(loadWithoutBar, modifierType, composerType))
        replaceStub(
            "tagRow",
            7,
            """
                move-object v0, p0
                check-cast v0, $serverItemType
                const/4 v1, 0x0
                const/4 v2, 0x0
                move-object v3, p1
                check-cast v3, $composerType
                const/4 v4, 0x0
                invoke-static/range { v0 .. v4 }, $tagRow
                return-void
            """,
        )
        replaceStub(
            "info",
            1,
            """
                check-cast p0, $headerType
                iget-object p0, p0, ${descriptor(headerInfo.fieldReference)}
                return-object p0
            """,
        )
        replaceStub(
            "openInfo",
            2,
            """
                check-cast p0, $headerType
                iget-object p0, p0, ${descriptor(headerInfo.fieldReference)}
                if-nez p0, :open
                sget-object p0, ${descriptor(serverLoad)}
                :open
                check-cast p1, $onOpenInfo
                invoke-interface { p1, p0 }, ${descriptor(openInfo)}
                return-void
            """,
        )
    }
}

private fun readColors(composer: String, colors: FieldReference, readLocal: MethodReference, colorsType: String) = """
    check-cast p0, $composer
    sget-object v0, ${descriptor(colors)}
    invoke-virtual { p0, v0 }, ${descriptor(readLocal)}
    move-result-object v0
    check-cast v0, $colorsType
"""

private fun showNumber(target: String, modifierType: String, composerType: String) = """
    check-cast p1, $modifierType
    check-cast p2, $composerType
    const/4 v0, 0x0
    invoke-static { p0, v0, p2, p1 }, $target
    return-void
"""

internal fun showColumns() {
    copyResources("protonvpn", ResourceGroup("drawable", *Array(SIGNAL_ICONS) { "hx_protonvpn_signal_$it.xml" }))
    val header = headerRowFingerprint().match()
    val featuresAndLoad = featuresAndLoadFingerprint().match()
    val row = rowFingerprint().match()
    val startGroup = descriptor(row.instructionMatches[1].methodReference)
    val endGroup = descriptor(row.instructionMatches[2].methodReference)
    val load = loadFingerprint(featuresAndLoad.classDef.type).match()
    replaceHostUiStubs(
        header,
        load.copyLoadAsLatency(startGroup, endGroup),
        load.copyLoad("hxLoad", startGroup, endGroup),
        load.copyLoad("hxLoadWithoutBar", startGroup, endGroup) {
            replaceInstruction(load.instructionMatches[4].index, "nop")
        },
        featuresAndLoad.copyFeaturesAndLoadAsTagRow(startGroup, endGroup),
    )
    row.showTagsAndPlaceMetrics()
    featuresAndLoad.showServerMetrics()
    header.showTitles()
}
