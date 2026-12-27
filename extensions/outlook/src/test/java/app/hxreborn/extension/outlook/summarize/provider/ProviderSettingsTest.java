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
package app.hxreborn.extension.outlook.summarize.provider;

import java.security.GeneralSecurityException;
import java.security.UnrecoverableKeyException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class ProviderSettingsTest {

    private static final String PLAIN_KEY = "sk-live-0123456789";

    private static final String OTHER_KEY = "sk-live-9876543210";

    private static final String BASE_URL = "https://api.example.com/v1";

    private static final String OTHER_URL = "https://other.example.com/v1";

    private static final String LEGACY_KEY = "api_key_encrypted";

    private static final String MODEL = "model-a";

    private static final long RACE_WINDOW_MS = 300;

    private static final long JOIN_TIMEOUT_MS = 10_000;

    private SharedPreferences preferences;

    @Before
    public void openPreferences() {
        this.preferences = RuntimeEnvironment.getApplication()
            .getSharedPreferences(ProviderSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @After
    public void clearPreferences() {
        this.preferences.edit().clear().commit();
    }

    @Test
    public void quickPromptsRoundTrip() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // when
        boolean saved = settings.setQuickPrompts(Arrays.asList(QuickPrompt.of(" Tone ", " What is the tone? ")));

        // then
        assertTrue(saved);
        assertEquals(1, settings.quickPrompts().size());
        assertEquals("Tone", settings.quickPrompts().get(0).label());
        assertEquals("What is the tone?", settings.quickPrompts().get(0).text());
    }

    @Test
    public void quickPromptsKeepTheFirstTen() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        List<QuickPrompt> prompts = new ArrayList<>();
        for (int index = 0; index < ProviderSettings.MAX_QUICK_PROMPTS + 2; index++) {
            prompts.add(QuickPrompt.of("Chip " + index, "Prompt " + index));
        }

        // when
        settings.setQuickPrompts(prompts);

        // then
        assertEquals(ProviderSettings.MAX_QUICK_PROMPTS, settings.quickPrompts().size());
        assertEquals("Chip 0", settings.quickPrompts().get(0).label());
    }

    @Test
    public void blankQuickPromptIsRejected() {
        // then
        assertNull(QuickPrompt.of("Tone", "  "));
        assertNull(QuickPrompt.of("", "What is the tone?"));
        assertEquals(QuickPrompt.MAX_LABEL_CHARS, QuickPrompt.of("x".repeat(40), "text").label().length());
    }

    @Test
    public void malformedQuickPromptsReadAsNone() {
        // given
        this.preferences.edit().putString("quick_prompts", "[{oops").commit();
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // then
        assertTrue(settings.quickPrompts().isEmpty());
    }

    @Test
    public void apiKeyRoundTripsButIsNeverStoredInPlainText() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);

        // when
        ApiKeySaveResult stored = settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // then
        assertEquals(ApiKeySaveResult.SAVED, stored);
        assertTrue(settings.hasApiKey());
        assertEquals(KeyState.SAVED, settings.checkSavedKey());
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
        for (Map.Entry<String, ?> entry : this.preferences.getAll().entrySet()) {
            assertFalse(String.valueOf(entry.getValue()).contains(PLAIN_KEY));
        }
        assertFalse(this.preferences.getAll().isEmpty());
    }

    @Test
    public void resetKeepsTheSavedKeyAndWhatTheUserWrote() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setModel(MODEL);
        settings.setSystemPrompt("Answer briefly");
        settings.setCustomInstructions("Use Spanish");
        settings.setQuickPrompts(List.of(QuickPrompt.of("Tone", "What is the tone?")));
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // when
        settings.resetToDefaults();

        // then
        assertEquals("", settings.baseUrl());
        assertEquals("", settings.model());
        assertEquals("Answer briefly", settings.systemPrompt());
        assertEquals("Use Spanish", settings.customInstructions());
        assertEquals(1, settings.quickPrompts().size());
        assertEquals(BaseUrlSaveResult.SAVED_WITH_KEY, settings.setBaseUrl(BASE_URL));
        assertEquals("", settings.model());
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void resetKeepsAKeySavedBeforeAddressesHadTheirOwn() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        this.preferences.edit()
            .putString("base_url", BASE_URL)
            .putString(LEGACY_KEY, new ReversingCipher().encrypt(PLAIN_KEY))
            .commit();

        // when
        settings.resetToDefaults();

        // then
        assertEquals(Set.of(ProviderSettings.keySlot(BASE_URL)), this.preferences.getAll().keySet());
    }

    @Test
    public void emptyKeyClearsStoredKey() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // when
        ApiKeySaveResult cleared = settings.setApiKey("", settings.baseUrl());

        // then
        assertEquals(ApiKeySaveResult.CLEARED, cleared);
        assertFalse(settings.hasApiKey());
        assertEquals(KeyState.NONE, settings.checkSavedKey());
        assertEquals("", settings.readConfig().apiKey);
        assertFalse(this.preferences.contains(ProviderSettings.keySlot(BASE_URL)));
    }

    @Test
    public void nullKeyClearsStoredKey() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // when
        ApiKeySaveResult cleared = settings.setApiKey(null, settings.baseUrl());

        // then
        assertEquals(ApiKeySaveResult.CLEARED, cleared);
        assertFalse(settings.hasApiKey());
    }

    @Test
    public void failedEncryptionStoresNothing() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new FailingCipher(true, false));
        settings.setBaseUrl(BASE_URL);

        // when
        ApiKeySaveResult stored = settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // then
        assertEquals(ApiKeySaveResult.STORAGE_FAILED, stored);
        assertFalse(settings.hasApiKey());
        assertFalse(this.preferences.contains(ProviderSettings.keySlot(BASE_URL)));
    }

    @Test
    public void failedDecryptionIsUnreadableNotAbsent() {
        // given
        ProviderSettings writer = new ProviderSettings(this.preferences, new ReversingCipher());
        writer.setBaseUrl(BASE_URL);
        writer.setApiKey(PLAIN_KEY, writer.baseUrl());
        ProviderSettings reader = new ProviderSettings(this.preferences, new FailingCipher(false, true));

        // when
        KeyState state = reader.checkSavedKey();
        ProviderConfig config = reader.readConfig();

        // then
        assertEquals(KeyState.UNREADABLE, state);
        assertEquals(KeyState.UNREADABLE, config.keyState);
        assertEquals("", config.apiKey);
        assertTrue(reader.hasApiKey());
    }

    @Test
    public void savingANewKeyRecoversAnUnusableAlias() {
        // given
        ResettableCipher cipher = new ResettableCipher();
        ProviderSettings settings = new ProviderSettings(this.preferences, cipher);
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());
        cipher.broken = true;
        KeyState before = settings.checkSavedKey();

        // when
        ApiKeySaveResult result = settings.setApiKey(OTHER_KEY, settings.baseUrl());

        // then
        assertEquals(KeyState.UNREADABLE, before);
        assertEquals(ApiKeySaveResult.SAVED, result);
        assertTrue(cipher.resets > 0);
        assertEquals(KeyState.SAVED, settings.checkSavedKey());
        assertEquals(OTHER_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void encryptionFailureKeepsAReadableKeyWithoutReset() {
        // given
        ResettableCipher cipher = new ResettableCipher();
        ProviderSettings settings = new ProviderSettings(this.preferences, cipher);
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());
        cipher.failEncrypt = true;

        // when
        ApiKeySaveResult result = settings.setApiKey(OTHER_KEY, settings.baseUrl());

        // then
        assertEquals(ApiKeySaveResult.STORAGE_FAILED, result);
        assertEquals(0, cipher.resets);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void transientKeystoreFailureKeepsTheAliasAndEverySavedKey() {
        // given
        ResettableCipher cipher = new ResettableCipher();
        ProviderSettings settings = new ProviderSettings(this.preferences, cipher);
        settings.setBaseUrl(OTHER_URL);
        settings.setApiKey(OTHER_KEY, settings.baseUrl());
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());
        cipher.transientFailure = true;

        // when
        ApiKeySaveResult result = settings.setApiKey("sk-new-1357924680", settings.baseUrl());
        cipher.transientFailure = false;

        // then
        assertEquals(ApiKeySaveResult.STORAGE_FAILED, result);
        assertEquals(0, cipher.resets);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
        settings.setBaseUrl(OTHER_URL);
        assertEquals(OTHER_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void aliasResetMakesKeysFromTheOldAliasUnreadable() {
        // given
        ResettableCipher cipher = new ResettableCipher();
        ProviderSettings settings = new ProviderSettings(this.preferences, cipher);
        settings.setBaseUrl(OTHER_URL);
        settings.setApiKey(OTHER_KEY, settings.baseUrl());
        settings.setBaseUrl(BASE_URL);
        cipher.broken = true;

        // when
        ApiKeySaveResult result = settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // then
        assertEquals(ApiKeySaveResult.SAVED, result);
        assertEquals(1, cipher.resets);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
        settings.setBaseUrl(OTHER_URL);
        assertEquals(KeyState.UNREADABLE, settings.checkSavedKey());
    }

    @Test
    public void keyEditedForAnotherAddressIsRefused() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        String editedBaseUrl = settings.baseUrl();
        settings.setBaseUrl(OTHER_URL);

        // when
        ApiKeySaveResult result = settings.setApiKey(PLAIN_KEY, editedBaseUrl);

        // then
        assertEquals(ApiKeySaveResult.STORAGE_FAILED, result);
        assertFalse(this.preferences.contains(ProviderSettings.keySlot(BASE_URL)));
        assertFalse(this.preferences.contains(ProviderSettings.keySlot(OTHER_URL)));
    }

    @Test
    public void keyEditedForAnotherPathOfTheSameAddressIsSaved() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        String editedBaseUrl = settings.baseUrl();
        settings.setBaseUrl("https://api.example.com/v2");

        // when
        ApiKeySaveResult result = settings.setApiKey(PLAIN_KEY, editedBaseUrl);

        // then
        assertEquals(ApiKeySaveResult.SAVED, result);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void baseUrlChangeWaitsForARunningLegacyKeyMove() throws InterruptedException {
        // given
        givenLegacyKey(BASE_URL);
        ScriptedPreferences hooked = new ScriptedPreferences(this.preferences, false);
        ProviderSettings reader = new ProviderSettings(hooked, new ReversingCipher());
        ProviderSettings editor = new ProviderSettings(this.preferences, new ReversingCipher());
        Thread change = new Thread(() -> editor.setBaseUrl(OTHER_URL));
        hooked.onLegacyRead = () -> {
            change.start();
            try {
                change.join(RACE_WINDOW_MS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        };

        // when
        reader.readConfig();
        change.join(JOIN_TIMEOUT_MS);

        // then
        assertFalse(change.isAlive());
        assertEquals(OTHER_URL, editor.baseUrl());
        assertFalse(this.preferences.contains(ProviderSettings.keySlot(OTHER_URL)));
        editor.setBaseUrl(BASE_URL);
        assertEquals(PLAIN_KEY, editor.readConfig().apiKey);
    }

    @Test
    public void bearerPrefixAndWhitespaceAreStripped() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);

        // when
        settings.setApiKey("  Bearer  " + PLAIN_KEY + "\t ", settings.baseUrl());
        String first = settings.readConfig().apiKey;
        settings.setApiKey("bEaReR " + OTHER_KEY, settings.baseUrl());

        // then
        assertEquals(PLAIN_KEY, first);
        assertEquals(OTHER_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void keyWithControlCharactersIsRejectedAndOldKeyKept() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // when
        ApiKeySaveResult lineBreak = settings.setApiKey("sk-one\nsk-two", settings.baseUrl());
        ApiKeySaveResult control = settings.setApiKey("sk-one" + (char) 0x07 + "x", settings.baseUrl());
        ApiKeySaveResult separator = settings.setApiKey("sk-one" + (char) 0x2028 + "x", settings.baseUrl());

        // then
        assertEquals(ApiKeySaveResult.INVALID_CHARACTERS, lineBreak);
        assertEquals(ApiKeySaveResult.INVALID_CHARACTERS, control);
        assertEquals(ApiKeySaveResult.INVALID_CHARACTERS, separator);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void keyWithNonAsciiCharactersIsRejectedAtSave() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // when
        ApiKeySaveResult accented = settings.setApiKey("sk-caf\u00e9-0123", settings.baseUrl());
        ApiKeySaveResult wide = settings.setApiKey("sk-\uff10\uff11\uff12", settings.baseUrl());

        // then
        assertEquals(ApiKeySaveResult.INVALID_CHARACTERS, accented);
        assertEquals(ApiKeySaveResult.INVALID_CHARACTERS, wide);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void failedBaseUrlWriteIsReportedApartFromAKeptKey() {
        // given
        ProviderSettings settings = new ProviderSettings(new ScriptedPreferences(this.preferences, true),
                new ReversingCipher());

        // when
        BaseUrlSaveResult result = settings.setBaseUrl(BASE_URL);

        // then
        assertEquals(BaseUrlSaveResult.STORAGE_FAILED, result);
        assertEquals("", settings.baseUrl());
    }

    @Test
    public void failedBaseUrlWriteKeepsThePreviousAddressInUse() {
        // given
        new ProviderSettings(this.preferences, new ReversingCipher()).setBaseUrl(BASE_URL);
        ProviderSettings settings = new ProviderSettings(new ScriptedPreferences(this.preferences, true),
                new ReversingCipher());

        // when
        BaseUrlSaveResult result = settings.setBaseUrl("https://other.example.com/v1");

        // then
        assertEquals(BaseUrlSaveResult.STORAGE_FAILED, result);
        assertEquals(BASE_URL, settings.baseUrl());
    }

    @Test
    public void failedKeyWriteKeepsThePreviousKey() {
        // given
        ProviderSettings writable = new ProviderSettings(this.preferences, new ReversingCipher());
        writable.setBaseUrl(BASE_URL);
        writable.setApiKey(PLAIN_KEY, BASE_URL);
        ProviderSettings settings = new ProviderSettings(new ScriptedPreferences(this.preferences, true),
                new ReversingCipher());

        // when
        ApiKeySaveResult replaced = settings.setApiKey(OTHER_KEY, BASE_URL);
        ApiKeySaveResult removed = settings.setApiKey("", BASE_URL);

        // then
        assertEquals(ApiKeySaveResult.STORAGE_FAILED, replaced);
        assertEquals(ApiKeySaveResult.STORAGE_FAILED, removed);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void failedCustomInstructionsWriteKeepsThePreviousInstructions() {
        // given
        new ProviderSettings(this.preferences, new ReversingCipher()).setCustomInstructions("Use bullets.");
        ProviderSettings settings = new ProviderSettings(new ScriptedPreferences(this.preferences, true),
                new ReversingCipher());

        // when
        boolean saved = settings.setCustomInstructions("Use one line.");

        // then
        assertFalse(saved);
        assertEquals("Use bullets.", settings.customInstructions());
    }

    @Test
    public void failedModelWriteKeepsThePreviousModel() {
        // given
        ProviderSettings writable = new ProviderSettings(this.preferences, new ReversingCipher());
        writable.setBaseUrl(BASE_URL);
        writable.setModel("model-a");
        ProviderSettings settings = new ProviderSettings(new ScriptedPreferences(this.preferences, true),
                new ReversingCipher());

        // when
        boolean saved = settings.setModel("model-b");

        // then
        assertFalse(saved);
        assertEquals("model-a", settings.model());
    }

    @Test
    public void customInstructionsAreTrimmedAndKeptInTheProviderFile() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // when
        boolean saved = settings.setCustomInstructions("  Answer in bullet points.\nKeep it short.  ");

        // then
        assertTrue(saved);
        assertEquals("Answer in bullet points.\nKeep it short.", settings.customInstructions());
        assertEquals("Answer in bullet points.\nKeep it short.", settings.readConfig().customInstructions);
        assertTrue(this.preferences.getAll().containsValue("Answer in bullet points.\nKeep it short."));
    }

    @Test
    public void customInstructionsAreCappedAtTheLimit() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        String tooLong = new String(new char[ProviderSettings.MAX_CUSTOM_INSTRUCTIONS_CHARS + 50]).replace('\0', 'a');

        // when
        settings.setCustomInstructions(tooLong);

        // then
        assertEquals(ProviderSettings.MAX_CUSTOM_INSTRUCTIONS_CHARS, settings.customInstructions().length());
    }

    @Test
    public void emptySystemPromptIsStoredAsUnset() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setSystemPrompt("List three bullets.");

        // when
        boolean saved = settings.setSystemPrompt("   ");

        // then
        assertTrue(saved);
        assertEquals("", settings.systemPrompt());
        assertFalse(this.preferences.getAll().containsValue("List three bullets."));
    }

    @Test
    public void failedSystemPromptWriteKeepsThePreviousPrompt() {
        // given
        new ProviderSettings(this.preferences, new ReversingCipher()).setSystemPrompt("List three bullets.");
        ProviderSettings settings = new ProviderSettings(new ScriptedPreferences(this.preferences, true),
                new ReversingCipher());

        // when
        boolean saved = settings.setSystemPrompt("Answer in one line.");

        // then
        assertFalse(saved);
        assertEquals("List three bullets.", settings.systemPrompt());
    }

    @Test
    public void systemPromptIsTrimmedAndCappedAtTheLimit() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        String tooLong = new String(new char[ProviderSettings.MAX_SYSTEM_PROMPT_CHARS + 50]).replace('\0', 'a');

        // when
        settings.setSystemPrompt("  " + tooLong);

        // then
        assertEquals(ProviderSettings.MAX_SYSTEM_PROMPT_CHARS, settings.systemPrompt().length());
    }

    @Test
    public void emptyCustomInstructionsTurnThemOff() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setCustomInstructions("Use French.");

        // when
        settings.setCustomInstructions("   ");

        // then
        assertEquals("", settings.customInstructions());
        assertEquals("", settings.readConfig().customInstructions);
    }

    @Test
    public void eachOriginKeepsItsOwnKey() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // when
        BaseUrlSaveResult toOther = settings.setBaseUrl(OTHER_URL);
        KeyState otherBefore = settings.checkSavedKey();
        settings.setApiKey(OTHER_KEY, settings.baseUrl());
        BaseUrlSaveResult back = settings.setBaseUrl(BASE_URL);
        String firstKey = settings.readConfig().apiKey;
        BaseUrlSaveResult otherAgain = settings.setBaseUrl(OTHER_URL);

        // then
        assertEquals(BaseUrlSaveResult.SAVED_WITHOUT_KEY, toOther);
        assertEquals(KeyState.NONE, otherBefore);
        assertEquals(BaseUrlSaveResult.SAVED_WITH_KEY, back);
        assertEquals(PLAIN_KEY, firstKey);
        assertEquals(BaseUrlSaveResult.SAVED_WITH_KEY, otherAgain);
        assertEquals(OTHER_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void schemeAndPortAreSeparateOrigins() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // when
        BaseUrlSaveResult schemeChange = settings.setBaseUrl("http://api.example.com/v1");
        boolean keyAfterSchemeChange = settings.hasApiKey();
        BaseUrlSaveResult portChange = settings.setBaseUrl("https://api.example.com:8443/v1");

        // then
        assertEquals(BaseUrlSaveResult.SAVED_WITHOUT_KEY, schemeChange);
        assertFalse(keyAfterSchemeChange);
        assertEquals(BaseUrlSaveResult.SAVED_WITHOUT_KEY, portChange);
        assertFalse(settings.hasApiKey());
    }

    @Test
    public void sameOriginWithAnotherPathKeepsTheKey() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // when
        BaseUrlSaveResult result = settings.setBaseUrl("HTTPS://API.example.com:443/v2/");

        // then
        assertEquals(BaseUrlSaveResult.SAVED_SAME_ADDRESS, result);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void keyCannotBeSavedWithoutAValidBaseUrl() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // when
        ApiKeySaveResult unset = settings.setApiKey(PLAIN_KEY, settings.baseUrl());
        settings.setBaseUrl("ftp://api.example.com/v1");
        ApiKeySaveResult invalid = settings.setApiKey(PLAIN_KEY, settings.baseUrl());
        ApiKeySaveResult cleared = settings.setApiKey("", settings.baseUrl());

        // then
        assertEquals(ApiKeySaveResult.NO_BASE_URL, unset);
        assertEquals(ApiKeySaveResult.NO_BASE_URL, invalid);
        assertEquals(ApiKeySaveResult.CLEARED, cleared);
        assertFalse(settings.hasApiKey());
        assertEquals(1, this.preferences.getAll().size());
    }

    @Test
    public void clearingTheBaseUrlHidesTheKeyUntilTheOriginReturns() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // when
        BaseUrlSaveResult cleared = settings.setBaseUrl("");
        ProviderConfig withoutAddress = settings.readConfig();
        BaseUrlSaveResult restored = settings.setBaseUrl(BASE_URL);

        // then
        assertEquals(BaseUrlSaveResult.SAVED_WITHOUT_ADDRESS, cleared);
        assertEquals("", withoutAddress.apiKey);
        assertEquals(KeyState.NONE, withoutAddress.keyState);
        assertEquals(BaseUrlSaveResult.SAVED_WITH_KEY, restored);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void configSnapshotCarriesOnlyTheKeyOfItsOrigin() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setModel(MODEL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());
        settings.setBaseUrl(OTHER_URL);

        // when
        ProviderConfig config = settings.readConfig();

        // then
        assertEquals(OTHER_URL, config.baseUrl);
        assertEquals("", config.apiKey);
        assertEquals(KeyState.NONE, config.keyState);
    }

    @Test
    public void clearingAKeyLeavesOtherOriginsAlone() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());
        settings.setBaseUrl(OTHER_URL);
        settings.setApiKey(OTHER_KEY, settings.baseUrl());

        // when
        settings.setApiKey("", settings.baseUrl());
        settings.setBaseUrl(BASE_URL);

        // then
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
        assertFalse(this.preferences.contains(ProviderSettings.keySlot(OTHER_URL)));
    }

    @Test
    public void unreadableKeyAndItsRecoveryStayWithTheirOrigin() {
        // given
        ResettableCipher cipher = new ResettableCipher();
        ProviderSettings settings = new ProviderSettings(this.preferences, cipher);
        settings.setBaseUrl(OTHER_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());
        this.preferences.edit().putString(ProviderSettings.keySlot(BASE_URL), "corrupt").commit();

        // when
        BaseUrlSaveResult switched = settings.setBaseUrl(BASE_URL);
        KeyState before = settings.checkSavedKey();
        ApiKeySaveResult saved = settings.setApiKey(OTHER_KEY, settings.baseUrl());
        settings.setBaseUrl(OTHER_URL);

        // then
        assertEquals(BaseUrlSaveResult.SAVED_KEY_UNREADABLE, switched);
        assertEquals(KeyState.UNREADABLE, before);
        assertEquals(ApiKeySaveResult.SAVED, saved);
        assertEquals(0, cipher.resets);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void encryptionFailureNeverResetsWhileAnotherOriginHasAReadableKey() {
        // given
        ResettableCipher cipher = new ResettableCipher();
        ProviderSettings settings = new ProviderSettings(this.preferences, cipher);
        settings.setBaseUrl(BASE_URL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());
        settings.setBaseUrl(OTHER_URL);
        cipher.failEncrypt = true;

        // when
        ApiKeySaveResult result = settings.setApiKey(OTHER_KEY, settings.baseUrl());
        settings.setBaseUrl(BASE_URL);

        // then
        assertEquals(ApiKeySaveResult.STORAGE_FAILED, result);
        assertEquals(0, cipher.resets);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void legacyKeyMovesToTheSavedOriginOnFirstRead() {
        // given
        givenLegacyKey(BASE_URL);
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // when
        String key = settings.readConfig().apiKey;
        BaseUrlSaveResult toOther = settings.setBaseUrl(OTHER_URL);
        BaseUrlSaveResult back = settings.setBaseUrl(BASE_URL);

        // then
        assertEquals(PLAIN_KEY, key);
        assertFalse(this.preferences.contains(LEGACY_KEY));
        assertTrue(this.preferences.contains(ProviderSettings.keySlot(BASE_URL)));
        assertEquals(BaseUrlSaveResult.SAVED_WITHOUT_KEY, toOther);
        assertEquals(BaseUrlSaveResult.SAVED_WITH_KEY, back);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void legacyKeyMovesBeforeTheFirstBaseUrlChange() {
        // given
        givenLegacyKey(BASE_URL);
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // when
        settings.setBaseUrl(OTHER_URL);
        boolean keyAtOther = settings.hasApiKey();
        settings.setBaseUrl(BASE_URL);

        // then
        assertFalse(keyAtOther);
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void legacyKeyWithoutAValidOriginIsDropped() {
        // given
        givenLegacyKey("");
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // when
        boolean hasKey = settings.hasApiKey();

        // then
        assertFalse(hasKey);
        assertFalse(this.preferences.contains(LEGACY_KEY));
        assertEquals(1, this.preferences.getAll().size());
    }

    @Test
    public void slotNamesAreStableDigestsOfTheOrigin() {
        // when
        String slot = ProviderSettings.keySlot(BASE_URL);

        // then
        assertTrue(slot.matches("api_key_origin_[0-9a-f]{64}"));
        assertEquals(slot, ProviderSettings.keySlot("HTTPS://API.example.com:443/v2/"));
        assertFalse(slot.equals(ProviderSettings.keySlot(OTHER_URL)));
        assertFalse(slot.contains("example"));
        assertNull(ProviderSettings.keySlot(""));
        assertNull(ProviderSettings.keySlot("ftp://api.example.com"));
    }

    @Test
    public void schemeLessBaseUrlIsSavedWithHttps() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // when
        settings.setBaseUrl(" api.example.com/v1/ ");

        // then
        assertEquals(BASE_URL, settings.baseUrl());
    }

    @Test
    public void configSnapshotHoldsEveryValue() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setModel(MODEL);
        settings.setApiKey(PLAIN_KEY, settings.baseUrl());

        // when
        ProviderConfig config = settings.readConfig();
        settings.setModel("model-b");

        // then
        assertEquals(BASE_URL, config.baseUrl);
        assertEquals(MODEL, config.model);
        assertEquals(PLAIN_KEY, config.apiKey);
        assertEquals(KeyState.SAVED, config.keyState);
        assertTrue(config.isConfigured());
    }

    @Test
    public void configuredNeedsBaseUrlAndModelButNoKey() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // when
        boolean empty = settings.readConfig().isConfigured();
        settings.setBaseUrl(BASE_URL);
        boolean onlyUrl = settings.readConfig().isConfigured();
        settings.setModel(MODEL);

        // then
        assertFalse(empty);
        assertFalse(onlyUrl);
        assertTrue(settings.readConfig().isConfigured());
        assertFalse(settings.hasApiKey());
    }

    @Test
    public void valuesAreTrimmed() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // when
        settings.setBaseUrl("  " + BASE_URL + " \n");
        settings.setModel(" " + MODEL + " ");
        settings.setApiKey("  " + PLAIN_KEY + "  ", settings.baseUrl());

        // then
        assertEquals(BASE_URL, settings.baseUrl());
        assertEquals(MODEL, settings.model());
        assertEquals(PLAIN_KEY, settings.readConfig().apiKey);
    }

    @Test
    public void unsetValuesAreEmpty() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // then
        assertEquals("", settings.baseUrl());
        assertEquals("", settings.model());
        assertEquals("", settings.readConfig().apiKey);
        assertFalse(settings.hasApiKey());
    }

    @Test
    public void modelIsRememberedPerAddress() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setBaseUrl(BASE_URL);
        settings.setModel(MODEL);

        // when
        settings.setBaseUrl(OTHER_URL);

        // then
        assertEquals("", settings.model());
        assertEquals("", settings.readConfig().model);
        settings.setModel("model-b");
        settings.setBaseUrl(BASE_URL + "/");
        assertEquals(MODEL, settings.model());
        settings.setBaseUrl(OTHER_URL);
        assertEquals("model-b", settings.model());
    }

    @Test
    public void legacyModelMovesToTheCurrentAddress() {
        // given
        this.preferences.edit().putString("base_url", BASE_URL).putString("model", MODEL).commit();
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());

        // when
        settings.setBaseUrl(OTHER_URL);

        // then
        assertFalse(this.preferences.contains("model"));
        assertEquals("", settings.model());
        settings.setBaseUrl(BASE_URL);
        assertEquals(MODEL, settings.model());
    }

    @Test
    public void modelSetBeforeAnyAddressGoesToTheFirstAddress() {
        // given
        ProviderSettings settings = new ProviderSettings(this.preferences, new ReversingCipher());
        settings.setModel(MODEL);

        // when
        settings.setBaseUrl(BASE_URL);

        // then
        assertEquals(MODEL, settings.model());
    }

    private void givenLegacyKey(String baseUrl) {
        this.preferences.edit()
            .putString("base_url", baseUrl)
            .putString(LEGACY_KEY, new ReversingCipher().encrypt(PLAIN_KEY))
            .commit();
    }

    private static final class ReversingCipher implements KeyCipher {

        @Override
        public String encrypt(String plainText) {
            return "v1:" + new StringBuilder(plainText).reverse();
        }

        @Override
        public String decrypt(String stored) {
            return new StringBuilder(stored.substring("v1:".length())).reverse().toString();
        }

        @Override
        public void reset() {
        }

    }

    private static final class FailingCipher implements KeyCipher {

        private final boolean failEncrypt;

        private final boolean failDecrypt;

        FailingCipher(boolean failEncrypt, boolean failDecrypt) {
            this.failEncrypt = failEncrypt;
            this.failDecrypt = failDecrypt;
        }

        @Override
        public String encrypt(String plainText) throws GeneralSecurityException {
            if (this.failEncrypt) {
                throw new GeneralSecurityException("boom");
            }
            return plainText;
        }

        @Override
        public String decrypt(String stored) throws GeneralSecurityException {
            if (this.failDecrypt) {
                throw new GeneralSecurityException("boom");
            }
            return stored;
        }

        @Override
        public void reset() {
        }

    }

    private static final class ResettableCipher implements KeyCipher {

        private boolean broken;

        private boolean failEncrypt;

        private boolean transientFailure;

        private int resets;

        private int aliasGeneration;

        @Override
        public String encrypt(String plainText) throws GeneralSecurityException {
            if (this.broken || this.transientFailure) {
                throw new UnrecoverableKeyException("alias lookup failed");
            }
            if (this.failEncrypt) {
                throw new GeneralSecurityException("keystore busy");
            }
            return prefix() + new StringBuilder(plainText).reverse();
        }

        @Override
        public String decrypt(String stored) throws GeneralSecurityException {
            if (this.broken || this.transientFailure || !stored.startsWith(prefix())) {
                throw new GeneralSecurityException("unusable alias");
            }
            return new StringBuilder(stored.substring(prefix().length())).reverse().toString();
        }

        @Override
        public void reset() throws GeneralSecurityException {
            if (this.transientFailure) {
                throw new GeneralSecurityException("keystore unavailable");
            }
            this.resets++;
            this.aliasGeneration++;
            this.broken = false;
        }

        private String prefix() {
            return "ok" + this.aliasGeneration + ":";
        }

    }

    private static final class ScriptedPreferences implements SharedPreferences {

        private final SharedPreferences delegate;

        private final boolean refuseWrites;

        private Runnable onLegacyRead;

        ScriptedPreferences(SharedPreferences delegate, boolean refuseWrites) {
            this.delegate = delegate;
            this.refuseWrites = refuseWrites;
        }

        @Override
        public Map<String, ?> getAll() {
            return this.delegate.getAll();
        }

        @Override
        public String getString(String key, String defValue) {
            String value = this.delegate.getString(key, defValue);
            Runnable hook = this.onLegacyRead;
            if (LEGACY_KEY.equals(key) && hook != null) {
                this.onLegacyRead = null;
                hook.run();
            }
            return value;
        }

        @Override
        public Set<String> getStringSet(String key, Set<String> defValues) {
            return this.delegate.getStringSet(key, defValues);
        }

        @Override
        public int getInt(String key, int defValue) {
            return this.delegate.getInt(key, defValue);
        }

        @Override
        public long getLong(String key, long defValue) {
            return this.delegate.getLong(key, defValue);
        }

        @Override
        public float getFloat(String key, float defValue) {
            return this.delegate.getFloat(key, defValue);
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            return this.delegate.getBoolean(key, defValue);
        }

        @Override
        public boolean contains(String key) {
            return this.delegate.contains(key);
        }

        @Override
        public Editor edit() {
            return this.refuseWrites ? new RefusingEditor(this.delegate.edit()) : this.delegate.edit();
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

    }

    private static final class RefusingEditor implements SharedPreferences.Editor {

        private final SharedPreferences.Editor live;

        RefusingEditor(SharedPreferences.Editor live) {
            this.live = live;
        }

        @Override
        public SharedPreferences.Editor putString(String key, String value) {
            this.live.putString(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putStringSet(String key, Set<String> values) {
            this.live.putStringSet(key, values);
            return this;
        }

        @Override
        public SharedPreferences.Editor putInt(String key, int value) {
            this.live.putInt(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putLong(String key, long value) {
            this.live.putLong(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putFloat(String key, float value) {
            this.live.putFloat(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putBoolean(String key, boolean value) {
            this.live.putBoolean(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor remove(String key) {
            this.live.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor clear() {
            this.live.clear();
            return this;
        }

        @Override
        public boolean commit() {
            this.live.apply();
            return false;
        }

        @Override
        public void apply() {
            this.live.apply();
        }

    }

}
