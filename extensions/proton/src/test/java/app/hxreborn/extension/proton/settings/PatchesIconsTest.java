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
package app.hxreborn.extension.proton.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

public final class PatchesIconsTest {

    private static final File DRAWABLES = new File("../../patches/src/main/resources/proton/drawable");

    @Test
    public void everyIconConstantHasADrawableFile() throws IllegalAccessException {
        int icons = 0;
        for (Field field : PatchesIcons.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == String.class
                    && !"PREFIX".equals(field.getName())) {
                final String name = (String) field.get(null);
                assertTrue(name, new File(DRAWABLES, name + ".xml").isFile());
                icons++;
            }
        }
        assertTrue(icons > 0);
    }

    @Test
    public void everyDrawableFileHasAnIconConstant() throws IllegalAccessException {
        final Set<String> names = new HashSet<>();
        for (Field field : PatchesIcons.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == String.class
                    && !"PREFIX".equals(field.getName())) {
                names.add(field.get(null) + ".xml");
            }
        }
        final Set<String> files = new HashSet<>();
        for (String file : DRAWABLES.list()) {
            files.add(file);
        }
        assertEquals(names, files);
    }

    @Test
    public void accountIconsDoNotRepeatWithinFiveAccounts() {
        final Set<String> icons = new HashSet<>();
        for (int index = 0; index < 5; index++) {
            icons.add(PatchesIcons.account(index));
        }
        assertEquals(5, icons.size());
    }

}
