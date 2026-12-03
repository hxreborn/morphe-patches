/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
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
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Stream;

import app.morphe.patcher.patch.Compatibility;
import app.morphe.patcher.patch.Patch;

public final class PatchCatalogWriter {

    private static final String CLASS_SUFFIX = "Kt.class";

    private static final String FIELD_SEPARATOR = "\t";

    private static final String SEPARATORS = "[\t\r\n]+";

    private PatchCatalogWriter() {
    }

    public static void main(String[] args) throws IOException, ReflectiveOperationException {
        Path output = Paths.get(args[0]);
        SortedSet<String> lines = new TreeSet<>();
        for (int index = 1; index < args.length; index++) {
            Path classes = Paths.get(args[index]);
            if (Files.isDirectory(classes)) {
                for (String className : patchClassNames(classes)) {
                    addPatches(Class.forName(className), lines);
                }
            }
        }
        Files.createDirectories(output.getParent());
        Files.write(output, lines, StandardCharsets.UTF_8);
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

    private static void addPatches(Class<?> type, SortedSet<String> lines) throws IllegalAccessException {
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
            for (Compatibility compatibility : patch.getCompatibility()) {
                if (compatibility.getPackageName() != null) {
                    lines.add(String.join(FIELD_SEPARATOR, compatibility.getPackageName(), clean(patch.getName()),
                            clean(description)));
                }
            }
        }
    }

    private static String clean(String value) {
        return value.replaceAll(SEPARATORS, " ").trim();
    }

}
