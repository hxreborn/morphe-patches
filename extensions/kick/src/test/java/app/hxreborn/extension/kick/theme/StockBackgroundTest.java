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
package app.hxreborn.extension.kick.theme;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

import android.app.Application;
import android.content.ContextWrapper;

import app.hxreborn.extension.kick.PatchSettings;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = BundleShadow.class)
public class StockBackgroundTest {

    private static final String STOCK_BUNDLE = "black #000000 base #090A0B overlay #090A0BA6";

    private final Application application = RuntimeEnvironment.getApplication();

    @After
    public void clearSettings() {
        PatchSettings.preferences(this.application).edit().clear().commit();
    }

    @Test
    public void switchedOnLoadsThePatchedAsset() {
        assertNull(StockBackground.prepareBundle(this.application));
    }

    @Test
    public void switchedOffRestoresOnlyTheReplacedColors() throws IOException {
        assertEquals(STOCK_BUNDLE, contentOf(switchedOffBundle()));
    }

    @Test
    public void laterStartsReuseTheCopy() throws IOException {
        File copy = switchedOffBundle();
        Files.write(copy.toPath(), "reused".getBytes(StandardCharsets.US_ASCII));

        assertEquals("reused", contentOf(new File(StockBackground.prepareBundle(this.application))));
    }

    @Test
    public void newerApkReplacesTheCopy() throws IOException {
        File copy = switchedOffBundle();
        Files.write(copy.toPath(), "outdated".getBytes(StandardCharsets.US_ASCII));
        File apk = File.createTempFile("kick", ".apk");
        assertTrue(copy.setLastModified(apk.lastModified() - TimeUnit.MINUTES.toMillis(1)));

        String path = StockBackground.prepareBundle(new ContextWrapper(this.application) {
            @Override
            public String getPackageCodePath() {
                return apk.getPath();
            }
        });

        assertEquals(STOCK_BUNDLE, contentOf(new File(path)));
    }

    @Test
    public void switchingOnDeletesTheCopy() {
        File copy = switchedOffBundle();

        PatchSettings.setEnabled(this.application, PatchSettings.AMOLED_THEME, true);

        assertNull(StockBackground.prepareBundle(this.application));
        assertFalse(copy.exists());
    }

    @Test
    public void missingContextLoadsThePatchedAsset() {
        assertNull(StockBackground.prepareBundle(null));
    }

    private File switchedOffBundle() {
        PatchSettings.setEnabled(this.application, PatchSettings.AMOLED_THEME, false);
        return new File(StockBackground.prepareBundle(this.application));
    }

    private static String contentOf(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.US_ASCII);
    }

}
