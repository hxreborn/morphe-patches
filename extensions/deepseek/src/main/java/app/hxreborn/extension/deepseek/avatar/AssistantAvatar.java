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
package app.hxreborn.extension.deepseek.avatar;

import java.io.File;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class AssistantAvatar {

    private static final String FILE_SCHEME = "file://";

    private static volatile String resolvedModel;

    private static volatile boolean modelResolved;

    private AssistantAvatar() {
    }

    public static boolean applyMode(boolean stock) {
        return applyMode(activeMode(), stock);
    }

    public static String imageModel() {
        if (!modelResolved) {
            resolvedModel = (activeMode() == AvatarMode.CUSTOM) ? model(AvatarImage.savedFile()) : null;
            modelResolved = true;
        }
        return resolvedModel;
    }

    static void forgetModel() {
        modelResolved = false;
        resolvedModel = null;
    }

    static boolean applyMode(AvatarMode mode, boolean stock) {
        return !mode.showsAvatar() && stock;
    }

    static String model(File file) {
        return (file != null && file.isFile()) ? FILE_SCHEME + file.getAbsolutePath() : null;
    }

    private static AvatarMode activeMode() {
        return AvatarMode.fromKey(PatchSettings.activeText(PatchSettings.ASSISTANT_AVATAR_MODE));
    }

    static AvatarMode mode() {
        return AvatarMode.fromKey(PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_MODE));
    }

    static boolean saveMode(AvatarMode mode) {
        return AvatarImage.saveMode(mode);
    }

    static String signature() {
        return mode().key() + ":" + PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE);
    }

}
