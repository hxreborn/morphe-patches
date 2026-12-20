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
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import app.morphe.patcher.patch.Compatibility;
import app.morphe.patcher.patch.Patch;

public final class PatchCatalogWriter {

    private static final String CLASS_SUFFIX = "Kt.class";

    private static final String FIELD_SEPARATOR = "\t";

    private static final Pattern SEPARATORS = Pattern.compile("[\t\r\n]+");

    private static final String CHANGELOG_SCOPES_FILE = "changelog-scopes.tsv";

    private static final String SCOPE_KIND = "scope";

    private static final String FAMILY_KIND = "family";

    private static final String ABOUT_INFO_CLASS = "app.morphe.patches.shared.misc.patchesmenu.AboutInfoKt";

    private static final String PATCHES_MENU_SCOPE_FIELD = "PATCHES_MENU_SCOPE";

    private static final String CHANGELOG_FAMILIES_FIELD = "CHANGELOG_FAMILIES";

    private static final String CHANGELOG_ALIASES_METHOD = "changelogAliases";

    private static final String SHARED_EXTENSION_PATCHES_CLASS = "app.morphe.patches.shared.misc.extension."
            + "SharedExtensionPatchesKt";

    private static final String PATCHES_MENU_PAYLOAD_FIELD = "sharedPatchesMenuExtensionPatch";

    private final Patch patchesMenuPayload;

    private final Method changelogAliases;

    private final SortedSet<String> catalogLines = new TreeSet<>();

    private final SortedSet<String> patchesMenuPackages = new TreeSet<>();

    private final SortedSet<String> aliasRows = new TreeSet<>();

    private PatchCatalogWriter() throws ReflectiveOperationException {
        this.patchesMenuPayload = staticField(SHARED_EXTENSION_PATCHES_CLASS, PATCHES_MENU_PAYLOAD_FIELD);
        this.changelogAliases = Class.forName(ABOUT_INFO_CLASS).getDeclaredMethod(CHANGELOG_ALIASES_METHOD,
                Compatibility.class);
    }

    public static void main(String[] args) throws IOException, ReflectiveOperationException {
        Path output = Path.of(args[0]);
        PatchCatalogWriter writer = new PatchCatalogWriter();
        for (Path classes : Arrays.stream(args, 1, args.length).map(Path::of).filter(Files::isDirectory)
                .collect(Collectors.toList())) {
            for (String className : patchClassNames(classes)) {
                writer.addPatches(Class.forName(className));
            }
        }
        Files.createDirectories(output.getParent());
        Files.write(output, writer.catalogLines);
        Files.write(output.resolveSibling(CHANGELOG_SCOPES_FILE), writer.scopeRows());
    }

    private List<String> scopeRows() throws ReflectiveOperationException {
        String patchesMenuScope = staticField(ABOUT_INFO_CLASS, PATCHES_MENU_SCOPE_FIELD);
        Map<String, List<Compatibility>> families = staticField(ABOUT_INFO_CLASS, CHANGELOG_FAMILIES_FIELD);
        List<String> rows = new ArrayList<>();
        this.patchesMenuPackages.forEach((packageName) -> rows.add(row(SCOPE_KIND, patchesMenuScope, packageName)));
        families.forEach((family, members) -> members
            .forEach((member) -> rows.add(row(FAMILY_KIND, family, member.getPackageName()))));
        rows.addAll(this.aliasRows);
        return rows;
    }

    @SuppressWarnings("unchecked")
    private void addPatches(Class<?> type) throws ReflectiveOperationException {
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || !Patch.class.isAssignableFrom(field.getType())) {
                continue;
            }
            field.setAccessible(true);
            Patch patch = (Patch) field.get(null);
            if (patch == null || patch.getName() == null || patch.getCompatibility() == null) {
                continue;
            }
            String name = clean(patch.getName());
            String description = clean(Objects.toString(patch.getDescription(), ""));
            boolean hasPatchesMenu = dependsOn(patch, this.patchesMenuPayload, new HashSet<>());
            for (Compatibility compatibility : patch.getCompatibility()) {
                String packageName = compatibility.getPackageName();
                if (packageName == null) {
                    continue;
                }
                this.catalogLines.add(row(packageName, name, description));
                if (hasPatchesMenu) {
                    this.patchesMenuPackages.add(packageName);
                }
                for (String alias : (List<String>) this.changelogAliases.invoke(null, compatibility)) {
                    this.aliasRows.add(row(FAMILY_KIND, alias, packageName));
                }
            }
        }
    }

    private static List<String> patchClassNames(Path classes) throws IOException {
        try (Stream<Path> files = Files.walk(classes)) {
            return files.filter((file) -> file.getFileName().toString().endsWith(CLASS_SUFFIX))
                .map((file) -> classes.relativize(file).toString().replace(file.getFileSystem().getSeparator(), "."))
                .map((relative) -> relative.substring(0, relative.length() - ".class".length()))
                .collect(Collectors.toList());
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T staticField(String className, String fieldName) throws ReflectiveOperationException {
        Field field = Class.forName(className).getDeclaredField(fieldName);
        field.setAccessible(true);
        return (T) field.get(null);
    }

    private static boolean dependsOn(Patch patch, Patch dependency, Set<Patch> visited) {
        for (Patch direct : patch.getDependencies()) {
            if (direct == dependency || (visited.add(direct) && dependsOn(direct, dependency, visited))) {
                return true;
            }
        }
        return false;
    }

    private static String row(String... fields) {
        return String.join(FIELD_SEPARATOR, fields);
    }

    private static String clean(String value) {
        return SEPARATORS.matcher(value).replaceAll(" ").trim();
    }

}
