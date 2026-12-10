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
package app.hxreborn.extension.localsend.settings;

@SuppressWarnings("unused")
public final class AppliedPatches {

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    public static boolean receiveInBackground() {
        return metadata("receiveInBackground", false) != null;
    }

    public static String receiveInBackgroundName() {
        return metadata("receiveInBackground", false);
    }

    public static boolean receivedFilesNotification() {
        return metadata("receivedFilesNotification", false) != null;
    }

    public static String receivedFilesNotificationName() {
        return metadata("receivedFilesNotification", false);
    }

    public static boolean sendTextAndClipboard() {
        return metadata("sendTextAndClipboard", false) != null;
    }

    public static String sendTextAndClipboardName() {
        return metadata("sendTextAndClipboard", false);
    }

    public static boolean keepOpenFilePrompt() {
        return metadata("keepOpenFilePrompt", false) != null;
    }

    public static String keepOpenFilePromptName() {
        return metadata("keepOpenFilePrompt", false);
    }

    public static String patchesRowName() {
        return metadata("patchesRow", false);
    }

    public static boolean hotspotQr() {
        return metadata("hotspotQr", false) != null;
    }

    public static String hotspotQrName() {
        return metadata("hotspotQr", false);
    }

    public static String filePickingName() {
        return metadata("filePicking", false);
    }

    public static String replaceExistingFilesName() {
        return metadata("replaceExistingFiles", false);
    }

    public static String keepScreenOnName() {
        return metadata("keepScreenOn", false);
    }

    public static boolean networkAddresses() {
        return metadata("networkAddresses", false) != null;
    }

    public static String networkAddressesName() {
        return metadata("networkAddresses", false);
    }

    public static String fullIpAddressName() {
        return metadata("fullIpAddress", false);
    }

}
