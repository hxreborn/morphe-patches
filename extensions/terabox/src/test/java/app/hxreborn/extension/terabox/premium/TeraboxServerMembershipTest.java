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
package app.hxreborn.extension.terabox.premium;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.ContentValues;
import android.content.Context;

import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.settings.AppliedPatches;
import app.hxreborn.extension.terabox.settings.EveryPatchApplied;
import app.morphe.extension.shared.Utils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { TeraboxServerMembershipTest.HostVipInfo.class, EveryPatchApplied.class })
public final class TeraboxServerMembershipTest {

    private static final int ORIGINAL = 0;

    private static final int TRANSCODE_1080P = 4;

    private static final String REMOTE_URL = "/From webpage/Clip.mp4";

    private static final String TRANSCODE_LOCAL_URL = "/storage/emulated/0/Download/TeraBox/Clip(1080P version).mov";

    private static final String TRANSCODE_FILE_NAME = "Clip(1080P version).mov";

    @Before
    public void setContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    @SuppressWarnings("ConstantValue")
    public void missingInfoIsNotAMember() {
        assertFalse(TeraboxServerMembership.isVip(null));
        assertEquals("0", TeraboxServerMembership.vipType(null));
    }

    @Test
    public void readsTheVipFlag() {
        assertTrue(TeraboxServerMembership.isVip(new VipInfo(true, 1)));
        assertFalse(TeraboxServerMembership.isVip(new VipInfo(false, 1)));
    }

    @Test
    public void reportsTheLevelOfAMember() {
        assertEquals("1", TeraboxServerMembership.vipType(new VipInfo(true, 1)));
        assertEquals("2", TeraboxServerMembership.vipType(new VipInfo(true, 2)));
        assertEquals("0", TeraboxServerMembership.vipType(new VipInfo(true, 0)));
    }

    @Test
    public void reportsNoLevelForANonMember() {
        assertEquals("0", TeraboxServerMembership.vipType(new VipInfo(false, 0)));
        assertEquals("0", TeraboxServerMembership.vipType(new VipInfo(false, 3)));
    }

    @Test
    public void downloadsTheOriginalForAFreeAccount() {
        assertEquals(ORIGINAL, TeraboxServerMembership.downloadResolution(new VipInfo(false, 0), TRANSCODE_1080P));
        assertEquals(ORIGINAL, TeraboxServerMembership.downloadResolution(null, TRANSCODE_1080P));
    }

    @Test
    public void keepsTheChosenResolutionForAMember() {
        assertEquals(TRANSCODE_1080P,
                TeraboxServerMembership.downloadResolution(new VipInfo(true, 1), TRANSCODE_1080P));
    }

    @Test
    public void keepsTheChosenResolutionWhenPremiumIsSwitchedOff() {
        PatchSettings.setEnabled(AppliedPatches.UNLOCK_PREMIUM, false);

        assertEquals(TRANSCODE_1080P,
                TeraboxServerMembership.downloadResolution(new VipInfo(false, 0), TRANSCODE_1080P));
    }

    @Test
    public void retriesAFailedTranscodeAsTheOriginalForAFreeAccount() {
        ContentValues task = failedTranscode();

        TeraboxServerMembership.retryInDownloadableResolution(new VipInfo(false, 0), task);

        assertEquals(ORIGINAL, (int) task.getAsInteger("resolution_type"));
        assertEquals("Clip.mp4", task.getAsString("file_name"));
        assertEquals("/storage/emulated/0/Download/TeraBox/Clip.mp4", task.getAsString("local_url"));
    }

    @Test
    public void retriesTheTranscodeForAMember() {
        ContentValues task = failedTranscode();

        TeraboxServerMembership.retryInDownloadableResolution(new VipInfo(true, 1), task);

        assertEquals(failedTranscode(), task);
    }

    @Test
    public void retriesTheTranscodeWhenPremiumIsSwitchedOff() {
        PatchSettings.setEnabled(AppliedPatches.UNLOCK_PREMIUM, false);
        ContentValues task = failedTranscode();

        TeraboxServerMembership.retryInDownloadableResolution(new VipInfo(false, 0), task);

        assertEquals(failedTranscode(), task);
    }

    @Test
    public void keepsATaskWithoutARemoteUrl() {
        ContentValues task = failedTranscode();
        task.remove("remote_url");
        ContentValues expected = new ContentValues(task);

        TeraboxServerMembership.retryInDownloadableResolution(new VipInfo(false, 0), task);

        assertEquals(expected, task);
    }

    private static ContentValues failedTranscode() {
        ContentValues task = new ContentValues();
        task.put("resolution_type", TRANSCODE_1080P);
        task.put("remote_url", REMOTE_URL);
        task.put("local_url", TRANSCODE_LOCAL_URL);
        task.put("file_name", TRANSCODE_FILE_NAME);
        return task;
    }

    @Implements(value = TeraboxServerMembership.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class HostVipInfo {

        @Implementation
        public static boolean serverIsVip(Object vipInfo) {
            return ((VipInfo) vipInfo).isVip;
        }

        @Implementation
        public static int serverVipLevel(Object vipInfo) {
            return ((VipInfo) vipInfo).vipLevel;
        }

    }

    @SuppressWarnings("unused")
    private static final class VipInfo {

        private final boolean isVip;

        private final int vipLevel;

        VipInfo(boolean isVip, int vipLevel) {
            this.isVip = isVip;
            this.vipLevel = vipLevel;
        }

    }

}
