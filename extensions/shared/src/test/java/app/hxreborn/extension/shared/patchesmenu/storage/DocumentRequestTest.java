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
package app.hxreborn.extension.shared.patchesmenu.storage;

import android.app.Activity;
import android.app.Fragment;
import android.content.Intent;
import android.net.Uri;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 30 })
public final class DocumentRequestTest {

    private static final String IMAGE_TYPE = "image/*";

    private static final String JSON_TYPE = "application/json";

    private static final String FILE_NAME = "backup.json";

    private static final String FRAGMENT_TAG = "hx_document_request";

    private static final int REQUEST_CODE = 0x4858;

    private static final Uri PICKED = Uri.parse("content://hx.test/picked");

    @Test
    public void openIntentCarriesTheRequestedMimeType() {
        Intent intent = DocumentRequest.openIntent(IMAGE_TYPE);

        Assert.assertEquals(Intent.ACTION_OPEN_DOCUMENT, intent.getAction());
        Assert.assertEquals(IMAGE_TYPE, intent.getType());
        Assert.assertTrue(intent.hasCategory(Intent.CATEGORY_OPENABLE));
    }

    @Test
    public void createIntentCarriesTypeAndFileName() {
        Intent intent = DocumentRequest.createIntent(JSON_TYPE, FILE_NAME);

        Assert.assertEquals(Intent.ACTION_CREATE_DOCUMENT, intent.getAction());
        Assert.assertEquals(JSON_TYPE, intent.getType());
        Assert.assertEquals(FILE_NAME, intent.getStringExtra(Intent.EXTRA_TITLE));
        Assert.assertTrue(intent.hasCategory(Intent.CATEGORY_OPENABLE));
    }

    @Test
    public void openTreeIntentRequestsPersistableReadAndWriteAccess() {
        Intent intent = DocumentRequest.openTreeIntent();

        Assert.assertEquals(Intent.ACTION_OPEN_DOCUMENT_TREE, intent.getAction());
        int required = Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
        Assert.assertEquals(required, intent.getFlags() & required);
    }

    @Test
    @SuppressWarnings("deprecation")
    public void deliverThePickedDocumentToTheRecreatedActivity() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        Activity opened = controller.get();
        Activity[] received = new Activity[1];
        Uri[] document = new Uri[1];
        DocumentRequest.open(opened, IMAGE_TYPE, (current, picked) -> {
            received[0] = current;
            document[0] = picked;
        });
        controller.recreate();
        Activity recreated = controller.get();
        Fragment request = recreated.getFragmentManager().findFragmentByTag(FRAGMENT_TAG);

        request.onActivityResult(REQUEST_CODE, Activity.RESULT_OK, new Intent().setData(PICKED));

        Assert.assertNotSame(opened, recreated);
        Assert.assertSame(recreated, received[0]);
        Assert.assertEquals(PICKED, document[0]);
    }

}
