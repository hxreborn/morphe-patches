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
package app.hxreborn.extension.movieboxtv.downloads;

import android.app.DownloadManager;
import android.content.Intent;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.shadows.ShadowLooper;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class DownloadServiceTest {

    private final ServiceController<DownloadService> controller = Robolectric.buildService(DownloadService.class)
        .create();

    @Test
    public void stopsAfterTheLastDownloadEnds() {
        start(1);
        start(2);

        complete(1);
        assertFalse(isStopped());

        complete(2);
        assertTrue(isStopped());
    }

    @Test
    public void keepsRunningWhenAnotherDownloadEnds() {
        start(1);

        complete(7);

        assertFalse(isStopped());
    }

    private void start(long id) {
        this.controller.get().onStartCommand(new Intent().putExtra(DownloadManager.EXTRA_DOWNLOAD_ID, id), 0, (int) id);
    }

    private void complete(long id) {
        this.controller.get()
            .sendBroadcast(new Intent(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
                .putExtra(DownloadManager.EXTRA_DOWNLOAD_ID, id));
        ShadowLooper.idleMainLooper();
    }

    private boolean isStopped() {
        return Shadows.shadowOf(this.controller.get()).isStoppedBySelf();
    }

}
