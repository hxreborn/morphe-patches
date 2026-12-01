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
package app.hxreborn.extension.netanalyzer.patchesmenu;

import android.content.Intent;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 29, 30 })
public class PatchesMenuExitTest {

    @Test
    public void navigationOnlyMenuLeavesWithoutRestarting() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), PatchesMenuActivity.class).putExtra(
                PatchesMenuActivity.EXTRA_ENTRIES, "App|Settings|app.hxreborn.extension.netanalyzer.settings.SettingsActivity");
        try (org.robolectric.android.controller.ActivityController<PatchesMenuActivity> controller = Robolectric
            .buildActivity(PatchesMenuActivity.class, intent)
            .setup()) {
            PatchesMenuActivity activity = controller.get();
            Assert.assertFalse(activity.isFinishing());

            activity.onBackPressed();

            Assert.assertTrue(activity.isFinishing());
            Assert.assertNull(ShadowAlertDialog.getLatestAlertDialog());
        }
    }

}
