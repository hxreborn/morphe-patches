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
const assert = require("node:assert/strict");
const fs = require("node:fs");

const script = fs.readFileSync(process.argv[2], "utf8");
const errors = [];
const logger = { error: (text) => errors.push(text) };
const ORIGIN = "https://www.amazon.de";
const LIST = ORIGIN + "/hz/wishlist/ls/LIST000001";

const item = (id, html) => ({ id: "", outerHTML: html || "", getAttribute: (name) => (name === "data-itemid" ? id : null) });
const wrapper = (id, html) => ({ id: "itemWrapper_" + id, outerHTML: html, getAttribute: () => null });
const next = (token) => "/hz/wishlist/slv/items?paginationToken=" + token;

function page({ title = "Gifts", items = [], more = next(""), captcha = false, titleId = "listTitle_LIST000001", listId = null } = {}) {
  return {
    querySelectorAll: () => items,
    querySelector(selector) {
      if (selector === "input#listId") return listId === null ? null : { value: listId };
      if (selector.includes("captcha")) return captcha ? {} : null;
      if (selector.includes("showMoreUrl")) return more === null ? null : { value: more };
      return title === null ? null : { id: titleId, textContent: " " + title + " " };
    },
  };
}

async function read(first, { responses = {}, address = LIST, responseStatus = 200 } = {}) {
  const window = {};
  const fetches = [];
  const location = { href: address, origin: new URL(address).origin };
  const fetch = (url, options) => {
    fetches.push([url, options]);
    const response = responses[new URL(url).searchParams.get("paginationToken")];
    if (!response) return Promise.reject(new Error("offline"));
    return Promise.resolve({ url: response.url || url, ok: response.ok !== false, text: () => Promise.resolve(response) });
  };
  class DOMParser { parseFromString(response) { return response.page; } }
  const performance = { getEntriesByType: () => [{ responseStatus }] };
  new Function("window", "document", "location", "fetch", "DOMParser", "setTimeout", "console", "performance", script)(
    window, first, location, fetch, DOMParser, (callback) => setImmediate(callback), logger, performance);
  for (let turn = 0; turn < 2000 && window.hxWishlistRead.status === "running"; turn++)
    await new Promise((resolve) => setImmediate(resolve));
  return { result: window.hxWishlistRead, fetches };
}

(async () => {
  const several = await read(
    page({ items: [item("1", "ASIN:B000000001|X"), item("2", "amzn1.asin.B000000002")], more: next("two") }),
    { responses: {
      two: { page: page({ items: [item("2", "amzn1.asin.B000000002"), wrapper("3", '<a href="/dp/B000000003/">')], more: next("three") }) },
      three: { page: page({ items: [item("4", "no product link")] }) },
    } });
  assert.equal(several.result.status, "complete");
  assert.equal(several.result.name, "Gifts");
  assert.equal(several.result.id, "LIST000001");
  assert.deepEqual(several.result.items, [
    { id: "1", asin: "B000000001" },
    { id: "2", asin: "B000000002" },
    { id: "3", asin: "B000000003" },
    { id: "4", asin: "" },
  ]);
  assert.deepEqual(several.fetches.map(([url]) => url), [ORIGIN + next("two"), ORIGIN + next("three")]);
  assert.equal(several.fetches[0][1].credentials, "include");

  const one = [item("1", "ASIN:B000000001|X")];
  const status = async (first, options) => (await read(first, options)).result.status;
  assert.equal(await status(page({ items: one })), "complete");
  assert.equal(await status(page()), "empty", "a list without items");
  assert.equal(await status(page({ title: null, items: one })), "empty", "a page without a list title");
  assert.equal(await status(page({ title: null }), { responseStatus: 404 }), "empty", "a private or missing list");
  assert.equal(await status(page({ title: null }), { responseStatus: 503 }), "unreadable", "a server error");
  assert.equal(await status(page({ captcha: true }), { responseStatus: 503 }), "captcha", "a captcha sent as an error");
  assert.equal(await status(page({ items: one, more: null })), "unreadable", "a page without the next page field");
  assert.equal(await status(page({ captcha: true })), "captcha");
  assert.equal(await status(page(), { address: ORIGIN + "/ap/signin" }), "signIn");

  const profile = (listId) => page({ items: one, titleId: "profile-list-name", listId });
  assert.equal((await read(profile("FROMINPUT1"))).result.id, "FROMINPUT1");
  assert.equal((await read(profile(null))).result.id, "");
  assert.equal(await status(page({ items: one, more: "/hz/wishlist/slv/items" })), "unreadable", "a next page field without a token");

  const paged = () => page({ items: one, more: next("two") });
  const second = (response) => ({ responses: { two: response } });
  assert.equal(await status(paged(), second({ page: page({ captcha: true }) })), "captcha");
  assert.equal(await status(paged(), second({ page: page(), url: ORIGIN + "/ap/signin?x" })), "signIn");
  assert.equal(await status(paged(), second({ page: page(), ok: false })), "unreadable");
  assert.equal(await status(paged(), second({ page: page({ more: null }) })), "unreadable");
  assert.equal(await status(paged(), second({ page: paged() })), "unreadable", "a next page that repeats");
  assert.equal(await status(paged()), "unreadable", "a failed request");

  const foreign = await read(page({ items: one, more: "https://evil.example" + next("two") }));
  assert.equal(foreign.result.status, "unreadable");
  assert.deepEqual(foreign.fetches, [], "a foreign next page is never requested");

  assert.ok(errors.length > 0, "an unreadable list is logged");
  assert.doesNotMatch(errors.join("\n"), /B00000000|LIST000001|Gifts/, "no product code is logged");

  process.stdout.write("wishlist-read.js harness passed\n");
})().catch((error) => { process.stdout.write(String(error.stack || error) + "\n"); process.exit(1); });
