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
package app.hxreborn.extension.deepseek.modellabel;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import android.content.Context;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class ReplyModelsTest {

    private static final String CHAT = "chat-a";

    private static final String OTHER_CHAT = "chat-b";

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
    }

    @After
    public void clearSavedModels() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(ReplyModels.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void unrecordedReplyHasNoModel() {
        Assert.assertNull(ReplyModels.modelType(CHAT, 2));
    }

    @Test
    public void repliesOfOneChatKeepTheirOwnModel() {
        ReplyModels.save(CHAT, 2, "default");
        ReplyModels.save(CHAT, 4, "expert");

        Assert.assertEquals("default", ReplyModels.modelType(CHAT, 2));
        Assert.assertEquals("expert", ReplyModels.modelType(CHAT, 4));
    }

    @Test
    public void sameReplyIdInAnotherChatHasNoModel() {
        ReplyModels.save(CHAT, 2, "vision");

        Assert.assertNull(ReplyModels.modelType(OTHER_CHAT, 2));
    }

    @Test
    public void incompleteReplyStartIsNotRecorded() {
        ReplyModels.save(CHAT, 2, null);
        ReplyModels.save(CHAT, null, "default");
        ReplyModels.save(null, 2, "default");

        Assert.assertNull(ReplyModels.modelType(CHAT, 2));
        Assert.assertNull(ReplyModels.modelType(null, 2));
    }

}
