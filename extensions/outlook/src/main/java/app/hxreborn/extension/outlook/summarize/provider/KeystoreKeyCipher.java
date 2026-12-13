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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyStore;
import java.security.ProviderException;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import app.hxreborn.extension.outlook.settings.PatchSettings;

final class KeystoreKeyCipher implements KeyCipher {

    private static final String PROVIDER = "AndroidKeyStore";

    private static final String KEY_ALIAS = "hx_outlook_ai_provider";

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    private static final int KEY_SIZE_BITS = 256;

    private static final int TAG_LENGTH_BITS = 128;

    private static final int IV_LENGTH_BYTES = 12;

    private static final Object KEY_LOCK = new Object();

    private static SecretKey cachedKey;

    @Override
    public String encrypt(String plainText) throws GeneralSecurityException {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key());
            byte[] iv = cipher.getIV();
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            byte[] stored = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, stored, 0, iv.length);
            System.arraycopy(encrypted, 0, stored, iv.length, encrypted.length);
            return Base64.encodeToString(stored, Base64.NO_WRAP);
        } catch (ProviderException | IOException ex) {
            Log.w(PatchSettings.LOG_TAG, "Keystore encryption failed");
            throw new GeneralSecurityException("Keystore encryption failed");
        }
    }

    @Override
    public String decrypt(String stored) throws GeneralSecurityException {
        try {
            byte[] bytes = Base64.decode(stored, Base64.NO_WRAP);
            if (bytes.length <= IV_LENGTH_BYTES) {
                throw new GeneralSecurityException("Stored key is too short");
            }
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key(),
                    new GCMParameterSpec(TAG_LENGTH_BITS, Arrays.copyOfRange(bytes, 0, IV_LENGTH_BYTES)));
            byte[] decrypted = cipher.doFinal(bytes, IV_LENGTH_BYTES, bytes.length - IV_LENGTH_BYTES);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (ProviderException | IOException | IllegalArgumentException ex) {
            Log.w(PatchSettings.LOG_TAG, "Keystore decryption failed");
            throw new GeneralSecurityException("Keystore decryption failed");
        }
    }

    @Override
    public void reset() throws GeneralSecurityException {
        synchronized (KEY_LOCK) {
            cachedKey = null;
            try {
                KeyStore keyStore = KeyStore.getInstance(PROVIDER);
                keyStore.load(null);
                if (keyStore.containsAlias(KEY_ALIAS)) {
                    keyStore.deleteEntry(KEY_ALIAS);
                }
            } catch (ProviderException | IOException ex) {
                Log.w(PatchSettings.LOG_TAG, "Keystore alias deletion failed");
                throw new GeneralSecurityException("Keystore alias deletion failed");
            }
        }
    }

    private static SecretKey key() throws GeneralSecurityException, IOException {
        synchronized (KEY_LOCK) {
            if (cachedKey != null) {
                return cachedKey;
            }
            KeyStore keyStore = KeyStore.getInstance(PROVIDER);
            keyStore.load(null);
            Key existing = keyStore.getKey(KEY_ALIAS, null);
            if (existing instanceof SecretKey) {
                cachedKey = (SecretKey) existing;
                return cachedKey;
            }
            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER);
            generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_SIZE_BITS)
                .build());
            cachedKey = generator.generateKey();
            return cachedKey;
        }
    }

}
