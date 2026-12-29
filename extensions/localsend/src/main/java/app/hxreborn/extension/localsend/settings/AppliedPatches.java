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
package app.hxreborn.extension.localsend.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String RECEIVE_IN_BACKGROUND = "receiveInBackground";

    public static final String RECEIVED_FILES_NOTIFICATION = "receivedFilesNotification";

    public static final String KEEP_OPEN_FILE_PROMPT = "keepOpenFilePrompt";

    public static final String REPLACE_EXISTING_FILES = "replaceExistingFiles";

    public static final String KEEP_SCREEN_ON = "keepScreenOn";

    public static final String SEND_TEXT_AND_CLIPBOARD = "sendTextAndClipboard";

    public static final String HOTSPOT_QR = "hotspotQr";

    public static final String NETWORK_ADDRESSES = "networkAddresses";

    private static final List<String> KEYS = Collections.unmodifiableList(Arrays.asList(RECEIVE_IN_BACKGROUND,
            RECEIVED_FILES_NOTIFICATION, KEEP_OPEN_FILE_PROMPT, SEND_TEXT_AND_CLIPBOARD, "patchesRow", HOTSPOT_QR,
            "filePicking", REPLACE_EXISTING_FILES, KEEP_SCREEN_ON, NETWORK_ADDRESSES, "fullIpAddress"));

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    public static List<String> keys() {
        return KEYS;
    }

    public static boolean isApplied(String key) {
        return name(key) != null;
    }

    public static String name(String key) {
        return metadata(key, false);
    }

}
