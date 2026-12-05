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
package app.hxreborn.extension.protonpass.autofill;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
public final class AutofillConfirmationTest {

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void asksWhenUnpatchedEvenWithStoredSkip() {
        PatchSettings.setEnabled(AutofillConfirmation.KEY, true);

        assertTrue(AutofillConfirmation.requiresConfirmation(true, false));
    }

    @Test
    @Config(shadows = Patched.class)
    public void asksByDefault() {
        assertTrue(AutofillConfirmation.requiresConfirmation(true, false));
    }

    @Test
    @Config(shadows = Patched.class)
    public void skipsDangerousAutofillWhenEnabled() {
        AutofillConfirmation.setSkipEnabled(true);

        assertFalse(AutofillConfirmation.requiresConfirmation(true, false));
    }

    @Test
    @Config(shadows = Patched.class)
    public void keepsUnverifiedBrowserWarningWhenEnabled() {
        AutofillConfirmation.setSkipEnabled(true);

        assertTrue(AutofillConfirmation.requiresConfirmation(true, true));
    }

    @Test
    @Config(shadows = Patched.class)
    public void neverAsksWhenHostDoesNotWarn() {
        assertFalse(AutofillConfirmation.requiresConfirmation(false, false));
    }

    @Implements(AutofillConfirmation.class)
    public static final class Patched {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

}
