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
package app.hxreborn.extension.outlook.printing;

import android.content.Context;
import android.view.View;
import app.hxreborn.extension.outlook.settings.PatchSettings;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "xxhdpi")
public final class PrintedEmailTest {

    private static final String HEADER = "<div>Subject</div>";

    private static final int XXHDPI_DENSITY = 3;

    private Context context;

    @Before
    public void readSettings() {
        this.context = RuntimeEnvironment.getApplication();
        PatchSettings.initialize(this.context);
    }

    @After
    public void clearSettings() {
        PatchSettings.preferences(this.context).edit().clear().commit();
    }

    @Test
    public void onlyPrintedEmailsAreImproved() {
        assertTrue(PrintedEmail.isImproved(true));
        assertFalse(PrintedEmail.isImproved(false));
    }

    @Test
    public void switchedOffKeepsTheStockPage() {
        PatchSettings.preferences(this.context).edit().putBoolean("improve_email_printing", false).commit();

        assertFalse(PrintedEmail.isImproved(true));
        assertEquals(HEADER, PrintedEmail.addFullWidthStyle(HEADER));
    }

    @Test
    public void headerKeepsItsTextBelowThePageStyle() {
        assertEquals(PrintedEmail.FULL_WIDTH_STYLE + HEADER, PrintedEmail.addFullWidthStyle(HEADER));
    }

    @Test
    public void pageWidthIsGivenInPixels() {
        assertEquals(PrintedEmail.PAGE_WIDTH_DP * XXHDPI_DENSITY, PrintedEmail.pageWidth(new View(this.context)));
    }

}
