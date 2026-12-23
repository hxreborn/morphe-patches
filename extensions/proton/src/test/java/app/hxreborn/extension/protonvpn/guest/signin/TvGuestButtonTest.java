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
package app.hxreborn.extension.protonvpn.guest.signin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Intent;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;

@RunWith(RobolectricTestRunner.class)
public final class TvGuestButtonTest {

    private Activity activity;

    @Before
    public void startActivity() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
    }

    @Test
    public void buttonIsFocusableAndUsesTheHostText() {
        TvGuestButton.attach(this.activity, new Intent(), android.R.string.ok);

        TextView button = button();

        assertTrue(button.isFocusable());
        assertEquals(this.activity.getString(android.R.string.ok), button.getText().toString());
    }

    @Test
    public void downKeyMovesFocusFromTheButtonToTheHostScreen() {
        View hostScreen = addHostScreen();
        TvGuestButton.attach(this.activity, new Intent(), android.R.string.ok);
        button().requestFocus();

        boolean handled = TvGuestButton.dispatchKeyEvent(this.activity,
                new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN));

        assertTrue(handled);
        assertTrue(hostScreen.hasFocus());
    }

    @Test
    public void upKeyMovesFocusFromTheHostScreenToTheButton() {
        View hostScreen = addHostScreen();
        TvGuestButton.attach(this.activity, new Intent(), android.R.string.ok);
        hostScreen.requestFocus();

        boolean handled = TvGuestButton.dispatchKeyEvent(this.activity,
                new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP));

        assertTrue(handled);
        assertTrue(button().hasFocus());
    }

    @Test
    public void clickingTheButtonOpensTheGuestScreenForAResult() {
        Intent guestIntent = new Intent("guest");
        TvGuestButton.attach(this.activity, guestIntent, android.R.string.ok);
        button().performClick();

        Intent started = Shadows.shadowOf(this.activity).getNextStartedActivityForResult().intent;
        assertEquals("guest", started.getAction());
    }

    private View addHostScreen() {
        View hostScreen = new View(this.activity);
        hostScreen.setFocusable(true);
        content().addView(hostScreen);
        return hostScreen;
    }

    private TextView button() {
        return (TextView) content().getChildAt(content().getChildCount() - 1);
    }

    private ViewGroup content() {
        return this.activity.findViewById(android.R.id.content);
    }

}
