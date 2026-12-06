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
package app.hxreborn.extension.viber.chats;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.UnderlineSpan;
import android.view.ViewGroup;
import android.widget.TextView;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import app.hxreborn.extension.viber.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class EditHistoryTest {

    private static final long MESSAGE_TOKEN = 5001L;

    private static final long OTHER_MESSAGE_TOKEN = 5002L;

    private static final long FIRST_EDIT_TOKEN = 6001L;

    private static final long SECOND_EDIT_TOKEN = 6002L;

    private static final long UNSENT_EDIT_TOKEN = 0L;

    private static final long SENT_DATE = 1_780_000_000_000L;

    private static final long FIRST_EDIT_DATE = 1_780_000_060_000L;

    private static final long SECOND_EDIT_DATE = 1_780_000_120_000L;

    private static final String ORIGINAL_TEXT = "see you at five";

    private static final String FIRST_EDIT_TEXT = "see you at six";

    private static final String SECOND_EDIT_TEXT = "see you at seven";

    private static final String THIRD_EDIT_TEXT = "see you at eight";

    private static final String MEDIA_BODY = "content://media/1";

    private static final String HOST_ICON_PLACEHOLDER = "    ";

    private static final String SENDER = "sender-1";

    private static final String OTHER_SENDER = "sender-2";

    private static final String EXPORT_WITHOUT_FORMAT = "{\"versions\":[{\"message_token\":5001,\"edit_token\":0,"
            + "\"text\":\"see you at five\",\"date\":1}]}";

    private static final String EXPORT_WITH_TEXT_TOKEN = "{\"format\":\"hx-viber-edit-history-1\",\"versions\":["
            + "{\"message_token\":5001,\"edit_token\":0,\"text\":\"see you at five\",\"date\":1},"
            + "{\"message_token\":\"first\",\"edit_token\":6001,\"text\":\"see you at six\",\"date\":2}]}";

    @Before
    public void prepare() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
    }

    @Test
    public void firstEditStoresOriginalAndEdit() {
        // when
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // then
        List<EditVersion> versions = versions(MESSAGE_TOKEN);
        Assert.assertEquals(2, versions.size());
        Assert.assertTrue(versions.get(0).isOriginal());
        Assert.assertEquals(ORIGINAL_TEXT, versions.get(0).text);
        Assert.assertEquals(SENT_DATE, versions.get(0).date);
        Assert.assertFalse(versions.get(1).isOriginal());
        Assert.assertEquals(FIRST_EDIT_TEXT, versions.get(1).text);
        Assert.assertEquals(FIRST_EDIT_DATE, versions.get(1).date);
    }

    @Test
    public void laterEditsFollowInOrder() {
        // when
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);
        edit(FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, SECOND_EDIT_TEXT, SECOND_EDIT_TOKEN, SECOND_EDIT_DATE);

        // then
        List<EditVersion> versions = versions(MESSAGE_TOKEN);
        Assert.assertEquals(3, versions.size());
        Assert.assertEquals(ORIGINAL_TEXT, versions.get(0).text);
        Assert.assertEquals(FIRST_EDIT_TEXT, versions.get(1).text);
        Assert.assertEquals(FIRST_EDIT_DATE, versions.get(1).date);
        Assert.assertEquals(SECOND_EDIT_TEXT, versions.get(2).text);
        Assert.assertEquals(SECOND_EDIT_DATE, versions.get(2).date);
    }

    @Test
    public void versionFromUnseenEditHasNoDate() {
        // when
        edit(FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, SECOND_EDIT_TEXT, SECOND_EDIT_TOKEN, SECOND_EDIT_DATE);

        // then
        List<EditVersion> versions = versions(MESSAGE_TOKEN);
        Assert.assertEquals(2, versions.size());
        Assert.assertFalse(versions.get(0).isOriginal());
        Assert.assertFalse(versions.get(0).hasDate());
        Assert.assertEquals(FIRST_EDIT_TEXT, versions.get(0).text);
    }

    @Test
    public void captionEditStoresCaptions() {
        // when
        EditHistory.rememberBeforeEdit(MESSAGE_TOKEN, MEDIA_BODY, ORIGINAL_TEXT, SENT_DATE, EditVersion.ORIGINAL_TOKEN);
        EditHistory.recordEdit(MESSAGE_TOKEN, MEDIA_BODY, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // then
        List<EditVersion> versions = versions(MESSAGE_TOKEN);
        Assert.assertEquals(ORIGINAL_TEXT, versions.get(0).text);
        Assert.assertEquals(FIRST_EDIT_TEXT, versions.get(1).text);
    }

    @Test
    public void missingCaptionIsStoredAsEmptyText() {
        // when
        EditHistory.rememberBeforeEdit(MESSAGE_TOKEN, MEDIA_BODY, null, SENT_DATE, EditVersion.ORIGINAL_TOKEN);
        EditHistory.recordEdit(MESSAGE_TOKEN, MEDIA_BODY, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // then
        Assert.assertEquals("", versions(MESSAGE_TOKEN).get(0).text);
    }

    @Test
    public void editWithoutTextChangeStoresNothing() {
        // when
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, ORIGINAL_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // then
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
    }

    @Test
    public void redeliveredEditIsStoredOnce() {
        // when
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // then
        Assert.assertEquals(2, versions(MESSAGE_TOKEN).size());
    }

    @Test
    public void editOfAnotherMessageStoresNothing() {
        // when
        EditHistory.rememberBeforeEdit(OTHER_MESSAGE_TOKEN, ORIGINAL_TEXT, "", SENT_DATE, EditVersion.ORIGINAL_TOKEN);
        EditHistory.recordEdit(MESSAGE_TOKEN, FIRST_EDIT_TEXT, "", FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // then
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
        Assert.assertFalse(EditHistory.hasHistory(OTHER_MESSAGE_TOKEN));
    }

    @Test
    public void unsentEditStoresOriginalAndEdit() {
        // when
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, UNSENT_EDIT_TOKEN, FIRST_EDIT_DATE);

        // then
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT);
        List<EditVersion> versions = versions(MESSAGE_TOKEN);
        Assert.assertTrue(versions.get(0).isOriginal());
        Assert.assertFalse(versions.get(1).isOriginal());
        Assert.assertEquals(FIRST_EDIT_DATE, versions.get(1).date);
    }

    @Test
    public void unsentEditAfterSentOneKeepsEachTextOnce() {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, UNSENT_EDIT_TOKEN, FIRST_EDIT_DATE);

        // when
        edit(FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, SECOND_EDIT_TEXT, UNSENT_EDIT_TOKEN, SECOND_EDIT_DATE);

        // then
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT, SECOND_EDIT_TEXT);
    }

    @Test
    public void unsentEditsInARowFollowInOrder() {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, UNSENT_EDIT_TOKEN, FIRST_EDIT_DATE);

        // when
        edit(FIRST_EDIT_TEXT, EditVersion.ORIGINAL_TOKEN, SECOND_EDIT_TEXT, UNSENT_EDIT_TOKEN, SECOND_EDIT_DATE);

        // then
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT, SECOND_EDIT_TEXT);
    }

    @Test
    public void unsentEditFollowsReceivedEdit() {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // when
        edit(FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, SECOND_EDIT_TEXT, UNSENT_EDIT_TOKEN, SECOND_EDIT_DATE);

        // then
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT, SECOND_EDIT_TEXT);
    }

    @Test
    public void receivedEditFollowsUnsentEdit() {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, UNSENT_EDIT_TOKEN, FIRST_EDIT_DATE);

        // when
        edit(FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, SECOND_EDIT_TEXT, SECOND_EDIT_TOKEN, SECOND_EDIT_DATE);

        // then
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT, SECOND_EDIT_TEXT);
    }

    @Test
    public void unsentEditBackToOriginalTextIsStored() {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, UNSENT_EDIT_TOKEN, FIRST_EDIT_DATE);

        // when
        edit(FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, ORIGINAL_TEXT, UNSENT_EDIT_TOKEN, SECOND_EDIT_DATE);

        // then
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT, ORIGINAL_TEXT);
    }

    @Test
    public void unsentEditFollowsUnseenEdit() {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // when
        edit(SECOND_EDIT_TEXT, SECOND_EDIT_TOKEN, THIRD_EDIT_TEXT, UNSENT_EDIT_TOKEN, SECOND_EDIT_DATE);

        // then
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT, SECOND_EDIT_TEXT, THIRD_EDIT_TEXT);
    }

    @Test
    public void olderEditDeliveredLateFillsGap() {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, SECOND_EDIT_TEXT, SECOND_EDIT_TOKEN, SECOND_EDIT_DATE);

        // when
        olderEdit(SECOND_EDIT_TOKEN, FIRST_EDIT_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_DATE);

        // then
        List<EditVersion> versions = versions(MESSAGE_TOKEN);
        Assert.assertEquals(3, versions.size());
        Assert.assertEquals(ORIGINAL_TEXT, versions.get(0).text);
        Assert.assertEquals(FIRST_EDIT_TEXT, versions.get(1).text);
        Assert.assertEquals(FIRST_EDIT_DATE, versions.get(1).date);
        Assert.assertEquals(SECOND_EDIT_TEXT, versions.get(2).text);
    }

    @Test
    public void olderEditFromAnotherSenderStoresNothing() {
        // when
        EditHistory.recordOlderEdit(MESSAGE_TOKEN, SECOND_EDIT_TOKEN, FIRST_EDIT_TOKEN, FIRST_EDIT_TEXT,
                FIRST_EDIT_DATE, SENDER, OTHER_SENDER);

        // then
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
    }

    @Test
    public void editNewerThanLastAppliedStoresNothing() {
        // when
        olderEdit(FIRST_EDIT_TOKEN, SECOND_EDIT_TOKEN, SECOND_EDIT_TEXT, SECOND_EDIT_DATE);

        // then
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
    }

    @Test
    public void editAlreadyAppliedStoresNothing() {
        // when
        olderEdit(FIRST_EDIT_TOKEN, FIRST_EDIT_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_DATE);

        // then
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
    }

    @Test
    public void unsentOlderEditStoresNothing() {
        // when
        olderEdit(FIRST_EDIT_TOKEN, UNSENT_EDIT_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_DATE);

        // then
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
    }

    @Test
    public void editWithoutRememberedTextStoresNothing() {
        // when
        EditHistory.recordEdit(MESSAGE_TOKEN, FIRST_EDIT_TEXT, "", FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // then
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
    }

    @Test
    public void uneditedMessageHasNoHistory() {
        // when
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // then
        Assert.assertTrue(EditHistory.hasHistory(MESSAGE_TOKEN));
        Assert.assertFalse(EditHistory.hasHistory(OTHER_MESSAGE_TOKEN));
    }

    @Test
    public void menuTitleKeepsHostIconAroundOwnLabel() {
        // given
        Activity activity = activity();
        String hostLabel = activity.getString(android.R.string.ok);
        SpannableString hostTitle = new SpannableString(HOST_ICON_PLACEHOLDER + hostLabel);
        UnderlineSpan icon = new UnderlineSpan();
        hostTitle.setSpan(icon, 0, 1, Spanned.SPAN_INCLUSIVE_INCLUSIVE);

        // when
        CharSequence title = EditHistory.menuTitle(activity, android.R.string.ok, hostTitle);

        // then
        Assert.assertEquals(HOST_ICON_PLACEHOLDER + "Edit history", title.toString());
        Assert.assertEquals(0, ((Spanned) title).getSpanStart(icon));
    }

    @Test
    public void menuTitleFallsBackToOwnLabel() {
        // given
        Activity activity = activity();

        // when
        CharSequence title = EditHistory.menuTitle(activity, android.R.string.ok, "");

        // then
        Assert.assertEquals("Edit history", title.toString());
    }

    @Test
    public void historyListsOriginalBeforeEdits() {
        // given
        Activity activity = activity();
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // when
        EditHistory.showHistory(activity, MESSAGE_TOKEN);

        // then
        ViewGroup list = shownVersions();
        Assert.assertEquals(4, list.getChildCount());
        Assert.assertTrue(textAt(list, 0).startsWith("Original"));
        Assert.assertEquals(ORIGINAL_TEXT, textAt(list, 1));
        Assert.assertTrue(textAt(list, 2).startsWith("Edited"));
        Assert.assertEquals(FIRST_EDIT_TEXT, textAt(list, 3));
    }

    @Test
    public void historyLabelsVersionWithoutDateAsEarlier() {
        // given
        Activity activity = activity();
        edit(FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, SECOND_EDIT_TEXT, SECOND_EDIT_TOKEN, SECOND_EDIT_DATE);

        // when
        EditHistory.showHistory(activity, MESSAGE_TOKEN);

        // then
        Assert.assertEquals("Earlier version", textAt(shownVersions(), 0));
    }

    @Test
    public void finishingActivityShowsNoHistory() {
        // given
        Activity activity = activity();
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);
        activity.finish();

        // when
        EditHistory.showHistory(activity, MESSAGE_TOKEN);

        // then
        Assert.assertNull(ShadowAlertDialog.getLatestAlertDialog());
    }

    @Test
    public void exportedVersionsImportIntoClearedStore() throws IOException {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);
        byte[] exported = exported();
        Assert.assertTrue(store().clear());
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));

        // when
        int added = store().importFrom(new ByteArrayInputStream(exported));

        // then
        List<EditVersion> versions = versions(MESSAGE_TOKEN);
        Assert.assertEquals(2, added);
        Assert.assertEquals(2, versions.size());
        Assert.assertEquals(ORIGINAL_TEXT, versions.get(0).text);
        Assert.assertEquals(SENT_DATE, versions.get(0).date);
        Assert.assertEquals(FIRST_EDIT_TEXT, versions.get(1).text);
        Assert.assertEquals(FIRST_EDIT_DATE, versions.get(1).date);
    }

    @Test
    public void importSkipsStoredVersions() throws IOException {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // when
        int added = store().importFrom(new ByteArrayInputStream(exported()));

        // then
        Assert.assertEquals(0, added);
        Assert.assertEquals(2, versions(MESSAGE_TOKEN).size());
    }

    @Test
    public void importSkipsOwnEditStoredUnderServerToken() throws IOException {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, UNSENT_EDIT_TOKEN, FIRST_EDIT_DATE);
        edit(FIRST_EDIT_TEXT, SECOND_EDIT_TOKEN, THIRD_EDIT_TEXT, UNSENT_EDIT_TOKEN, SECOND_EDIT_DATE);
        byte[] exportedByAuthor = exported();
        Assert.assertTrue(store().clear());
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);

        // when
        int added = store().importFrom(new ByteArrayInputStream(exportedByAuthor));

        // then
        Assert.assertEquals(1, added);
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT, THIRD_EDIT_TEXT);
    }

    @Test
    public void importSkipsServerTokenOfStoredOwnEdit() throws IOException {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);
        byte[] exportedByReceiver = exported();
        Assert.assertTrue(store().clear());
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, UNSENT_EDIT_TOKEN, FIRST_EDIT_DATE);

        // when
        int added = store().importFrom(new ByteArrayInputStream(exportedByReceiver));

        // then
        Assert.assertEquals(0, added);
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT);
    }

    @Test
    public void importSkipsOwnEditsStoredBeforeServerTokens() throws IOException {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, UNSENT_EDIT_TOKEN, FIRST_EDIT_DATE);
        edit(FIRST_EDIT_TEXT, EditVersion.ORIGINAL_TOKEN, SECOND_EDIT_TEXT, UNSENT_EDIT_TOKEN, SECOND_EDIT_DATE);
        byte[] exportedByAuthor = exported();
        Assert.assertTrue(store().clear());
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);
        edit(FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, SECOND_EDIT_TEXT, SECOND_EDIT_TOKEN, SECOND_EDIT_DATE);

        // when
        int added = store().importFrom(new ByteArrayInputStream(exportedByAuthor));

        // then
        Assert.assertEquals(0, added);
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT, SECOND_EDIT_TEXT);
    }

    @Test
    public void importAddsVersionBetweenStoredOnes() throws IOException {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);
        edit(FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, SECOND_EDIT_TEXT, SECOND_EDIT_TOKEN, SECOND_EDIT_DATE);
        byte[] exported = exported();
        Assert.assertTrue(store().clear());
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, SECOND_EDIT_TEXT, SECOND_EDIT_TOKEN, SECOND_EDIT_DATE);

        // when
        int added = store().importFrom(new ByteArrayInputStream(exported));

        // then
        Assert.assertEquals(1, added);
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT, SECOND_EDIT_TEXT);
    }

    @Test
    public void importKeepsTextRepeatedAfterAnotherVersion() throws IOException {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);
        edit(FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, ORIGINAL_TEXT, SECOND_EDIT_TOKEN, SECOND_EDIT_DATE);
        byte[] exported = exported();
        Assert.assertTrue(store().clear());

        // when
        int added = store().importFrom(new ByteArrayInputStream(exported));

        // then
        Assert.assertEquals(3, added);
        assertTexts(ORIGINAL_TEXT, FIRST_EDIT_TEXT, ORIGINAL_TEXT);
    }

    @Test
    public void emptyStoreExportsFileThatAddsNothing() throws IOException {
        // when
        int added = store().importFrom(new ByteArrayInputStream(exported()));

        // then
        Assert.assertEquals(0, added);
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
    }

    @Test
    public void importRejectsFileWithoutFormat() {
        // when
        Assert.assertThrows(IOException.class, () -> store()
            .importFrom(new ByteArrayInputStream(EXPORT_WITHOUT_FORMAT.getBytes(StandardCharsets.UTF_8))));

        // then
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
    }

    @Test
    public void importWithMalformedEntryStoresNothing() {
        // when
        Assert.assertThrows(IOException.class, () -> store()
            .importFrom(new ByteArrayInputStream(EXPORT_WITH_TEXT_TOKEN.getBytes(StandardCharsets.UTF_8))));

        // then
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
    }

    @Test
    public void clearRemovesVersionsAndFile() {
        // given
        edit(ORIGINAL_TEXT, EditVersion.ORIGINAL_TOKEN, FIRST_EDIT_TEXT, FIRST_EDIT_TOKEN, FIRST_EDIT_DATE);
        Assert.assertTrue(store().sizeBytes() > 0);

        // when
        boolean cleared = store().clear();

        // then
        Assert.assertTrue(cleared);
        Assert.assertEquals(0, store().sizeBytes());
        Assert.assertFalse(EditHistory.hasHistory(MESSAGE_TOKEN));
    }

    private static EditHistoryStore store() {
        return new EditHistoryStore(RuntimeEnvironment.getApplication());
    }

    private static byte[] exported() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        store().exportTo(output);
        return output.toByteArray();
    }

    private static void edit(String text, long editToken, String editedText, long newEditToken, long editDate) {
        EditHistory.rememberBeforeEdit(MESSAGE_TOKEN, text, "", SENT_DATE, editToken);
        EditHistory.recordEdit(MESSAGE_TOKEN, editedText, "", newEditToken, editDate);
    }

    private static void olderEdit(long lastEditToken, long editToken, String text, long editDate) {
        EditHistory.recordOlderEdit(MESSAGE_TOKEN, lastEditToken, editToken, text, editDate, SENDER, SENDER);
    }

    private static Activity activity() {
        return Robolectric.buildActivity(Activity.class).setup().get();
    }

    private static void assertTexts(String... expected) {
        List<String> texts = new ArrayList<>();
        for (EditVersion version : versions(MESSAGE_TOKEN)) {
            texts.add(version.text);
        }
        Assert.assertEquals(Arrays.asList(expected), texts);
    }

    private static List<EditVersion> versions(long messageToken) {
        return store().readVersions(messageToken);
    }

    private static ViewGroup shownVersions() {
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        ViewGroup scroll = (ViewGroup) Shadows.shadowOf(dialog).getView();
        return (ViewGroup) scroll.getChildAt(0);
    }

    private static String textAt(ViewGroup list, int index) {
        return ((TextView) list.getChildAt(index)).getText().toString();
    }

}
