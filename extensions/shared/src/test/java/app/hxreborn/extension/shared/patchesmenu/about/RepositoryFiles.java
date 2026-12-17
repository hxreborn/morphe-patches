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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

final class RepositoryFiles {

    private static final String ROOT = "../..";

    private static final String STRINGS = "patches/src/main/resources/addresources/";

    private static final String STRINGS_FILE = "/patchesmenu/strings.xml";

    static final String LICENSE = read("LICENSE");

    static final String NOTICE = read("NOTICE");

    static final List<String> MENU_STRINGS = Arrays.asList(read(STRINGS + "values" + STRINGS_FILE),
            read(STRINGS + "values-bg-rBG" + STRINGS_FILE), read(STRINGS + "values-ru-rRU" + STRINGS_FILE));

    private RepositoryFiles() {
    }

    private static String read(String name) {
        try {
            return new String(Files.readAllBytes(Paths.get(ROOT, name)), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new UncheckedIOException("Cannot read the repository " + name, ex);
        }
    }

}
