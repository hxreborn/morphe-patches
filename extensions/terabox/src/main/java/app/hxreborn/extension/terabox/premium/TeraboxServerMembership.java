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

import android.content.ContentValues;

import app.hxreborn.extension.terabox.PatchSettings;

@SuppressWarnings("unused")
public final class TeraboxServerMembership {

    private static final String NOT_A_MEMBER = "0";

    private static final int ORIGINAL_RESOLUTION = 0;

    private static final String RESOLUTION_TYPE = "resolution_type";

    private static final String REMOTE_URL = "remote_url";

    private static final String LOCAL_URL = "local_url";

    private static final String FILE_NAME = "file_name";

    private TeraboxServerMembership() {
    }

    static boolean serverIsVip(Object vipInfo) {
        return false;
    }

    static int serverVipLevel(Object vipInfo) {
        return 0;
    }

    public static boolean isVip(Object vipInfo) {
        return vipInfo != null && serverIsVip(vipInfo);
    }

    public static String vipType(Object vipInfo) {
        return (isVip(vipInfo)) ? String.valueOf(serverVipLevel(vipInfo)) : NOT_A_MEMBER;
    }

    public static int downloadResolution(Object vipInfo, int resolution) {
        if (!PatchSettings.isPremiumUnlocked() || isVip(vipInfo)) {
            return resolution;
        }
        return ORIGINAL_RESOLUTION;
    }

    public static void retryInDownloadableResolution(Object vipInfo, ContentValues task) {
        Integer resolution = task.getAsInteger(RESOLUTION_TYPE);
        String remoteUrl = task.getAsString(REMOTE_URL);
        String localUrl = task.getAsString(LOCAL_URL);
        if (resolution == null || remoteUrl == null || localUrl == null
                || downloadResolution(vipInfo, resolution) == resolution) {
            return;
        }
        String fileName = remoteUrl.substring(remoteUrl.lastIndexOf('/') + 1);
        task.put(RESOLUTION_TYPE, ORIGINAL_RESOLUTION);
        task.put(FILE_NAME, fileName);
        task.put(LOCAL_URL, localUrl.substring(0, localUrl.lastIndexOf('/') + 1) + fileName);
    }

}
