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
package app.hxreborn.extension.deepseek.localapi.access;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

public class ApiKeysTest {

    private static final String WELL_FORMED = "sk-hx-[0-9a-f]{64}";

    private static final int SAMPLE_COUNT = 100;

    @Test
    public void generatesWellFormedKeys() {
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            assertWellFormed(ApiKeys.generate());
        }
    }

    @Test
    public void generatesDifferentKeys() {
        Set<String> keys = new HashSet<>();
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            keys.add(ApiKeys.generate());
        }
        Assert.assertEquals(SAMPLE_COUNT, keys.size());
    }

    @Test
    public void generatesAsciiKeysUnderArabicLocale() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("ar-EG-u-nu-arab"));
        try {
            assertWellFormed(ApiKeys.generate());
        } finally {
            Locale.setDefault(original);
        }
    }

    private static void assertWellFormed(String key) {
        Assert.assertTrue(key, key.matches(WELL_FORMED));
    }

}
