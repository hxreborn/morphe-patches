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
package app.hxreborn.extension.protonmail.composer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.WebAssets;

@RunWith(RobolectricTestRunner.class)
public final class ComposerTextSizeTest {

    private static final String APP_SCRIPT = "function debugLog(message) {}";

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void patchedBuildAddsItsScriptAfterTheAppsScript() {
        final String script = ComposerTextSize.extendEditorScript(APP_SCRIPT);

        assertTrue(script.startsWith(APP_SCRIPT + '\n'));
        assertTrue(script.endsWith(WebAssets.COMPOSER_TEXT_SIZE));
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void switchedOffKeepsTheAppsScript() {
        ComposerTextSize.setKept(false);

        assertEquals(APP_SCRIPT, ComposerTextSize.extendEditorScript(APP_SCRIPT));
    }

    @Test
    public void unpatchedBuildKeepsTheAppsScript() {
        assertEquals(APP_SCRIPT, ComposerTextSize.extendEditorScript(APP_SCRIPT));
    }

}
