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

import java.util.concurrent.atomic.AtomicInteger;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class DeferredRefreshTest {

    @Test
    public void refreshOnceAfterThePageCloses() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout container = new FrameLayout(activity);
        activity.setContentView(container);
        View page = new View(activity);
        container.addView(page);
        AtomicInteger refreshes = new AtomicInteger();
        page.addOnAttachStateChangeListener(new DeferredRefresh(refreshes::incrementAndGet));
        ShadowLooper.idleMainLooper();
        Assert.assertEquals(0, refreshes.get());

        container.removeView(page);
        ShadowLooper.idleMainLooper();
        container.addView(page);
        container.removeView(page);
        ShadowLooper.idleMainLooper();

        Assert.assertEquals(1, refreshes.get());
    }

}
