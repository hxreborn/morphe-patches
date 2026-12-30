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
package app.hxreborn.extension.deepseek.instructions;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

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
        ShadowToast.reset();
    }

    @After
    public void resetPreferences() {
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
    public void keepAFirstMessageThatAlreadyStartsWithTheSavedText() {
        CustomInstructions.save(INSTRUCTIONS);
        String sent = CustomInstructions.prefix(MESSAGE, null, null);

        Assert.assertEquals(sent, CustomInstructions.prefix(sent, null, null));
    }

    @Test
    public void keepAFirstMessageThatStartsWithEarlierInstructions() {
        CustomInstructions.save(INSTRUCTIONS);
        String sent = CustomInstructions.prefix(MESSAGE, null, null);
        CustomInstructions.save("Answer in Spanish.");

        Assert.assertEquals(sent, CustomInstructions.prefix(sent, null, null));
    }

    @Test
    public void editOnlyTheQuestion() {
        CustomInstructions.save("first\n\nsecond\nthird");
        String sent = CustomInstructions.prefix(MESSAGE, null, null);

        Assert.assertEquals(MESSAGE, CustomInstructions.withoutInstructions(sent, null));
    }

    @Test
    public void editOnlyTheQuestionAfterTheInstructionsChanged() {
        CustomInstructions.save(INSTRUCTIONS);
        String sent = CustomInstructions.prefix(MESSAGE, null, null);
        CustomInstructions.save(INSTRUCTIONS + "\n\nUse short words.");
        String sentLater = CustomInstructions.prefix(MESSAGE, null, null);
        CustomInstructions.save("");

        Assert.assertEquals(MESSAGE, CustomInstructions.withoutInstructions(sent, null));
        Assert.assertEquals(MESSAGE, CustomInstructions.withoutInstructions(sentLater, null));
    }

    @Test
    public void editOnlyTheQuestionAfterReset() {
        CustomInstructions.save(INSTRUCTIONS);
        String sent = CustomInstructions.prefix(MESSAGE, null, null);
        PatchSettings.resetToDefaults();

        Assert.assertEquals(MESSAGE, CustomInstructions.withoutInstructions(sent, null));
    }

    @Test
    public void editOnlyTheQuestionWithInstructionsFromAnEarlierVersion() {
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, INSTRUCTIONS);
        String sent = CustomInstructions.prefix(MESSAGE, null, null);

        Assert.assertEquals(MESSAGE, CustomInstructions.withoutInstructions(sent, null));
        CustomInstructions.save("Answer in Spanish.");
        Assert.assertEquals(MESSAGE, CustomInstructions.withoutInstructions(sent, null));
    }

    @Test
    public void editAnEmptyQuestionSentWithInstructions() {
        CustomInstructions.save(INSTRUCTIONS);

        Assert.assertEquals("", CustomInstructions.withoutInstructions(INSTRUCTIONS + "\n\n", null));
        Assert.assertEquals("", CustomInstructions.withoutInstructions(INSTRUCTIONS, null));
    }

    @Test
    public void editOtherQuestionsWhole() {
        CustomInstructions.save(INSTRUCTIONS);
        String followUp = INSTRUCTIONS + "\n\n" + MESSAGE;

        Assert.assertEquals(followUp, CustomInstructions.withoutInstructions(followUp, 4));
        Assert.assertEquals(MESSAGE, CustomInstructions.withoutInstructions(MESSAGE, null));
        Assert.assertEquals(INSTRUCTIONS + " " + MESSAGE,
                CustomInstructions.withoutInstructions(INSTRUCTIONS + " " + MESSAGE, null));
        Assert.assertNull(CustomInstructions.withoutInstructions(null, null));
    }

    @Test
    public void sendTheCurrentInstructionsOnceWithAnEditedFirstQuestion() {
        CustomInstructions.save(INSTRUCTIONS);
        String sent = CustomInstructions.prefix(MESSAGE, null, null);
        CustomInstructions.save("Answer in Spanish.");
        String edited = CustomInstructions.withoutInstructions(sent, null) + " And a dog?";

        Assert.assertEquals("Answer in Spanish.\n\n" + MESSAGE + " And a dog?",
                CustomInstructions.prefixEdited(null, edited));
    }

    @Test
    public void sendAnEditedLaterQuestionAsTyped() {
        CustomInstructions.save(INSTRUCTIONS);

        Assert.assertEquals(MESSAGE, CustomInstructions.prefixEdited(4, MESSAGE));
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
    public void keepLineBreaksInsideTheSavedText() {
        CustomInstructions.save("  first\nsecond  ");

        Assert.assertEquals("first\nsecond\n\n" + MESSAGE, CustomInstructions.prefix(MESSAGE, null, null));
    }

    @Test
    public void sendALongTextWhole() {
        String instructions = "a".repeat(100_000);
        CustomInstructions.save(instructions);

        Assert.assertEquals(instructions + "\n\n" + MESSAGE, CustomInstructions.prefix(MESSAGE, null, null));
        ShadowLooper.idleMainLooper();
        Assert.assertNull(ShadowToast.getLatestToast());
    }

    @Test
    public void sendTheMessageAloneAndSaySoWhenBothAreTooLong() {
        CustomInstructions.save("a".repeat(100_000));
        String message = "a".repeat(60_000);

        Assert.assertEquals(message, CustomInstructions.prefix(message, null, null));
        ShadowLooper.idleMainLooper();
        Assert.assertEquals("Sent without your custom instructions. Together with this message they are too long",
                ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void leaveRoomForAMessageAtTheMaximum() {
        String longest = "a".repeat(127_000);
        CustomInstructions.save(longest);

        Assert.assertEquals(100, CustomInstructions.percentOfMaximum(longest));
        Assert.assertTrue(CustomInstructions.prefix("a".repeat(15_000), null, null).startsWith(longest));
    }

    @Test
    public void countOneCharacterOverTheMaximumAsTooLong() {
        Assert.assertEquals(101, CustomInstructions.percentOfMaximum("a".repeat(127_274)));
    }

    @Test
    public void keepTheMenuSummaryShort() {
        Assert.assertEquals(200, CustomInstructions.summary("a".repeat(100_000)).length());
    }

    @Test
    public void collapseLineBreaksInTheMenuSummary() {
        Assert.assertEquals("first second", CustomInstructions.summary("first\n second"));
    }

}
