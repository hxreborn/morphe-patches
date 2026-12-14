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
package app.hxreborn.extension.deepseek.chat.menu;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;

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

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = MarkdownCopyRowTest.CapturingMessageMenu.class)
public final class MarkdownCopyRowTest {

    private static final String LABEL_RESOURCE = "hx_deepseek_copy_markdown";

    private static final int LABEL_ID = 7;

    private static final Object MESSAGE = new Object();

    private static final Object SESSION = new Object();

    private static String text;

    private static MenuAction action;

    private final MarkdownCopyRow row = new MarkdownCopyRow();

    @Before
    public void initializePreferences() {
        text = null;
        action = null;
        PatchSettings.initialize(new LabelledContext(RuntimeEnvironment.getApplication(), LABEL_ID));
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void copyTheMarkdownWithoutCitations() {
        text = "\n**Water** boils at 100 C.[citation:1]\n";
        row.item(MESSAGE, SESSION);

        action.run(MESSAGE, SESSION);

        Assert.assertEquals("**Water** boils at 100 C.", clipboardText());
    }

    @Test
    public void leaveTheClipboardAloneForAnEmptyReply() {
        text = "[citation:1]";
        row.item(MESSAGE, SESSION);
        ClipboardManager clipboard = clipboard();
        clipboard.setPrimaryClip(ClipData.newPlainText("before", "kept"));

        action.run(MESSAGE, SESSION);

        Assert.assertEquals("kept", clipboardText());
    }

    @Test
    public void leaveTheClipboardAloneWithoutAReplyText() {
        text = null;
        row.item(MESSAGE, SESSION);
        clipboard().setPrimaryClip(ClipData.newPlainText("before", "kept"));

        action.run(MESSAGE, SESSION);

        Assert.assertEquals("kept", clipboardText());
    }

    @Test
    public void buildNoItemWhenTheLabelIsMissing() {
        PatchSettings.initialize(new LabelledContext(RuntimeEnvironment.getApplication(), 0));

        Assert.assertNull(row.item(MESSAGE, SESSION));
        Assert.assertNull(action);
    }

    private static ClipboardManager clipboard() {
        return (ClipboardManager) RuntimeEnvironment.getApplication().getSystemService(Context.CLIPBOARD_SERVICE);
    }

    private static String clipboardText() {
        return clipboard().getPrimaryClip().getItemAt(0).getText().toString();
    }

    private static final class LabelledContext extends ContextWrapper {

        private final Resources resources;

        LabelledContext(Context base, int labelId) {
            super(base);
            Resources baseResources = base.getResources();
            this.resources = new Resources(baseResources.getAssets(), baseResources.getDisplayMetrics(),
                    baseResources.getConfiguration()) {

                @Override
                public int getIdentifier(String name, String defType, String defPackage) {
                    return LABEL_RESOURCE.equals(name) ? labelId : 0;
                }

            };
        }

        @Override
        public Context getApplicationContext() {
            return this;
        }

        @Override
        public Resources getResources() {
            return this.resources;
        }

    }

    @Implements(MessageMenu.class)
    @SuppressWarnings("unused")
    public static final class CapturingMessageMenu {

        @Implementation
        protected static Object item(Object icon, int labelResource, Object message, Object session,
                MenuAction clickAction) {
            action = clickAction;
            return new Object();
        }

        @Implementation
        protected static Object copyIcon() {
            return null;
        }

        @Implementation
        protected static String messageText(Object message) {
            return text;
        }

    }

}
