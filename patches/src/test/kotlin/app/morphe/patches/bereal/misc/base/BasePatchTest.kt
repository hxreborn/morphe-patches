/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.base

import app.morphe.patcher.patch.Patch
import app.morphe.patches.bereal.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.bereal.misc.fix.version.spoofVersionPatch
import java.lang.reflect.Modifier
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val BEREAL_PACKAGE_PATH = "app/morphe/patches/bereal"
private const val EXPECTED_FEATURE_PATCHES = 22

internal class BasePatchTest {
    @Test
    fun `include signature and version spoofs with every named BeReal patch`() {
        val features = namedBeRealPatches()

        assertEquals(EXPECTED_FEATURE_PATCHES, features.size)
        for (feature in features) {
            assertTrue(feature.allDependencies().containsAll(setOf(spoofSignaturePatch, spoofVersionPatch)), feature.name)
        }
    }

    private fun namedBeRealPatches(): List<Patch> {
        val packageName = BEREAL_PACKAGE_PATH.replace('/', '.')
        val roots = javaClass.classLoader.getResources(BEREAL_PACKAGE_PATH).toList().map { Path.of(it.toURI()) }

        return roots
            .flatMap { root ->
                Files.walk(root).use { paths ->
                    paths
                        .filter { it.fileName.toString().endsWith("Kt.class") }
                        .map { "$packageName.${root.relativize(it).toString().removeSuffix(".class").replace('/', '.')}" }
                        .toList()
                }
            }
            .map { Class.forName(it) }
            .flatMap { it.declaredFields.toList() }
            .filter { Modifier.isStatic(it.modifiers) && Patch::class.java.isAssignableFrom(it.type) }
            .map { field ->
                field.isAccessible = true
                field.get(null) as Patch
            }
            .filter { it.name != null }
            .distinct()
    }

    private fun Patch.allDependencies(): Set<Patch> {
        val dependencies = mutableSetOf<Patch>()

        fun collect(patch: Patch) {
            if (dependencies.add(patch)) patch.dependencies.forEach(::collect)
        }

        collect(this)

        return dependencies
    }
}
