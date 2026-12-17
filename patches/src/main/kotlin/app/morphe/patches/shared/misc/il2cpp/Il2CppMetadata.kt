/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.il2cpp

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val METADATA_MAGIC = 0xfab11baf.toInt()
private const val VERSION_OFFSET = 4
private const val SECTION_DIRECTORY_OFFSET = 8
private const val SECTION_COUNTS_VERSION = 38
private const val VARIABLE_PARAMETER_INDEX_VERSION = 39
private const val ELEMENT_TYPE_REMOVED_VERSION = 35
private val SUPPORTED_VERSIONS = setOf(31, 39)

private const val STRINGS_SECTION = 2
private const val METHODS_SECTION = 5
private const val PARAMETERS_SECTION = 10
private const val FIELDS_SECTION = 11
private const val GENERIC_CONTAINERS_SECTION = 14
private const val NESTED_TYPES_SECTION = 15
private const val INTERFACE_OFFSETS_SECTION = 18
private const val TYPE_DEFINITIONS_SECTION = 19
private const val IMAGES_SECTION = 20

private const val INT_BYTES = 4
private const val SHORT_BYTES = 2
private const val INTERFACE_OFFSET_VALUE_BYTES = 4
private const val FIELD_NAME_AND_TOKEN_BYTES = 8
private const val TOKEN_ROW_MASK = 0xffffff
private const val METHOD_ATTRIBUTE_STATIC = 0x10
private const val METHOD_ATTRIBUTE_ABSTRACT = 0x400

internal class Il2CppMethod(
    val name: String,
    val parameterCount: Int,
    val row: Int,
    val isStatic: Boolean,
    val isAbstract: Boolean,
)

internal class Il2CppMetadata(bytes: ByteArray) {
    private val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    private val version: Int
    private val sectionEntryBytes: Int
    private val image: Layout
    private val typeDefinition: Layout
    private val method: Layout
    private val field: Layout

    init {
        if (bytes.size < SECTION_DIRECTORY_OFFSET || buffer.getInt(0) != METADATA_MAGIC) {
            throw PatchException(
                "global-metadata.dat does not start with the il2cpp magic 0x${METADATA_MAGIC.toUInt().toString(16)}, " +
                    "so it is encrypted or packed and cannot be read",
            )
        }
        version = buffer.getInt(VERSION_OFFSET)
        if (version !in SUPPORTED_VERSIONS) {
            throw PatchException(
                "global-metadata.dat is il2cpp metadata version $version, " +
                    "only versions ${SUPPORTED_VERSIONS.joinToString()} can be read",
            )
        }
        val hasSectionCounts = version >= SECTION_COUNTS_VERSION
        sectionEntryBytes = if (hasSectionCounts) 3 * INT_BYTES else 2 * INT_BYTES

        val typeIndexWidth = if (hasSectionCounts) typeIndexWidth() else INT_BYTES
        val typeDefinitionIndexWidth = if (hasSectionCounts) indexWidth(sectionCount(TYPE_DEFINITIONS_SECTION)) else INT_BYTES
        val genericContainerIndexWidth = if (hasSectionCounts) indexWidth(sectionCount(GENERIC_CONTAINERS_SECTION)) else INT_BYTES
        val parameterIndexWidth = if (version >= VARIABLE_PARAMETER_INDEX_VERSION) indexWidth(sectionCount(PARAMETERS_SECTION)) else INT_BYTES

        image = Layout(
            IMAGES_SECTION,
            "name" to INT_BYTES, "assembly" to INT_BYTES, "firstType" to typeDefinitionIndexWidth, "typeCount" to INT_BYTES,
            "exportedTypeStart" to typeDefinitionIndexWidth, "exportedTypeCount" to INT_BYTES, "entryPoint" to INT_BYTES, "token" to INT_BYTES,
            "customAttributeStart" to INT_BYTES, "customAttributeCount" to INT_BYTES,
        )
        typeDefinition = Layout(
            TYPE_DEFINITIONS_SECTION,
            *listOfNotNull(
                "name" to INT_BYTES, "namespace" to INT_BYTES, "byvalType" to typeIndexWidth, "declaringType" to typeIndexWidth,
                "parent" to typeIndexWidth, ("elementType" to INT_BYTES).takeIf { version < ELEMENT_TYPE_REMOVED_VERSION },
                "genericContainer" to genericContainerIndexWidth, "flags" to INT_BYTES, "firstField" to INT_BYTES, "firstMethod" to INT_BYTES,
                "firstEvent" to INT_BYTES, "firstProperty" to INT_BYTES, "nestedTypesStart" to INT_BYTES, "interfacesStart" to INT_BYTES,
                "vtableStart" to INT_BYTES, "interfaceOffsetsStart" to INT_BYTES, "methodCount" to SHORT_BYTES, "propertyCount" to SHORT_BYTES,
                "fieldCount" to SHORT_BYTES, "eventCount" to SHORT_BYTES, "nestedTypeCount" to SHORT_BYTES, "vtableCount" to SHORT_BYTES,
                "interfacesCount" to SHORT_BYTES, "interfaceOffsetsCount" to SHORT_BYTES, "bitfield" to INT_BYTES, "token" to INT_BYTES,
            ).toTypedArray(),
        )
        method = Layout(
            METHODS_SECTION,
            "name" to INT_BYTES, "declaringType" to typeDefinitionIndexWidth, "returnType" to typeIndexWidth,
            "returnParameterToken" to INT_BYTES, "parameterStart" to parameterIndexWidth, "genericContainer" to genericContainerIndexWidth,
            "token" to INT_BYTES, "flags" to SHORT_BYTES, "implementationFlags" to SHORT_BYTES, "slot" to SHORT_BYTES, "parameterCount" to SHORT_BYTES,
        )
        field = Layout(FIELDS_SECTION, "name" to INT_BYTES, "type" to typeIndexWidth, "token" to INT_BYTES)
    }

    fun topLevelType(assembly: String, typeName: String, namespace: String = ""): Int {
        val types = imageTypes(assembly).filter {
            typeName(it) == typeName && string(typeDefinition.read(it, "namespace")) == namespace && isTopLevel(it)
        }
        return types.singleOrNull()
            ?: throw PatchException("$assembly has ${types.size} top-level types named ${qualifiedName(namespace, typeName)}")
    }

    private fun qualifiedName(namespace: String, typeName: String) = if (namespace.isEmpty()) typeName else "$namespace.$typeName"

    fun topLevelTypeDeclaring(assembly: String, methodNames: Set<String>): Int {
        val types = imageTypes(assembly).filter { type ->
            isTopLevel(type) && methods(type).map { it.name }.containsAll(methodNames)
        }
        return types.singleOrNull()
            ?: throw PatchException("$assembly has ${types.size} top-level types declaring ${methodNames.joinToString()}")
    }

    fun nestedTypes(type: Int): List<Int> {
        val start = typeDefinition.read(type, "nestedTypesStart")
        val offset = sectionOffset(NESTED_TYPES_SECTION)
        return (0 until typeDefinition.read(type, "nestedTypeCount")).map { buffer.getInt(offset + (start + it) * INT_BYTES) }
    }

    fun typeName(type: Int) = string(typeDefinition.read(type, "name"))

    fun fieldNames(type: Int): List<String> {
        val start = typeDefinition.read(type, "firstField")
        return (start until start + typeDefinition.read(type, "fieldCount")).map { string(field.read(it, "name")) }
    }

    fun methods(type: Int): List<Il2CppMethod> {
        val start = typeDefinition.read(type, "firstMethod")
        return (start until start + typeDefinition.read(type, "methodCount")).map {
            Il2CppMethod(
                string(method.read(it, "name")),
                method.read(it, "parameterCount"),
                method.read(it, "token") and TOKEN_ROW_MASK,
                method.read(it, "flags") and METHOD_ATTRIBUTE_STATIC != 0,
                method.read(it, "flags") and METHOD_ATTRIBUTE_ABSTRACT != 0,
            )
        }
    }

    fun methodRow(assembly: String, typeName: String, namespace: String, methodName: String, parameterCount: Int): Int {
        val type = topLevelType(assembly, typeName, namespace)
        val matches = methods(type).filter { it.name == methodName && it.parameterCount == parameterCount }
        return matches.singleOrNull()?.row
            ?: throw PatchException(
                "${qualifiedName(namespace, typeName)} in $assembly has ${matches.size} methods named $methodName " +
                    "with $parameterCount parameters",
            )
    }

    private fun imageTypes(assembly: String): IntRange {
        val images = (0 until image.count).filter { string(image.read(it, "name")) == assembly }
        val match = images.singleOrNull() ?: throw PatchException("global-metadata.dat has ${images.size} images named $assembly")
        val first = image.read(match, "firstType")
        return first until first + image.read(match, "typeCount")
    }

    private fun typeIndexWidth() = if (sectionCount(INTERFACE_OFFSETS_SECTION) > 0) {
        sectionSize(INTERFACE_OFFSETS_SECTION) / sectionCount(INTERFACE_OFFSETS_SECTION) - INTERFACE_OFFSET_VALUE_BYTES
    } else {
        sectionSize(FIELDS_SECTION) / sectionCount(FIELDS_SECTION) - FIELD_NAME_AND_TOKEN_BYTES
    }

    private fun isTopLevel(type: Int) = typeDefinition.isNull(type, "declaringType")

    private fun sectionOffset(section: Int) = buffer.getInt(SECTION_DIRECTORY_OFFSET + section * sectionEntryBytes)

    private fun sectionSize(section: Int) = buffer.getInt(SECTION_DIRECTORY_OFFSET + section * sectionEntryBytes + INT_BYTES)

    private fun sectionCount(section: Int) = buffer.getInt(SECTION_DIRECTORY_OFFSET + section * sectionEntryBytes + 2 * INT_BYTES)

    private fun indexWidth(count: Int) = when {
        count <= UByte.MAX_VALUE.toInt() -> Byte.SIZE_BYTES
        count <= UShort.MAX_VALUE.toInt() -> Short.SIZE_BYTES
        else -> Int.SIZE_BYTES
    }

    private fun string(index: Int): String {
        val section = sectionOffset(STRINGS_SECTION)
        val limit = section + sectionSize(STRINGS_SECTION)
        val start = section + index
        if (index < 0 || start >= limit) throw PatchException("global-metadata.dat string index $index is out of range")
        var end = start
        while (end < limit && buffer.get(end) != 0.toByte()) end++
        return String(buffer.array(), start, end - start, Charsets.UTF_8)
    }

    private inner class Layout(private val section: Int, vararg fields: Pair<String, Int>) {
        private val offsets = HashMap<String, Pair<Int, Int>>()
        private val size: Int
        val count: Int

        init {
            var at = 0
            fields.forEach { (name, width) ->
                offsets[name] = at to width
                at += width
            }
            size = at
            if (version >= SECTION_COUNTS_VERSION && sectionSize(section) != sectionCount(section) * size) {
                throw PatchException(
                    "global-metadata.dat section $section holds ${sectionCount(section)} records in ${sectionSize(section)} " +
                        "bytes, not $size bytes each",
                )
            }
            count = sectionSize(section) / size
        }

        fun read(record: Int, name: String): Int {
            val (offset, width) = offsets.getValue(name)
            val at = sectionOffset(section) + record * size + offset
            return when (width) {
                Byte.SIZE_BYTES -> buffer.get(at).toInt() and 0xff
                Short.SIZE_BYTES -> buffer.getShort(at).toInt() and 0xffff
                else -> buffer.getInt(at)
            }
        }

        fun isNull(record: Int, name: String): Boolean {
            val (_, width) = offsets.getValue(name)
            val value = read(record, name)
            return if (width == Int.SIZE_BYTES) value < 0 else value == (1 shl (width * Byte.SIZE_BITS)) - 1
        }
    }
}
