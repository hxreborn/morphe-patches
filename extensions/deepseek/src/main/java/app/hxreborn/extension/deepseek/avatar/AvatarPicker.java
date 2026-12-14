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

import android.app.Activity;
import android.content.Context;
import android.net.Uri;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.PatchesSettingsActivity;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.storage.DocumentRequest;

final class AvatarPicker {

    private static final String IMAGE_TYPE = "image/*";

    private static final String THREAD_NAME = "hxAvatarImport";

    private AvatarPicker() {
    }

    static void pick(Activity opened) {
        DocumentRequest.open(opened, IMAGE_TYPE,
                (current, document) -> importInBackground(current, document));
    }

    private static void importInBackground(Activity current, Uri document) {
        Context application = current.getApplicationContext();
        int ticket = AvatarImage.importTicket();
        PatchesSettingsActivity.discardImport(PatchSettings.ASSISTANT_AVATAR_MODE);
        new Thread(() -> {
            boolean imported = AvatarImage.importPicture(application, document, ticket);
            current.runOnUiThread(() -> finish(application, ticket, imported));
        }, THREAD_NAME).start();
    }

    private static void finish(Context application, int ticket, boolean imported) {
        AssistantAvatar.forgetModel();
        if (imported) {
            PatchesSettingsActivity.deliverImport(PatchSettings.ASSISTANT_AVATAR_MODE, AssistantAvatar::signature,
                    null);
        } else if (AvatarImage.isCurrent(ticket)) {
            PatchesSettingsActivity.deliverImport(PatchSettings.ASSISTANT_AVATAR_MODE, null, MenuStrings
                .text(application, "hx_deepseek_avatar_import_failed", "Couldn't use that picture. Try another image"));
        }
    }

}
