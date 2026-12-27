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
package app.hxreborn.extension.viber.chats;

import android.widget.TextView;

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

import app.hxreborn.extension.viber.PatchSettings;
import app.hxreborn.extension.viber.settings.AppliedPatches;
import app.hxreborn.extension.viber.settings.PatchSetting;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        shadows = { KeptDeletedMessagesTest.AppliedKeepDeleted.class, KeptDeletedMessagesTest.DeletedLabel.class })
public final class KeptDeletedMessagesTest {

    private static final long KEPT_TOKEN = 41L;

    private static final long OTHER_TOKEN = 42L;

    private static final String EDITED_TEXT = "Edited";

    private static final String DELETED_TEXT = "Cancel";

    @Before
    public void prepare() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @After
    public void reset() {
        PatchSettings.resetToDefaults();
        RuntimeEnvironment.getApplication()
            .getSharedPreferences("hx_viber_kept_deleted_messages", 0)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void keepsIncomingMessageByDefault() {
        Assert.assertTrue(KeptDeletedMessages.keep(true, KEPT_TOKEN));
    }

    @Test
    public void ignoresOwnMessage() {
        Assert.assertFalse(KeptDeletedMessages.keep(false, KEPT_TOKEN));
        TextView label = label();
        Assert.assertFalse(KeptDeletedMessages.updateLabel(label, false, KEPT_TOKEN));
    }

    @Test
    public void ignoresMessageWhenSwitchedOff() {
        PatchSettings.setEnabled(PatchSetting.KEEP_DELETED_MESSAGES.id, false);
        Assert.assertFalse(KeptDeletedMessages.keep(true, KEPT_TOKEN));
        Assert.assertFalse(KeptDeletedMessages.updateLabel(label(), false, KEPT_TOKEN));
    }

    @Test
    public void marksKeptMessageWithDeletedLabel() {
        KeptDeletedMessages.keep(true, KEPT_TOKEN);
        TextView label = label();
        Assert.assertTrue(KeptDeletedMessages.updateLabel(label, false, KEPT_TOKEN));
        Assert.assertEquals(DELETED_TEXT, label.getText().toString());
    }

    @Test
    public void restoresEditedLabelOnRecycledView() {
        KeptDeletedMessages.keep(true, KEPT_TOKEN);
        TextView label = label();
        KeptDeletedMessages.updateLabel(label, false, KEPT_TOKEN);
        Assert.assertTrue(KeptDeletedMessages.updateLabel(label, true, OTHER_TOKEN));
        Assert.assertEquals(EDITED_TEXT, label.getText().toString());
        Assert.assertFalse(KeptDeletedMessages.updateLabel(label, false, OTHER_TOKEN));
    }

    @Test
    public void rememberKeptMessage() {
        KeptDeletedMessages.keep(true, KEPT_TOKEN);
        Assert.assertTrue(KeptDeletedMessages.updateLabel(label(), false, KEPT_TOKEN));
    }

    private static TextView label() {
        TextView label = new TextView(RuntimeEnvironment.getApplication());
        label.setText(EDITED_TEXT);
        return label;
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class AppliedKeepDeleted {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "keepDeletedMessages".equals(key) ? "keepDeletedMessages" : null;
        }

    }

    @Implements(value = KeptDeletedMessages.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class DeletedLabel {

        @Implementation
        protected static int deletedLabelId() {
            return android.R.string.cancel;
        }

    }

}
