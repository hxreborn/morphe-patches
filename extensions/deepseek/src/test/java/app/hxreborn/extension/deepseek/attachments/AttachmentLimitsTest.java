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
package app.hxreborn.extension.deepseek.attachments;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = AttachmentLimitsTest.AppliedLiftAttachmentLimits.class)
public final class AttachmentLimitsTest {

    private static final String HOST_KEY = "kv_settings_limit";

    private static final int HOST_COUNT = 50;

    private static final int HOST_SIZE = 104857600;

    private SharedPreferences host;

    @Before
    public void initializePreferences() throws ReflectiveOperationException {
        clearPause();
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        this.host = RuntimeEnvironment.getApplication().getSharedPreferences("host", Context.MODE_PRIVATE);
        this.host.edit().clear().commit();
    }

    @After
    public void resetPreferences() throws ReflectiveOperationException {
        PatchSettings.resetToDefaults();
        this.host.edit().clear().commit();
        clearPause();
    }

    private static void clearPause() throws ReflectiveOperationException {
        Field paused = PatchSettings.class.getDeclaredField("paused");
        paused.setAccessible(true);
        paused.setBoolean(null, false);
    }

    @Test
    public void appDefaultKeepsTheHostLimits() {
        Assert.assertEquals(HOST_COUNT, AttachmentLimits.fileCount(HOST_COUNT));
        Assert.assertEquals(HOST_SIZE, AttachmentLimits.fileSize(HOST_SIZE));
        Assert.assertFalse(AttachmentLimits.containsFileCount(this.host, HOST_KEY));
        Assert.assertFalse(AttachmentLimits.containsFileSize(this.host, HOST_KEY));
    }

    @Test
    public void chosenCountRaisesTheHostCount() {
        PatchSettings.setInteger(PatchSettings.ATTACHMENT_COUNT, 2);

        Assert.assertEquals(500, AttachmentLimits.fileCount(HOST_COUNT));
        Assert.assertTrue(AttachmentLimits.containsFileCount(this.host, HOST_KEY));
        Assert.assertEquals(500, AttachmentLimits.readFileCount(this.host, HOST_KEY));
        Assert.assertEquals(HOST_SIZE, AttachmentLimits.fileSize(HOST_SIZE));
    }

    @Test
    public void chosenSizeRaisesTheHostSize() {
        PatchSettings.setInteger(PatchSettings.ATTACHMENT_SIZE, 3);

        Assert.assertEquals(Integer.MAX_VALUE, AttachmentLimits.fileSize(HOST_SIZE));
        Assert.assertTrue(AttachmentLimits.containsFileSize(this.host, HOST_KEY));
        Assert.assertEquals(Integer.MAX_VALUE, AttachmentLimits.readFileSize(this.host, HOST_KEY));
    }

    @Test
    public void higherHostCountWinsOverTheChosenCount() {
        PatchSettings.setInteger(PatchSettings.ATTACHMENT_COUNT, 0);

        Assert.assertEquals(5000, AttachmentLimits.fileCount(5000));
    }

    @Test
    public void unchosenReadFollowsTheHostStore() {
        this.host.edit().putInt(HOST_KEY, 77).commit();

        Assert.assertTrue(AttachmentLimits.containsFileCount(this.host, HOST_KEY));
        Assert.assertEquals(77, AttachmentLimits.readFileCount(this.host, HOST_KEY));
    }

    @Test
    public void unknownSavedIndexKeepsTheHostLimit() {
        PatchSettings.setInteger(PatchSettings.ATTACHMENT_COUNT, 99);

        Assert.assertEquals(HOST_COUNT, AttachmentLimits.fileCount(HOST_COUNT));
    }

    @Test
    public void crashPauseKeepsTheHostLimits() {
        PatchSettings.setInteger(PatchSettings.ATTACHMENT_COUNT, 0);
        PatchSettings.pause();

        Assert.assertEquals(HOST_COUNT, AttachmentLimits.fileCount(HOST_COUNT));
        Assert.assertFalse(AttachmentLimits.acceptsFileType(Collections.emptySet(), "zip"));
    }

    @Test
    public void everyFileTypeIsAcceptedByDefault() {
        Assert.assertTrue(AttachmentLimits.acceptsFileType(Collections.emptySet(), "zip"));
    }

    @Test
    public void switchOffAcceptsOnlyListedTypes() {
        PatchSettings.setEnabled(PatchSettings.ACCEPT_EVERY_FILE_TYPE, false);
        Set<String> accepted = new HashSet<>(Collections.singleton("pdf"));

        Assert.assertTrue(AttachmentLimits.acceptsFileType(accepted, "pdf"));
        Assert.assertFalse(AttachmentLimits.acceptsFileType(accepted, "zip"));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedLiftAttachmentLimits {

        @Implementation
        protected static boolean liftAttachmentLimits() {
            return true;
        }

    }

}
