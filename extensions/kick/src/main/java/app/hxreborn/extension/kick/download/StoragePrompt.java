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
package app.hxreborn.extension.kick.download;

import android.Manifest;
import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

@SuppressWarnings("deprecation")
public final class StoragePrompt extends Fragment {

    private static final String PLAYER_ID = "playerId";

    private static final String DENIED = "Allow storage access to download videos";

    static boolean isNeeded(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && context
            .checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED;
    }

    static void open(Activity activity, String playerId) {
        Bundle arguments = new Bundle();
        arguments.putString(PLAYER_ID, playerId);
        StoragePrompt prompt = new StoragePrompt();
        prompt.setArguments(arguments);
        activity.getFragmentManager().beginTransaction().add(prompt, null).commitAllowingStateLoss();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            requestPermissions(new String[] { Manifest.permission.WRITE_EXTERNAL_STORAGE }, 0);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        Activity activity = getActivity();
        getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
        if (isNeeded(activity)) {
            Toast.makeText(activity, DENIED, Toast.LENGTH_LONG).show();
        } else {
            DownloadRow.download(activity, getArguments().getString(PLAYER_ID));
        }
    }

}
