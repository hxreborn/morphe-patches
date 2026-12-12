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
package app.hxreborn.extension.outlook.settings;

import android.app.Activity;
import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.MenuItem;
import android.view.View;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.fakes.RoboMenu;
import org.robolectric.shadows.ShadowDialog;

import app.hxreborn.extension.outlook.summarize.SummarizeAction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = SummarizeActionTest.PatchedItemId.class)
public final class SummarizeActionTest {

    private static final int SUMMARIZE_ITEM_ID = 0x7f0b9001;

    private static final int OTHER_ITEM_ID = 0x7f0b9002;

    private static final String STOCK_TITLE = "Stock title";

    private static final String STILL_LOADING = "This message is still loading. Close this panel and try again in "
            + "a moment.";

    private Context context;

    @Before
    public void initializeSettings() {
        this.context = RuntimeEnvironment.getApplication();
        PatchSettings.initialize(this.context);
    }

    @After
    public void clearSettings() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void hidesTheItemWhenTheSwitchIsOff() {
        // given
        PatchSettings.setEnabled(PatchSettings.SUMMARIZE_MESSAGES_WITH_AI, false);
        RoboMenu menu = givenMenu();

        // when
        SummarizeAction.prepareMenuItem(menu);

        // then
        assertFalse(menu.findItem(SUMMARIZE_ITEM_ID).isVisible());
    }

    @Test
    public void showsTheHiddenItemWhenTheSwitchIsOn() {
        // given
        PatchSettings.setEnabled(PatchSettings.SUMMARIZE_MESSAGES_WITH_AI, true);
        RoboMenu menu = givenMenu();
        menu.findItem(SUMMARIZE_ITEM_ID).setVisible(false);

        // when
        SummarizeAction.prepareMenuItem(menu);

        // then
        assertTrue(menu.findItem(SUMMARIZE_ITEM_ID).isVisible());
    }

    @Test
    public void leavesOtherItemsVisible() {
        // given
        PatchSettings.setEnabled(PatchSettings.SUMMARIZE_MESSAGES_WITH_AI, false);
        RoboMenu menu = givenMenu();

        // when
        SummarizeAction.prepareMenuItem(menu);

        // then
        assertTrue(menu.findItem(OTHER_ITEM_ID).isVisible());
    }

    @Test
    public void recognizesTheSummarizeItem() {
        assertTrue(SummarizeAction.isSummarizeItem(givenMenu().findItem(SUMMARIZE_ITEM_ID)));
    }

    @Test
    public void ignoresAnotherItem() {
        assertFalse(SummarizeAction.isSummarizeItem(givenMenu().findItem(OTHER_ITEM_ID)));
    }

    @Test
    public void ignoresAMissingItem() {
        assertFalse(SummarizeAction.isSummarizeItem(null));
    }

    @Test
    public void sheetClickOpensThePanelInTheActivityBehindAThemedView() {
        // given
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        View clicked = new View(new ContextThemeWrapper(activity, android.R.style.Theme_DeviceDefault));
        SummarizeAction click = (SummarizeAction) SummarizeAction.sheetClick(new Object());

        // when
        Object result = click.invoke(clicked);

        // then
        assertNull(result);
        assertTrue(ViewTexts.latestDialogTexts().contains(STILL_LOADING));
    }

    @Test
    public void sheetEntryFollowsTheSwitch() {
        // given
        PatchSettings.setEnabled(PatchSettings.SUMMARIZE_MESSAGES_WITH_AI, false);
        boolean whileOff = SummarizeAction.showsInSheet();

        // when
        PatchSettings.setEnabled(PatchSettings.SUMMARIZE_MESSAGES_WITH_AI, true);

        // then
        assertFalse(whileOff);
        assertTrue(SummarizeAction.showsInSheet());
    }

    @Test
    public void saysTheMessageIsStillLoadingWhenItIsMissing() {
        // given
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        // when
        SummarizeAction.openFromDialog(activity, null, null);

        // then
        assertTrue(ViewTexts.latestDialogTexts().contains(STILL_LOADING));
    }

    @Test
    public void opensNoPanelWithoutAnActivity() {
        // when
        SummarizeAction.openFromDialog(null, new Object(), new Object());

        // then
        assertNull(ShadowDialog.getLatestDialog());
    }

    private RoboMenu givenMenu() {
        RoboMenu menu = new RoboMenu(this.context);
        MenuItem other = menu.add(0, OTHER_ITEM_ID, 0, STOCK_TITLE);
        other.setVisible(true);
        menu.add(0, SUMMARIZE_ITEM_ID, 0, STOCK_TITLE);
        return menu;
    }

    @Implements(value = SummarizeAction.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class PatchedItemId {

        @Implementation
        protected static int itemId() {
            return SUMMARIZE_ITEM_ID;
        }

    }

}
