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
package app.hxreborn.extension.shared.patchesmenu.storage;

import android.content.Intent;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 30 })
public final class DocumentRequestTest {

    private static final String IMAGE_TYPE = "image/*";

    private static final String JSON_TYPE = "application/json";

    private static final String FILE_NAME = "backup.json";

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

}
