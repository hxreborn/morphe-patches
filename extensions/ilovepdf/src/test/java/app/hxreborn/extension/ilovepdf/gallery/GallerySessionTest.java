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
package app.hxreborn.extension.ilovepdf.gallery;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 36)
public final class GallerySessionTest {

    private static final Uri PICTURE = Uri.parse("content://pictures/1");

    private static final long TIMEOUT_NANOS = TimeUnit.SECONDS.toNanos(10);

    private final Application application = RuntimeEnvironment.getApplication();

    private final List<String> delivered = new ArrayList<>();

    @Test
    public void deliversThePickedPicture() {
        ActivityController<Activity> tool = openTool();

        pickPicture(tool.get());

        Assert.assertTrue(waitUntil(() -> this.delivered.size() == 1));
        tool.destroy();
    }

    @Test
    public void deliversNothingWhenThePickerIsCancelled() {
        ActivityController<Activity> tool = openTool();
        GallerySession session = GallerySession.ofTool(tool.get());
        session.deliverTo((activity, paths) -> this.delivered.addAll(paths));
        session.pick(request());

        session.onActivityResult(requestCode(tool.get()), Activity.RESULT_CANCELED, null);
        session.pick(request());

        Assert.assertNotNull(Shadows.shadowOf(tool.get()).getNextStartedActivityForResult());
        Assert.assertTrue(this.delivered.isEmpty());
        tool.destroy();
    }

    @Test
    public void opensOnePickerForTwoQuickTaps() {
        ActivityController<Activity> tool = openTool();
        GallerySession session = GallerySession.ofTool(tool.get());

        session.pick(request());
        session.pick(request());

        Assert.assertNotNull(Shadows.shadowOf(tool.get()).getNextStartedActivityForResult());
        Assert.assertNull(Shadows.shadowOf(tool.get()).getNextStartedActivityForResult());
        tool.destroy();
    }

    @Test
    public void deliversAfterTheProcessWasRestored() {
        ActivityController<Activity> killed = openTool();
        GallerySession.ofTool(killed.get()).pick(request());
        int requestCode = requestCode(killed.get());
        Bundle state = new Bundle();
        killed.saveInstanceState(state).destroy();
        ActivityController<Activity> restored = Robolectric.buildActivity(Activity.class).setup(state);
        GallerySession session = (GallerySession) restored.get()
            .getFragmentManager()
            .findFragmentByTag("hx_gallery_session");

        session.onActivityResult(requestCode, Activity.RESULT_OK, new Intent().setData(givenPicture()));
        Assert.assertTrue(waitUntil(() -> root().exists()));
        session.deliverTo((activity, paths) -> this.delivered.addAll(paths));

        Assert.assertTrue(waitUntil(() -> this.delivered.size() == 1));
        restored.destroy();
    }

    @Test
    public void keepsThePicturesWhileAnotherToolIsOpen() {
        ActivityController<Activity> first = openTool();
        pickPicture(first.get());
        Assert.assertTrue(waitUntil(() -> this.delivered.size() == 1));
        ActivityController<Activity> second = openTool();

        second.destroy();
        ShadowLooper.idleMainLooper();

        Assert.assertTrue(new File(this.delivered.get(0)).exists());
        first.destroy();
        Assert.assertTrue(waitUntil(() -> !root().exists()));
    }

    private ActivityController<Activity> openTool() {
        ActivityController<Activity> tool = Robolectric.buildActivity(Activity.class).setup();
        GallerySession.ofTool(tool.get());
        return tool;
    }

    private void pickPicture(Activity activity) {
        GallerySession session = GallerySession.ofTool(activity);
        session.deliverTo((current, paths) -> this.delivered.addAll(paths));
        session.pick(request());
        session.onActivityResult(requestCode(activity), Activity.RESULT_OK, new Intent().setData(givenPicture()));
    }

    private Uri givenPicture() {
        Shadows.shadowOf(this.application.getContentResolver())
            .registerInputStream(PICTURE, new ByteArrayInputStream(new byte[] { 1 }));
        return PICTURE;
    }

    private static PictureRequest request() {
        return PictureRequest.several(Collections.singletonList("JPG"));
    }

    private static int requestCode(Activity activity) {
        return Shadows.shadowOf(activity).getNextStartedActivityForResult().requestCode;
    }

    private File root() {
        return new File(this.application.getCacheDir(), "hx_gallery_pictures");
    }

    private static boolean waitUntil(Condition condition) {
        long deadline = System.nanoTime() + TIMEOUT_NANOS;
        while (!condition.isMet()) {
            if (System.nanoTime() > deadline) {
                return false;
            }
            Thread.yield();
            ShadowLooper.idleMainLooper();
        }
        return true;
    }

}
