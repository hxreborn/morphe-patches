/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.progress

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.readeraProgressChoicesExtensionPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceMethod
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.asSequence
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import org.w3c.dom.Element

private const val EXTENSION = "Lapp/hxreborn/extension/readera/progress/"
private const val CHOICES = "${EXTENSION}ProgressChoices;"
private const val TEXT = "${EXTENSION}ProgressText;"
private const val PAGE_CHOICES = "Lorg/readera/pref/a0;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val ROW_LISTENER = "Landroid/view/View${'$'}OnClickListener;"

private val CHOICE_CONSTANTS = listOf("CLOCK" to "clock", "BATTERY" to "battery")

private fun publicNameOf(type: String, id: Long): String =
    document("res/values/public.xml").use { document ->
        document.getElementsByTagName("public").asSequence().map { it as Element }.single {
            it.getAttribute("type") == type && it.getAttribute("id").removePrefix("0x").toLong(16) == id
        }.getAttribute("name")
    }

@Suppress("unused")
val clockAndBatteryProgressPatch = patch(
    name = "Clock and battery page indicators",
    description = "Adds Clock and Battery to the Indicator of pages choices, next to line, page number, percent and off.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(patchesSettingsPatch, disableSignatureChecksPatch, readeraProgressChoicesExtensionPatch)

    execute {
        registerReadEraPatch(
            "Clock and battery page indicators",
            "Adds Clock and Battery to the Indicator of pages choices",
        )

        val enumMatch = ProgressModeFingerprint.matchAll(1..1).single()
        val mode = enumMatch.classDef
        val modeType = mode.type
        val modeFields = mutableMapOf<String, FieldReference>()
        var constantName = ""
        enumMatch.method.instructions.forEach { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            if (instruction.opcode == Opcode.CONST_STRING) {
                constantName = (reference as StringReference).string
            } else if (instruction.opcode == Opcode.SPUT_OBJECT && constantName.isNotEmpty()) {
                modeFields[constantName] = reference as FieldReference
                constantName = ""
            }
        }
        val dotField = modeFields.getValue("DOT_ON_LINE")
        val pageField = modeFields.getValue("PAGE_NUMBER")
        val percentField = modeFields.getValue("PERCENT_READ")
        val noneField = modeFields.getValue("NONE")
        val nameField = mode.fields.single { it.type == "Ljava/lang/String;" && !AccessFlags.STATIC.isSet(it.accessFlags) }
        val valuesMethod = mode.methods.single { it.returnType == "[$modeType" && it.parameterTypes.isEmpty() && AccessFlags.STATIC.isSet(it.accessFlags) && it.name != "values" }

        val choiceFields = CHOICE_CONSTANTS.mapIndexed { index, (name, _) ->
            val field = ImmutableField(
                modeType,
                "hx${name.lowercase().replaceFirstChar { it.uppercase() }}",
                modeType,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value or AccessFlags.ENUM.value,
                null,
                null,
                null,
            ).toMutable()
            mode.fields.add(field)
            index to "$modeType->${field.name}:$modeType"
        }.toMap()

        mode.addMethod(
            "<init>",
            listOf("Ljava/lang/String;", "I", "Ljava/lang/String;"),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.CONSTRUCTOR.value,
            4,
            """
                invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V
                iput-object p3, p0, ${descriptor(nameField)}
                return-void
            """,
        )

        val valuesCall = enumMatch.method.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC && (it as ReferenceInstruction)
                .reference.let { reference -> reference is MethodReference && reference.name == valuesMethod.name && reference.definingClass == modeType }
        }
        check(valuesCall >= 0) { "No call to $modeType->${valuesMethod.name} in the static initializer" }
        val firstNewOrdinal = modeFields.size
        enumMatch.method.addInstructions(
            valuesCall,
            CHOICE_CONSTANTS.mapIndexed { index, (name, value) ->
                """
                    new-instance t0, $modeType
                    const/4 t1, ${firstNewOrdinal + index}
                    const-string t2, "$name"
                    const-string t3, "$value"
                    invoke-direct {t0, t2, t1, t3}, $modeType-><init>(Ljava/lang/String;ILjava/lang/String;)V
                    sput-object t0, ${choiceFields.getValue(index)}
                """
            }.joinToString("\n"),
        )
        val allModes = listOf(dotField, pageField, percentField, noneField).map(::descriptor) + choiceFields.values
        mode.replaceMethod(
            valuesMethod.name,
            3,
            buildString {
                appendLine("const/4 v0, 0x${allModes.size.toString(16)}")
                appendLine("new-array v0, v0, [$modeType")
                allModes.forEachIndexed { index, field ->
                    appendLine("sget-object v1, $field")
                    appendLine("const/4 v2, 0x${index.toString(16)}")
                    appendLine("aput-object v1, v0, v2")
                }
                appendLine("return-object v0")
            },
        )

        val clock = choiceFields.getValue(0)
        val battery = choiceFields.getValue(1)

        val rows = ChoiceRowsFingerprint.matchAll(1..1).single()
        val (layoutLoad, _, firstRow) = rows.instructionMatches
        val handler = choiceHandlerFingerprint(modeType).matchAll(1..1).single().method
        rows.classDef.addMethod(
            "hxChoose",
            listOf("I"),
            "V",
            AccessFlags.PUBLIC.value,
            3,
            """
                if-nez p1, :battery
                sget-object v0, $clock
                goto :choose
                :battery
                sget-object v0, $battery
                :choose
                invoke-virtual {p0, v0}, ${descriptor(handler)}
                invoke-virtual {p0}, Landroid/app/Fragment;->getActivity()Landroid/app/Activity;
                move-result-object v0
                invoke-virtual {v0}, Landroid/app/Activity;->onBackPressed()V
                return-void
            """,
        )
        mutableClassDefBy(CHOICES).replaceStub(
            "choose",
            2,
            """
                check-cast p0, $PAGE_CHOICES
                invoke-virtual {p0, p1}, $PAGE_CHOICES->hxChoose(I)V
                return-void
            """,
        )

        val rowType = firstRow.methodReference.definingClass
        val rowConstructor = firstRow.methodReference
        val rowChecked = rows.method.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference }
            .filterIsInstance<MethodReference>()
            .first { it.definingClass == rowType && it.parameterTypes == listOf("Z") }
        val rowTitle = mutableClassDefBy(rowType).methods.single {
            it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == "V" && AccessFlags.PUBLIC.isSet(it.accessFlags)
        }
        val rowIds = rows.method.instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                (instruction as ReferenceInstruction).reference.let {
                    it is MethodReference && it.definingClass == rowType && it.name == "<init>"
                }
        }.map { (index, instruction) ->
            val idRegister = (instruction as FiveRegisterInstruction).registerE
            val load = (index - 1 downTo 0).first {
                val candidate = rows.method.getInstruction(it)
                candidate.opcode == Opcode.CONST && (candidate as OneRegisterInstruction).registerA == idRegister
            }
            rows.method.getInstruction<WideLiteralInstruction>(load).wideLiteral
        }
        check(rowIds.size == 4) { "Expected four choice rows in the page indicator, found ${rowIds.size}" }
        val percentRowId = rowIds[2]
        val rowLayoutName = publicNameOf("layout", layoutLoad.getInstruction<WideLiteralInstruction>().wideLiteral).let { page ->
            document("res/layout/$page.xml").use { document ->
                document.getElementsByTagName("include").asSequence().map { it as Element }.first {
                    it.getAttribute("android:id") == "@id/${publicNameOf("id", percentRowId)}"
                }.getAttribute("layout").removePrefix("@layout/")
            }
        }
        val rowLayoutId = resourceId(ResourceType.LAYOUT, rowLayoutName)
        val rowsReturn = rows.method.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val modeRegister = rows.method.getInstruction<OneRegisterInstruction>(
            rows.method.instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    (instruction as ReferenceInstruction).reference
                        .let { it is MethodReference && it.definingClass == PAGE_CHOICES && it.parameterTypes.isEmpty() && it.returnType == modeType }
            } + 1,
        ).registerA
        rows.method.addInstructions(
            rowsReturn,
            buildString {
                appendLine("const t0, $percentRowId")
                appendLine("const t1, $rowLayoutId")
                CHOICE_CONSTANTS.indices.forEach { index ->
                    appendLine("invoke-static {p1, t0, t1}, $CHOICES->addRow(Landroid/view/View;II)I")
                    appendLine("move-result t0")
                    appendLine("new-instance t2, $rowType")
                    appendLine("const/4 t3, $index")
                    appendLine("invoke-static {p0, t3}, $CHOICES->listener(Ljava/lang/Object;I)$ROW_LISTENER")
                    appendLine("move-result-object t3")
                    appendLine("const/4 t4, 0x1")
                    appendLine("invoke-direct {t2, p1, t0, t4, t3}, ${descriptor(rowConstructor)}")
                    appendLine("const/4 t3, $index")
                    appendLine("invoke-static {t3}, $CHOICES->label(I)Ljava/lang/String;")
                    appendLine("move-result-object t3")
                    appendLine("invoke-virtual {t2, t3}, $rowType->${rowTitle.name}(Ljava/lang/String;)V")
                    appendLine("sget-object t3, ${choiceFields.getValue(index)}")
                    appendLine("const/4 t4, 0x0")
                    appendLine("if-ne v$modeRegister, t3, :unchecked_$index")
                    appendLine("const/4 t4, 0x1")
                    appendLine(":unchecked_$index")
                    appendLine("invoke-virtual {t2, t4}, ${descriptor(rowChecked)}")
                }
            },
        )

        val update = progressUpdateFingerprint(modeType).matchAll(1..1).single()
        val (_, modeResult) = update.instructionMatches
        val textField = update.classDef.fields.single { it.type == TEXT_VIEW }
        val modeIn = modeResult.getInstruction<OneRegisterInstruction>().registerA
        update.method.addInstructions(
            modeResult.index + 1,
            buildString {
                appendLine("iget-object t0, p0, ${descriptor(textField)}")
                appendLine("invoke-static {t0}, $TEXT->stop(${TEXT_VIEW})V")
                CHOICE_CONSTANTS.indices.forEach { index ->
                    appendLine("sget-object t1, ${choiceFields.getValue(index)}")
                    appendLine("if-ne v$modeIn, t1, :not_$index")
                    appendLine("const/4 t1, $index")
                    appendLine("invoke-static {t0, t1}, $TEXT->show(${TEXT_VIEW}I)V")
                    appendLine("return-void")
                    appendLine(":not_$index")
                }
            },
        )

        val visibility = progressVisibilityFingerprint(modeType, pageField).matchAll(1..1).single()
        val (_, pageLoad, pageCheck) = visibility.instructionMatches
        val textBranch = visibility.method.getInstruction<BuilderOffsetInstruction>(pageCheck.index).target.location.instruction!!
        val visibleMode = pageCheck.getInstruction<TwoRegisterInstruction>().registerA
        val scratch = pageLoad.getInstruction<OneRegisterInstruction>().registerA
        visibility.method.addInstructions(
            pageCheck.index,
            CHOICE_CONSTANTS.indices.joinToString("\n", postfix = "\nsget-object v$scratch, ${descriptor(pageField)}") { index ->
                """
                    sget-object v$scratch, ${choiceFields.getValue(index)}
                    if-eq v$visibleMode, v$scratch, :text_$index
                """
            },
            *CHOICE_CONSTANTS.indices.map { ExternalLabel("text_$it", textBranch) }.toTypedArray(),
        )

        val summaries = progressSummaryFingerprint(modeType).matchAll(2..2)
        summaries.forEach { summary ->
            val (_, settingsCall, _, modeRead, textRead) = summary.instructionMatches
            val settings = settingsCall.methodReference
            val modeFieldRef = modeRead.getInstruction<ReferenceInstruction>().reference as FieldReference
            val textRef = textRead.getInstruction<ReferenceInstruction>().reference as FieldReference
            summary.method.addInstructions(
                0,
                """
                    invoke-static {}, ${descriptor(settings)}
                    move-result-object t0
                    iget-object t0, t0, ${descriptor(modeFieldRef)}
                    iget-object t1, p0, ${descriptor(textRef)}
                    invoke-static {t1, t0}, $CHOICES->summarize(${TEXT_VIEW}Ljava/lang/Enum;)Z
                    move-result t0
                    if-eqz t0, :stock
                    return-void
                """,
                ExternalLabel("stock", summary.method.getInstruction(0)),
            )
        }
    }
}
