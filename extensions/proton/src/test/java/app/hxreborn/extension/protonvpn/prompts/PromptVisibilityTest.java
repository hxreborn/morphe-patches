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
package app.hxreborn.extension.protonvpn.prompts;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
public final class PromptVisibilityTest {

    private static final Object UPDATE = new Object();

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void hidesEveryPromptByDefault() {
        assertTrue(PromptVisibility.isHidden());
        assertFalse(PromptVisibility.showsPrompt(true));
        assertNull(PromptVisibility.visibleUpdate(UPDATE));
    }

    @Test
    public void keepsTheAppsDecisionWhenTurnedOff() {
        // when
        PromptVisibility.setHidden(false);

        // then
        assertTrue(PromptVisibility.showsPrompt(true));
        assertFalse(PromptVisibility.showsPrompt(false));
        assertSame(UPDATE, PromptVisibility.visibleUpdate(UPDATE));
        assertNull(PromptVisibility.visibleUpdate(null));
    }

}
