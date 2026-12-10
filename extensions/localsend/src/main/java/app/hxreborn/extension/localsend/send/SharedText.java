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
package app.hxreborn.extension.localsend.send;

import android.app.Activity;
import android.content.Intent;

final class SharedText {

    private static final String TEXT_MIME_TYPE = "text/plain";

    private SharedText() {
    }

    static void sendToApp(Activity activity, CharSequence text) {
        Intent host = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (host == null) {
            return;
        }
        activity.startActivity(new Intent(Intent.ACTION_SEND).setComponent(host.getComponent())
            .setType(TEXT_MIME_TYPE)
            .putExtra(Intent.EXTRA_TEXT, text.toString())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

}
