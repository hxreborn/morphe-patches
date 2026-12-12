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
package app.hxreborn.extension.outlook.summarize.provider;

import java.security.GeneralSecurityException;

import android.content.SharedPreferences;

public final class ProviderFixtures {

    public static final String PREFERENCES_NAME = ProviderSettings.PREFERENCES_NAME;

    private ProviderFixtures() {
    }

    public static ProviderSettings readableSettings(SharedPreferences preferences) {
        return new ProviderSettings(preferences, new ReversingCipher());
    }

    public static ProviderSettings unreadableSettings(SharedPreferences preferences) {
        return new ProviderSettings(preferences, new UnreadableCipher());
    }

    public static ProviderSettings settingsUnableToRead(SharedPreferences preferences, String unreadableKey) {
        return new ProviderSettings(preferences, new SelectiveCipher(unreadableKey));
    }

    public static ProviderConfig config(String baseUrl, String model, String apiKey, KeyState keyState) {
        return new ProviderConfig(baseUrl, model, apiKey, keyState, "");
    }

    private static final class ReversingCipher implements KeyCipher {

        @Override
        public String encrypt(String plainText) {
            return new StringBuilder(plainText).reverse().toString();
        }

        @Override
        public String decrypt(String stored) {
            return new StringBuilder(stored).reverse().toString();
        }

        @Override
        public void reset() {
        }

    }

    private static final class SelectiveCipher implements KeyCipher {

        private final String unreadableKey;

        SelectiveCipher(String unreadableKey) {
            this.unreadableKey = unreadableKey;
        }

        @Override
        public String encrypt(String plainText) {
            return new StringBuilder(plainText).reverse().toString();
        }

        @Override
        public String decrypt(String stored) throws GeneralSecurityException {
            String plainText = new StringBuilder(stored).reverse().toString();
            if (plainText.equals(this.unreadableKey)) {
                throw new GeneralSecurityException("broken alias");
            }
            return plainText;
        }

        @Override
        public void reset() {
        }

    }

    private static final class UnreadableCipher implements KeyCipher {

        @Override
        public String encrypt(String plainText) throws GeneralSecurityException {
            throw new GeneralSecurityException("broken alias");
        }

        @Override
        public String decrypt(String stored) throws GeneralSecurityException {
            throw new GeneralSecurityException("broken alias");
        }

        @Override
        public void reset() {
        }

    }

}
