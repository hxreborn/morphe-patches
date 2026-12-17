/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.il2cpp

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal const val FIXTURE_BASE_ADDRESS = 0x40000L
internal const val FIXTURE_ALPHA = "Alpha.dll"
internal const val FIXTURE_BETA = "Beta.dll"
internal const val ALPHA = 0
internal const val BETA = 1

private const val METADATA_MAGIC = 0xfab11baf.toInt()
private const val SECTION_COUNT = 31
private const val STRINGS_SECTION = 2
private const val METHODS_SECTION = 5
private const val PARAMETERS_SECTION = 10
private const val FIELDS_SECTION = 11
private const val GENERIC_CONTAINERS_SECTION = 14
private const val NESTED_TYPES_SECTION = 15
private const val INTERFACE_OFFSETS_SECTION = 18
private const val TYPE_DEFINITIONS_SECTION = 19
private const val IMAGES_SECTION = 20
private const val NO_DECLARING_TYPE = -1
private const val METHOD_TOKEN_PREFIX = 0x06000000
internal const val STATIC_METHOD_FLAG = 0x10
internal const val ABSTRACT_METHOD_FLAG = 0x400
private const val INTERFACE_OFFSET_TYPE_BYTES = 2

private const val ELF_HEADER_SIZE = 64
private const val PROGRAM_HEADER_SIZE = 56
private const val SECTION_HEADER_SIZE = 64
private const val DATA_OFFSET = 0x100
private const val POINTER_SIZE = 8
private const val MODULE_SIZE = 32
private const val FUNCTION_SIZE = 8
private const val RELOCATION_SIZE = 24
private const val RELATIVE_RELOCATION = 1027L
private const val JUMP_SLOT_RELOCATION = 1026L
private const val SECTION_TYPE_RELA = 4

internal class FixtureMethod(val name: String, val parameters: Int, val row: Int, val flags: Int = 0) {
    val hasBody get() = flags and ABSTRACT_METHOD_FLAG == 0
}

internal class FixtureType(
    val name: String,
    val namespace: String,
    val declaringType: Int,
    val methods: List<FixtureMethod>,
    val fields: List<String> = emptyList(),
    val nestedTypes: List<Int> = emptyList(),
)

internal class FixtureImage(val name: String, val types: List<FixtureType>)

internal val FIXTURE_IMAGES = listOf(
    FixtureImage(
        FIXTURE_ALPHA,
        listOf(
            FixtureType("Gate", "", NO_DECLARING_TYPE, listOf(FixtureMethod("IsOn", 0, 1), FixtureMethod("IsOn", 1, 2))),
            FixtureType(
                "Helper",
                "Util",
                NO_DECLARING_TYPE,
                listOf(FixtureMethod("IsOn", 0, 3)),
                fields = listOf("other"),
                nestedTypes = listOf(2, 3),
            ),
            FixtureType(
                "Gate",
                "",
                1,
                listOf(
                    FixtureMethod(".ctor", 0, 4),
                    FixtureMethod("a", 1, 5),
                    FixtureMethod("b", 1, 6, STATIC_METHOD_FLAG),
                    FixtureMethod("e", 1, 8, ABSTRACT_METHOD_FLAG),
                ),
                fields = listOf("failureCount"),
            ),
            FixtureType("c", "", 1, listOf(FixtureMethod("d", 0, 7)), fields = listOf("internet")),
        ),
    ),
    FixtureImage(
        FIXTURE_BETA,
        listOf(FixtureType("Gate", "", NO_DECLARING_TYPE, listOf(FixtureMethod("Other", 0, 1), FixtureMethod("IsOn", 0, 2)))),
    ),
)

private class FixtureLayout(version: Int) {
    private val wide = version < 38
    private val typeIndex = if (wide) 4 else INTERFACE_OFFSET_TYPE_BYTES
    private val small = if (wide) 4 else 1
    private val parameterIndex = if (version >= 39) 1 else 4
    val sectionEntry = if (wide) 8 else 12
    val image = listOf("name" to 4, "assembly" to 4, "firstType" to small, "typeCount" to 4, "exportedStart" to small,
        "exportedCount" to 4, "entryPoint" to 4, "token" to 4, "caStart" to 4, "caCount" to 4)
    val type = listOfNotNull("name" to 4, "namespace" to 4, "byval" to typeIndex, "declaringType" to typeIndex,
        "parent" to typeIndex, ("element" to 4).takeIf { version < 35 }, "genericContainer" to small, "flags" to 4,
        "firstField" to 4, "firstMethod" to 4, "firstEvent" to 4, "firstProperty" to 4, "nestedTypesStart" to 4,
        "interfacesStart" to 4, "vtableStart" to 4, "interfaceOffsetsStart" to 4, "methodCount" to 2,
        "propertyCount" to 2, "fieldCount" to 2, "eventCount" to 2, "nestedTypeCount" to 2, "vtableCount" to 2,
        "interfacesCount" to 2, "interfaceOffsetsCount" to 2, "bitfield" to 4, "token" to 4)
    val method = listOf("name" to 4, "declaringType" to small, "returnType" to typeIndex, "returnParameterToken" to 4,
        "parameterStart" to parameterIndex, "genericContainer" to small, "token" to 4, "flags" to 2,
        "implementationFlags" to 2, "slot" to 2, "parameterCount" to 2)
    val field = listOf("name" to 4, "type" to typeIndex, "token" to 4)
    val interfaceOffset = INTERFACE_OFFSET_TYPE_BYTES + 4
}

private class FixtureTable(private val fields: List<Pair<String, Int>>, count: Int) {
    private val size = fields.sumOf { it.second }
    val bytes = ByteArray(size * count)
    val count = count

    fun put(record: Int, name: String, value: Int) {
        var at = record * size
        for ((field, width) in fields) {
            if (field == name) {
                for (byte in 0 until width) bytes[at + byte] = (value shr (byte * 8)).toByte()
                return
            }
            at += width
        }
        error("no field $name")
    }
}

internal fun fixtureMetadata(version: Int = 31): ByteArray {
    val layout = FixtureLayout(version)
    val strings = ByteArrayOutputStream()
    val stringIndexes = HashMap<String, Int>()
    fun string(value: String) = stringIndexes.getOrPut(value) {
        strings.size().also { strings.write(value.toByteArray() + 0) }
    }
    val allTypes = FIXTURE_IMAGES.flatMap { it.types }
    val methods = FixtureTable(layout.method, allTypes.sumOf { it.methods.size })
    val fields = FixtureTable(layout.field, allTypes.sumOf { it.fields.size })
    val types = FixtureTable(layout.type, allTypes.size)
    val images = FixtureTable(layout.image, FIXTURE_IMAGES.size)
    val nested = ByteBuffer.allocate(allTypes.sumOf { it.nestedTypes.size } * 4).order(ByteOrder.LITTLE_ENDIAN)
    var typeIndex = 0
    var methodIndex = 0
    var fieldIndex = 0
    var nestedIndex = 0
    FIXTURE_IMAGES.forEachIndexed { imageIndex, image ->
        images.put(imageIndex, "name", string(image.name))
        images.put(imageIndex, "firstType", typeIndex)
        images.put(imageIndex, "typeCount", image.types.size)
        image.types.forEach { type ->
            types.put(typeIndex, "name", string(type.name))
            types.put(typeIndex, "namespace", string(type.namespace))
            types.put(typeIndex, "declaringType", type.declaringType)
            types.put(typeIndex, "firstMethod", methodIndex)
            types.put(typeIndex, "methodCount", type.methods.size)
            types.put(typeIndex, "firstField", fieldIndex)
            types.put(typeIndex, "fieldCount", type.fields.size)
            types.put(typeIndex, "nestedTypesStart", nestedIndex)
            types.put(typeIndex, "nestedTypeCount", type.nestedTypes.size)
            type.methods.forEach { method ->
                methods.put(methodIndex, "name", string(method.name))
                methods.put(methodIndex, "token", METHOD_TOKEN_PREFIX or method.row)
                methods.put(methodIndex, "flags", method.flags)
                methods.put(methodIndex, "parameterCount", method.parameters)
                methodIndex++
            }
            type.fields.forEach { field ->
                fields.put(fieldIndex++, "name", string(field))
            }
            type.nestedTypes.forEach { nested.putInt(nestedIndex++ * 4, it) }
            typeIndex++
        }
    }
    val sections = listOf(
        Triple(STRINGS_SECTION, strings.toByteArray(), strings.size()),
        Triple(METHODS_SECTION, methods.bytes, methods.count),
        Triple(PARAMETERS_SECTION, ByteArray(0), 0),
        Triple(FIELDS_SECTION, fields.bytes, fields.count),
        Triple(GENERIC_CONTAINERS_SECTION, ByteArray(0), 0),
        Triple(NESTED_TYPES_SECTION, nested.array(), nestedIndex),
        Triple(INTERFACE_OFFSETS_SECTION, ByteArray(layout.interfaceOffset), 1),
        Triple(TYPE_DEFINITIONS_SECTION, types.bytes, types.count),
        Triple(IMAGES_SECTION, images.bytes, images.count),
    )
    val headerSize = 8 + SECTION_COUNT * layout.sectionEntry
    val output = ByteBuffer.allocate(headerSize + sections.sumOf { it.second.size }).order(ByteOrder.LITTLE_ENDIAN)
    output.putInt(0, METADATA_MAGIC)
    output.putInt(4, version)
    var offset = headerSize
    sections.forEach { (section, content, count) ->
        val entry = 8 + section * layout.sectionEntry
        output.putInt(entry, offset)
        output.putInt(entry + 4, content.size)
        if (layout.sectionEntry == 12) output.putInt(entry + 8, count)
        output.position(offset)
        output.put(content)
        offset += content.size
    }
    return output.array()
}

internal fun fixtureLibrary(): ByteArray {
    val methodCounts = FIXTURE_IMAGES.map { it.types.sumOf { type -> type.methods.size } }
    val nameOffsets = FIXTURE_IMAGES.indices.map { DATA_OFFSET + it * 16 }
    val modulesOffset = DATA_OFFSET + FIXTURE_IMAGES.size * 16
    val tablesOffset = modulesOffset + FIXTURE_IMAGES.size * MODULE_SIZE
    val tableOffsets = methodCounts.indices.map { tablesOffset + methodCounts.take(it).sum() * POINTER_SIZE }
    val functionsOffset = tablesOffset + methodCounts.sum() * POINTER_SIZE
    val functionOffset = { image: Int, row: Int -> functionsOffset + (methodCounts.take(image).sum() + row - 1) * FUNCTION_SIZE }
    val relocationsOffset = functionsOffset + methodCounts.sum() * FUNCTION_SIZE
    val relocations = mutableListOf<Triple<Long, Long, Long>>()
    FIXTURE_IMAGES.indices.forEach { image ->
        val module = FIXTURE_BASE_ADDRESS + modulesOffset + image * MODULE_SIZE
        relocations += Triple(module, RELATIVE_RELOCATION, FIXTURE_BASE_ADDRESS + nameOffsets[image])
        relocations += Triple(module + 16, RELATIVE_RELOCATION, FIXTURE_BASE_ADDRESS + tableOffsets[image])
        val bodyless = FIXTURE_IMAGES[image].types.flatMap { it.methods }.filterNot { it.hasBody }.map { it.row }
        (1..methodCounts[image]).filterNot { it in bodyless }.forEach { row ->
            relocations += Triple(
                FIXTURE_BASE_ADDRESS + tableOffsets[image] + (row - 1) * POINTER_SIZE,
                RELATIVE_RELOCATION,
                FIXTURE_BASE_ADDRESS + functionOffset(image, row),
            )
        }
    }
    relocations += Triple(FIXTURE_BASE_ADDRESS, JUMP_SLOT_RELOCATION, 0L)
    val sorted = relocations.sortedBy { it.first }
    val sectionsOffset = relocationsOffset + sorted.size * RELOCATION_SIZE
    val output = ByteBuffer.allocate(sectionsOffset + SECTION_HEADER_SIZE * 2).order(ByteOrder.LITTLE_ENDIAN)

    output.putInt(0, 0x464c457f)
    output.put(4, 2)
    output.putShort(0x12, 0xb7)
    output.putLong(0x20, ELF_HEADER_SIZE.toLong())
    output.putLong(0x28, sectionsOffset.toLong())
    output.putShort(0x36, PROGRAM_HEADER_SIZE.toShort())
    output.putShort(0x38, 1)
    output.putShort(0x3a, SECTION_HEADER_SIZE.toShort())
    output.putShort(0x3c, 2)

    val program = ELF_HEADER_SIZE
    output.putInt(program, 1)
    output.putLong(program + 0x08, 0)
    output.putLong(program + 0x10, FIXTURE_BASE_ADDRESS)
    output.putLong(program + 0x20, output.capacity().toLong())

    FIXTURE_IMAGES.forEachIndexed { image, entry ->
        output.position(nameOffsets[image])
        output.put(entry.name.toByteArray() + 0)
        output.putInt(modulesOffset + image * MODULE_SIZE + 8, methodCounts[image])
        (1..methodCounts[image]).forEach { row -> output.putLong(functionOffset(image, row), functionMarker(image, row)) }
    }
    sorted.forEachIndexed { index, (offset, type, addend) ->
        val base = relocationsOffset + index * RELOCATION_SIZE
        output.putLong(base, offset)
        output.putLong(base + 8, type)
        output.putLong(base + 16, addend)
    }
    val relocationSection = sectionsOffset + SECTION_HEADER_SIZE
    output.putInt(relocationSection + 4, SECTION_TYPE_RELA)
    output.putLong(relocationSection + 0x18, relocationsOffset.toLong())
    output.putLong(relocationSection + 0x20, (sorted.size * RELOCATION_SIZE).toLong())
    return output.array()
}

internal fun functionMarker(image: Int, row: Int) = 0x1000L * (image + 1) + row

internal fun fixtureFunctionAddressOf(image: Int, row: Int): Long {
    val methodCounts = FIXTURE_IMAGES.map { it.types.sumOf { type -> type.methods.size } }
    val modulesOffset = DATA_OFFSET + FIXTURE_IMAGES.size * 16
    val tablesOffset = modulesOffset + FIXTURE_IMAGES.size * MODULE_SIZE
    val functionsOffset = tablesOffset + methodCounts.sum() * POINTER_SIZE
    return FIXTURE_BASE_ADDRESS + functionsOffset + (methodCounts.take(image).sum() + row - 1) * FUNCTION_SIZE
}
