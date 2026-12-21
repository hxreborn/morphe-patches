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
package app.hxreborn.extension.localsend.receive;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import app.hxreborn.extension.localsend.PatchSettings;

public final class ReceiveLauncherActivity extends Activity {

    private static final int NOTIFICATION_PERMISSION_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (PatchSettings.receiveInBackground(this)) {
            ReceiveService.start(this);
            Toast.makeText(getApplicationContext(),
                    new ReceiveStrings(this).started(PatchSettings.sessionMinutes(this)), Toast.LENGTH_LONG).show();
            if (NotificationPermission.isMissing(this)) {
                requestPermissions(new String[] { Manifest.permission.POST_NOTIFICATIONS },
                        NOTIFICATION_PERMISSION_REQUEST);
                return;
            }
        }
        openHost();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (!NotificationPermission.isMissing(this) && ReceiveService.isRunning()) {
            ReceiveService.start(this);
        }
        openHost();
    }

    private void openHost() {
        Intent host = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (host != null) {
            startActivity(host);
        }
        finish();
    }

}
