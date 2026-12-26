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
package app.hxreborn.extension.deepseek.settings;

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.view.ViewGroup;
import android.widget.TextView;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class LoginEntryTest {

    private static final int MIN_TOUCH_TARGET_DP = 48;

    private static final String ENTRY_DESTINATION = "Destination(0x1f) route=com.deepseek.chat.ui.pages.AuthNestedGraph.MainEntryRoute";

    private static final String PASSWORD_DESTINATION = "Destination(0x2a) route=com.deepseek.chat.ui.pages.AuthNestedGraph.PasswordLoginRoute";

    private static final String CHAT_DESTINATION = "Destination(0x3b) route=com.deepseek.chat.ui.pages.ChatRoute";

    private static final String LONGER_ENTRY_NAME = "Destination(0x1f) route=com.deepseek.chat.ui.pages.AuthNestedGraph.MainEntryRouteExtra";

    private static final String GRAPH_DESTINATION = "NavGraph(0x4c) route=com.deepseek.chat.ui.pages.AuthNestedGraph"
            + " startDestination={ComposeNavigator.Destination(0x1f)"
            + " route=com.deepseek.chat.ui.pages.AuthNestedGraph.MainEntryRoute}";

    private static final String GRAPH_WITHOUT_RESOLVED_START = "NavGraph(0x4c)"
            + " route=com.deepseek.chat.ui.pages.AuthNestedGraph"
            + " startDestination=com.deepseek.chat.ui.pages.AuthNestedGraph.MainEntryRoute";

    @Test
    public void entryRouteMatchesTheFirstSignInPage() {
        Assert.assertTrue(LoginEntry.isEntryRoute(ENTRY_DESTINATION));
    }

    @Test
    public void graphWhoseStartIsTheEntryRouteIsNotTheEntryRoute() {
        Assert.assertFalse(LoginEntry.isEntryRoute(GRAPH_DESTINATION));
        Assert.assertFalse(LoginEntry.isEntryRoute(GRAPH_WITHOUT_RESOLVED_START));
    }

    @Test
    public void otherSignInPagesAreNotTheEntryRoute() {
        Assert.assertFalse(LoginEntry.isEntryRoute(PASSWORD_DESTINATION));
    }

    @Test
    public void chatRouteIsNotTheEntryRoute() {
        Assert.assertFalse(LoginEntry.isEntryRoute(CHAT_DESTINATION));
    }

    @Test
    public void longerRouteNameIsNotTheEntryRoute() {
        Assert.assertFalse(LoginEntry.isEntryRoute(LONGER_ENTRY_NAME));
    }

    @Test
    public void nullAndBlankDestinationsAreNotTheEntryRoute() {
        Assert.assertFalse(LoginEntry.isEntryRoute(null));
        Assert.assertFalse(LoginEntry.isEntryRoute(""));
        Assert.assertFalse(LoginEntry.isEntryRoute("null"));
    }

    @Test
    public void showOnlyOnTheEntryRouteWithTheSwitchOn() {
        Assert.assertTrue(LoginEntry.shouldShow(true, true));
        Assert.assertFalse(LoginEntry.shouldShow(true, false));
        Assert.assertFalse(LoginEntry.shouldShow(false, true));
        Assert.assertFalse(LoginEntry.shouldShow(false, false));
    }

    @Test
    public void listenerWithoutAnActivityIgnoresEveryDestination() {
        LoginEntryListener listener = new LoginEntryListener(null);

        listener.onDestination(ENTRY_DESTINATION);
        listener.onDestination(null);
    }

    @Test
    public void otherRoutesLeaveTheActivityContentUntouched() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        ViewGroup content = activity.findViewById(android.R.id.content);
        LoginEntryListener listener = new LoginEntryListener(activity);

        listener.onDestination(CHAT_DESTINATION);
        listener.onDestination(PASSWORD_DESTINATION);

        Assert.assertEquals(0, content.getChildCount());
        Assert.assertNull(content.findViewWithTag(LoginEntry.PILL_TAG));
    }

    @Test
    @Config(shadows = LoginEntryTest.HostAccent.class)
    public void signInButtonIsTallEnoughToTap() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new LoginEntry(new WeakReference<>(activity)).update(ENTRY_DESTINATION);
        TextView pill = activity.<ViewGroup>findViewById(android.R.id.content).findViewWithTag(LoginEntry.PILL_TAG);
        float density = activity.getResources().getDisplayMetrics().density;
        Assert.assertTrue(pill.getMinHeight() >= Math.round(MIN_TOUCH_TARGET_DP * density));
    }

    @Implements(value = MenuPalette.class, isInAndroidSdk = false)
    public static final class HostAccent {

        @Implementation
        protected static int accentColorId() {
            return android.R.color.black;
        }

    }

}
