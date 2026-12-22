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
package app.hxreborn.extension.keepa.accounts;

import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class Accounts {

    static final long THROTTLE_MS = 15 * 60_000L;
    static final String AUTOMATIC = "auto";
    static final String TAG_BELOW = "below";
    static final String TAG_FLAG = "flag";
    static final String TAG_OFF = "off";

    private static final int HTTP_TOO_MANY_REQUESTS = 429;

    private final JSONObject document;

    private JSONObject owners;

    private final List<Account> accounts = new ArrayList<>();

    private Accounts(JSONObject document, JSONObject owners) throws JSONException {
        this.document = document;
        this.owners = owners;
        final JSONArray array = (document.has("accounts")) ? document.getJSONArray("accounts") : new JSONArray();
        for (int i = 0; i < array.length(); i++) {
            this.accounts.add(Account.fromJson(array.getJSONObject(i)));
        }
    }

    static Accounts parse(String documentJson, String ownersJson) throws JSONException {
        return new Accounts(new JSONObject(documentJson), new JSONObject(ownersJson));
    }

    JSONObject toJson() throws JSONException {
        final JSONArray array = new JSONArray();
        for (Account account : this.accounts) {
            array.put(account.toJson());
        }
        return this.document.put("primaryId", primaryId()).put("allocation", allocationId()).put("accounts", array);
    }

    JSONObject owners() {
        return this.owners;
    }

    List<Account> all() {
        return this.accounts;
    }

    String primaryId() {
        return this.document.optString("primaryId", "");
    }

    String allocationId() {
        return this.document.optString("allocation", AUTOMATIC);
    }

    String tagPlacement() {
        return this.document.optString("tagPlacement", TAG_BELOW);
    }

    void setTagPlacement(String placement) throws JSONException {
        if (TAG_BELOW.equals(placement) || TAG_FLAG.equals(placement) || TAG_OFF.equals(placement)) {
            this.document.put("tagPlacement", placement);
        }
    }

    void invalidate(String id) {
        final Account account = find(id);
        if (account != null) {
            account.state = AccountState.INVALID;
        }
    }

    Account find(String id) {
        for (Account account : this.accounts) {
            if (account.id.equals(id)) {
                return account;
            }
        }
        return null;
    }

    int trackedTotal() {
        int total = 0;
        for (Account account : this.accounts) {
            total += account.tracked;
        }
        return total;
    }

    int limitTotal() {
        int total = 0;
        for (Account account : this.accounts) {
            total += account.limitOrDefault();
        }
        return total;
    }

    String summary() {
        if (this.accounts.isEmpty()) {
            return "";
        }
        final String counts = trackedTotal() + " / " + limitTotal() + " tracked";
        return (this.accounts.size() != 1) ? this.accounts.size() + " accounts, " + counts : counts;
    }

    String allocate(String asin, long now) throws JSONException {
        final JSONArray existing = this.owners.optJSONArray(asin);
        if (existing != null && existing.length() > 0) {
            return existing.getString(0);
        }
        final Account account = accountWithSpace(now);
        return (account != null) ? account.id : "";
    }

    JSONObject allocateImport(JSONArray asins, long now) throws JSONException {
        final Account account = accountWithSpace(now);
        final JSONArray batch = new JSONArray();
        for (int i = 0; account != null && i < Math.min(asins.length(), account.importCapacity()); i++) {
            batch.put(asins.getString(i));
        }
        return new JSONObject().put("accountId", (account != null) ? account.id : "")
            .put("asins", batch)
            .put("refused", (account != null) ? "" : importRefusal(now));
    }

    private String importRefusal(long now) {
        String refusal = "full";
        for (Account account : this.accounts) {
            if (account.hasSpace()) {
                if (account.isThrottled(now)) {
                    return "busy";
                }
                refusal = "signedOut";
            }
        }
        return refusal;
    }

    private Account accountWithSpace(long now) {
        final Account selected = find(allocationId());
        if (selected != null && selected.canTrack(now)) {
            return selected;
        }
        final Account primary = find(primaryId());
        if (primary != null && primary.canTrack(now)) {
            return primary;
        }
        for (Account account : this.accounts) {
            if (account.canTrack(now)) {
                return account;
            }
        }
        return null;
    }

    JSONObject mergeOverviews(JSONObject responses, long now) throws JSONException {
        final Map<String, JSONObject> trackingsByAsin = new LinkedHashMap<>();
        final Map<String, JSONObject> productsByKey = new LinkedHashMap<>();
        final JSONObject previousOwners = this.owners;
        this.owners = new JSONObject();
        int totalCount = 0;
        int totalLimit = 0;

        for (Account account : this.accounts) {
            final JSONObject response = responses.optJSONObject(account.id);
            if (response == null || response.optInt("status", 0) != HttpURLConnection.HTTP_OK
                    || response.has("error")) {
                keepOwnership(previousOwners, account.id);
                continue;
            }
            final int reportedLimit = response.optInt("maxTrackingAllowed", 0);
            if (reportedLimit > 0) {
                account.limit = reportedLimit;
            }
            account.tracked = response.optInt("trackingCount", 0);
            account.refreshedAt = now;
            if (account.state == AccountState.THROTTLED && !account.isThrottled(now)) {
                account.markHealthy();
            }
            totalCount += account.tracked;
            totalLimit += account.limitOrDefault();

            final JSONArray trackings = response.optJSONArray("trackings");
            for (int i = 0; trackings != null && i < trackings.length(); i++) {
                final JSONObject tracking = trackings.getJSONObject(i);
                final String asin = tracking.optString("asin", "");
                if (asin.isEmpty()) {
                    continue;
                }
                if (!trackingsByAsin.containsKey(asin)) {
                    trackingsByAsin.put(asin, tracking);
                }
                addOwner(asin, account.id);
            }
            final int returnedCount = (trackings != null) ? trackings.length() : 0;
            if (returnedCount < account.tracked) {
                keepOwnership(previousOwners, account.id);
            }
            addProducts(productsByKey, response.optJSONArray("products"));
            addProducts(productsByKey, response.optJSONArray("noHistoryProducts"));
        }

        return new JSONObject().put("status", HttpURLConnection.HTTP_OK)
            .put("trackingCount", totalCount)
            .put("maxTrackingAllowed", totalLimit)
            .put("trackings", new JSONArray(trackingsByAsin.values()))
            .put("products", new JSONArray(productsByKey.values()));
    }

    void applyAddResult(String asin, String accountId, boolean succeeded, String errorType) throws JSONException {
        final Account account = find(accountId);
        if (account == null) {
            return;
        }
        if (succeeded) {
            recordOwner(account, asin);
            account.markHealthy();
        } else if ("maxTrackingReached".equals(errorType)) {
            if (account.limit <= 0) {
                account.limit = Math.max(account.tracked, 1);
            }
            account.tracked = Math.max(account.tracked, account.limit);
        }
    }

    void applyImport(JSONArray asins, String accountId) throws JSONException {
        final Account account = find(accountId);
        if (account == null) {
            return;
        }
        for (int i = 0; i < asins.length(); i++) {
            recordOwner(account, asins.getString(i));
        }
    }

    private void recordOwner(Account account, String asin) throws JSONException {
        if (addOwner(asin, account.id)) {
            account.tracked += 1;
        }
    }

    void applyReject(String accountId, int status, long now) {
        final Account account = find(accountId);
        if (account == null) {
            return;
        }
        if (status == HttpURLConnection.HTTP_UNAUTHORIZED) {
            account.state = AccountState.INVALID;
        } else if (status == HTTP_TOO_MANY_REQUESTS) {
            account.state = AccountState.THROTTLED;
            account.throttledUntil = now + THROTTLE_MS;
        }
    }

    void applyDelete(String asin, String accountId) throws JSONException {
        final Account account = find(accountId);
        if (removeOwner(asin, accountId) && account != null) {
            account.tracked = Math.max(0, account.tracked - 1);
        }
    }

    void upsertByUsername(String token, String username, String email, long now) throws JSONException {
        Account account = null;
        for (Account candidate : this.accounts) {
            if (candidate.username.equals(username)) {
                account = candidate;
                break;
            }
        }
        if (account == null) {
            account = new Account(UUID.randomUUID().toString());
            account.username = username;
            account.addedAt = now;
            this.accounts.add(account);
        }
        account.token = token;
        account.email = email;
        account.markHealthy();
        this.document.put("primaryId", account.id);
    }

    void updateToken(String id, String token) {
        final Account account = find(id);
        if (account == null) {
            return;
        }
        account.token = token;
        account.markHealthy();
    }

    void setPrimary(String id) throws JSONException {
        if (find(id) != null) {
            this.document.put("primaryId", id);
        }
    }

    void setAllocation(String allocation) throws JSONException {
        if (AUTOMATIC.equals(allocation) || find(allocation) != null) {
            this.document.put("allocation", allocation);
        }
    }

    void remove(String id) throws JSONException {
        final Account removed = find(id);
        if (removed == null) {
            return;
        }
        this.accounts.remove(removed);
        final List<String> asins = new ArrayList<>();
        final Iterator<String> keys = this.owners.keys();
        while (keys.hasNext()) {
            asins.add(keys.next());
        }
        for (String asin : asins) {
            removeOwner(asin, id);
        }
        if (id.equals(primaryId())) {
            this.document.put("primaryId", nextPrimaryId());
        }
        if (id.equals(allocationId())) {
            this.document.put("allocation", AUTOMATIC);
        }
    }

    private String nextPrimaryId() {
        for (Account account : this.accounts) {
            if (account.state == AccountState.OK) {
                return account.id;
            }
        }
        return (this.accounts.isEmpty()) ? "" : this.accounts.get(0).id;
    }

    private void keepOwnership(JSONObject previousOwners, String accountId) throws JSONException {
        final Iterator<String> asins = previousOwners.keys();
        while (asins.hasNext()) {
            final String asin = asins.next();
            if (containsId(previousOwners.getJSONArray(asin), accountId)) {
                addOwner(asin, accountId);
            }
        }
    }

    private boolean addOwner(String asin, String accountId) throws JSONException {
        JSONArray ids = this.owners.optJSONArray(asin);
        if (ids == null) {
            ids = new JSONArray();
            this.owners.put(asin, ids);
        }
        if (containsId(ids, accountId)) {
            return false;
        }
        ids.put(accountId);
        return true;
    }

    private boolean removeOwner(String asin, String accountId) throws JSONException {
        final JSONArray ids = this.owners.optJSONArray(asin);
        if (ids == null || !containsId(ids, accountId)) {
            return false;
        }
        final JSONArray remaining = new JSONArray();
        for (int i = 0; i < ids.length(); i++) {
            if (!ids.getString(i).equals(accountId)) {
                remaining.put(ids.getString(i));
            }
        }
        if (remaining.length() == 0) {
            this.owners.remove(asin);
        } else {
            this.owners.put(asin, remaining);
        }
        return true;
    }

    private static boolean containsId(JSONArray ids, String id) throws JSONException {
        for (int i = 0; i < ids.length(); i++) {
            if (ids.getString(i).equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static void addProducts(Map<String, JSONObject> productsByKey, JSONArray products) throws JSONException {
        for (int i = 0; products != null && i < products.length(); i++) {
            final JSONObject product = products.getJSONObject(i);
            final String key = product.optString("asin", "") + ":" + product.optInt("domainId", 0);
            if (!productsByKey.containsKey(key)) {
                productsByKey.put(key, product);
            }
        }
    }

}
