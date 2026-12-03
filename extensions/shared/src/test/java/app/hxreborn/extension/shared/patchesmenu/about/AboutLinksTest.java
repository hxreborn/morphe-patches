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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowPackageManager;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class AboutLinksTest {

    private static final ComponentName MANAGER_LAUNCHER = new ComponentName("app.morphe.manager",
            "app.morphe.manager.MainActivity_Default");

    private final Activity activity = AboutFixtures.activity();

    @Test
    public void commitUrlAcceptsHexShasOnly() {
        Assertions.assertThat(AboutLinks.commitUrl("abc1234"))
            .isEqualTo("https://github.com/hxreborn/morphe-patches/commit/abc1234");
        Assertions.assertThat(AboutLinks.commitUrl(null)).isNull();
        Assertions.assertThat(AboutLinks.commitUrl("ABC1234")).isNull();
        Assertions.assertThat(AboutLinks.commitUrl("abc12")).isNull();
        Assertions.assertThat(AboutLinks.commitUrl("abc1234/../x")).isNull();
    }

    @Test
    public void managerLaunchStartsTheManagerLauncherActivity() throws PackageManager.NameNotFoundException {
        ShadowPackageManager packages = Shadows.shadowOf(this.activity.getPackageManager());
        packages.addActivityIfNotPresent(MANAGER_LAUNCHER);
        IntentFilter launcher = new IntentFilter(Intent.ACTION_MAIN);
        launcher.addCategory(Intent.CATEGORY_LAUNCHER);
        packages.addIntentFilterForActivity(MANAGER_LAUNCHER, launcher);

        AboutLinks.openManager(this.activity);

        Intent intent = Shadows.shadowOf(this.activity).getNextStartedActivity();
        Assertions.assertThat(intent.getComponent()).isEqualTo(MANAGER_LAUNCHER);
        Assertions.assertThat(intent.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK).isNotZero();
    }

    @Test
    public void missingManagerOpensTheAddSourceAddress() {
        AboutLinks.openManager(this.activity);

        Intent intent = Shadows.shadowOf(this.activity).getNextStartedActivity();
        Assertions.assertThat(intent.getAction()).isEqualTo(Intent.ACTION_VIEW);
        Assertions.assertThat(intent.getDataString()).isEqualTo(AboutLinks.ADD_SOURCE_URL);
    }

    @Test
    public void missingBrowserDoesNotCrash() {
        Context context = new ContextWrapper(this.activity) {
            @Override
            public void startActivity(Intent intent) {
                throw new ActivityNotFoundException();
            }
        };

        AboutLinks.openUrl(context, AboutLinks.GITHUB_URL);

        Assertions.assertThat(Shadows.shadowOf(this.activity).getNextStartedActivity()).isNull();
    }

}
