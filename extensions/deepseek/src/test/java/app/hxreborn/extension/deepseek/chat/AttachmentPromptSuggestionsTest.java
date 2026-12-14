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
package app.hxreborn.extension.deepseek.chat;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = AttachmentPromptSuggestionsTest.AppliedRemoveAttachmentPromptSuggestions.class)
public final class AttachmentPromptSuggestionsTest {

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        Assert.assertTrue(PatchSettings.removeAttachmentPromptSuggestions());
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void keepSuggestionsOffWhenNotShown() {
        Assert.assertFalse(AttachmentPromptSuggestions.showAttachmentPromptSuggestions(false));
    }

    @Test
    public void removeSuggestionsWhenTheSwitchIsOn() {
        Assert.assertFalse(AttachmentPromptSuggestions.showAttachmentPromptSuggestions(true));
    }

    @Test
    public void keepSuggestionsWhenTheSwitchIsOff() {
        PatchSettings.setEnabled(PatchSettings.REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS, false);

        Assert.assertTrue(AttachmentPromptSuggestions.showAttachmentPromptSuggestions(true));
        Assert.assertFalse(AttachmentPromptSuggestions.showAttachmentPromptSuggestions(false));
    }

    @Test
    public void followTheSwitchWithoutRestarting() {
        PatchSettings.setEnabled(PatchSettings.REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS, false);
        Assert.assertTrue(AttachmentPromptSuggestions.showAttachmentPromptSuggestions(true));

        PatchSettings.setEnabled(PatchSettings.REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS, true);

        Assert.assertFalse(AttachmentPromptSuggestions.showAttachmentPromptSuggestions(true));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedRemoveAttachmentPromptSuggestions {

        @Implementation
        protected static boolean removeAttachmentPromptSuggestions() {
            return true;
        }

    }

}
