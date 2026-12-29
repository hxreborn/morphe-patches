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
package app.hxreborn.extension.quitzilla.reset;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.app.Activity;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.FrameLayout;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class QuickResetTest {

    private static final int WINDOW_HEIGHT = 1000;

    private static final int PAGE_HEIGHT = 900;

    private static final int BAR_MARGIN = 8;

    private final List<Boolean> handled = new ArrayList<>();

    private Activity activity;

    private SharedPreferences preferences;

    private View button;

    @Before
    public void setUp() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.preferences = PreferenceManager.getDefaultSharedPreferences(this.activity);
        this.button = new View(this.activity);
        this.button.setOnClickListener(
                (clicked) -> this.handled.add(QuickReset.saveOnHold(this.activity, new SavedEntry(1), () -> 1)));
        QuickReset.resetOnHold(this.button);
    }

    @After
    public void clearPreferences() {
        this.preferences.edit().clear().commit();
    }

    @Test
    public void tapOpensTheForm() {
        this.button.performClick();

        assertEquals(Collections.singletonList(false), this.handled);
        assertFalse(this.preferences.contains("lastResetPaywallShown"));
    }

    @Test
    public void holdSavesInsteadOfOpeningTheForm() {
        assertTrue(this.button.performLongClick());

        assertEquals(Collections.singletonList(true), this.handled);
        assertTrue(this.preferences.contains("lastResetPaywallShown"));
    }

    @Test
    public void tapAfterHoldOpensTheForm() {
        this.button.performLongClick();
        this.button.performClick();

        assertEquals(Arrays.asList(true, false), this.handled);
    }

    @Test
    public void barClearsWhatSitsBelowThePage() {
        final FrameLayout content = this.activity.findViewById(android.R.id.content);
        final View page = new View(this.activity);
        final SnackbarLayout bar = new SnackbarLayout(this.activity);
        final FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(0, 0);
        layout.bottomMargin = BAR_MARGIN;
        bar.setLayoutParams(layout);
        content.addView(page);
        content.layout(0, 0, WINDOW_HEIGHT, WINDOW_HEIGHT);
        page.layout(0, 0, WINDOW_HEIGHT, PAGE_HEIGHT);

        QuickReset.raiseAbovePageEnd(bar, page);

        assertEquals(BAR_MARGIN + WINDOW_HEIGHT - PAGE_HEIGHT, bar.originalBottomMargin);
    }

}
