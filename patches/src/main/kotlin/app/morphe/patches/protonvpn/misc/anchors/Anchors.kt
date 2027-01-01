/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.anchors

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal open class ToStringFingerprint(prefix: String) : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(string(prefix, StringComparisonType.STARTS_WITH)),
)

internal object ServerGroupToStringFingerprint : ToStringFingerprint("ServerGroup(data=")

private const val EXTENSION_KOTLIN_UNIT_TYPE = "Lkotlin/Unit;"

internal object KotlinUnitToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("kotlin.Unit"),
)

internal val unitClass
    get() = KotlinUnitToStringFingerprint.matchAll().map { it.originalClassDef }.let { classes ->
        classes.singleOrNull { it.type != EXTENSION_KOTLIN_UNIT_TYPE } ?: classes.single()
    }

internal val unitInstanceField
    get() = unitClass.let { unit ->
        "${unit.type}->${unit.staticFields.single { it.type == unit.type }.name}:${unit.type}"
    }

private const val PLAY_BILLING_ACTIVITY = "Lcom/android/billingclient/api/ProxyBillingActivity;"

internal val isPlayBuild
    get() = classDefByOrNull(PLAY_BILLING_ACTIVITY) != null

internal object ServerGroupsMainScreenStateToStringFingerprint :
    ToStringFingerprint("ServerGroupsMainScreenState(selectedFilter=")

internal object VpnUserToStringFingerprint : ToStringFingerprint("VpnUser(userId=")

internal object VpnUserIsFreeUserFingerprint : Fingerprint(
    classFingerprint = VpnUserToStringFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Integer;", name = "intValue"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
    ),
)

internal val vpnUserType
    get() = VpnUserToStringFingerprint.originalClassDef.type

internal fun isFreeUserCall(
    location: InstructionLocation = InstructionLocation.MatchAfterAnywhere(),
) = methodCall(VpnUserIsFreeUserFingerprint.originalMethod, location)

private const val EXTENSION_MEMBERS_CLASS = "Lapp/hxreborn/extension/protonvpn/anchors/Members;"

internal fun setExtensionMember(member: String, value: String) =
    mutableClassDefBy(EXTENSION_MEMBERS_CLASS).methods.single { it.name == member }.returnEarly(value)

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference

internal fun findPropertyField(toString: Fingerprint, property: String): FieldReference {
    toString.match()
    val instructions = toString.originalMethod.implementation!!.instructions.toList()
    val (nextLabels, openingLabel) = instructions
        .mapNotNull { (it.reference() as? StringReference)?.string }
        .filter { it.endsWith("=") }
        .partition { it.startsWith(", ") }
    val labels = openingLabel + nextLabels
    val labelIndex = labels.indexOfFirst { label ->
        label.endsWith("$property=") &&
            label.dropLast(property.length + 1).let { it.endsWith("(") || it.endsWith(", ") }
    }
    if (labelIndex < 0) throw PatchException("No $property in ${toString.originalMethod}")
    val fields = instructions
        .filter { it.opcode.name.startsWith("iget") }
        .mapNotNull { it.reference() as? FieldReference }
        .filter { it.definingClass == toString.originalClassDef.type }
        .distinct()
    if (fields.size != labels.size) {
        throw PatchException("${toString.originalMethod} reads ${fields.size} fields for ${labels.size} labels")
    }
    return fields[labelIndex]
}

private fun propertyGetters(toString: Fingerprint, field: FieldReference) =
    toString.originalClassDef.methods.filter { method ->
        method.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.toList()?.let { body ->
                body.size == 2 && body[0].reference() == field
            } == true
    }

internal fun propertyGetter(toString: Fingerprint, property: String) =
    propertyGetters(toString, findPropertyField(toString, property)).firstOrNull()
        ?: throw PatchException("No getter for $property in ${toString.originalClassDef.type}")

internal fun propertyGetterCall(toString: Fingerprint, property: String): InstructionFilter {
    val field = findPropertyField(toString, property)
    val getters = propertyGetters(toString, field)
    if (getters.isEmpty()) throw PatchException("No getter for $field")
    return anyInstruction(*getters.map { methodCall(it) }.toTypedArray())
}

internal fun propertyRead(toString: Fingerprint, property: String): InstructionFilter {
    val field = findPropertyField(toString, property)
    val read = fieldAccess(field, listOf(Opcode.IGET, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN))
    val getters = propertyGetters(toString, field)
    return anyInstruction(read, *getters.map { methodCall(it) }.toTypedArray())
}

/**
 * Reference keys for every way [property] can be read: the field itself and
 * each trivial getter for it, formatted as the field or method reference an
 * instruction carries. Lets a patch scan a matched method and hook every
 * read, not only the reads its fingerprint happened to match.
 */
internal fun propertyReadReferences(toString: Fingerprint, property: String): Set<String> {
    val field = findPropertyField(toString, property)
    val fieldKey = "${field.definingClass}->${field.name}:${field.type}"
    val getterKeys = propertyGetters(toString, field).map { getter ->
        "${getter.definingClass}->${getter.name}(${getter.parameterTypes.joinToString("")})${getter.returnType}"
    }
    return setOf(fieldKey, *getterKeys.toTypedArray())
}
