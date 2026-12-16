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
package app.hxreborn.extension.deepseek.greeting;

import java.lang.reflect.Field;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class CustomGreetingTest {

    private static final String STOCK = "Hello, let's start chatting";

    private static final String CUSTOM = "Good to see you";

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void keepTheStockGreetingWhenNothingIsSaved() {
        Assert.assertEquals(STOCK, CustomGreeting.replace(STOCK));
    }

    @Test
    public void keepAMissingStockGreetingWhenNothingIsSaved() {
        Assert.assertNull(CustomGreeting.replace(null));
    }

    @Test
    public void replaceTheStockGreetingWithTheSavedText() {
        CustomGreeting.save(CUSTOM);

        Assert.assertEquals(CUSTOM, CustomGreeting.replace(STOCK));
    }

    @Test
    public void replaceAMissingStockGreetingWithTheSavedText() {
        CustomGreeting.save(CUSTOM);

        Assert.assertEquals(CUSTOM, CustomGreeting.replace(null));
    }

    @Test
    public void keepTheStockGreetingAfterSavingBlankText() {
        CustomGreeting.save(CUSTOM);
        CustomGreeting.save("  \n ");

        Assert.assertEquals(STOCK, CustomGreeting.replace(STOCK));
    }

    @Test
    public void keepTheStockGreetingAfterReset() {
        CustomGreeting.save(CUSTOM);
        PatchSettings.resetToDefaults();

        Assert.assertEquals(STOCK, CustomGreeting.replace(STOCK));
    }

    @Test
    public void keepTheStockGreetingWhilePaused() throws ReflectiveOperationException {
        CustomGreeting.save(CUSTOM);
        PatchSettings.pause();
        try {
            Assert.assertEquals(STOCK, CustomGreeting.replace(STOCK));
        } finally {
            Field paused = PatchSettings.class.getDeclaredField("paused");
            paused.setAccessible(true);
            paused.setBoolean(null, false);
        }
    }

    @Test
    public void collapseWhitespaceIntoOneLine() {
        Assert.assertEquals("Hi there friend", CustomGreeting.normalize("  Hi\n there\t friend "));
    }

    @Test
    public void cutTextAtTheLengthLimit() {
        String typed = new String(new char[CustomGreeting.MAX_LENGTH + 1]).replace('\0', 'a');

        Assert.assertEquals(CustomGreeting.MAX_LENGTH, CustomGreeting.normalize(typed).length());
    }

}
