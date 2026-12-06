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
package app.hxreborn.extension.viber.settings;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implements;
import org.robolectric.annotation.Implementation;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 }, manifest = Config.NONE, shadows = AppliedPatchRowsTest.HostIcons.class)
@SuppressWarnings("deprecation")
public final class AppliedPatchRowsTest {

    private static final String PATCH_NAME = "Remove chat payment actions";

    private static final String DESCRIPTION = "Explains the selected feature. Includes its full caveat on another line. Needs no shortened text.";

    private static final int NARROW_ROW_WIDTH_PX = 320;

    private static final float LARGE_TEXT_SP = 24f;

    @Test
    @Config(sdk = { 28, 36 }, shadows = { HostIcons.class, LongPatchDescription.class })
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void wrapSwitchDescriptionWithoutEllipsisAtLargeTextSize() {
        Context context = RuntimeEnvironment.getApplication();
        SettingsRows rows = new SettingsRows(context, new SettingsStyle(context));
        LinearLayout card = rows.card();
        app.hxreborn.extension.shared.patchesmenu.RestartReminder reminder = new app.hxreborn.extension.shared.patchesmenu.RestartReminder(
                (prompt) -> Assert.fail("Unexpected reminder"), () -> Assert.fail("Unexpected app restart"));
        rows.switchRow(card, PatchSetting.REMOVE_CHAT_PAYMENTS.icon(), PatchSetting.REMOVE_CHAT_PAYMENTS.title(),
                PatchSetting.REMOVE_CHAT_PAYMENTS.description(context), true,
                reminder.setting(PatchSetting.REMOVE_CHAT_PAYMENTS.key, PatchSetting.REMOVE_CHAT_PAYMENTS.restartPolicy,
                        () -> true),
                (checked) -> {
                });
        LinearLayout row = (LinearLayout) card.getChildAt(0);
        LinearLayout labels = (LinearLayout) row.getChildAt(1);
        TextView description = (TextView) labels.getChildAt(1);
        description.setTextSize(LARGE_TEXT_SP);

        card.measure(View.MeasureSpec.makeMeasureSpec(NARROW_ROW_WIDTH_PX, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        card.layout(0, 0, card.getMeasuredWidth(), card.getMeasuredHeight());

        Assert.assertEquals(DESCRIPTION, description.getText().toString());
        Assert.assertNull(description.getEllipsize());
        Assert.assertTrue(description.getLineCount() > 1);
        for (int line = 0; line < description.getLineCount(); line++) {
            Assert.assertEquals(0, description.getLayout().getEllipsisCount(line));
        }
        Assert.assertTrue(description.getHeight() >= description.getLayout().getHeight());
    }

    @Implements(value = SettingsStyle.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class HostIcons {

        @Implementation
        protected Drawable hostIcon(String name, int tint) {
            return new ColorDrawable(tint);
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class LongPatchDescription {

        @Implementation
        protected static String removeChatPaymentsName() {
            return PATCH_NAME;
        }

        @Implementation
        protected static String removeChatPaymentsDescription() {
            return DESCRIPTION;
        }

    }

}
