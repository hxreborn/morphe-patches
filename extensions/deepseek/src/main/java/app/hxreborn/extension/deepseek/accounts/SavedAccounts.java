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
package app.hxreborn.extension.deepseek.accounts;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.ProviderException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

final class SavedAccounts {

    private static final String DIRECTORY = "hx_deepseek_accounts";

    private final File directory;

    private final SessionCipher cipher;

    SavedAccounts(Context context, SessionCipher cipher) {
        this.directory = new File(context.getNoBackupFilesDir(), DIRECTORY);
        this.cipher = cipher;
    }

    boolean isEmpty() {
        return ids().isEmpty();
    }

    List<SavedAccount> all() {
        List<SavedAccount> accounts = new ArrayList<>();
        for (String id : ids()) {
            SavedAccount account = read(id);
            accounts.add((account != null) ? account : SavedAccount.unreadable(id));
        }
        return accounts;
    }

    SavedAccount read(String id) {
        try {
            SavedAccount account = SavedAccount.parse(this.cipher.decrypt(id, file(id).readFully()));
            return (account != null && account.id.equals(id)) ? account : null;
        } catch (IOException | GeneralSecurityException | ProviderException ex) {
            Log.w(PatchSettings.LOG_TAG, "A saved account could not be opened", ex);
            return null;
        }
    }

    boolean save(SavedAccount account) {
        if (!this.directory.isDirectory() && !this.directory.mkdirs()) {
            Log.w(PatchSettings.LOG_TAG, "The folder for saved accounts could not be created");
            return false;
        }
        AtomicFile file = file(account.id);
        FileOutputStream output = null;
        try {
            byte[] encrypted = this.cipher.encrypt(account.id, account.session);
            output = file.startWrite();
            output.write(encrypted);
            file.finishWrite(output);
        } catch (IOException | GeneralSecurityException | ProviderException ex) {
            Log.w(PatchSettings.LOG_TAG, "The account could not be saved", ex);
            file.failWrite(output);
            return false;
        }
        return read(account.id) != null;
    }

    boolean delete(String id) {
        file(id).delete();
        return !ids().contains(id);
    }

    private List<String> ids() {
        String[] names = this.directory.list();
        List<String> ids = new ArrayList<>();
        if (names != null) {
            for (String name : names) {
                if (SavedAccount.isId(name)) {
                    ids.add(name);
                }
            }
        }
        Collections.sort(ids);
        return ids;
    }

    private AtomicFile file(String id) {
        return new AtomicFile(new File(this.directory, id));
    }

}
