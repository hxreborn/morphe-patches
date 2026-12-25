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

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

final class TestSessionCipher implements SessionCipher {

    private static final String SEPARATOR = "|";

    boolean fails;

    @Override
    public byte[] encrypt(String accountId, String session) throws GeneralSecurityException {
        failIfRequested();
        return (accountId + SEPARATOR + session).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String decrypt(String accountId, byte[] stored) throws GeneralSecurityException {
        failIfRequested();
        String text = new String(stored, StandardCharsets.UTF_8);
        if (!text.startsWith(accountId + SEPARATOR)) {
            throw new GeneralSecurityException("Saved for another account");
        }
        return text.substring(accountId.length() + SEPARATOR.length());
    }

    private void failIfRequested() throws GeneralSecurityException {
        if (this.fails) {
            throw new GeneralSecurityException("Requested failure");
        }
    }

}
