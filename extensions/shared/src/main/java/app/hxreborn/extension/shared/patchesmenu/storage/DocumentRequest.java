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
package app.hxreborn.extension.shared.patchesmenu.storage;

import android.app.Activity;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;

@SuppressWarnings("deprecation")
public final class DocumentRequest extends Fragment {

    private static final String FRAGMENT_TAG = "hx_document_request";

    private static final String ANY_TYPE = "*/*";

    private static final int REQUEST_CODE = 0x4858;

    private Intent intent;

    private DocumentReceiver receiver;

    public static void create(Activity activity, String mimeType, String fileName, DocumentReceiver receiver) {
        start(activity, createIntent(mimeType, fileName), receiver);
    }

    static void open(Activity activity, DocumentReceiver receiver) {
        open(activity, ANY_TYPE, receiver);
    }

    public static void open(Activity activity, String mimeType, DocumentReceiver receiver) {
        start(activity, openIntent(mimeType), receiver);
    }

    static Intent createIntent(String mimeType, String fileName) {
        return new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType(mimeType)
            .putExtra(Intent.EXTRA_TITLE, fileName);
    }

    static Intent openIntent(String mimeType) {
        return new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mimeType);
    }

    private static void start(Activity activity, Intent intent, DocumentReceiver receiver) {
        DocumentRequest request = new DocumentRequest();
        request.intent = intent;
        request.receiver = receiver;
        request.setRetainInstance(true);
        activity.getFragmentManager().beginTransaction().add(request, FRAGMENT_TAG).commitAllowingStateLoss();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (this.intent == null) {
            detachReceiver();
            return;
        }
        try {
            startActivityForResult(this.intent, REQUEST_CODE);
        } catch (ActivityNotFoundException ex) {
            detachReceiver().documentPicked(getActivity(), null);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        Activity current = getActivity();
        DocumentReceiver detached = detachReceiver();
        if (detached != null && requestCode == REQUEST_CODE && resultCode == Activity.RESULT_OK && data != null
                && data.getData() != null) {
            detached.documentPicked(current, data.getData());
        }
    }

    private DocumentReceiver detachReceiver() {
        DocumentReceiver detached = this.receiver;
        this.receiver = null;
        getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
        return detached;
    }

}
