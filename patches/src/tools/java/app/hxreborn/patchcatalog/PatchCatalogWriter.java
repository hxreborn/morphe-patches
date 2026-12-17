/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.patchcatalog;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Stream;

import app.morphe.patcher.patch.Compatibility;
import app.morphe.patcher.patch.Patch;

public final class PatchCatalogWriter {

    private static final String CLASS_SUFFIX = "Kt.class";

    private static final String FIELD_SEPARATOR = "\t";

    private static final String SEPARATORS = "[\t\r\n]+";

    private static final String CHANGELOG_SCOPES_FILE = "changelog-scopes.tsv";

    private static final String SCOPE_KIND = "scope";

    private static final String FAMILY_KIND = "family";

    private static final String ABOUT_INFO_CLASS = "app.morphe.patches.shared.misc.patchesmenu.AboutInfoKt";

    private static final String PATCHES_MENU_SCOPE_FIELD = "PATCHES_MENU_SCOPE";

    private static final String CHANGELOG_FAMILIES_FIELD = "CHANGELOG_FAMILIES";

    private static final String SHARED_EXTENSION_PATCHES_CLASS = "app.morphe.patches.shared.misc.extension."
            + "SharedExtensionPatchesKt";

    private static final String PATCHES_MENU_PAYLOAD_FIELD = "sharedPatchesMenuExtensionPatch";

    private PatchCatalogWriter() {
    }

    public static void main(String[] args) throws IOException, ReflectiveOperationException {
        Path output = Paths.get(args[0]);
        SortedSet<String> lines = new TreeSet<>();
        SortedSet<String> patchesMenuPackages = new TreeSet<>();
        Patch patchesMenuPayload = staticField(SHARED_EXTENSION_PATCHES_CLASS, PATCHES_MENU_PAYLOAD_FIELD);
        for (int index = 1; index < args.length; index++) {
            Path classes = Paths.get(args[index]);
            if (Files.isDirectory(classes)) {
                for (String className : patchClassNames(classes)) {
                    addPatches(Class.forName(className), patchesMenuPayload, lines, patchesMenuPackages);
                }
            }
        }
        Files.createDirectories(output.getParent());
        Files.write(output, lines, StandardCharsets.UTF_8);
        String patchesMenuScope = staticField(ABOUT_INFO_CLASS, PATCHES_MENU_SCOPE_FIELD);
        List<String> scopeRows = new ArrayList<>();
        for (String packageName : patchesMenuPackages) {
            scopeRows.add(String.join(FIELD_SEPARATOR, SCOPE_KIND, patchesMenuScope, packageName));
        }
        addFamilyRows(scopeRows);
        Files.write(output.resolveSibling(CHANGELOG_SCOPES_FILE), scopeRows, StandardCharsets.UTF_8);
    }

    private static void addFamilyRows(List<String> scopeRows) throws ReflectiveOperationException {
        Map<String, List<Compatibility>> families = staticField(ABOUT_INFO_CLASS, CHANGELOG_FAMILIES_FIELD);
        for (Map.Entry<String, List<Compatibility>> family : families.entrySet()) {
            for (Compatibility member : family.getValue()) {
                scopeRows.add(String.join(FIELD_SEPARATOR, FAMILY_KIND, family.getKey(), member.getPackageName()));
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T staticField(String className, String fieldName) throws ReflectiveOperationException {
        Field field = Class.forName(className).getDeclaredField(fieldName);
        field.setAccessible(true);
        return (T) field.get(null);
    }

    private static List<String> patchClassNames(Path classes) throws IOException {
        List<String> names = new ArrayList<>();
        try (Stream<Path> files = Files.walk(classes)) {
            files.filter((file) -> file.getFileName().toString().endsWith(CLASS_SUFFIX)).forEach((file) -> {
                String relative = classes.relativize(file).toString().replace(file.getFileSystem().getSeparator(), ".");
                names.add(relative.substring(0, relative.length() - ".class".length()));
            });
        }
        return names;
    }

    private static void addPatches(Class<?> type, Patch patchesMenuPayload, SortedSet<String> lines,
            SortedSet<String> patchesMenuPackages) throws IllegalAccessException {
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || !Patch.class.isAssignableFrom(field.getType())) {
                continue;
            }
            field.setAccessible(true);
            Patch patch = (Patch) field.get(null);
            if (patch == null || patch.getName() == null || patch.getCompatibility() == null) {
                continue;
            }
            String description = (patch.getDescription() != null) ? patch.getDescription() : "";
            boolean hasPatchesMenu = dependsOn(patch, patchesMenuPayload, new HashSet<>());
            for (Compatibility compatibility : patch.getCompatibility()) {
                if (compatibility.getPackageName() != null) {
                    lines.add(String.join(FIELD_SEPARATOR, compatibility.getPackageName(), clean(patch.getName()),
                            clean(description)));
                    if (hasPatchesMenu) {
                        patchesMenuPackages.add(compatibility.getPackageName());
                    }
                }
            }
        }
    }

    private static boolean dependsOn(Patch patch, Patch dependency, Set<Patch> visited) {
        for (Patch direct : patch.getDependencies()) {
            if (direct == dependency || (visited.add(direct) && dependsOn(direct, dependency, visited))) {
                return true;
            }
        }
        return false;
    }

    private static String clean(String value) {
        return value.replaceAll(SEPARATORS, " ").trim();
    }

}
