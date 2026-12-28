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

import android.content.Context;

import app.hxreborn.extension.localsend.PatchSettings;
import app.hxreborn.extension.localsend.receive.ReceiveService;
import app.hxreborn.extension.localsend.receive.ReceiveTileService;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PatchToggle implements PatchSwitch {

    RECEIVE_IN_BACKGROUND(AppliedPatches.RECEIVE_IN_BACKGROUND, PatchSettings.RECEIVE_IN_BACKGROUND,
            "hx_localsend_ic_receive",
            "Adds a quick settings tile that receives files with the screen off. "
                    + "A notification shows the stop time plus Stop now and Add 10 min."),
    RECEIVED_NOTIFICATION(AppliedPatches.RECEIVED_FILES_NOTIFICATION, PatchSettings.RECEIVED_NOTIFICATION,
            "hx_localsend_ic_notification", "Shows a notification when a file arrives while LocalSend is closed."),
    REPLACE_EXISTING_FILES(AppliedPatches.REPLACE_EXISTING_FILES, PatchSettings.KEEP_BOTH_FILES,
            "hx_localsend_ic_file_copy", "Saves a received file over a file with the same name"),
    KEEP_OPEN_FILE_PROMPT(AppliedPatches.KEEP_OPEN_FILE_PROMPT, PatchSettings.OPEN_FILE_AUTO_CLOSE,
            "hx_localsend_ic_pin", "Keeps the Open file prompt on screen after a Quick Save until you close it."),
    KEEP_SCREEN_ON(AppliedPatches.KEEP_SCREEN_ON, PatchSettings.STOCK_SCREEN_TIMEOUT, "hx_localsend_ic_light_mode",
            "Keeps the screen on while LocalSend sends or receives files");

    private final String patchKey;

    private final String settingName;

    private final String iconName;

    private final String description;

    PatchToggle(String patchKey, String settingName, String iconName, String description) {
        this.patchKey = patchKey;
        this.settingName = settingName;
        this.iconName = iconName;
        this.description = description;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied(this.patchKey);
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.patchKey);
    }

    @Override
    public String description(Context context) {
        return MenuStrings.patchDescription(context, patchName(), this.description);
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.settingName;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return RestartPolicy.LIVE;
    }

    @Override
    public boolean isEnabled(Context context) {
        return switch (this) {
            case RECEIVE_IN_BACKGROUND -> PatchSettings.receiveInBackground(context);
            case RECEIVED_NOTIFICATION -> PatchSettings.receivedNotification(context);
            case REPLACE_EXISTING_FILES, KEEP_OPEN_FILE_PROMPT, KEEP_SCREEN_ON ->
                isApplied() && !PatchSettings.usesStockBehavior(context, this.settingName);
        };
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return switch (this) {
            case RECEIVE_IN_BACKGROUND -> saveReceiveInBackground(context, enabled);
            case RECEIVED_NOTIFICATION -> PatchSettings.setEnabled(context, this.settingName, enabled);
            case REPLACE_EXISTING_FILES, KEEP_OPEN_FILE_PROMPT, KEEP_SCREEN_ON ->
                PatchSettings.setStockBehavior(context, this.settingName, !enabled);
        };
    }

    private boolean saveReceiveInBackground(Context context, boolean enabled) {
        boolean saved = PatchSettings.setEnabled(context, this.settingName, enabled);
        if (!enabled && ReceiveService.isRunning()) {
            ReceiveService.stop(context);
        }
        ReceiveTileService.refresh();
        return saved;
    }

}
