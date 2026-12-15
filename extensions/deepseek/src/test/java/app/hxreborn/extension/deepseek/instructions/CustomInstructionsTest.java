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
package app.hxreborn.extension.deepseek.instructions;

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
public final class CustomInstructionsTest {

    private static final String MESSAGE = "What is a cat?";

    private static final String INSTRUCTIONS = "Answer in three bullet points.";

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @After
    public void resetPreferences() throws ReflectiveOperationException {
        Field paused = PatchSettings.class.getDeclaredField("paused");
        paused.setAccessible(true);
        paused.setBoolean(null, false);
        PatchSettings.resetToDefaults();
    }

    @Test
    public void sendTheStockMessageWhenNothingIsSaved() {
        Assert.assertEquals(MESSAGE, CustomInstructions.prefix(MESSAGE, null, null));
    }

    @Test
    public void putTheSavedTextBeforeTheFirstMessageOfANewChat() {
        CustomInstructions.save(INSTRUCTIONS);

        Assert.assertEquals(INSTRUCTIONS + "\n\n" + MESSAGE, CustomInstructions.prefix(MESSAGE, null, null));
    }

    @Test
    public void keepTheMessageOfAnExistingChat() {
        CustomInstructions.save(INSTRUCTIONS);

        Assert.assertEquals(MESSAGE, CustomInstructions.prefix(MESSAGE, 4, null));
    }

    @Test
    public void keepARetriedMessage() {
        CustomInstructions.save(INSTRUCTIONS);

        Assert.assertEquals(MESSAGE, CustomInstructions.prefix(MESSAGE, null, "retry"));
    }

    @Test
    public void keepAMissingMessage() {
        CustomInstructions.save(INSTRUCTIONS);

        Assert.assertNull(CustomInstructions.prefix(null, null, null));
    }

    @Test
    public void keepTheMessageAfterSavingBlankText() {
        CustomInstructions.save(INSTRUCTIONS);
        CustomInstructions.save(" \n ");

        Assert.assertEquals(MESSAGE, CustomInstructions.prefix(MESSAGE, null, null));
    }

    @Test
    public void keepTheMessageAfterReset() {
        CustomInstructions.save(INSTRUCTIONS);
        PatchSettings.resetToDefaults();

        Assert.assertEquals(MESSAGE, CustomInstructions.prefix(MESSAGE, null, null));
    }

    @Test
    public void keepTheMessageWhilePaused() {
        CustomInstructions.save(INSTRUCTIONS);
        PatchSettings.pause();

        Assert.assertEquals(MESSAGE, CustomInstructions.prefix(MESSAGE, null, null));
    }

    @Test
    public void keepLineBreaksInsideTheSavedText() {
        CustomInstructions.save("  first\nsecond  ");

        Assert.assertEquals("first\nsecond\n\n" + MESSAGE, CustomInstructions.prefix(MESSAGE, null, null));
    }

    @Test
    public void cutTextAtTheLengthLimit() {
        String typed = new String(new char[CustomInstructions.MAX_LENGTH + 1]).replace('\0', 'a');

        Assert.assertEquals(CustomInstructions.MAX_LENGTH, CustomInstructions.normalize(typed).length());
    }

    @Test
    public void collapseLineBreaksInTheMenuSummary() {
        Assert.assertEquals("first second", CustomInstructions.summary("first\n second"));
    }

}
