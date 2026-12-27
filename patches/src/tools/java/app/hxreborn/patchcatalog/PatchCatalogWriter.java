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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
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

    private final SortedSet<String> catalogLines = new TreeSet<>();

    public static void main(String[] args) throws IOException, ReflectiveOperationException {
        Path output = Path.of(args[0]);
        PatchCatalogWriter writer = new PatchCatalogWriter();
        for (Path classes : Arrays.stream(args, 1, args.length)
            .map(Path::of)
            .filter(Files::isDirectory)
            .collect(Collectors.toList())) {
            for (String className : patchClassNames(classes)) {
                writer.addPatches(Class.forName(className));
            }
        }
        Files.createDirectories(output.getParent());
        Files.write(output, writer.catalogLines);
    }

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
            for (Compatibility compatibility : patch.getCompatibility()) {
                String packageName = compatibility.getPackageName();
                if (packageName == null) {
                    continue;
                }
                this.catalogLines.add(String.join(FIELD_SEPARATOR, packageName, name, description));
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

    private static String clean(String value) {
        return SEPARATORS.matcher(value).replaceAll(" ").trim();
    }

}
