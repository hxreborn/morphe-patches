# Patches

> Generated from `patches-list.json` for **v1.120.0-dev.5** (`dev`)&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1068 patches** across **296 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;back to [README](README.md)

---

## 1Weather (com.handmark.expressweather)

<img src="https://publicmetadata.co.uk/com.handmark.expressweather" width="48" height="48" align="top" alt="">

**Supported versions:**

| 13.1.0 | 12.9.3 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="1weather-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/oneweather/misc/telemetry/DisableTrackingPatch.kt) | Stops installs, sessions and in-app events from reaching AppsFlyer. |
| <a id="1weather-hide-news-tab"></a>[**Hide News tab**](patches/src/main/kotlin/app/morphe/patches/oneweather/misc/news/HideNewsTabPatch.kt) | Hides the News tab from the bottom bar. News links open the Today screen. |
| <a id="1weather-hide-shorts"></a>[**Hide Shorts**](patches/src/main/kotlin/app/morphe/patches/oneweather/misc/shorts/HideShortsPatch.kt) | Hides the 1Weather Shorts card from the Today screen. |
| <a id="1weather-hide-skyla"></a>[**Hide Skyla**](patches/src/main/kotlin/app/morphe/patches/oneweather/misc/skyla/HideSkylaPatch.kt) | Hides the Skyla AI assistant, its prompts and the Summarize buttons. |
| <a id="1weather-hide-today-cards"></a>[**Hide Today cards**](patches/src/main/kotlin/app/morphe/patches/oneweather/misc/todaycards/HideTodayCardsPatch.kt) | Hides the weather cards you choose from the Today screen. Does nothing until you pick a card in the patches menu. |
| <a id="1weather-hide-rating-and-widget-prompts"></a>[**Hide rating and widget prompts**](patches/src/main/kotlin/app/morphe/patches/oneweather/misc/prompts/HideRatingAndWidgetPromptsPatch.kt) | Hides the rating dialog and the prompt to add a widget that appear when the app opens. |
| <a id="1weather-hide-sponsored-stories-and-promos"></a>[**Hide sponsored stories and promos**](patches/src/main/kotlin/app/morphe/patches/oneweather/misc/sponsored/HideSponsoredStoriesPatch.kt) | Hides the sponsored stories feed and the promo card carousel from the Today screen. |
| <a id="1weather-hide-wildfire-cards"></a>[**Hide wildfire cards**](patches/src/main/kotlin/app/morphe/patches/oneweather/misc/wildfires/HideWildfireCardsPatch.kt) | Hides the wildfire cards from the Today screen, even when a fire is close to you. Keeps official weather alerts. Turn it on in the patches menu. |
| <a id="1weather-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/oneweather/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium and removes ads. |

---

## 3way (app.threesome.dating)

<img src="https://publicmetadata.co.uk/app.threesome.dating" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.1.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="3way-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/threeway/misc/premium/UnlockPremiumPatch.kt) | Unlocks Gold: unblurred photos of the people who liked or visited you, the Gold crown, and the advanced search filters. |

---

## aCalendar (org.withouthat.acalendar)

<img src="https://publicmetadata.co.uk/org.withouthat.acalendar" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.9.6 | 2.9.8 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="acalendar-deliver-reminders-on-time"></a>**Deliver reminders on time** | Shows event and task reminders at the set minute, even in deep sleep. |
| <a id="acalendar-unlock-acalendar"></a>[**Unlock aCalendar+**](patches/src/main/kotlin/app/morphe/patches/acalendar/misc/premium/UnlockPlusPatch.kt) | Unlocks public holidays, color schemes, business features and tasks, and removes ads. |

---

## Afterlight (com.fueled.afterlight)

<img src="https://publicmetadata.co.uk/com.fueled.afterlight" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.8 |
| :---: |

| Patch | Details |
|---|---|
| <a id="afterlight-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Google Drive backup and restore of Fusions work only with this patch. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="afterlight-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/afterlight/misc/premium/UnlockProPatch.kt) | Unlocks Pro presets, filters, effects, frames, light leaks and texture overlays. |

---

## Air Explorer (com.mobile.airexplorer)

<img src="https://publicmetadata.co.uk/com.mobile.airexplorer" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.6.0 | 1.6.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="air-explorer-remove-pro-promotion"></a>[**Remove Pro promotion**](patches/src/main/kotlin/app/morphe/patches/airexplorer/misc/ads/RemoveProPromotionPatch.kt) | Removes the Pro promotion from the file browser, accounts, transfers and sync pages. |

---

## Airbrush (com.magicv.airbrush)

<img src="https://publicmetadata.co.uk/com.magicv.airbrush" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.23.0 | 8.24.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="airbrush-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/airbrush/misc/tracking/DisableTrackingPatch.kt) | Stops Adjust from collecting attribution data. |
| <a id="airbrush-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="airbrush-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/airbrush/misc/premium/UnlockPremiumPatch.kt) | Unlocks Premium video filters and removes ads, upgrade prompts and the ad consent form. |

---

## Albo (com.thesortdapp.sortd)

<img src="https://publicmetadata.co.uk/com.thesortdapp.sortd" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.28.2 | 1.29.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="albo-enable-guest-sign-in"></a>[**Enable guest sign-in**](patches/src/main/kotlin/app/morphe/patches/albo/misc/guest/EnableGuestSignInPatch.kt) | Enables guest sign-in without a Google account. |
| <a id="albo-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="albo-remove-bulk-import-limit"></a>[**Remove bulk import limit**](patches/src/main/kotlin/app/morphe/patches/albo/misc/imports/RemoveBulkImportLimitPatch.kt) | Removes the credit limit on bulk imports and the weekly limit on link imports. |
| <a id="albo-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/albo/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro and Max features. Import limits are not included. |

---

## AliExpress (com.alibaba.aliexpresshd)

<img src="https://publicmetadata.co.uk/com.alibaba.aliexpresshd" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.182.2 | 8.185.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="aliexpress-choose-checkout-currency"></a>[**Choose checkout currency**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/checkout/ChooseCheckoutCurrencyPatch.kt) | Sends checkout and payment requests in the currency you pick and keeps the rest of the app in yours. Starts after you pick one in the Patches menu. |
| <a id="aliexpress-claim-gogo-match-check-in"></a>[**Claim GoGo Match check-in**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/gogomatch/ClaimGoGoMatchCheckInPatch.kt) | Claims the GoGo Match daily check-in reward when you open or return to the app. Can also check on a timer. Starts after you turn it on in the Patches menu. |
| <a id="aliexpress-clone-app"></a>[**Clone app**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/clone/CloneAppPatch.kt) | Changes the app package name to allow installing AliExpress multiple times. By default ".hx" is appended to the package name. Each cloned install must use a unique package name.<br><sub>Options: Package name, App name</sub> |
| <a id="aliexpress-collect-daily-coins"></a>[**Collect daily coins**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/coins/CollectDailyCoinsPatch.kt) | Checks in for Daily coins and completes browse tasks when you open or return to the app. Can also check on a timer. Browse tasks pause when you leave the app and resume when you return. Starts after you turn it on in the Patches menu. |
| <a id="aliexpress-disable-analytics"></a>[**Disable analytics**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/analytics/DisableAnalyticsPatch.kt) | Stops usage statistics and affiliate link reports. |
| <a id="aliexpress-disable-update-prompts"></a>[**Disable update prompts**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/updates/DisableUpdatePromptsPatch.kt) | Removes automatic update dialogs. The Version row in Settings still checks manually. |
| <a id="aliexpress-enable-image-saving"></a>[**Enable image saving**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/images/EnableImageSavingPatch.kt) | Shows a save button on full-screen product and review photos. |
| <a id="aliexpress-fix-back-navigation"></a>[**Fix back navigation**](patches/src/main/kotlin/app/morphe/patches/aliexpress/layout/navigation/FixBackNavigationPatch.kt) | Returns to the search results, product or store you came from instead of Home. Keeps more pages open. |
| <a id="aliexpress-fix-dark-mode"></a>[**Fix dark mode**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/theme/DarkThemePatch.kt) | Fixes the screens and web pages the built-in Dark mode leaves white. Requires Android 10 or later. |
| <a id="aliexpress-floating-navigation-bar"></a>[**Floating navigation bar**](patches/src/main/kotlin/app/morphe/patches/aliexpress/layout/navigation/FloatingNavigationBarPatch.kt) | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. Starts after you turn it on in the Patches menu. |
| <a id="aliexpress-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="aliexpress-hide-navigation-buttons"></a>[**Hide navigation buttons**](patches/src/main/kotlin/app/morphe/patches/aliexpress/layout/navigation/HideNavigationButtonsPatch.kt) | Hides the chosen tabs from the bottom bar. |
| <a id="aliexpress-remove-bundle-deals"></a>[**Remove bundle deals**](patches/src/main/kotlin/app/morphe/patches/aliexpress/search/RemoveBundleDealsPatch.kt) | Removes Bundle deals listings from search results and product feeds, plus the Bundle deals box and tile on Home, and the SuperDeals tile, which has its own switch. |
| <a id="aliexpress-remove-promotional-notifications"></a>[**Remove promotional notifications**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/notifications/RemovePromotionalNotificationsPatch.kt) | Stops notifications that AliExpress marks as promotions. Order, delivery and seller messages still arrive. |
| <a id="aliexpress-remove-promotional-popups"></a>[**Remove promotional popups**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/promotions/RemovePromotionalPopupsPatch.kt) | Stops coupon offers opening over Home and search results. |
| <a id="aliexpress-remove-sponsored-items"></a>[**Remove sponsored items**](patches/src/main/kotlin/app/morphe/patches/aliexpress/ads/RemoveSponsoredItemsPatch.kt) | Removes paid placements from search results and product feeds. |
| <a id="aliexpress-sanitize-sharing-links"></a>[**Sanitize sharing links**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/sharing/SanitizeSharingLinksPatch.kt) | Shares and copies only the plain product link, without tracking or added text. |
| <a id="aliexpress-show-price-ranges"></a>[**Show price ranges**](patches/src/main/kotlin/app/morphe/patches/aliexpress/product/ShowPriceRangesPatch.kt) | Shows the highest option price beside the price on product pages when it is at least twice as high. |
| <a id="aliexpress-skip-splash-promotions"></a>[**Skip splash promotions**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/splash/SkipSplashPromotionsPatch.kt) | Skips the full-screen promotion shown at launch. |
| <a id="aliexpress-spoof-signature"></a>[**Spoof signature**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/signin/SpoofSignaturePatch.kt) | Restores product loading on patched installs. |
| <a id="aliexpress-use-daily-spin"></a>[**Use daily spin**](patches/src/main/kotlin/app/morphe/patches/aliexpress/misc/spin/UseDailySpinPatch.kt) | Uses the free daily spin in Play &amp; Earn when you open or return to the app. Can also check on a timer. Starts after you turn it on in the Patches menu. |

---

## All Video Player App (com.allformatplayer.streamvideoplayer)

<img src="https://publicmetadata.co.uk/com.allformatplayer.streamvideoplayer" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.4 |
| :---: |

| Patch | Details |
|---|---|
| <a id="all-video-player-app-allow-offline-use"></a>[**Allow offline use**](patches/src/main/kotlin/app/morphe/patches/allvideoplayer/offline/AllowOfflineUsePatch.kt) | Opens the app without an internet connection. |
| <a id="all-video-player-app-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/allvideoplayer/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Facebook and OneSignal from collecting usage data. |
| <a id="all-video-player-app-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/allvideoplayer/ads/HideAdsPatch.kt) | Removes app open, interstitial and native ads, and the promoted apps list. |
| <a id="all-video-player-app-remove-rating-prompts"></a>[**Remove rating prompts**](patches/src/main/kotlin/app/morphe/patches/allvideoplayer/rate/RemoveRatingPromptsPatch.kt) | Removes the prompts asking for a rating. |
| <a id="all-video-player-app-resume-after-screen-lock"></a>[**Resume after screen lock**](patches/src/main/kotlin/app/morphe/patches/allvideoplayer/resume/ResumeAfterScreenLockPatch.kt) | Resumes videos where playback stopped after the screen locks, including videos the library has not listed yet. |
| <a id="all-video-player-app-resume-videos-opened-from-other-apps"></a>[**Resume videos opened from other apps**](patches/src/main/kotlin/app/morphe/patches/allvideoplayer/resume/ResumeExternalVideosPatch.kt) | Resumes videos opened from a file manager or gallery where playback stopped. |
| <a id="all-video-player-app-skip-splash-delay"></a>[**Skip splash delay**](patches/src/main/kotlin/app/morphe/patches/allvideoplayer/splash/SkipSplashDelayPatch.kt) | Opens the app without waiting on the splash screen. |
| <a id="all-video-player-app-start-without-subtitles"></a>[**Start without subtitles**](patches/src/main/kotlin/app/morphe/patches/allvideoplayer/subtitles/StartWithoutSubtitlesPatch.kt) | Starts videos with subtitles off, even when the file marks a track as default or forced. A track the app remembers for a file still shows. |

---

## All-In-One Calculator (all.in.one.calculator)

<img src="https://publicmetadata.co.uk/all.in.one.calculator" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.4.0 | 3.4.4 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="all-in-one-calculator-gmscore-support"></a>[**GmsCore support**](patches/src/main/kotlin/app/morphe/patches/allinonecalculator/misc/gms/GmsCoreSupportPatch.kt) | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="all-in-one-calculator-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/allinonecalculator/misc/premium/UnlockPremiumPatch.kt) | Unlocks the Pro tools and removes ads. |

---

## Aloa (com.getaloa.app)

<img src="https://publicmetadata.co.uk/com.getaloa.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.3.7 | 1.3.8 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="aloa-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/aloa/misc/tracking/DisableTrackingPatch.kt) | Stops Adjust, PostHog and Firebase from collecting usage data. |
| <a id="aloa-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="aloa-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/aloa/misc/premium/UnlockPremiumPatch.kt) | Unlocks conversations, tutor lessons and roadmaps. |

---

## AlpineQuest (psyberia.alpinequest.free)

<img src="https://publicmetadata.co.uk/psyberia.alpinequest.free" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.4.1 | 2.4.1b |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="alpinequest-unlock-full-version"></a>[**Unlock full version**](patches/src/main/kotlin/app/morphe/patches/alpinequest/misc/activation/UnlockFullVersionPatch.kt) | Unlocks the Off-Road Explorer features. |

---

## AnyTracker (com.shervinkoushan.anyTracker)

<img src="https://publicmetadata.co.uk/com.shervinkoushan.anyTracker" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.5.6 | 7.5.10 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="anytracker-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/anytracker/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics and Crashlytics from collecting usage data and crash reports. |
| <a id="anytracker-unlock-platinum"></a>[**Unlock Platinum**](patches/src/main/kotlin/app/morphe/patches/anytracker/misc/premium/UnlockPlatinumPatch.kt) | Unlocks the Platinum plan with unlimited tracked items, every-minute updates, widgets, watchlists and backups. |

---

## Apk Extractor (com.toralabs.apkextractor)

<img src="https://publicmetadata.co.uk/com.toralabs.apkextractor" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.0.2 |
| :---: |

| Patch | Details |
|---|---|
| <a id="apk-extractor-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/toralabsapkextractor/misc/theme/AmoledThemePatch.kt) | Adds a pure black option to the dark theme. |
| <a id="apk-extractor-follow-system-theme"></a>[**Follow system theme**](patches/src/main/kotlin/app/morphe/patches/toralabsapkextractor/misc/theme/FollowSystemThemePatch.kt) | Adds an Auto choice to the Theme dialog that follows the system theme. |
| <a id="apk-extractor-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/toralabsapkextractor/misc/ads/RemoveAdsPatch.kt) | Removes ads and the ad consent form. |
| <a id="apk-extractor-remove-nags"></a>[**Remove nags**](patches/src/main/kotlin/app/morphe/patches/toralabsapkextractor/misc/nags/RemoveNagsPatch.kt) | Removes the rate prompt and the rating, ad removal and support entries. |
| <a id="apk-extractor-save-split-apps"></a>[**Save split apps**](patches/src/main/kotlin/app/morphe/patches/toralabsapkextractor/misc/files/SaveSplitAppsPatch.kt) | Saves every part of an app that comes in several APK files as one .apks file. Shows when an app could not be saved. |

---

## APK Extractor & XAPK Installer (com.sugarapps.apkextractor)

<img src="https://publicmetadata.co.uk/com.sugarapps.apkextractor" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.3 |
| :---: |

| Patch | Details |
|---|---|
| <a id="apk-extractor-xapk-installer-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/apkextractor/misc/premium/UnlockPremiumPatch.kt) | Unlocks Premium and removes ads. |

---

## APNA Tunnel Lite (com.apnatunnel.lite)

<img src="https://publicmetadata.co.uk/com.apnatunnel.lite" width="48" height="48" align="top" alt="">

**Supported versions:**

| APNA |
| :---: |

| Patch | Details |
|---|---|
| <a id="apna-tunnel-lite-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/apnatunnel/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics and Firebase Sessions from collecting usage data. |
| <a id="apna-tunnel-lite-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/apnatunnel/misc/ads/RemoveAdsPatch.kt) | Removes app open, banner and interstitial ads and the ad consent form. |

---

## Arc Player (com.videoplayer.arcplayer)

<img src="https://publicmetadata.co.uk/com.videoplayer.arcplayer" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.5.1.147 | 1.5.2.149 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="arc-player-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/arcplayer/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics and Firebase Sessions from collecting usage data. |
| <a id="arc-player-fix-brightness-gesture"></a>[**Fix brightness gesture**](patches/src/main/kotlin/app/morphe/patches/arcplayer/video/brightness/FixBrightnessGesturePatch.kt) | Starts the brightness gesture at the current brightness. On some phones that store levels above 255, dim levels still start too bright. |
| <a id="arc-player-remove-rating-prompts"></a>[**Remove rating prompts**](patches/src/main/kotlin/app/morphe/patches/arcplayer/misc/rate/RemoveRatingPromptsPatch.kt) | Removes the feedback and rating popup that appears after watching videos. |
| <a id="arc-player-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/arcplayer/misc/premium/UnlockPremiumPatch.kt) | Unlocks the pure black theme and custom subtitle fonts, and removes the premium prompts. |

---

## ArduinoDroid (name.antonsmirnov.android.arduinodroid2)

<img src="https://publicmetadata.co.uk/name.antonsmirnov.android.arduinodroid2" width="48" height="48" align="top" alt="">

**Supported versions:**

| 9.8.0 | 9.9.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="arduinodroid-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/arduinodroid/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium features, removes ads and removes flashing limits. |

---

## AT Theme Studio (com.at.studio)

<img src="https://publicmetadata.co.uk/com.at.studio" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.0.0 | 2.1.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="at-theme-studio-unlock-pro-plus"></a>[**Unlock Pro Plus**](patches/src/main/kotlin/app/morphe/patches/atstudio/misc/premium/UnlockProPlusPatch.kt) | Unlocks Pro and Pro Plus themes, widgets, wallpapers, volume panels and unlock animations, plus Depth Lock Screen, Dynamic Wallpaper, Now Bar and Fluid notifications. |

---

## Athan (com.athan)

<img src="https://publicmetadata.co.uk/com.athan" width="48" height="48" align="top" alt="">

**Supported versions:**

| 11.0.8 | 11.0.9 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="athan-dark-theme"></a>[**Dark theme**](patches/src/main/kotlin/app/morphe/patches/athan/misc/theme/DarkThemePatch.kt) | Shows the app in dark colors when the system dark theme is on. |
| <a id="athan-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/athan/misc/tracking/DisableTrackingPatch.kt) | Stops usage events from reaching Firebase and Facebook, and disables Crashlytics and Firebase performance monitoring. |
| <a id="athan-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="athan-hide-home-promo-cards"></a>[**Hide home promo cards**](patches/src/main/kotlin/app/morphe/patches/athan/misc/home/HideHomePromoCardsPatch.kt) | Hides the sponsored card, the Remove ads banner, and the Google Calendar and notification settings prompts on the home screen. |
| <a id="athan-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/athan/ads/RemoveAdsPatch.kt) | Removes banner, native, app open and interstitial ads, including the ad shown before sharing. |
| <a id="athan-remove-promotions"></a>[**Remove promotions**](patches/src/main/kotlin/app/morphe/patches/athan/misc/promotion/RemovePromotionsPatch.kt) | Removes the Athan Academy banner in the Quran tab, and the Academy popup and teacher feedback bar in the chapter reader. |
| <a id="athan-save-images-to-gallery"></a>[**Save images to gallery**](patches/src/main/kotlin/app/morphe/patches/athan/misc/share/SaveImagesToGalleryPatch.kt) | Adds a Save to gallery option to the share sheet of verse, dua and greeting card images. Requires Android 10 or newer. |
| <a id="athan-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/athan/misc/premium/UnlockPremiumPatch.kt) | Unlocks Athan Premium, including the premium Quran themes and athans, and removes ads. |

---

## AtloMaps (com.atlogis.atlomaps)

<img src="https://publicmetadata.co.uk/com.atlogis.atlomaps" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.0.4 | 2.1.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="atlomaps-remove-rating-prompt"></a>[**Remove rating prompt**](patches/src/main/kotlin/app/morphe/patches/atlomaps/misc/rating/RemoveRatingPromptPatch.kt) | Removes the "Rate AtloMaps" dialog the app opens after a few starts. |
| <a id="atlomaps-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/atlomaps/misc/premium/UnlockPremiumPatch.kt) | Unlocks the custom map sources, navigation settings and backup restore. Premium map packages are not included. |

---

## ATV Launcher (ca.dstudio.atvlauncher.pro)

<img src="https://publicmetadata.co.uk/ca.dstudio.atvlauncher.pro" width="48" height="48" align="top" alt="">

**Supported versions:**

| 0.1.43-sideload | 0.1.44-sideload |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="atv-launcher-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/atvlauncher/misc/premium/UnlockProPatch.kt) | Unlocks Pro features and removes the 14-day trial. Gallery setup downloads are not unlocked. |

---

## atvTools (dev.vodik7.atvtools)

<img src="https://publicmetadata.co.uk/dev.vodik7.atvtools" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.3.2 | 2.0.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="atvtools-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/atvtools/misc/premium/UnlockPremiumPatch.kt) | Unlocks all features and removes the ads. |

---

## Audible (com.audible.application)

<img src="https://publicmetadata.co.uk/com.audible.application" width="48" height="48" align="top" alt="">

**Supported versions:**

| 26.49.03 | 26.51.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="audible-disable-autoplay-on-bluetooth-connect"></a>[**Disable autoplay on Bluetooth connect**](patches/src/main/kotlin/app/morphe/patches/audible/playback/DisableBluetoothAutoplayPatch.kt) | Keeps the book paused when a car or headphones connect over Bluetooth. Needs the Nearby devices permission on Android 12 or newer. |
| <a id="audible-hide-membership-upselling"></a>[**Hide membership upselling**](patches/src/main/kotlin/app/morphe/patches/audible/misc/upselling/HideMembershipUpsellingPatch.kt) | Hides the membership promotion on the Home screen and the free trial bottom sheet. |
| <a id="audible-open-library-on-launch"></a>[**Open Library on launch**](patches/src/main/kotlin/app/morphe/patches/audible/startup/OpenLibraryOnLaunchPatch.kt) | Opens the Library tab instead of Home on launch. Applies only while signed in. |

---

## Audiobook Unlimited for Kindle (com.oneletters.audiobooksai)

<img src="https://publicmetadata.co.uk/com.oneletters.audiobooksai" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.7.32 |
| :---: |

| Patch | Details |
|---|---|
| <a id="audiobook-unlimited-for-kindle-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="audiobook-unlimited-for-kindle-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/audiobookunlimited/misc/premium/UnlockPremiumPatch.kt) | Unlocks Unlimited Books and skips the subscription offer shown after onboarding. Disables OTA updates. |

---

## AudioLab (com.hitrolab.audioeditor)

<img src="https://publicmetadata.co.uk/com.hitrolab.audioeditor" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.3.33 |
| :---: |

| Patch | Details |
|---|---|
| <a id="audiolab-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/audiolab/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro tools and removes ads, reward videos and upgrade prompts. The AI tools are not included. |

---

## Audiomack (com.audiomack)

<img src="https://publicmetadata.co.uk/com.audiomack" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.13.0 | 8.14.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="audiomack-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/audiomack/misc/tracking/DisableTrackingPatch.kt) | Stops Crashlytics, Firebase Sessions and AppsFlyer from collecting usage data. |
| <a id="audiomack-export-downloaded-songs"></a>[**Export downloaded songs**](patches/src/main/kotlin/app/morphe/patches/audiomack/misc/downloads/ExportDownloadedSongsPatch.kt) | Adds Save to device and Share file to the menu of downloaded songs. Saves songs to Music/Audiomack as Artist - Title, with their tags and cover art. Requires Android 10 or later. |
| <a id="audiomack-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="audiomack-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/audiomack/misc/premium/UnlockPremiumPatch.kt) | Unlocks Plus features. Region-limited songs are still restricted. |

---

## Bangla Calendar (com.outscar.bd.bongcal)

<img src="https://publicmetadata.co.uk/com.outscar.bd.bongcal" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.0.01q |
| :---: |

| Patch | Details |
|---|---|
| <a id="bangla-calendar-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/banglacalendar/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics and Crashlytics from collecting usage data. |
| <a id="bangla-calendar-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/banglacalendar/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium and removes ads. |

---

## BeHisabi (com.neonbhoot.behisabi)

<img src="https://publicmetadata.co.uk/com.neonbhoot.behisabi" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.0.8 | 1.0.9 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="behisabi-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/behisabi/misc/premium/UnlockPremiumPatch.kt) | Unlocks BeHisabi Pro features. AI features require your own API key. |

---

## BeReal (com.bereal.ft)

<img src="https://publicmetadata.co.uk/com.bereal.ft" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.101.1 | 3.105.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="bereal-back-up-memories"></a>[**Back up memories**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/backup/BackupMemoriesPatch.kt) | Adds Back up memories to hxreborn patches. Saves every memory as separate back and front photos with the time, place and caption, plus the BTS video. Writes JSON sidecars with location, friends' usernames and comments to Download/BeReal unless a folder is picked. On a mount install, keep BeReal open until it finishes. |
| <a id="bereal-change-download-location"></a>[**Change download location**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/download/ChangeDownloadLocationPatch.kt) | Saves downloaded BeReals to Pictures/BeReal, DCIM/BeReal or a folder you pick. Requires Android 10 or newer. |
| <a id="bereal-clone-app"></a>[**Clone app**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/clone/CloneAppPatch.kt) | Installs BeReal as a separate app alongside the original, with its own account. Sign in by email, with an address already linked to your account. Each copy needs a different package name.<br><sub>Options: Package name, App name</sub> |
| <a id="bereal-custom-befake-header"></a>[**Custom BeFake header**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/header/CustomBeFakeHeaderPatch.kt) | Replaces the BeReal wordmark in the top bar and posting header with BeFake. |
| <a id="bereal-custom-location"></a>[**Custom location**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/post/CustomLocationPatch.kt) | Sets the location shown on your BeReal to a place you choose on a map or by name. |
| <a id="bereal-custom-retake-count"></a>[**Custom retake count**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/post/CustomRetakeCountPatch.kt) | Asks before each BeReal how many retakes your friends see on it. |
| <a id="bereal-disable-data-collection"></a>[**Disable data collection**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/privacy/DisableDataCollectionPatch.kt) | Turns off ad tracking, Firebase crash reports and sessions, Amplitude and Datadog analytics, Adjust attribution and the Shake bug reporter. |
| <a id="bereal-disable-typing-indicator"></a>[**Disable typing indicator**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/typing/DisableTypingIndicatorPatch.kt) | Stops showing friends that you're typing in a chat. You still see when they type. |
| <a id="bereal-disable-view-receipts"></a>[**Disable view receipts**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/seen/DisableViewReceiptsPatch.kt) | Stops sending which BeReals you viewed and which chats you opened. |
| <a id="bereal-fix-camera-from-notification"></a>[**Fix camera from notification**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/camera/FixCameraFromNotificationPatch.kt) | Opens the camera when you tap the Time to BeReal notification, even if BeReal was closed. |
| <a id="bereal-post-from-gallery"></a>[**Post from gallery**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/gallery/GalleryPhotosPatch.kt) | Adds a gallery button to the camera for picking the back and front photo of your BeReal. |
| <a id="bereal-remove-friends-of-friends-prompts"></a>[**Remove Friends of Friends prompts**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/fof/RemoveFriendsOfFriendsPromptsPatch.kt) | Removes the "Share with Friends of Friends" card and the end-of-feed messages. |
| <a id="bereal-remove-friends-of-friends-tab"></a>[**Remove Friends of Friends tab**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/fof/RemoveFriendsOfFriendsTabPatch.kt) | Removes the Friends of Friends tab from the home screen. |
| <a id="bereal-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/ads/RemoveAdsPatch.kt) | Removes the full-screen ad at launch and sponsored BeReals in both feeds. Stops the ad networks from loading. |
| <a id="bereal-remove-contacts-permission"></a>[**Remove contacts permission**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/privacy/RemoveContactsPermissionPatch.kt) | Stops BeReal from asking for or reading your phone's contacts. |
| <a id="bereal-remove-friend-suggestions"></a>[**Remove friend suggestions**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/friends/RemoveFriendSuggestionsPatch.kt) | Removes suggested friends, Contacts on BeReal and popular accounts from the Friends screen and the feed. |
| <a id="bereal-remove-late-flag"></a>[**Remove late flag**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/post/RemoveLateFlagPatch.kt) | Sends BeReals you take after the moment's window as on time. After you take a late BeReal, a toggle on the photo lets you send that post as late instead. |
| <a id="bereal-remove-late-label"></a>[**Remove late label**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/late/RemoveLateLabelPatch.kt) | Replaces the late label on friends' BeReals with how long ago they posted. |
| <a id="bereal-remove-promotions"></a>[**Remove promotions**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/promos/RemovePromotionsPatch.kt) | Removes Recap cards, the "How's BeReal?" review prompt, the profile completion card, the notifications banner and the music tooltip. |
| <a id="bereal-remove-streak-prompts"></a>[**Remove streak prompts**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/streak/RemoveStreakPromptsPatch.kt) | Removes the offers to recover your streak and the Save your streak sheet. Your streak count doesn't change. |
| <a id="bereal-remove-update-prompts"></a>[**Remove update prompts**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/update/RemoveUpdatePromptsPatch.kt) | Removes BeReal's required and suggested update dialogs, the Play Store update prompt and the Update BeReal notification. |
| <a id="bereal-remove-watermark"></a>[**Remove watermark**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/download/RemoveWatermarkPatch.kt) | Saves downloaded BeReals at full size without the BeReal logo. |
| <a id="bereal-save-friends-bereals"></a>[**Save friends' BeReals**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/download/SaveFriendsBeRealsPatch.kt) | Adds Download to the 3-dot menu of friends' BeReals in the feed and on the RealMoji screen. |
| <a id="bereal-show-friends-posts-before-posting"></a>[**Show friends' posts before posting**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/blur/ShowFriendsPostsPatch.kt) | Shows friends' BeReals in My Friends and Friends of Friends before you post your own. |
| <a id="bereal-unlock-2026-recap"></a>[**Unlock 2026 recap**](patches/src/main/kotlin/app/morphe/patches/bereal/misc/promos/UnlockYearlyRecapPatch.kt) | Shows your 2026 recap before BeReal turns it on for your account. Needs BeReal 3.105.1. |

---

## BetterSleep (ipnossoft.rma.free)

<img src="https://publicmetadata.co.uk/ipnossoft.rma.free" width="48" height="48" align="top" alt="">

**Supported versions:**

| 26.20 |
| :---: |

| Patch | Details |
|---|---|
| <a id="bettersleep-skip-rating-screens"></a>[**Skip rating screens**](patches/src/main/kotlin/app/morphe/patches/bettersleep/misc/rate/SkipRatingScreensPatch.kt) | Skips the screens asking you to rate a SleepTale, meditation or SleepMoves session after it ends. |
| <a id="bettersleep-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/bettersleep/misc/premium/UnlockPremiumPatch.kt) | Unlocks all premium content and skips the free trial screen. |

---

## Biobird Flashcards (com.biobird.exvee)

<img src="https://publicmetadata.co.uk/com.biobird.exvee" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.0.0 | 4.0.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="biobird-flashcards-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="biobird-flashcards-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/biobird/misc/premium/UnlockPremiumPatch.kt) | Unlocks all chapters and previous-year papers. Signing in requires GmsCore support. |

---

## BitTorrent (com.bittorrent.client)

<img src="https://publicmetadata.co.uk/com.bittorrent.client" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.4.3 |
| :---: |

| Patch | Details |
|---|---|
| <a id="bittorrent-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/bittorrent/misc/theme/AmoledThemePatch.kt) | Adds a setting that makes dialogs, snackbars, buttons and cards pure black in dark mode. |
| <a id="bittorrent-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/bittorrent/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics from collecting usage data and keeps Crashlytics and Firebase Sessions off. |
| <a id="bittorrent-fix-screen-insets"></a>[**Fix screen insets**](patches/src/main/kotlin/app/morphe/patches/bittorrent/layout/insets/FixScreenInsetsPatch.kt) | Keeps main screens and settings clear of system bars and display cutouts on Android 17. |
| <a id="bittorrent-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/bittorrent/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro settings and removes ads. |

---

## Biwenger (com.biwenger.app)

<img src="https://publicmetadata.co.uk/com.biwenger.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.0.7 | 4.0.8 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="biwenger-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="biwenger-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/biwenger/ads/RemoveAdsPatch.kt) | Removes banner, interstitial, rewarded, native and app open ads. |
| <a id="biwenger-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/biwenger/premium/UnlockPremiumPatch.kt) | Unlocks the Premium league settings that the server accepts. The server refuses custom scoring, release clauses, substitutes and player tracking. Actions that cost credits still charge you, with no confirmation. |

---

## blockit (com.hypenet.focused)

<img src="https://publicmetadata.co.uk/com.hypenet.focused" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.3.9 | 2.3.10 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="blockit-free-parachutes"></a>[**Free parachutes**](patches/src/main/kotlin/app/morphe/patches/blockit/misc/parachutes/FreeParachutesPatch.kt) | Adds parachute packs without a purchase. |
| <a id="blockit-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/blockit/misc/premium/UnlockPremiumPatch.kt) | Unlocks Premium, the big suitcase and the sound pack. |
| <a id="blockit-use-all-suitcases-at-once"></a>[**Use all suitcases at once**](patches/src/main/kotlin/app/morphe/patches/blockit/misc/suitcases/UseAllSuitcasesPatch.kt) | Keeps the apps of all three suitcases usable during a block. Turn it off in the app's settings to use only the suitcase in hand. Suitcases two and three need Premium. |

---

## Blossom Blast Saga (com.king.blossomblast)

<img src="https://publicmetadata.co.uk/com.king.blossomblast" width="48" height="48" align="top" alt="">

**Supported versions:**

| 100.234.0.1 | 100.235.1.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="blossom-blast-saga-add-boosters"></a>[**Add boosters**](patches/src/main/kotlin/app/morphe/patches/blossomblast/misc/boosters/AddBoostersPatch.kt) | Tops up each booster to 999 every time the game starts. |
| <a id="blossom-blast-saga-add-extra-moves"></a>[**Add extra moves**](patches/src/main/kotlin/app/morphe/patches/blossomblast/misc/moves/AddExtraMovesPatch.kt) | Starts every level with five extra moves. |
| <a id="blossom-blast-saga-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/ads/HideAdsPatch.kt) | Stops ad networks from starting and blocks rewarded and interstitial ads. |
| <a id="blossom-blast-saga-unlimited-lives"></a>[**Unlimited lives**](patches/src/main/kotlin/app/morphe/patches/blossomblast/misc/lives/UnlimitedLivesPatch.kt) | Gives unlimited lives for 24 hours every time the game starts. |
| <a id="blossom-blast-saga-unlock-booster-slots"></a>[**Unlock booster slots**](patches/src/main/kotlin/app/morphe/patches/blossomblast/misc/slots/UnlockBoosterSlotsPatch.kt) | Opens all booster slots from level 2. |

---

## Bluetooth Keyboard & Mouse (io.appground.blek)

<img src="https://publicmetadata.co.uk/io.appground.blek" width="48" height="48" align="top" alt="">

**Supported versions:**

| 🧪&nbsp;6.26.5 |
| :---: |

| Patch | Details |
|---|---|
| <a id="bluetooth-keyboard-mouse-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/bluetoothkeyboard/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro layouts, themes and settings. |

---

## BlurWall (apps.automan.blurwallpaper)

<img src="https://publicmetadata.co.uk/apps.automan.blurwallpaper" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.9.8 | 3.0.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="blurwall-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/blurwall/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="blurwall-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/blurwall/misc/tracking/DisableTrackingPatch.kt) | Stops the Google Mobile Ads SDK from starting and reading the advertising ID. |
| <a id="blurwall-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/blurwall/misc/premium/UnlockPremiumPatch.kt) | Unlocks the HalfBlur effect. |

---

## botim (im.thebot.messenger)

<img src="https://publicmetadata.co.uk/im.thebot.messenger" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.23.1 | 4.24.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="botim-disable-background-logging"></a>[**Disable background logging**](patches/src/main/kotlin/app/morphe/patches/botim/misc/logging/DisableBackgroundLoggingPatch.kt) | Stops the logging service and the extra background process the app starts at launch. |
| <a id="botim-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/botim/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Adjust, MoEngage, Amplitude, Huawei analytics, ad measurement and botim's own screen and tap tracking. |
| <a id="botim-fix-sign-in"></a>[**Fix sign-in**](patches/src/main/kotlin/app/morphe/patches/botim/misc/signin/FixSignInPatch.kt) | Fixes sending the verification code when signing in with a phone number. |
| <a id="botim-hide-all-tab"></a>[**Hide All tab**](patches/src/main/kotlin/app/morphe/patches/botim/layout/navigation/HideAllTabPatch.kt) | Hides the All tab from the bottom bar. Turn it on in the patches menu. |
| <a id="botim-hide-home-tab"></a>[**Hide Home tab**](patches/src/main/kotlin/app/morphe/patches/botim/layout/navigation/HideHomeTabPatch.kt) | Hides the Home tab from the bottom bar and opens the app on Calls. Turn it on in the patches menu. |
| <a id="botim-remove-home-sections"></a>[**Remove Home sections**](patches/src/main/kotlin/app/morphe/patches/botim/layout/home/RemoveHomeSectionsPatch.kt) | Removes the Services grid, Discover more banners and the search bar from Home. |
| <a id="botim-remove-botim-ai"></a>[**Remove botim AI**](patches/src/main/kotlin/app/morphe/patches/botim/layout/ai/RemoveBotimAiPatch.kt) | Removes Chat with botim AI from New chat and New call. |
| <a id="botim-remove-unused-permissions"></a>[**Remove unused permissions**](patches/src/main/kotlin/app/morphe/patches/botim/misc/permissions/RemoveUnusedPermissionsPatch.kt) | Removes permissions that no feature needs, such as access to the advertising ID, ad attribution and changing Wi-Fi settings. |
| <a id="botim-spoof-signature"></a>[**Spoof signature**](patches/src/main/kotlin/app/morphe/patches/botim/misc/signin/SpoofSignaturePatch.kt) | Lets a new phone number receive the verification code and sign in. |
| <a id="botim-unlock-vip"></a>[**Unlock VIP**](patches/src/main/kotlin/app/morphe/patches/botim/misc/premium/UnlockVipPatch.kt) | Removes ads and upgrade prompts. Shows the VIP badge in the header. |

---

## Brain Out (com.mind.quiz.brain.out)

<img src="https://publicmetadata.co.uk/com.mind.quiz.brain.out" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.5.3 | 3.5.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="brain-out-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/brainout/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Firebase Sessions and Adjust from collecting usage data. |
| <a id="brain-out-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/brainout/ads/RemoveAdsPatch.kt) | Removes banner, native, interstitial, splash and rewarded ads. Actions that waited on an ad run immediately. |

---

## Bubble Level (net.androgames.level)

<img src="https://publicmetadata.co.uk/net.androgames.level" width="48" height="48" align="top" alt="">

**Supported versions:**

| 12.0.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="bubble-level-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/bubblelevel/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase from collecting usage data and crash reports. |
| <a id="bubble-level-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/bubblelevel/ads/RemoveAdsPatch.kt) | Removes the banner, the full-screen ads and the promotions for the developer's other apps. |
| <a id="bubble-level-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/bubblelevel/misc/premium/UnlockProPatch.kt) | Unlocks the AR cross laser and grid, hands-free mode, remote display, target slope and presets, the camper and RV leveler, unlimited comparative measurements and reports without watermark. |

---

## CalcNote (com.burton999.notecal)

<img src="https://publicmetadata.co.uk/com.burton999.notecal" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.25.111 | 2.25.112 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="calcnote-unlock-pro"></a>[**Unlock pro**](patches/src/main/kotlin/app/morphe/patches/calcnote/misc/premium/UnlockProPatch.kt) | Unlocks Pro features and removes ads. |

---

## Candy Crush Saga (com.king.candycrushsaga)

<img src="https://publicmetadata.co.uk/com.king.candycrushsaga" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.340.0.1 | 1.341.2.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="candy-crush-saga-add-boosters"></a>[**Add boosters**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/boosters/AddBoostersPatch.kt) | Adds 1,000 of each booster every time the game starts. A booster is usable from its usual level, or from the first level with Unlock booster slots. |
| <a id="candy-crush-saga-add-extra-moves"></a>[**Add extra moves**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/moves/AddExtraMovesPatch.kt) | Starts every level with five extra moves. |
| <a id="candy-crush-saga-close-game-with-back"></a>[**Close game with Back**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/exit/CloseGameWithBackPatch.kt) | Pressing Back on the map or the title screen ends the game and removes it from recent apps. |
| <a id="candy-crush-saga-disable-events"></a>[**Disable events**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/events/DisableEventsPatch.kt) | Turns off limited-time events such as races, quests and leagues. |
| <a id="candy-crush-saga-disable-notifications"></a>[**Disable notifications**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/notifications/DisableNotificationsPatch.kt) | Stops game reminders and the notification permission prompt. |
| <a id="candy-crush-saga-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/tracking/DisableTrackingPatch.kt) | Stops AppsFlyer, Braze, Firebase Analytics and Google measurement from collecting data, and removes the advertising ID and install referrer permissions. Braze push and in-app messages stop too. |
| <a id="candy-crush-saga-hide-ads"></a>**Hide ads** | Stops ad networks from starting and blocks rewarded and interstitial ads. |
| <a id="candy-crush-saga-parked-app-for-android-auto"></a>[**Parked app for Android Auto**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/androidauto/ParkedAppPatch.kt) | Lists the game on the Android Auto car screen while parked. Requires Android 15 or newer. Android Auto needs Unknown sources turned on in its developer settings. |
| <a id="candy-crush-saga-remove-ad-offers"></a>[**Remove ad offers**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/ads/offers/RemoveAdOffersPatch.kt) | Removes offers to watch an ad for extra moves, lives or boosters. |
| <a id="candy-crush-saga-remove-offer-pop-ups"></a>[**Remove offer pop-ups**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/layout/popups/RemoveOfferPopupsPatch.kt) | Removes pop-ups selling bundles, passes and limited-time offers. |
| <a id="candy-crush-saga-remove-rating-prompts"></a>[**Remove rating prompts**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/rating/RemoveRatingPromptsPatch.kt) | Removes prompts asking to rate the game after a level. |
| <a id="candy-crush-saga-toggle-events"></a>[**Toggle events**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/events/ToggleEventsPatch.kt) | Adds an Events switch to Settings &gt; Features. Turning it on brings races, quests and leagues back on the next game start. |
| <a id="candy-crush-saga-unlimited-lives"></a>[**Unlimited lives**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/lives/UnlimitedLivesPatch.kt) | Adds 24 hours of unlimited lives every time the game starts. |
| <a id="candy-crush-saga-unlock-booster-slots"></a>[**Unlock booster slots**](patches/src/main/kotlin/app/morphe/patches/candycrushsaga/misc/slots/UnlockBoosterSlotsPatch.kt) | Unlocks all booster slots from the first level. |

---

## Candy Crush Soda Saga (com.king.candycrushsodasaga)

<img src="https://publicmetadata.co.uk/com.king.candycrushsodasaga" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.331.3 | 1.332.6 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="candy-crush-soda-saga-add-boosters"></a>**Add boosters** | Adds 1,000 of each booster every time the game starts. A booster is usable from its usual level, or from the first level with Unlock booster slots. |
| <a id="candy-crush-soda-saga-add-extra-moves"></a>**Add extra moves** | Starts every level with five extra moves. |
| <a id="candy-crush-soda-saga-disable-events"></a>**Disable events** | Turns off limited-time events such as races, quests and leagues. |
| <a id="candy-crush-soda-saga-disable-notifications"></a>**Disable notifications** | Stops game reminders and the notification permission prompt. |
| <a id="candy-crush-soda-saga-disable-tracking"></a>**Disable tracking** | Stops AppsFlyer, Braze, Firebase Analytics and Google measurement from collecting data, and removes the advertising ID and install referrer permissions. Braze push and in-app messages stop too. |
| <a id="candy-crush-soda-saga-hide-ads"></a>**Hide ads** | Stops ad networks from starting and blocks rewarded and interstitial ads. |
| <a id="candy-crush-soda-saga-parked-app-for-android-auto"></a>**Parked app for Android Auto** | Lists the game on the Android Auto car screen while parked. Requires Android 15 or newer. Android Auto needs Unknown sources turned on in its developer settings. |
| <a id="candy-crush-soda-saga-remove-ad-offers"></a>**Remove ad offers** | Removes offers to watch an ad for extra moves, lives or boosters. |
| <a id="candy-crush-soda-saga-remove-offer-pop-ups"></a>**Remove offer pop-ups** | Removes pop-ups selling bundles, passes and limited-time offers. |
| <a id="candy-crush-soda-saga-remove-rating-prompts"></a>**Remove rating prompts** | Removes prompts asking to rate the game after a level. |
| <a id="candy-crush-soda-saga-unlimited-lives"></a>**Unlimited lives** | Adds 24 hours of unlimited lives every time the game starts. |
| <a id="candy-crush-soda-saga-unlock-booster-slots"></a>**Unlock booster slots** | Unlocks all booster slots from the first level. |

---

## Cast Plug-in for Musicolet (in.krosbits.castplugin)

<img src="https://publicmetadata.co.uk/in.krosbits.castplugin" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.9 |
| :---: |

| Patch | Details |
|---|---|
| <a id="cast-plug-in-for-musicolet-remove-app-protection"></a>[**Remove app protection**](patches/src/main/kotlin/app/morphe/patches/musicoletcastplugin/misc/protection/RemoveAppProtectionPatch.kt) | Lets a patched build start. Cast in Musicolet requires both apps patched with the same signing key. |

---

## Castle (com.external.castle)

<img src="https://publicmetadata.co.uk/com.external.castle" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.1.4 | 2.1.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="castle-disable-update-prompt"></a>[**Disable update prompt**](patches/src/main/kotlin/app/morphe/patches/castle/misc/update/DisableUpdatePromptPatch.kt) | Disables the new version dialog and the required update. |
| <a id="castle-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/castle/ads/RemoveAdsPatch.kt) | Removes banner, video, interstitial and rewarded ads. Actions that waited on a rewarded ad run immediately. |
| <a id="castle-spoof-signature"></a>[**Spoof signature**](patches/src/main/kotlin/app/morphe/patches/castle/misc/fix/signature/SpoofSignaturePatch.kt) | Removes the modified app warning that stops video playback. |
| <a id="castle-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/castle/misc/premium/UnlockPremiumPatch.kt) | Unlocks member-only titles, shows the account as Premium and removes the premium bundle offer. Requires a signed-in account. |

---

## Castle for TV (com.gxnet.castle.indiatv)

<img src="https://publicmetadata.co.uk/com.gxnet.castle.indiatv" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.1.6 | 1.1.7 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="castle-for-tv-disable-update-prompt"></a>[**Disable update prompt**](patches/src/main/kotlin/app/morphe/patches/castletv/misc/update/DisableUpdatePromptPatch.kt) | Disables the new version dialog. |
| <a id="castle-for-tv-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/castletv/ads/RemoveAdsPatch.kt) | Removes the pre-roll and mid-roll ads from playback. |
| <a id="castle-for-tv-spoof-signature"></a>[**Spoof signature**](patches/src/main/kotlin/app/morphe/patches/castletv/misc/fix/signature/SpoofSignaturePatch.kt) | Removes the modified app warning that stops video playback. |
| <a id="castle-for-tv-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/castletv/misc/premium/UnlockPremiumPatch.kt) | Unlocks member-only titles and shows the account as Premium. Requires a signed-in account. |

---

## Catzy (com.nieruo.healthapp)

<img src="https://publicmetadata.co.uk/com.nieruo.healthapp" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.61.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="catzy-max-intimacy-level"></a>**Max intimacy level** | Raises pet intimacy to the highest level. |
| <a id="catzy-remove-usage-limits"></a>**Remove usage limits** | Removes daily caps on store refreshes, blind boxes, feeding, petting and the Book of Answers. Opens the Item Recycling Center every day and shortens pet exploration to three minutes. |
| <a id="catzy-unlimited-cat-coins"></a>**Unlimited cat coins** | Buys every store item without running out of cat coins. |
| <a id="catzy-unlock-premium"></a>**Unlock premium** | Unlocks premium goals, journeys, breathing exercises, focus timers, sounds and themes. |

---

## Chess Scanner (com.stervs.chessscanner)

<img src="https://publicmetadata.co.uk/com.stervs.chessscanner" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.8.33 | 1.8.36 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="chess-scanner-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/chessscanner/misc/premium/UnlockPremiumPatch.kt) | Unlocks Chess Scanner Pro. |

---

## Chipolo (chipolo.net.v3)

<img src="https://publicmetadata.co.uk/chipolo.net.v3" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.13.0 | 5.14.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="chipolo-gmscore-support"></a>**GmsCore support** | Opens Chipolo with its map and Google sign-in on phones without Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options. The position dot also needs MicroG to have precise location access all the time.<br><sub>Options: MicroG version</sub> |

---

## Chollometro (com.chollometro)

<img src="https://publicmetadata.co.uk/com.chollometro" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.22.05 | 8.23.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="chollometro-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="chollometro-compact-deal-cards"></a>**Compact deal cards** | Shrinks deal cards and their loading placeholders to a density you pick in the patches menu. |
| <a id="chollometro-disable-analytics"></a>**Disable analytics** | Stops usage, crash and engagement reports. |
| <a id="chollometro-disable-browsing-history"></a>**Disable browsing history** | Stops visited, shared and seen deals from being recorded on your account. |
| <a id="chollometro-disable-tracking-vendor-startup"></a>**Disable tracking vendor startup** | Stops the Vungle, Adjust and Facebook Audience Network startup providers and Google's background event upload jobs from running. |
| <a id="chollometro-disable-tracking-vendors"></a>**Disable tracking vendors** | Blocks optional tracking vendors and SDKs, keeps their privacy switches off and withholds the advertising ID. |
| <a id="chollometro-enable-debug-menu"></a>**Enable debug menu** | Shows the hidden developer menu in the main screen. |
| <a id="chollometro-exact-times"></a>**Exact times** | Shows the date and time on deals, discussions and comments instead of how long ago they were posted. |
| <a id="chollometro-filter-deals"></a>**Filter deals** | Hides deals by keyword, store, member, category, price, temperature, expiry or in-store availability, using rules you set in the patches menu. |
| <a id="chollometro-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="chollometro-hide-club-popups"></a>**Hide Club popups** | Removes the Club points popups after voting and the visit challenge popup on the home screen. |
| <a id="chollometro-hide-deal-page-prompts"></a>**Hide deal page prompts** | Removes the Never miss a deal alert suggestions and the vote prompt from deal pages. |
| <a id="chollometro-hide-deal-suggestions"></a>**Hide deal suggestions** | Removes the You may also like section from deal pages. |
| <a id="chollometro-keep-event-icon"></a>**Keep event icon** | Keeps the selected event icon after the event ends. |
| <a id="chollometro-local-keyword-alerts"></a>**Local keyword alerts** | Keeps keyword alerts on the device and notifies you about new matching deals. Add and manage them from the main screen menu. Requires a standard install. |
| <a id="chollometro-mark-alerts-read-on-open"></a>**Mark alerts read on open** | Marks the Alerts list as read each time you open it, as its Mark all as read button does. |
| <a id="chollometro-material-3-loading-indicator"></a>**Material 3 loading indicator** | Shows morphing Material 3 Expressive shapes while pages and lists load. |
| <a id="chollometro-material-3-switches"></a>**Material 3 switches** | Styles in-app switches as Material 3 switches. |
| <a id="chollometro-material-you-accent"></a>**Material You accent** | Adds an accent colour setting to use your system palette on Android 12 and later. |
| <a id="chollometro-open-deal-links-directly"></a>**Open deal links directly** | Opens the store page without the deal redirect and drops affiliate tags. |
| <a id="chollometro-randomize-hardware-id"></a>**Randomize hardware ID** | Replaces the device-derived Pepper ID with one random ID per app installation. |
| <a id="chollometro-remove-ads"></a>**Remove ads** | Removes ad placements and sponsored deals. |
| <a id="chollometro-remove-deal-link-identifiers"></a>**Remove deal link identifiers** | Removes user and device identifiers from deal links and shares deals as plain page links. |
| <a id="chollometro-show-event-icons"></a>**Show event icons** | Shows event icons in the app icon picker. |
| <a id="chollometro-show-price-with-shipping"></a>**Show price with shipping** | Adds the total with shipping next to a deal's shipping cost. |
| <a id="chollometro-skip-consent-screen"></a>**Skip consent screen** | Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, because the app turns on several optional vendors when the screen is skipped. |
| <a id="chollometro-start-on-alerts-tab"></a>**Start on Alerts tab** | Opens the Alerts tab instead of Home when you start the app from the launcher. Links and notifications open their own screen. |
| <a id="chollometro-unlock-tier-icons"></a>**Unlock tier icons** | Unlocks membership tier icons in the app icon picker. |

---

## Citra (com.theemulator.citra)

<img src="https://publicmetadata.co.uk/com.theemulator.citra" width="48" height="48" align="top" alt="">

**Supported versions:**

| b3105a4-googleplay |
| :---: |

| Patch | Details |
|---|---|
| <a id="citra-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/citra/ads/RemoveAdsPatch.kt) | Removes ads during onboarding, browsing, and game launch. Shows a one-time note about Azahar on first launch. |
| <a id="citra-remove-startup-prompts"></a>[**Remove startup prompts**](patches/src/main/kotlin/app/morphe/patches/citra/prompts/RemoveStartupPromptsPatch.kt) | Skips the maintenance and forced update screens that a server flag can raise, and removes the rate and Telegram prompts at launch. |

---

## ClassDojo (com.classdojo.android)

<img src="https://publicmetadata.co.uk/com.classdojo.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 9.20.0 | 9.24.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="classdojo-unlock-progress-reports"></a>[**Unlock progress reports**](patches/src/main/kotlin/app/morphe/patches/classdojo/misc/reports/UnlockProgressReportsPatch.kt) | Unlocks detailed progress statistics. Date and points filters keep their existing limits. Report limits can return after in-app updates. |

---

## clever-tanken (de.mobilesoftwareag.clevertanken)

<img src="https://publicmetadata.co.uk/de.mobilesoftwareag.clevertanken" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.5.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="clever-tanken-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/clevertanken/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Facebook and Netcheck from collecting usage and network data. Skips the consent screen without accepting anything, and hides the Netcheck request and switch. |
| <a id="clever-tanken-gmscore-support"></a>[**GmsCore support**](patches/src/main/kotlin/app/morphe/patches/clevertanken/misc/gms/GmsCoreSupportPatch.kt) | Shows the map and its price markers through MicroG. Requires MicroG 8, or MicroG 7 if selected in the options. It must match the device's architecture. The position dot also needs MicroG to have precise location access all the time. Price alerts keep using Google Play Services.<br><sub>Options: MicroG version</sub> |
| <a id="clever-tanken-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/clevertanken/ads/RemoveAdsPatch.kt) | Removes ads from the station lists and news, sponsored pins from the map, the ad-free offer, recommended apps and rating requests. |

---

## Clink (ltd.anti.clink)

<img src="https://publicmetadata.co.uk/ltd.anti.clink" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.1.2 | 2.1.4 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="clink-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/clink/misc/premium/UnlockProPatch.kt) | Unlocks Clink Pro. |

---

## Clip Studio Paint (jp.co.celsys.clipstudiopaint.googleplay)

<img src="https://publicmetadata.co.uk/jp.co.celsys.clipstudiopaint.googleplay" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.2.1 | 5.2.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="clip-studio-paint-hide-status-bar"></a>[**Hide status bar**](patches/src/main/kotlin/app/morphe/patches/clipstudiopaint/misc/statusbar/HideStatusBarPatch.kt) | Gives the canvas the space of the status bar. Swipe down from the top to see the bar for a moment. On phones with a camera cutout, only landscape gains space. |
| <a id="clip-studio-paint-lower-android-requirement"></a>[**Lower Android requirement**](patches/src/main/kotlin/app/morphe/patches/clipstudiopaint/misc/compatibility/Android12SupportPatch.kt) | Lowers the minimum Android version to Android 12. |
| <a id="clip-studio-paint-open-drawing-on-launch"></a>[**Open drawing on launch**](patches/src/main/kotlin/app/morphe/patches/clipstudiopaint/misc/launch/OpenDrawingOnLaunchPatch.kt) | Opens the selected Studio or Simple Mode workspace on launch. |
| <a id="clip-studio-paint-skip-plan-selection"></a>[**Skip plan selection**](patches/src/main/kotlin/app/morphe/patches/clipstudiopaint/misc/launch/SkipPlanSelectionPatch.kt) | Opens the app in doodle mode without showing the plan selection screen. Log in from the home screen to use a plan. |
| <a id="clip-studio-paint-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/clipstudiopaint/misc/premium/UnlockPremiumPatch.kt) | Removes the monthly drawing time limit. Unlocks saving and exporting in doodle mode and full-length timelapse export with an optional logo. |

---

## Clone App (com.pengyou.cloneapp)

<img src="https://publicmetadata.co.uk/com.pengyou.cloneapp" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.2.6 | 4.2.7 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="clone-app-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/cloneapp/misc/tracking/DisableTrackingPatch.kt) | Stops sending usage events, the cloned app list and the private browser's search and download history to the developer, and disables Firebase Analytics. |
| <a id="clone-app-fix-manage-google-account"></a>[**Fix Manage Google account**](patches/src/main/kotlin/app/morphe/patches/cloneapp/misc/googleaccount/FixManageGoogleAccountPatch.kt) | Opens the Google Account settings from Manage Google account. |
| <a id="clone-app-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/cloneapp/ads/RemoveAdsPatch.kt) | Removes splash, banner, native and interstitial ads, including the ad shown when a cloned app opens, and the ad consent form. |
| <a id="clone-app-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/cloneapp/misc/premium/UnlockPremiumPatch.kt) | Unlocks VIP: multiple copies of each app, batch cloning, bubble mode, custom themes and no ads. Removes the 50% off offer and the Free VIP, Renew VIP and Get F-Code entries. |

---

## Coddy (tech.coddy.coddyapp)

<img src="https://publicmetadata.co.uk/tech.coddy.coddyapp" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.3.11 |
| :---: |

| Patch | Details |
|---|---|
| <a id="coddy-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/coddy/misc/premium/UnlockPremiumPatch.kt) | Unlocks Coddy Plus with unlimited energy and no ads, and removes the free project limit. |

---

## Color Widgets (com.blueskysoft.colorwidgets)

<img src="https://publicmetadata.co.uk/com.blueskysoft.colorwidgets" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.12.8 |
| :---: |

| Patch | Details |
|---|---|
| <a id="color-widgets-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="color-widgets-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Concepts (com.tophatch.concepts)

<img src="https://publicmetadata.co.uk/com.tophatch.concepts" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2026.12.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="concepts-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Google Drive backup works only with this patch. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="concepts-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/concepts/misc/premium/UnlockPremiumPatch.kt) | Unlocks all brushes, library objects, unlimited layers, shape guides and every export format, and removes upgrade offers, trial offers and automatic rating prompts. |

---

## Connected2.me (com.connected2.ozzy.c2m)

<img src="https://publicmetadata.co.uk/com.connected2.ozzy.c2m" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.396 | 3.397 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="connected2-me-enable-chat-in-all-regions"></a>[**Enable chat in all regions**](patches/src/main/kotlin/app/morphe/patches/connected2/misc/region/EnableChatInAllRegionsPatch.kt) | Enables sign-in and chat in regions the server blocks. Creating an account still requires a supported region. |
| <a id="connected2-me-keep-deleted-messages"></a>[**Keep deleted messages**](patches/src/main/kotlin/app/morphe/patches/connected2/misc/deleted/KeepDeletedMessagesPatch.kt) | Keeps messages the other person deletes and marks deleted text messages with 🗑. |
| <a id="connected2-me-remove-app-protection"></a>[**Remove app protection**](patches/src/main/kotlin/app/morphe/patches/connected2/misc/protection/RemoveAppProtectionPatch.kt) | Lets a patched build start. |
| <a id="connected2-me-remove-screenshot-restriction"></a>[**Remove screenshot restriction**](patches/src/main/kotlin/app/morphe/patches/connected2/misc/screenshot/RemoveScreenshotRestrictionPatch.kt) | Allows screenshots of view-once photos and videos. |
| <a id="connected2-me-spoof-signature"></a>[**Spoof signature**](patches/src/main/kotlin/app/morphe/patches/connected2/misc/fix/signature/SpoofSignaturePatch.kt) | Enables sign-up and sign-in. |

---

## Cubasis LE 3 (com.steinberg.cubasisle3)

<img src="https://publicmetadata.co.uk/com.steinberg.cubasisle3" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.8.6 | 3.9 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="cubasis-le-3-add-project-template"></a>[**Add project template**](patches/src/main/kotlin/app/morphe/patches/cubasisle3/misc/templates/AddProjectTemplatePatch.kt) | Adds an empty project template when the APK lacks the Play content pack, so new projects open. Demo projects, loops and instrument sounds still need the content pack. |
| <a id="cubasis-le-3-disable-telemetry"></a>[**Disable telemetry**](patches/src/main/kotlin/app/morphe/patches/cubasisle3/misc/telemetry/DisableTelemetryPatch.kt) | Stops crash reports, sessions and configuration requests from reaching Bugsnag. |
| <a id="cubasis-le-3-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/cubasisle3/misc/premium/UnlockPremiumPatch.kt) | Unlocks the full Cubasis version and the in-app shop content. |

---

## Cx File Explorer (com.cxinventor.file.explorer)

<img src="https://publicmetadata.co.uk/com.cxinventor.file.explorer" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.8.1 | 2.8.3 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="cx-file-explorer-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/cx/misc/theme/AmoledThemePatch.kt) | Adds a pure black option to the dark theme. |
| <a id="cx-file-explorer-dark-theme"></a>[**Dark theme**](patches/src/main/kotlin/app/morphe/patches/cx/misc/theme/DarkThemePatch.kt) | Renders the app's dark theme and adds it to the settings. |
| <a id="cx-file-explorer-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/cx/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium and removes ads. |

---

## Cxxdroid (ru.iiec.cxxdroid)

<img src="https://publicmetadata.co.uk/ru.iiec.cxxdroid" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.0_arm64 | 6.1_arm64 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="cxxdroid-amoled-dark-theme"></a>**AMOLED dark theme** | Adds an AMOLED option to Settings &gt; Appearance &gt; Editor theme (dark). Applies only while the Dark theme is active. |
| <a id="cxxdroid-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics from collecting usage data. |
| <a id="cxxdroid-multi-select-files-in-open"></a>**Multi-select files in Open** | Adds multi-select to File &gt; Open. Long-press a file to start selecting, tap more files to add or remove them, then open them all at once in separate tabs. Select all and Clear appear in the toolbar, and Back cancels the selection. |
| <a id="cxxdroid-unlock-premium"></a>**Unlock premium** | Unlocks premium and removes ads. |

---

## DataLake 3.0 (com.digitalindiacorporation.datalake)

<img src="https://publicmetadata.co.uk/com.digitalindiacorporation.datalake" width="48" height="48" align="top" alt="">

**Supported versions:**

| 🧪&nbsp;1.0.36 |
| :---: |

| Patch | Details |
|---|---|
| <a id="datalake-3-0-allow-mock-locations"></a>[**Allow mock locations**](patches/src/main/kotlin/app/morphe/patches/datalake/misc/mocklocation/AllowMockLocationsPatch.kt) | Removes the Developer Mode Enabled prompt and the mock location warning. |

---

## Dealabs (com.dealabs.apps.android)

<img src="https://publicmetadata.co.uk/com.dealabs.apps.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.22.05 | 8.23.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="dealabs-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="dealabs-compact-deal-cards"></a>**Compact deal cards** | Shrinks deal cards and their loading placeholders to a density you pick in the patches menu. |
| <a id="dealabs-disable-analytics"></a>**Disable analytics** | Stops usage, crash and engagement reports. |
| <a id="dealabs-disable-browsing-history"></a>**Disable browsing history** | Stops visited, shared and seen deals from being recorded on your account. |
| <a id="dealabs-disable-tracking-vendor-startup"></a>**Disable tracking vendor startup** | Stops the Vungle, Adjust and Facebook Audience Network startup providers and Google's background event upload jobs from running. |
| <a id="dealabs-disable-tracking-vendors"></a>**Disable tracking vendors** | Blocks optional tracking vendors and SDKs, keeps their privacy switches off and withholds the advertising ID. |
| <a id="dealabs-enable-debug-menu"></a>**Enable debug menu** | Shows the hidden developer menu in the main screen. |
| <a id="dealabs-exact-times"></a>**Exact times** | Shows the date and time on deals, discussions and comments instead of how long ago they were posted. |
| <a id="dealabs-filter-deals"></a>**Filter deals** | Hides deals by keyword, store, member, category, price, temperature, expiry or in-store availability, using rules you set in the patches menu. |
| <a id="dealabs-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="dealabs-hide-club-popups"></a>**Hide Club popups** | Removes the Club points popups after voting and the visit challenge popup on the home screen. |
| <a id="dealabs-hide-deal-page-prompts"></a>**Hide deal page prompts** | Removes the Never miss a deal alert suggestions and the vote prompt from deal pages. |
| <a id="dealabs-hide-deal-suggestions"></a>**Hide deal suggestions** | Removes the You may also like section from deal pages. |
| <a id="dealabs-keep-event-icon"></a>**Keep event icon** | Keeps the selected event icon after the event ends. |
| <a id="dealabs-local-keyword-alerts"></a>**Local keyword alerts** | Keeps keyword alerts on the device and notifies you about new matching deals. Add and manage them from the main screen menu. Requires a standard install. |
| <a id="dealabs-mark-alerts-read-on-open"></a>**Mark alerts read on open** | Marks the Alerts list as read each time you open it, as its Mark all as read button does. |
| <a id="dealabs-material-3-loading-indicator"></a>**Material 3 loading indicator** | Shows morphing Material 3 Expressive shapes while pages and lists load. |
| <a id="dealabs-material-3-switches"></a>**Material 3 switches** | Styles in-app switches as Material 3 switches. |
| <a id="dealabs-material-you-accent"></a>**Material You accent** | Adds an accent colour setting to use your system palette on Android 12 and later. |
| <a id="dealabs-open-deal-links-directly"></a>**Open deal links directly** | Opens the store page without the deal redirect and drops affiliate tags. |
| <a id="dealabs-randomize-hardware-id"></a>**Randomize hardware ID** | Replaces the device-derived Pepper ID with one random ID per app installation. |
| <a id="dealabs-remove-ads"></a>**Remove ads** | Removes ad placements and sponsored deals. |
| <a id="dealabs-remove-deal-link-identifiers"></a>**Remove deal link identifiers** | Removes user and device identifiers from deal links and shares deals as plain page links. |
| <a id="dealabs-show-event-icons"></a>**Show event icons** | Shows event icons in the app icon picker. |
| <a id="dealabs-show-price-with-shipping"></a>**Show price with shipping** | Adds the total with shipping next to a deal's shipping cost. |
| <a id="dealabs-skip-consent-screen"></a>**Skip consent screen** | Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, because the app turns on several optional vendors when the screen is skipped. |
| <a id="dealabs-start-on-alerts-tab"></a>**Start on Alerts tab** | Opens the Alerts tab instead of Home when you start the app from the launcher. Links and notifications open their own screen. |
| <a id="dealabs-unlock-tier-icons"></a>**Unlock tier icons** | Unlocks membership tier icons in the app icon picker. |

---

## DeepSeek (com.deepseek.chat)

<img src="https://publicmetadata.co.uk/com.deepseek.chat" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.11.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="deepseek-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme page background with pure black on the chat, drawer, welcome and Settings pages, with dark grey cards in Settings. The dark launch screen is black too. |
| <a id="deepseek-animated-reply-text-wave"></a>**Animated reply text wave** | Sweeps a moving light band across neutral-colored chat text such as replies. Adds a Wave speed row with Slow, Normal and Fast. Stops in battery saver and when animations are off. Turn it on in the patches menu. |
| <a id="deepseek-attach-long-pasted-text-as-a-file"></a>**Attach long pasted text as a file** | Attaches text pasted into the message box as a TXT file chip when it is 10,000 characters or more and within the model input limit. |
| <a id="deepseek-chat-wallpaper"></a>**Chat wallpaper** | Shows a picture of your choice behind the chat and sign-in pages. A visibility slider blends it with the page color and a fit row places it on the full screen, the top half or the bottom half. On tablets the sidebar sits on the picture too. In-app Settings pages keep their solid color. |
| <a id="deepseek-choose-launcher-icon"></a>**Choose launcher icon** | Adds a Choose launcher icon row to the patches menu with Default, Blue, Dark and Black choices. |
| <a id="deepseek-clear-old-cached-images"></a>**Clear old cached images** | Deletes cached images and chart renders that are older than 3, 7 or 30 days when DeepSeek starts. Adds a Storage section with an age row to the patches menu. The cleanup runs at most once a day, so a changed age applies after the next daily cleanup. Off until you pick an age. |
| <a id="deepseek-continue-in-new-chat"></a>**Continue in new chat** | Adds a Continue in new chat row to the long-press menu of a message. Opens a new chat with the old one attached as a text file. Long chats keep the newest messages that fit. Leaves out reasoning and attachments. |
| <a id="deepseek-continue-paused-replies-automatically"></a>**Continue paused replies automatically** | Taps Continue for you when the server stops a long reply early, up to five times per reply. Stopping a reply yourself still stops it. |
| <a id="deepseek-copy-reply-as-markdown"></a>**Copy reply as Markdown** | Adds a Copy as Markdown row to the long-press menu of a reply. Copies the reply with its Markdown formatting and removes citation markers. Shows a Copied toast below Android 13. |
| <a id="deepseek-copy-reply-reasoning"></a>**Copy reply reasoning** | Adds a Copy reasoning row to the long-press menu of a reply that has a thinking block. Copies the reasoning text. Shows a Copied toast below Android 13. |
| <a id="deepseek-custom-accent-color"></a>**Custom accent color** | Replaces the stock blue on buttons and chips with a preset color you pick, in light and dark mode. |
| <a id="deepseek-custom-assistant-avatar"></a>**Custom assistant avatar** | Shows the DeepSeek whale or your own picture beside assistant replies, with rows to choose and remove the picture. Off keeps the stock look. |
| <a id="deepseek-custom-home-greeting"></a>**Custom home greeting** | Replaces the greeting on the empty chat home with your own text. Keeps the stock greeting while the text is empty. |
| <a id="deepseek-custom-instructions"></a>**Custom instructions** | Adds your text before the first message of each new chat. It shows in that message, but not in the edit box. Sends the stock message while the text is empty. |
| <a id="deepseek-custom-user-message-color"></a>**Custom user message color** | Recolors the bubble behind your own messages, the fade on long messages and the font size preview for light and dark themes and picks readable text on it. An empty color keeps the stock bubble. |
| <a id="deepseek-disable-root-checks"></a>**Disable root checks** | Reports no su, Magisk or root traces to the device check SDK. The native checks are off whatever the menu switch says. |
| <a id="deepseek-disable-tracking"></a>**Disable tracking** | Stops DeepSeek from starting its AppLog and APMPlus analytics and from uploading its own telemetry batches. |
| <a id="deepseek-disable-update-prompts"></a>**Disable update prompts** | Skips the automatic update check and its dialog at launch and during chats. Leaves Check for updates in Settings and the Update Required dialog working. |
| <a id="deepseek-emoji-rain-on-keywords"></a>**Emoji rain on keywords** | Rains your emoji over the chat when a message you send contains one of your keywords, matched anywhere in the text and ignoring case. Does nothing until you add a keyword in the patches menu. |
| <a id="deepseek-export-chat-database-backup"></a>**Export chat database backup** | Adds an Export chat database backup row to the Storage section of the patches menu. Saves the local chat databases to a zip file you choose. Chats you have not opened on this device are not included. |
| <a id="deepseek-finish-replies-in-the-background"></a>**Finish replies in the background** | Keeps a reply streaming for up to 20 minutes after you leave DeepSeek, with a Writing a reply notification while it runs and a Reply ready notification when it finishes. Asks once for notification access with your first reply. With the screen off, Android can still pause the reply. Turn it on in the patches menu. |
| <a id="deepseek-gmscore-support"></a>**GmsCore support** | Opens DeepSeek on phones without Google Play Services and signs in with Google through MicroG. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="deepseek-keep-chats-out-of-model-training"></a>**Keep chats out of model training** | Turns off the Data controls option that lets DeepSeek use your chats to train its models and keeps it from being turned back on. The opt-out is sent when you open Data controls. Requires a signed-in account. |
| <a id="deepseek-lift-attachment-limits"></a>**Lift attachment limits** | Raises the app limits on attachment count and size and can accept any file type. Adds rows in the Message box section for each. A value lower than the server limit keeps the server limit. The server may still refuse a file. |
| <a id="deepseek-lift-edit-and-regenerate-limits"></a>**Lift edit and regenerate limits** | Lets you edit a message and regenerate a reply past six versions. From the seventh on, Regenerate sends your question again as a new version of it, without options such as More concise. |
| <a id="deepseek-local-api"></a>**Local API** | Lets other apps on this phone use your DeepSeek account, at an address and with a key that work like the OpenAI API. Turn it on in the patches menu. Only apps on this phone can reach it, and requests count toward your account's limits. |
| <a id="deepseek-open-patches-from-sign-in"></a>**Open patches from sign-in** | Adds a Patches button at the top left of the first sign-in screen that opens the patches menu before you sign in. The button appears on that screen only. |
| <a id="deepseek-remove-attachment-prompt-suggestions"></a>**Remove attachment prompt suggestions** | Removes the suggested prompts above the message box after you attach an image or file. |
| <a id="deepseek-remove-model-switch-suggestions"></a>**Remove model switch suggestions** | Removes banners that suggest switching to another model. |
| <a id="deepseek-save-chat-as-markdown-file"></a>**Save chat as Markdown file** | Adds a Save chat row to the long-press menu of a message. Saves the open chat as a Markdown file you choose, or copies it as Markdown. Leaves out reasoning and attachments. |
| <a id="deepseek-show-chat-statistics"></a>**Show chat statistics** | Adds a patches menu row that counts the chats, messages, characters in your messages, replies and reasoning, and the oldest chat stored on this device. Counts only chats that were opened on this device. Names each account by its email or masked phone number when known. |
| <a id="deepseek-show-copy-button-on-code-in-reasoning"></a>**Show copy button on code in reasoning** | Shows the language label, Copy and full screen buttons on code blocks inside the reasoning section. |
| <a id="deepseek-show-message-details"></a>**Show message details** | Adds a Details row to the long-press menu of a message. Opens a dialog with the sent time, message ID, parent ID, role, status, thinking flag and token count, with Copy and Close buttons. |
| <a id="deepseek-show-standard-home-greeting"></a>**Show standard home greeting** | Shows the standard heading on the empty chat home instead of the rotating greetings. |
| <a id="deepseek-spinning-home-whale-logo"></a>**Spinning home whale logo** | Rotates the whale logo on the empty chat home at the speed you choose. Leaves the lying whale and model icons still. Turn it on in the patches menu. |
| <a id="deepseek-swipe-to-open-settings"></a>**Swipe to open settings** | Opens DeepSeek settings when you swipe left from the right side of the chat. Ignored while the sidebar or the keyboard is open. |
| <a id="deepseek-swipe-up-to-start-a-new-chat"></a>**Swipe up to start a new chat** | Swipe up at the bottom of a chat to start a new one. |
| <a id="deepseek-switch-between-saved-accounts"></a>**Switch between saved accounts** | Adds an Accounts page to the patches menu that keeps several accounts signed in and switches between them. Saved sign-ins are encrypted on this device. Each account keeps its own chats, custom instructions, greeting, wallpaper, assistant picture and emoji rain. Switching restarts the app. |
| <a id="deepseek-text-math-and-search-defaults"></a>**Text, math and search defaults** | Adds rows in the Replies section to choose the selected text format, inline or separate panel text selection, how single dollar math renders, whether HTML previews show, and the web search state at launch and in new chats. Every row follows the app's own value until you pick one. |
| <a id="deepseek-voice-input-timing-and-bitrate"></a>**Voice input timing and bitrate** | Adds a Voice input section to the patches menu with rows for the press-and-hold time, the recording time after release, the silent microphone timeout and the voice upload bitrate. Every row follows the app's own value until you pick one. A row for a setting the app version no longer has does nothing. |

---

## DepthPix (com.androholic.wallpapersdepthpix)

<img src="https://publicmetadata.co.uk/com.androholic.wallpapersdepthpix" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.0.42 | 1.0.44 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="depthpix-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="depthpix-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/depthpix/ads/HideAdsPatch.kt) | Removes banner, native, interstitial and rewarded ads, and skips the ad consent form at start. |
| <a id="depthpix-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/depthpix/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro wallpapers, 3D motion, particles and clock presets. Unlimited photo designs are not included. |

---

## Desh Telugu Keyboard (com.telug.keyboard.for.android)

<img src="https://publicmetadata.co.uk/com.telug.keyboard.for.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 17.7.6 | 17.7.7 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="desh-telugu-keyboard-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/deshtelugu/misc/tracking/DisableTrackingPatch.kt) | Stops the keyboard sending typed text, voice input, usage events, device details, install attribution and crash reports to Desh Keyboard, Meta and Firebase. |
| <a id="desh-telugu-keyboard-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/deshtelugu/misc/premium/UnlockPremiumPatch.kt) | Unlocks Premium, which removes promoted app suggestions and the Desh Keyboard signature added to messages and shared stickers. |

---

## DevCheck (flar2.devcheck)

<img src="https://publicmetadata.co.uk/flar2.devcheck" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.63 | 6.68 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="devcheck-hide-menu-items"></a>[**Hide menu items**](patches/src/main/kotlin/app/morphe/patches/devcheck/layout/menu/HideMenuItemsPatch.kt) | Hides Manage subscription, Share and About from the main menu. |
| <a id="devcheck-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/devcheck/misc/premium/UnlockPremiumPatch.kt) | Unlocks the Pro tools, tests, themes and colors. |

---

## Dokuen Japanese Reader (io.github.dokuendev.dokuenreader)

<img src="https://publicmetadata.co.uk/io.github.dokuendev.dokuenreader" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.11.0 | 1.10.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="dokuen-japanese-reader-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/dokuenreader/misc/premium/UnlockProPatch.kt) | Unlocks OCR plugins, dictionary extensions, Anki customization and the gold theme and icon. Built-in Cloud Scan needs a subscription. |

---

## Drawing Pad Lite (com.raed.drawing)

<img src="https://publicmetadata.co.uk/com.raed.drawing" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.6.3 |
| :---: |

| Patch | Details |
|---|---|
| <a id="drawing-pad-lite-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="drawing-pad-lite-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## DSeek (com.deepseek.chat.nov)

<img src="https://publicmetadata.co.uk/com.deepseek.chat.nov" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.11.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="dseek-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme page background with pure black on the chat, drawer, welcome and Settings pages, with dark grey cards in Settings. The dark launch screen is black too. |
| <a id="dseek-animated-reply-text-wave"></a>**Animated reply text wave** | Sweeps a moving light band across neutral-colored chat text such as replies. Adds a Wave speed row with Slow, Normal and Fast. Stops in battery saver and when animations are off. Turn it on in the patches menu. |
| <a id="dseek-attach-long-pasted-text-as-a-file"></a>**Attach long pasted text as a file** | Attaches text pasted into the message box as a TXT file chip when it is 10,000 characters or more and within the model input limit. |
| <a id="dseek-chat-wallpaper"></a>**Chat wallpaper** | Shows a picture of your choice behind the chat and sign-in pages. A visibility slider blends it with the page color and a fit row places it on the full screen, the top half or the bottom half. On tablets the sidebar sits on the picture too. In-app Settings pages keep their solid color. |
| <a id="dseek-choose-launcher-icon"></a>**Choose launcher icon** | Adds a Choose launcher icon row to the patches menu with Default, Blue, Dark and Black choices. |
| <a id="dseek-clear-old-cached-images"></a>**Clear old cached images** | Deletes cached images and chart renders that are older than 3, 7 or 30 days when DeepSeek starts. Adds a Storage section with an age row to the patches menu. The cleanup runs at most once a day, so a changed age applies after the next daily cleanup. Off until you pick an age. |
| <a id="dseek-continue-in-new-chat"></a>**Continue in new chat** | Adds a Continue in new chat row to the long-press menu of a message. Opens a new chat with the old one attached as a text file. Long chats keep the newest messages that fit. Leaves out reasoning and attachments. |
| <a id="dseek-continue-paused-replies-automatically"></a>**Continue paused replies automatically** | Taps Continue for you when the server stops a long reply early, up to five times per reply. Stopping a reply yourself still stops it. |
| <a id="dseek-copy-reply-as-markdown"></a>**Copy reply as Markdown** | Adds a Copy as Markdown row to the long-press menu of a reply. Copies the reply with its Markdown formatting and removes citation markers. Shows a Copied toast below Android 13. |
| <a id="dseek-copy-reply-reasoning"></a>**Copy reply reasoning** | Adds a Copy reasoning row to the long-press menu of a reply that has a thinking block. Copies the reasoning text. Shows a Copied toast below Android 13. |
| <a id="dseek-custom-accent-color"></a>**Custom accent color** | Replaces the stock blue on buttons and chips with a preset color you pick, in light and dark mode. |
| <a id="dseek-custom-assistant-avatar"></a>**Custom assistant avatar** | Shows the DeepSeek whale or your own picture beside assistant replies, with rows to choose and remove the picture. Off keeps the stock look. |
| <a id="dseek-custom-home-greeting"></a>**Custom home greeting** | Replaces the greeting on the empty chat home with your own text. Keeps the stock greeting while the text is empty. |
| <a id="dseek-custom-instructions"></a>**Custom instructions** | Adds your text before the first message of each new chat. It shows in that message, but not in the edit box. Sends the stock message while the text is empty. |
| <a id="dseek-custom-user-message-color"></a>**Custom user message color** | Recolors the bubble behind your own messages, the fade on long messages and the font size preview for light and dark themes and picks readable text on it. An empty color keeps the stock bubble. |
| <a id="dseek-disable-root-checks"></a>**Disable root checks** | Reports no su, Magisk or root traces to the device check SDK. The native checks are off whatever the menu switch says. |
| <a id="dseek-disable-tracking"></a>**Disable tracking** | Stops DeepSeek from starting its AppLog and APMPlus analytics and from uploading its own telemetry batches. |
| <a id="dseek-disable-update-prompts"></a>**Disable update prompts** | Skips the automatic update check and its dialog at launch and during chats. Leaves Check for updates in Settings and the Update Required dialog working. |
| <a id="dseek-emoji-rain-on-keywords"></a>**Emoji rain on keywords** | Rains your emoji over the chat when a message you send contains one of your keywords, matched anywhere in the text and ignoring case. Does nothing until you add a keyword in the patches menu. |
| <a id="dseek-export-chat-database-backup"></a>**Export chat database backup** | Adds an Export chat database backup row to the Storage section of the patches menu. Saves the local chat databases to a zip file you choose. Chats you have not opened on this device are not included. |
| <a id="dseek-finish-replies-in-the-background"></a>**Finish replies in the background** | Keeps a reply streaming for up to 20 minutes after you leave DeepSeek, with a Writing a reply notification while it runs and a Reply ready notification when it finishes. Asks once for notification access with your first reply. With the screen off, Android can still pause the reply. Turn it on in the patches menu. |
| <a id="dseek-gmscore-support"></a>**GmsCore support** | Opens DeepSeek on phones without Google Play Services and signs in with Google through MicroG. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="dseek-keep-chats-out-of-model-training"></a>**Keep chats out of model training** | Turns off the Data controls option that lets DeepSeek use your chats to train its models and keeps it from being turned back on. The opt-out is sent when you open Data controls. Requires a signed-in account. |
| <a id="dseek-lift-attachment-limits"></a>**Lift attachment limits** | Raises the app limits on attachment count and size and can accept any file type. Adds rows in the Message box section for each. A value lower than the server limit keeps the server limit. The server may still refuse a file. |
| <a id="dseek-lift-edit-and-regenerate-limits"></a>**Lift edit and regenerate limits** | Lets you edit a message and regenerate a reply past six versions. From the seventh on, Regenerate sends your question again as a new version of it, without options such as More concise. |
| <a id="dseek-local-api"></a>**Local API** | Lets other apps on this phone use your DeepSeek account, at an address and with a key that work like the OpenAI API. Turn it on in the patches menu. Only apps on this phone can reach it, and requests count toward your account's limits. |
| <a id="dseek-open-patches-from-sign-in"></a>**Open patches from sign-in** | Adds a Patches button at the top left of the first sign-in screen that opens the patches menu before you sign in. The button appears on that screen only. |
| <a id="dseek-remove-attachment-prompt-suggestions"></a>**Remove attachment prompt suggestions** | Removes the suggested prompts above the message box after you attach an image or file. |
| <a id="dseek-remove-model-switch-suggestions"></a>**Remove model switch suggestions** | Removes banners that suggest switching to another model. |
| <a id="dseek-save-chat-as-markdown-file"></a>**Save chat as Markdown file** | Adds a Save chat row to the long-press menu of a message. Saves the open chat as a Markdown file you choose, or copies it as Markdown. Leaves out reasoning and attachments. |
| <a id="dseek-show-chat-statistics"></a>**Show chat statistics** | Adds a patches menu row that counts the chats, messages, characters in your messages, replies and reasoning, and the oldest chat stored on this device. Counts only chats that were opened on this device. Names each account by its email or masked phone number when known. |
| <a id="dseek-show-copy-button-on-code-in-reasoning"></a>**Show copy button on code in reasoning** | Shows the language label, Copy and full screen buttons on code blocks inside the reasoning section. |
| <a id="dseek-show-message-details"></a>**Show message details** | Adds a Details row to the long-press menu of a message. Opens a dialog with the sent time, message ID, parent ID, role, status, thinking flag and token count, with Copy and Close buttons. |
| <a id="dseek-show-standard-home-greeting"></a>**Show standard home greeting** | Shows the standard heading on the empty chat home instead of the rotating greetings. |
| <a id="dseek-spinning-home-whale-logo"></a>**Spinning home whale logo** | Rotates the whale logo on the empty chat home at the speed you choose. Leaves the lying whale and model icons still. Turn it on in the patches menu. |
| <a id="dseek-swipe-to-open-settings"></a>**Swipe to open settings** | Opens DeepSeek settings when you swipe left from the right side of the chat. Ignored while the sidebar or the keyboard is open. |
| <a id="dseek-swipe-up-to-start-a-new-chat"></a>**Swipe up to start a new chat** | Swipe up at the bottom of a chat to start a new one. |
| <a id="dseek-switch-between-saved-accounts"></a>**Switch between saved accounts** | Adds an Accounts page to the patches menu that keeps several accounts signed in and switches between them. Saved sign-ins are encrypted on this device. Each account keeps its own chats, custom instructions, greeting, wallpaper, assistant picture and emoji rain. Switching restarts the app. |
| <a id="dseek-text-math-and-search-defaults"></a>**Text, math and search defaults** | Adds rows in the Replies section to choose the selected text format, inline or separate panel text selection, how single dollar math renders, whether HTML previews show, and the web search state at launch and in new chats. Every row follows the app's own value until you pick one. |
| <a id="dseek-voice-input-timing-and-bitrate"></a>**Voice input timing and bitrate** | Adds a Voice input section to the patches menu with rows for the press-and-hold time, the recording time after release, the silent microphone timeout and the voice upload bitrate. Every row follows the app's own value until you pick one. A row for a setting the app version no longer has does nothing. |

---

## Duolingo (com.duolingo)

<img src="https://publicmetadata.co.uk/com.duolingo" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.109.5 | 🧪&nbsp;6.110.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="duolingo-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="duolingo-accept-last-speaking-try"></a>[**Accept last speaking try**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/speaking/AcceptLastSpeakingTryPatch.kt) | Counts the third and last try of a speaking exercise as right. Duolingo still checks the first two tries and marks a wrong pick as wrong. Word cards, video calls and roleplay don't change. |
| <a id="duolingo-disable-dynamic-app-icon"></a>[**Disable dynamic app icon**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/icon/DisableDynamicAppIconPatch.kt) | Keeps the default launcher icon. |
| <a id="duolingo-disable-forced-update"></a>[**Disable forced update**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/update/DisableForcedUpdatePatch.kt) | Replaces the screen that blocks an outdated app with a daily reminder. Features Duolingo drops for old versions can still fail. |
| <a id="duolingo-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/tracking/DisableTrackingPatch.kt) | Stops analytics, crash reports and ad attribution. Covers Adjust, Sentry, Firebase Analytics and Facebook, and removes the advertising ID and install attribution permissions. |
| <a id="duolingo-enable-debug-mode"></a>[**Enable debug mode**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/debug/EnableDebugModePatch.kt) | Shows the debug menu and debug button. Turn it on in the patches menu. |
| <a id="duolingo-hide-navigation-buttons"></a>[**Hide navigation buttons**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/navigation/HideNavigationButtonsPatch.kt) | Removes Quests, Leagues, Feed, Shop or Super from the bottom bar. Choose them in the patches menu. |
| <a id="duolingo-hide-suggested-feed-posts"></a>[**Hide suggested feed posts**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/feed/HideSuggestedFeedPostsPatch.kt) | Hides posts by people you don't follow and friend suggestions. Keeps your own posts, Duolingo news and friend quests. Turn it on in the patches menu. |
| <a id="duolingo-linear-lesson-progress"></a>[**Linear lesson progress**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/progress/LinearLessonProgressPatch.kt) | Moves the lesson progress bar by the same amount for every correct answer. The bar starts almost empty. A mistake still moves it less, or moves it back. |
| <a id="duolingo-mute-character-voices"></a>[**Mute character voices**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/voice/MuteCharacterVoicesPatch.kt) | Mutes the characters in Math and Chess, except in Step by step levels. Keeps the Math tutor, sound effects and language lesson voices. Turn it on in the patches menu. |
| <a id="duolingo-prevent-screenshot-detection"></a>[**Prevent screenshot detection**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/screenshot/PreventScreenshotDetectionPatch.kt) | Keeps the lesson going when you take a screenshot. The screenshot saves to the gallery, with no Share this sentence sheet or detected screenshot notice. |
| <a id="duolingo-show-keyboard-button"></a>[**Show keyboard button**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/keyboard/ShowKeyboardButtonPatch.kt) | Adds the keyboard button to word bank translations. They open with the keyboard or the word bank, whichever you picked last. |
| <a id="duolingo-skip-after-lesson-prompts"></a>[**Skip after-lesson prompts**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/sessionend/SkipAfterLessonPromptsPatch.kt) | Skips the screens after a lesson that ask for a rating, a survey, friends, notifications, a reminder or a home screen widget, and the promos for other Duolingo features. A switch in the patches menu also skips streak and league screens and keeps reward screens. |
| <a id="duolingo-skip-collected-puzzle-pieces"></a>[**Skip collected puzzle pieces**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/puzzle/SkipCollectedPuzzlePiecesPatch.kt) | Gives puzzle pieces you don't own yet after lessons. Works in avatar collection events. After you finish every puzzle, lessons award duplicates again. Pieces bought in the shop are unchanged. |
| <a id="duolingo-unlimited-rampup-time"></a>[**Unlimited RampUp time**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/rampup/UnlimitedRampUpTimePatch.kt) | Holds the RampUp timer at one hour. Turn it on in the patches menu. |
| <a id="duolingo-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/duolingo/misc/premium/UnlockPremiumPatch.kt) | Unlocks Super, removes ads and keeps energy full. Video calls do not work. |

---

## DWG FastView (com.gstarmc.android)

<img src="https://publicmetadata.co.uk/com.gstarmc.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.20.0 | 5.21.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="dwg-fastview-block-telemetry"></a>[**Block telemetry**](patches/src/main/kotlin/app/morphe/patches/gstarmc/misc/telemetry/BlockTelemetryPatch.kt) | Blocks the Umeng, ByteDance and ad network analytics endpoints. |
| <a id="dwg-fastview-hide-rating-dialog"></a>[**Hide rating dialog**](patches/src/main/kotlin/app/morphe/patches/gstarmc/misc/rating/HideRatingDialogPatch.kt) | Removes the prompt asking for a store review. |
| <a id="dwg-fastview-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/gstarmc/misc/premium/UnlockPremiumPatch.kt) | Unlocks the paid drawing, annotation and measurement tools, and removes ads. |

---

## Earbuds for Galaxy Buds (com.aaltostudio.sa.buds.android)

<img src="https://publicmetadata.co.uk/com.aaltostudio.sa.buds.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 🧪&nbsp;1.3.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="earbuds-for-galaxy-buds-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/buds/misc/tracking/DisableTrackingPatch.kt) | Stops Mixpanel from sending onboarding and connection events with your earbuds model and device name. |
| <a id="earbuds-for-galaxy-buds-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/buds/misc/premium/UnlockPremiumPatch.kt) | Unlocks Premium and removes the Premium wall. |

---

## Echo Equalizer (com.hapibits.soundlift)

<img src="https://publicmetadata.co.uk/com.hapibits.soundlift" width="48" height="48" align="top" alt="">

**Supported versions:**

| 10.3 | 10.8 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="echo-equalizer-run-without-notifications"></a>[**Run without notifications**](patches/src/main/kotlin/app/morphe/patches/echoequalizer/misc/notifications/RunWithoutNotificationsPatch.kt) | Runs the equalizer, effects and saved profiles with notifications turned off. |
| <a id="echo-equalizer-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/echoequalizer/misc/premium/UnlockPremiumPatch.kt) | Unlocks Echo Pro, including the 15- and 31-band equalizers, compressor, limiter and Safe Hearing protect mode. |

---

## Echogram (com.liori.echogram)

<img src="https://publicmetadata.co.uk/com.liori.echogram" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.1.0 | 1.1.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="echogram-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/echogram/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium features. Cloud Sync is not unlocked. |

---

## Edge Lighting - Borderlight (com.pixelkraft.edgelighting)

<img src="https://publicmetadata.co.uk/com.pixelkraft.edgelighting" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.3.26 |
| :---: |

| Patch | Details |
|---|---|
| <a id="edge-lighting-borderlight-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="edge-lighting-borderlight-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Etsy (com.etsy.android)

<img src="https://publicmetadata.co.uk/com.etsy.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.8.0 | 8.10.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="etsy-block-shop"></a>[**Block shop**](patches/src/main/kotlin/app/morphe/patches/etsy/shops/BlockShopPatch.kt) | Adds Block shop to a listing's menu and hides that shop's listings in search and image search results. The same menu unblocks the shop. |
| <a id="etsy-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/etsy/ads/HideAdsPatch.kt) | Removes promoted listings and the "with Ads" label from search results. |
| <a id="etsy-remove-screenshot-restriction"></a>[**Remove screenshot restriction**](patches/src/main/kotlin/app/morphe/patches/etsy/misc/screenshot/RemoveScreenshotRestrictionPatch.kt) | Allows screenshots and screen recording of checkout and the order confirmation. |
| <a id="etsy-show-you-tab"></a>[**Show You tab**](patches/src/main/kotlin/app/morphe/patches/etsy/layout/navigation/ShowYouTabPatch.kt) | Adds the You tab with your account, orders and messages to the bottom bar when you are signed in. |

---

## ExifTool for photo and video (com.exiftool.free)

<img src="https://publicmetadata.co.uk/com.exiftool.free" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.1.5-gms | 5.1.10-gms |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="exiftool-for-photo-and-video-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/exiftool/misc/ads/RemoveAdsPatch.kt) | Removes ads. |
| <a id="exiftool-for-photo-and-video-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/exiftool/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium editing and watermark features. |

---

## Extreme Car Driving Simulator (com.aim.racing)

<img src="https://publicmetadata.co.uk/com.aim.racing" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.28.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="extreme-car-driving-simulator-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/extremecardriving/misc/ads/RemoveAdsPatch.kt) | Removes banner, interstitial, app open and billboard ads, and the ad-free offer. Grants ad rewards without a video. |
| <a id="extreme-car-driving-simulator-unlimited-currency"></a>[**Unlimited currency**](patches/src/main/kotlin/app/morphe/patches/extremecardriving/misc/currency/UnlimitedCurrencyPatch.kt) | Sets gold, gears and diamonds to 999,999 at each start and makes spending them free. |
| <a id="extreme-car-driving-simulator-unlock-all-cars"></a>[**Unlock all cars**](patches/src/main/kotlin/app/morphe/patches/extremecardriving/misc/cars/UnlockCarsPatch.kt) | Makes every car in the garage free to claim at any level. Cars missing from the APK download from the game server. |

---

## Fast STL Viewer (com.performance.meshview)

<img src="https://publicmetadata.co.uk/com.performance.meshview" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.01 | 3.06 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="fast-stl-viewer-keep-system-bars"></a>[**Keep system bars**](patches/src/main/kotlin/app/morphe/patches/faststlviewer/layout/systembars/KeepSystemBarsPatch.kt) | Keeps the status bar and the Back and Home buttons on screen. Hide them with View &gt; Full screen. |
| <a id="fast-stl-viewer-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/faststlviewer/misc/premium/UnlockPremiumPatch.kt) | Unlocks slice view, colors, lighting, normals, measurements, printability analysis and transform, and removes ads. |

---

## Fddb (com.fddb)

<img src="https://publicmetadata.co.uk/com.fddb" width="48" height="48" align="top" alt="">

**Supported versions:**

| v7.11.1-Build-1-gms-release | v7.11.3-Build-1-gms-release |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="fddb-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/fddb/misc/premium/UnlockPremiumPatch.kt) | Unlocks the weekly report, intermittent fasting, the calorie and nutrient planners, and custom nutrient targets. |

---

## Film(ish) (com.filmish.android)

<img src="https://publicmetadata.co.uk/com.filmish.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.2.4 | 2.0.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="film-ish-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/filmish/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro filters and tools, and exports without a watermark. |

---

## Flights25 (de.app.flighttracker)

<img src="https://publicmetadata.co.uk/de.app.flighttracker" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.4.8 | 2.0.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="flights25-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="flights25-remove-calendar-import-limit"></a>[**Remove calendar import limit**](patches/src/main/kotlin/app/morphe/patches/flights25/misc/premium/CalendarImportPatch.kt) | Removes limit on single-flight calendar imports. |
| <a id="flights25-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/flights25/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium features. AI imports, Gmail scans and automatic calendar imports are not unlocked. |

---

## FlipaClip (com.vblast.flipaclip)

<img src="https://publicmetadata.co.uk/com.vblast.flipaclip" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.0.3 |
| :---: |

| Patch | Details |
|---|---|
| <a id="flipaclip-disable-long-press-eyedropper"></a>[**Disable long press eyedropper**](patches/src/main/kotlin/app/morphe/patches/flipaclip/drawing/DisableLongPressEyedropperPatch.kt) | Keeps drawing in your color when you press and hold or start a line slowly. The eyedropper button still works. |
| <a id="flipaclip-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/flipaclip/misc/ads/RemoveAdsPatch.kt) | Removes fullscreen ads when opening projects. |
| <a id="flipaclip-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/flipaclip/misc/premium/UnlockPremiumPatch.kt) | Unlocks paid editing tools and export options. Voice maker and Magic Cut are excluded. |

---

## Flipboard (flipboard.app)

<img src="https://publicmetadata.co.uk/flipboard.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.3.69 | 4.3.70 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="flipboard-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/flipboard/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="flipboard-disable-automatic-home-feeds"></a>[**Disable automatic Home feeds**](patches/src/main/kotlin/app/morphe/patches/flipboard/home/DisableAutomaticHomeFeedsPatch.kt) | Skips automatically added Home tabs. |
| <a id="flipboard-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/flipboard/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Firebase Sessions, Adjust, comScore and Branch from collecting usage data. |
| <a id="flipboard-hide-paywalled-stories"></a>[**Hide paywalled stories**](patches/src/main/kotlin/app/morphe/patches/flipboard/layout/feed/HidePaywalledStoriesPatch.kt) | Hides stories labeled Subscription may be required in For You, topics and related stories. Some paywalled stories have no label and still show. If every newly loaded story would be hidden, Flipboard shows them. |
| <a id="flipboard-hide-video-stories"></a>[**Hide video stories**](patches/src/main/kotlin/app/morphe/patches/flipboard/layout/feed/HideVideoStoriesPatch.kt) | Hides video stories in For You, topics and related stories. If every newly loaded story would be hidden, Flipboard shows them. |
| <a id="flipboard-remove-sponsored-cards"></a>[**Remove sponsored cards**](patches/src/main/kotlin/app/morphe/patches/flipboard/ads/RemoveSponsoredCardsPatch.kt) | Removes sponsored cards from feeds and banners from the article reader. |

---

## FocusNow (com.ferdinandobermeier.focusmate)

<img src="https://publicmetadata.co.uk/com.ferdinandobermeier.focusmate" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.8.0 | 4.0.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="focusnow-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/focusnow/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics and Crashlytics from collecting usage data. |
| <a id="focusnow-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="focusnow-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/focusnow/misc/premium/UnlockPremiumPatch.kt) | Unlocks FocusNow Pro. |

---

## Fonts Aa (com.neupanedinesh.fonts.fontskeyboard)

<img src="https://publicmetadata.co.uk/com.neupanedinesh.fonts.fontskeyboard" width="48" height="48" align="top" alt="">

**Supported versions:**

| 18.4.8 |
| :---: |

| Patch | Details |
|---|---|
| <a id="fonts-aa-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="fonts-aa-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## ForusApp (com.myvitale.forus)

<img src="https://publicmetadata.co.uk/com.myvitale.forus" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.0.18 | 3.0.20 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="forusapp-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/forus/misc/premium/UnlockPremiumPatch.kt) | Unlocks all premium features. |

---

## FPS Monitor - FPS Meter (yugi.oh.fps_overlay)

<img src="https://publicmetadata.co.uk/yugi.oh.fps_overlay" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.1.5 |
| :---: |

| Patch | Details |
|---|---|
| <a id="fps-monitor-fps-meter-unlock-ultra"></a>[**Unlock Ultra**](patches/src/main/kotlin/app/morphe/patches/fpsoverlay/misc/premium/UnlockUltraPatch.kt) | Unlocks session detail, unlimited overlay time, full history, custom colors, the Quick Settings tile and the home screen widget. |

---

## Freedom (to.freedom.android2)

<img src="https://publicmetadata.co.uk/to.freedom.android2" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.21.0 | 7.21.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="freedom-remove-upsells"></a>[**Remove upsells**](patches/src/main/kotlin/app/morphe/patches/freedom/misc/upsell/RemoveUpsellsPatch.kt) | Removes the sign-up trial offers and the Unlock Premium prompts on Today and in Settings. |
| <a id="freedom-unlock-locked-mode"></a>[**Unlock Locked Mode**](patches/src/main/kotlin/app/morphe/patches/freedom/misc/lockedmode/UnlockLockedModePatch.kt) | Unlocks Locked Mode on free accounts. |

---

## FV File Explorer (com.folderv.file)

<img src="https://publicmetadata.co.uk/com.folderv.file" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.29.2 | 2.0.0.2612280933 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="fv-file-explorer-remove-banner-ads"></a>[**Remove banner ads**](patches/src/main/kotlin/app/morphe/patches/fvfileexplorer/ads/RemoveBannerAdsPatch.kt) | Removes banner ads from the home screen and archive viewer. |

---

## Gestor de gastos (ru.innim.my_finance)

<img src="https://publicmetadata.co.uk/ru.innim.my_finance" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.17.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="gestor-de-gastos-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/gestordegastos/misc/ads/RemoveAdsPatch.kt) | Removes app open, interstitial, banner and native ads, and the ad consent form. |
| <a id="gestor-de-gastos-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/gestordegastos/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium as a lifetime subscription. |

---

## GIF Maker - GIF Editor (com.media.zatashima.studio)

<img src="https://publicmetadata.co.uk/com.media.zatashima.studio" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.6.12.486Q |
| :---: |

| Patch | Details |
|---|---|
| <a id="gif-maker-gif-editor-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/gifmaker/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Firebase Sessions and Firebase performance monitoring from collecting usage data. |
| <a id="gif-maker-gif-editor-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/gifmaker/misc/premium/UnlockPremiumPatch.kt) | Unlocks very high quality, smooth color gradients and all effects, frames, shapes and backgrounds, and removes ads and automatic rating prompts. |

---

## Glass Widgets (com.jndapp.glass.widgets)

<img src="https://publicmetadata.co.uk/com.jndapp.glass.widgets" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.0.10 | 1.0.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="glass-widgets-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/glasswidgets/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro widgets, glass styles and settings and removes ads. |

---

## Glassify (com.mahmoudzadah.glassifywidgets)

<img src="https://publicmetadata.co.uk/com.mahmoudzadah.glassifywidgets" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.8.3 | 1.8.4 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="glassify-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/glassify/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics and Firebase Sessions from collecting usage data. |
| <a id="glassify-disable-update-prompts"></a>[**Disable update prompts**](patches/src/main/kotlin/app/morphe/patches/glassify/misc/update/DisableUpdatePromptsPatch.kt) | Stops the Google Play update dialog, the in-app Update available and Update ready prompts and the Widget Updates battery prompt at launch. |
| <a id="glassify-fix-clock-widgets"></a>[**Fix clock widgets**](patches/src/main/kotlin/app/morphe/patches/glassify/misc/clock/FixClockWidgetsPatch.kt) | Updates clock widgets when the screen turns on, even with Live updates off. |
| <a id="glassify-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/glassify/misc/premium/UnlockProPatch.kt) | Unlocks all widgets and glass styles and removes ads. The Walls tab needs a root mount install on a device that passes Play Integrity. |

---

## Grammarly (com.grammarly.android.keyboard)

<img src="https://publicmetadata.co.uk/com.grammarly.android.keyboard" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.128.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="grammarly-unlock-pro-suggestions"></a>[**Unlock Pro suggestions**](patches/src/main/kotlin/app/morphe/patches/grammarly/suggestions/UnlockProSuggestionsPatch.kt) | Shows the full text of Pro writing suggestions and lets you apply them. |

---

## Graph Messenger (ir.ilmili.telegraph)

<img src="https://publicmetadata.co.uk/ir.ilmili.telegraph" width="48" height="48" align="top" alt="">

**Supported versions:**

| 13.4.6.3 | 13.2.2.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="graph-messenger-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/graphmessenger/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics and AppMetrica from collecting and sending usage data. |
| <a id="graph-messenger-keep-timed-media"></a>[**Keep timed media**](patches/src/main/kotlin/app/morphe/patches/graphmessenger/misc/timedmedia/KeepTimedMediaPatch.kt) | Stops photos, videos and voice messages with a timer from self-destructing after you open them. Media Telegram's servers already deleted can't be restored. |
| <a id="graph-messenger-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/graphmessenger/misc/ads/RemoveAdsPatch.kt) | Removes banner, interstitial, native, app open and rewarded ads, Graph's own promotions, Telegram sponsored messages and the proxy sponsor channel. |
| <a id="graph-messenger-remove-forced-update"></a>[**Remove forced update**](patches/src/main/kotlin/app/morphe/patches/graphmessenger/misc/update/RemoveForcedUpdatePatch.kt) | Removes the dialog that blocks the app when Graph marks this version unsupported. |
| <a id="graph-messenger-remove-restrictions"></a>[**Remove restrictions**](patches/src/main/kotlin/app/morphe/patches/graphmessenger/misc/restrictions/RemoveRestrictionsPatch.kt) | Allows copying, forwarding, saving and screenshots in chats and channels that restrict them. |
| <a id="graph-messenger-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/graphmessenger/misc/premium/UnlockPremiumPatch.kt) | Unlocks Graph Premium and Telegram Premium features in the client. Features Telegram's servers meter still need a Premium account. |

---

## Ground News (com.checkitt)

<img src="https://publicmetadata.co.uk/com.checkitt" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.3.0 | 5.4.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="ground-news-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/groundnews/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="ground-news-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/groundnews/misc/tracking/DisableTrackingPatch.kt) | Stops usage analytics and crash reporting. |
| <a id="ground-news-open-articles-in-browser"></a>[**Open articles in browser**](patches/src/main/kotlin/app/morphe/patches/groundnews/misc/browser/OpenArticlesInBrowserPatch.kt) | Opens news articles in the default browser instead of the built-in page. |
| <a id="ground-news-remove-article-ads"></a>[**Remove article ads**](patches/src/main/kotlin/app/morphe/patches/groundnews/misc/ads/RemoveArticleAdsPatch.kt) | Blocks advertising hosts in the in-app article browser. |
| <a id="ground-news-remove-promotions"></a>[**Remove promotions**](patches/src/main/kotlin/app/morphe/patches/groundnews/misc/promotions/RemovePromotionsPatch.kt) | Removes subscription promotions from the main screen. |
| <a id="ground-news-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/groundnews/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium features. |

---

## GSMArena (com.gsmarena.android)

<img src="https://publicmetadata.co.uk/com.gsmarena.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.9.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="gsmarena-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/gsmarena/ads/RemoveAdsPatch.kt) | Removes banner and interstitial ads and the sponsor image in the side menu, and skips the ad consent form at start. |

---

## Habitify (co.unstatic.habitify)

<img src="https://publicmetadata.co.uk/co.unstatic.habitify" width="48" height="48" align="top" alt="">

**Supported versions:**

| 55.0.0 | 56.0.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="habitify-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="habitify-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/habitify/misc/premium/UnlockPremiumPatch.kt) | Unlocks lifetime Pro features and unlimited habits. Requires a signed-in account. |

---

## Hidden Settings (com.ceyhan.sets)

<img src="https://publicmetadata.co.uk/com.ceyhan.sets" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.50 | 7.51 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="hidden-settings-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/hiddensettings/misc/theme/AmoledThemePatch.kt) | Adds a setting that makes the background, app bar and navigation bar pure black in dark mode. Cards, the drawer and bottom sheets go black, dim or keep their color. Find it in the app's Settings under hxreborn patches. |
| <a id="hidden-settings-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="hidden-settings-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/hiddensettings/ads/RemoveAdsPatch.kt) | Removes banner and interstitial ads and the ad consent form. Rewarded ads the app offers for a feature are left untouched. |
| <a id="hidden-settings-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/hiddensettings/misc/premium/UnlockPremiumPatch.kt) | Unlocks Hidden Settings Premium features, including the AI assistant. |

---

## Hindu Calendar (com.alokmandavgane.hinducalendar)

<img src="https://publicmetadata.co.uk/com.alokmandavgane.hinducalendar" width="48" height="48" align="top" alt="">

**Supported versions:**

| 9.4.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="hindu-calendar-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/hinducalendar/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics from collecting usage data. |
| <a id="hindu-calendar-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/hinducalendar/ads/HideAdsPatch.kt) | Removes banner and interstitial ads and the Remove Ads menu item. |
| <a id="hindu-calendar-show-tithi-names-in-month-widget"></a>[**Show tithi names in month widget**](patches/src/main/kotlin/app/morphe/patches/hinducalendar/widget/ShowTithiNamesPatch.kt) | Shows the name of each tithi in the month widget instead of its number. Keeps the number when the widget is too narrow for the names. |

---

## HotUKDeals (com.tippingcanoe.hukd)

<img src="https://publicmetadata.co.uk/com.tippingcanoe.hukd" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.22.05 | 8.23.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="hotukdeals-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="hotukdeals-compact-deal-cards"></a>**Compact deal cards** | Shrinks deal cards and their loading placeholders to a density you pick in the patches menu. |
| <a id="hotukdeals-disable-analytics"></a>**Disable analytics** | Stops usage, crash and engagement reports. |
| <a id="hotukdeals-disable-browsing-history"></a>**Disable browsing history** | Stops visited, shared and seen deals from being recorded on your account. |
| <a id="hotukdeals-disable-tracking-vendor-startup"></a>**Disable tracking vendor startup** | Stops the Vungle, Adjust and Facebook Audience Network startup providers and Google's background event upload jobs from running. |
| <a id="hotukdeals-disable-tracking-vendors"></a>**Disable tracking vendors** | Blocks optional tracking vendors and SDKs, keeps their privacy switches off and withholds the advertising ID. |
| <a id="hotukdeals-enable-debug-menu"></a>**Enable debug menu** | Shows the hidden developer menu in the main screen. |
| <a id="hotukdeals-exact-times"></a>**Exact times** | Shows the date and time on deals, discussions and comments instead of how long ago they were posted. |
| <a id="hotukdeals-filter-deals"></a>**Filter deals** | Hides deals by keyword, store, member, category, price, temperature, expiry or in-store availability, using rules you set in the patches menu. |
| <a id="hotukdeals-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="hotukdeals-hide-club-popups"></a>**Hide Club popups** | Removes the Club points popups after voting and the visit challenge popup on the home screen. |
| <a id="hotukdeals-hide-deal-page-prompts"></a>**Hide deal page prompts** | Removes the Never miss a deal alert suggestions and the vote prompt from deal pages. |
| <a id="hotukdeals-hide-deal-suggestions"></a>**Hide deal suggestions** | Removes the You may also like section from deal pages. |
| <a id="hotukdeals-keep-event-icon"></a>**Keep event icon** | Keeps the selected event icon after the event ends. |
| <a id="hotukdeals-local-keyword-alerts"></a>**Local keyword alerts** | Keeps keyword alerts on the device and notifies you about new matching deals. Add and manage them from the main screen menu. Requires a standard install. |
| <a id="hotukdeals-mark-alerts-read-on-open"></a>**Mark alerts read on open** | Marks the Alerts list as read each time you open it, as its Mark all as read button does. |
| <a id="hotukdeals-material-3-loading-indicator"></a>**Material 3 loading indicator** | Shows morphing Material 3 Expressive shapes while pages and lists load. |
| <a id="hotukdeals-material-3-switches"></a>**Material 3 switches** | Styles in-app switches as Material 3 switches. |
| <a id="hotukdeals-material-you-accent"></a>**Material You accent** | Adds an accent colour setting to use your system palette on Android 12 and later. |
| <a id="hotukdeals-open-deal-links-directly"></a>**Open deal links directly** | Opens the store page without the deal redirect and drops affiliate tags. |
| <a id="hotukdeals-randomize-hardware-id"></a>**Randomize hardware ID** | Replaces the device-derived Pepper ID with one random ID per app installation. |
| <a id="hotukdeals-remove-ads"></a>**Remove ads** | Removes ad placements and sponsored deals. |
| <a id="hotukdeals-remove-deal-link-identifiers"></a>**Remove deal link identifiers** | Removes user and device identifiers from deal links and shares deals as plain page links. |
| <a id="hotukdeals-show-event-icons"></a>**Show event icons** | Shows event icons in the app icon picker. |
| <a id="hotukdeals-show-price-with-shipping"></a>**Show price with shipping** | Adds the total with shipping next to a deal's shipping cost. |
| <a id="hotukdeals-skip-consent-screen"></a>**Skip consent screen** | Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, because the app turns on several optional vendors when the screen is skipped. |
| <a id="hotukdeals-start-on-alerts-tab"></a>**Start on Alerts tab** | Opens the Alerts tab instead of Home when you start the app from the launcher. Links and notifications open their own screen. |
| <a id="hotukdeals-unlock-tier-icons"></a>**Unlock tier icons** | Unlocks membership tier icons in the app icon picker. |

---

## Hourly Chime: Talking Clock (com.caynax.hourlychime)

<img src="https://publicmetadata.co.uk/com.caynax.hourlychime" width="48" height="48" align="top" alt="">

**Supported versions:**

| 16.3.1 | 16.5.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="hourly-chime-talking-clock-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/hourlychime/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium chime settings and removes ads. |

---

## Hypic (com.xt.retouchoversea)

<img src="https://publicmetadata.co.uk/com.xt.retouchoversea" width="48" height="48" align="top" alt="">

**Supported versions:**

| 10.5.0 | 10.7.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="hypic-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="hypic-hide-upgrade-promotions"></a>[**Hide upgrade promotions**](patches/src/main/kotlin/app/morphe/patches/hypic/misc/upselling/HideUpgradePromotionsPatch.kt) | Hides the Pro button on the home screen, the Pro banner and promotions on the Me tab, free trial tips in the editor and on export, and Plans &amp; billing in Settings. Closes subscription pages before they show. |
| <a id="hypic-remove-reinstall-prompt"></a>[**Remove reinstall prompt**](patches/src/main/kotlin/app/morphe/patches/hypic/misc/prompt/RemoveReinstallPromptPatch.kt) | Removes the prompt to download the official app. Keeps saved app data. |
| <a id="hypic-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/hypic/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro filters, effects, templates and tools. AI features that use server credits are not unlocked. |

---

## iLovePDF (com.ilovepdf.www)

<img src="https://publicmetadata.co.uk/com.ilovepdf.www" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.2.3 | 4.3.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="ilovepdf-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="ilovepdf-pick-pictures-from-the-gallery"></a>[**Pick pictures from the gallery**](patches/src/main/kotlin/app/morphe/patches/ilovepdf/misc/gallery/PickPicturesFromGalleryPatch.kt) | Adds a Gallery button to tools that take pictures. It opens the Android photo picker. |
| <a id="ilovepdf-remove-rating-prompts"></a>[**Remove rating prompts**](patches/src/main/kotlin/app/morphe/patches/ilovepdf/misc/rate/RemoveRatingPromptsPatch.kt) | Removes the dialog that asks you to rate iLovePDF. |
| <a id="ilovepdf-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/ilovepdf/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium PDF tools and cloud storage features. |

---

## imo (com.imo.android.imoim)

<img src="https://publicmetadata.co.uk/com.imo.android.imoim" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2026.11.1031 | 2026.11.1041 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="imo-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/imo/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="imo-allow-sending-apk-files"></a>[**Allow sending APK files**](patches/src/main/kotlin/app/morphe/patches/imo/misc/files/AllowSendingApkFilesPatch.kt) | Adds the Apps option to the chat file menu for sending installed apps as APK files. |
| <a id="imo-allow-story-recording-during-calls"></a>[**Allow story recording during calls**](patches/src/main/kotlin/app/morphe/patches/imo/misc/story/AllowStoryRecordingInCallPatch.kt) | Allows recording and posting stories while a call is active. |
| <a id="imo-disable-analytics"></a>[**Disable analytics**](patches/src/main/kotlin/app/morphe/patches/imo/misc/analytics/DisableAnalyticsPatch.kt) | Blocks usage statistics sent to imo, AppsFlyer, Firebase and Facebook, and the advertising ID upload. |
| <a id="imo-disable-update-check"></a>[**Disable update check**](patches/src/main/kotlin/app/morphe/patches/imo/misc/update/DisableUpdateCheckPatch.kt) | Removes the forced update screen and the update prompts. |
| <a id="imo-download-view-once-media"></a>[**Download view-once media**](patches/src/main/kotlin/app/morphe/patches/imo/misc/viewonce/DownloadViewOnceMediaPatch.kt) | Adds the Download button to view-once photos and videos. |
| <a id="imo-enable-burn-after-read-messages"></a>[**Enable burn-after-read messages**](patches/src/main/kotlin/app/morphe/patches/imo/misc/burn/EnableBurnAfterReadPatch.kt) | Adds the burn-after-read option to voice messages in private and group chats. |
| <a id="imo-enable-chat-search-results"></a>[**Enable chat search results**](patches/src/main/kotlin/app/morphe/patches/imo/misc/search/EnableChatSearchResultsPatch.kt) | Adds a results list to in-chat search. |
| <a id="imo-enable-jump-to-first-unread"></a>[**Enable jump to first unread**](patches/src/main/kotlin/app/morphe/patches/imo/misc/unread/EnableJumpToUnreadPatch.kt) | Jumps to the first unread chat when the Chats tab is double-tapped. |
| <a id="imo-enable-message-translation"></a>[**Enable message translation**](patches/src/main/kotlin/app/morphe/patches/imo/misc/translation/EnableMessageTranslationPatch.kt) | Enables translating received messages. |
| <a id="imo-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="imo-hide-voice-club-tab"></a>[**Hide Voice Club tab**](patches/src/main/kotlin/app/morphe/patches/imo/misc/tabs/HideVoiceClubTabPatch.kt) | Removes the Voice Club tab from the home screen. |
| <a id="imo-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/imo/ads/HideAdsPatch.kt) | Removes splash, chat list, story and end-of-call ads, and skips the ad consent form. |
| <a id="imo-hide-chat-list-call-button"></a>[**Hide chat list call button**](patches/src/main/kotlin/app/morphe/patches/imo/misc/calls/HideChatListCallButtonPatch.kt) | Hides the call button beside each chat in the chat list. Calls still start from inside a chat. |
| <a id="imo-hide-invite-prompts"></a>[**Hide invite prompts**](patches/src/main/kotlin/app/morphe/patches/imo/misc/invite/HideInvitePromptsPatch.kt) | Hides the invite friends dialog, the invite entry in the chat list, the call sharing banner and the Invite to Official imo dialog for unregistered numbers. |
| <a id="imo-keep-deleted-messages"></a>[**Keep deleted messages**](patches/src/main/kotlin/app/morphe/patches/imo/misc/deleted/KeepDeletedMessagesPatch.kt) | Keeps received messages and their media when the sender deletes them for everyone and marks them as deleted. |
| <a id="imo-keep-screen-on-while-recording"></a>[**Keep screen on while recording**](patches/src/main/kotlin/app/morphe/patches/imo/misc/recording/KeepScreenOnWhileRecordingPatch.kt) | Keeps the screen on while recording a voice message. |
| <a id="imo-prevent-screenshot-detection"></a>[**Prevent screenshot detection**](patches/src/main/kotlin/app/morphe/patches/imo/misc/screenshot/PreventScreenshotDetectionPatch.kt) | Stops chats and calls from reporting screenshots and screen recordings to the other person. |
| <a id="imo-raise-gif-size-limit"></a>[**Raise GIF size limit**](patches/src/main/kotlin/app/morphe/patches/imo/misc/limits/RaiseGifSizeLimitPatch.kt) | Raises the size limit on GIFs picked for custom stickers to 100 MB. |
| <a id="imo-raise-time-machine-erase-limit"></a>[**Raise Time Machine erase limit**](patches/src/main/kotlin/app/morphe/patches/imo/misc/limits/RaiseTimeMachineEraseLimitPatch.kt) | Raises the limit on messages erased at once with Time Machine to 1000. |
| <a id="imo-raise-channel-video-limit"></a>[**Raise channel video limit**](patches/src/main/kotlin/app/morphe/patches/imo/misc/channel/RaiseChannelVideoLimitPatch.kt) | Raises the length limit on videos posted to a channel to 24 hours. |
| <a id="imo-raise-media-sending-limit"></a>[**Raise media sending limit**](patches/src/main/kotlin/app/morphe/patches/imo/misc/limits/RaiseMediaSendingLimitPatch.kt) | Raises the limit on photos, videos and files sent at once to 100 and the size of each photo and video to 3 GB. |
| <a id="imo-remove-chat-protection"></a>[**Remove chat protection**](patches/src/main/kotlin/app/morphe/patches/imo/misc/privacy/RemoveChatProtectionPatch.kt) | Allows copying, sharing, forwarding and downloading messages in chats with chat privacy or Time Machine turned on. |
| <a id="imo-remove-contact-selection-limit"></a>[**Remove contact selection limit**](patches/src/main/kotlin/app/morphe/patches/imo/misc/limits/RemoveContactSelectionLimitPatch.kt) | Raises the limit on contacts selected for iBubble close friends, Family Guard invites and group calls to 999. Experimental. |
| <a id="imo-remove-forwarding-restrictions"></a>[**Remove forwarding restrictions**](patches/src/main/kotlin/app/morphe/patches/imo/misc/forwarding/RemoveForwardingRestrictionsPatch.kt) | Allows forwarding disappearing and view-once text messages. |
| <a id="imo-remove-premium-entry"></a>[**Remove premium entry**](patches/src/main/kotlin/app/morphe/patches/imo/misc/premium/RemovePremiumEntryPatch.kt) | Removes the imo Premium entry from the Me page. |
| <a id="imo-remove-screenshot-restriction"></a>[**Remove screenshot restriction**](patches/src/main/kotlin/app/morphe/patches/imo/misc/screenshot/RemoveScreenshotRestrictionPatch.kt) | Allows screenshots and screen recording in chats, calls, media and profiles. |
| <a id="imo-remove-story-notification-limit"></a>[**Remove story notification limit**](patches/src/main/kotlin/app/morphe/patches/imo/misc/story/RemoveStoryNotificationLimitPatch.kt) | Removes the 5 minute spacing between story notifications from 18:00 to 23:59. |
| <a id="imo-remove-story-video-limit"></a>[**Remove story video limit**](patches/src/main/kotlin/app/morphe/patches/imo/misc/story/RemoveStoryVideoLimitPatch.kt) | Removes the length limit on story videos picked from the gallery or recorded. |
| <a id="imo-send-long-messages"></a>[**Send long messages**](patches/src/main/kotlin/app/morphe/patches/imo/misc/messages/SendLongMessagesPatch.kt) | Sends text longer than 2000 characters as consecutive messages. Raises the chat input limit to 10000 characters. Privacy Chat messages are cut at 2000 characters. |
| <a id="imo-show-privacy-chat-in-notifications"></a>[**Show Privacy Chat in notifications**](patches/src/main/kotlin/app/morphe/patches/imo/misc/privacy/ShowPrivacyChatInNotificationsPatch.kt) | Shows Privacy Chat messages in notifications instead of "You have a new message". Anyone who sees your screen can read them. |
| <a id="imo-show-full-profile-photos"></a>[**Show full profile photos**](patches/src/main/kotlin/app/morphe/patches/imo/misc/privacy/ShowFullProfilePhotosPatch.kt) | Opens profile photos in full size when their owner restricts it. |
| <a id="imo-show-invisible-friends-in-contacts"></a>[**Show invisible friends in contacts**](patches/src/main/kotlin/app/morphe/patches/imo/misc/invisiblefriends/ShowInvisibleFriendsInContactsPatch.kt) | Adds the Invisible Friends entry to the contacts list. Requires at least one invisible friend. |
| <a id="imo-spoof-signature"></a>[**Spoof signature**](patches/src/main/kotlin/app/morphe/patches/imo/misc/signin/SpoofSignaturePatch.kt) | Restores phone verification by call when signing in and lets the app get its push token. |
| <a id="imo-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/imo/misc/premium/UnlockPremiumPatch.kt) | Unlocks imo Premium. |

---

## imo HD (com.imo.android.imoimhd)

<img src="https://publicmetadata.co.uk/com.imo.android.imoimhd" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2026.10.1048 | 2026.11.1048 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="imo-hd-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="imo-hd-allow-sending-apk-files"></a>**Allow sending APK files** | Adds the Apps option to the chat file menu for sending installed apps as APK files. |
| <a id="imo-hd-allow-story-recording-during-calls"></a>**Allow story recording during calls** | Allows recording and posting stories while a call is active. |
| <a id="imo-hd-disable-analytics"></a>**Disable analytics** | Blocks usage statistics sent to imo, AppsFlyer, Firebase and Facebook, and the advertising ID upload. |
| <a id="imo-hd-disable-update-check"></a>**Disable update check** | Removes the forced update screen and the update prompts. |
| <a id="imo-hd-download-view-once-media"></a>**Download view-once media** | Adds the Download button to view-once photos and videos. |
| <a id="imo-hd-enable-burn-after-read-messages"></a>**Enable burn-after-read messages** | Adds the burn-after-read option to voice messages in private and group chats. |
| <a id="imo-hd-enable-chat-search-results"></a>**Enable chat search results** | Adds a results list to in-chat search. |
| <a id="imo-hd-enable-jump-to-first-unread"></a>**Enable jump to first unread** | Jumps to the first unread chat when the Chats tab is double-tapped. |
| <a id="imo-hd-enable-message-translation"></a>**Enable message translation** | Enables translating received messages. |
| <a id="imo-hd-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="imo-hd-hide-voice-club-tab"></a>**Hide Voice Club tab** | Removes the Voice Club tab from the home screen. |
| <a id="imo-hd-hide-ads"></a>**Hide ads** | Removes splash, chat list, story and end-of-call ads, and skips the ad consent form. |
| <a id="imo-hd-hide-chat-list-call-button"></a>**Hide chat list call button** | Hides the call button beside each chat in the chat list. Calls still start from inside a chat. |
| <a id="imo-hd-hide-invite-prompts"></a>**Hide invite prompts** | Hides the invite friends dialog, the invite entry in the chat list, the call sharing banner and the Invite to Official imo dialog for unregistered numbers. |
| <a id="imo-hd-keep-deleted-messages"></a>**Keep deleted messages** | Keeps received messages and their media when the sender deletes them for everyone and marks them as deleted. |
| <a id="imo-hd-keep-screen-on-while-recording"></a>**Keep screen on while recording** | Keeps the screen on while recording a voice message. |
| <a id="imo-hd-prevent-screenshot-detection"></a>**Prevent screenshot detection** | Stops chats and calls from reporting screenshots and screen recordings to the other person. |
| <a id="imo-hd-raise-gif-size-limit"></a>**Raise GIF size limit** | Raises the size limit on GIFs picked for custom stickers to 100 MB. |
| <a id="imo-hd-raise-time-machine-erase-limit"></a>**Raise Time Machine erase limit** | Raises the limit on messages erased at once with Time Machine to 1000. |
| <a id="imo-hd-raise-channel-video-limit"></a>**Raise channel video limit** | Raises the length limit on videos posted to a channel to 24 hours. |
| <a id="imo-hd-raise-media-sending-limit"></a>**Raise media sending limit** | Raises the limit on photos, videos and files sent at once to 100 and the size of each photo and video to 3 GB. |
| <a id="imo-hd-remove-chat-protection"></a>**Remove chat protection** | Allows copying, sharing, forwarding and downloading messages in chats with chat privacy or Time Machine turned on. |
| <a id="imo-hd-remove-contact-selection-limit"></a>**Remove contact selection limit** | Raises the limit on contacts selected for iBubble close friends, Family Guard invites and group calls to 999. Experimental. |
| <a id="imo-hd-remove-forwarding-restrictions"></a>**Remove forwarding restrictions** | Allows forwarding disappearing and view-once text messages. |
| <a id="imo-hd-remove-premium-entry"></a>**Remove premium entry** | Removes the imo Premium entry from the Me page. |
| <a id="imo-hd-remove-screenshot-restriction"></a>**Remove screenshot restriction** | Allows screenshots and screen recording in chats, calls, media and profiles. |
| <a id="imo-hd-remove-story-notification-limit"></a>**Remove story notification limit** | Removes the 5 minute spacing between story notifications from 18:00 to 23:59. |
| <a id="imo-hd-remove-story-video-limit"></a>**Remove story video limit** | Removes the length limit on story videos picked from the gallery or recorded. |
| <a id="imo-hd-send-long-messages"></a>**Send long messages** | Sends text longer than 2000 characters as consecutive messages. Raises the chat input limit to 10000 characters. Privacy Chat messages are cut at 2000 characters. |
| <a id="imo-hd-show-privacy-chat-in-notifications"></a>**Show Privacy Chat in notifications** | Shows Privacy Chat messages in notifications instead of "You have a new message". Anyone who sees your screen can read them. |
| <a id="imo-hd-show-full-profile-photos"></a>**Show full profile photos** | Opens profile photos in full size when their owner restricts it. |
| <a id="imo-hd-show-invisible-friends-in-contacts"></a>**Show invisible friends in contacts** | Adds the Invisible Friends entry to the contacts list. Requires at least one invisible friend. |
| <a id="imo-hd-spoof-signature"></a>**Spoof signature** | Restores phone verification by call when signing in and lets the app get its push token. |
| <a id="imo-hd-unlock-premium"></a>**Unlock premium** | Unlocks imo Premium. |

---

## Infinite Painter (com.brakefield.painter)

<img src="https://publicmetadata.co.uk/com.brakefield.painter" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.2.12 |
| :---: |

| Patch | Details |
|---|---|
| <a id="infinite-painter-undo-pen-button-action"></a>[**Undo pen button action**](patches/src/main/kotlin/app/morphe/patches/infinitepainter/stylus/UndoPenButtonActionPatch.kt) | Adds Undo to the pen button actions in the stylus settings. Each press takes back one more stroke. |
| <a id="infinite-painter-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/infinitepainter/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro features and removes upgrade prompts. |

---

## Ink Craft (com.intellectx.platen)

<img src="https://publicmetadata.co.uk/com.intellectx.platen" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.8.5 | 1.10.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="ink-craft-remove-ads-and-reel-watermark"></a>[**Remove ads and reel watermark**](patches/src/main/kotlin/app/morphe/patches/inkcraft/ads/RemoveAdsAndReelWatermarkPatch.kt) | Removes banner and interstitial ads and the Ink Craft mark on exported typing reels. |

---

## InstAddr (air.kukulive.mailnow)

<img src="https://publicmetadata.co.uk/air.kukulive.mailnow" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2026.12.29.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="instaddr-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/instaddr/tracking/DisableTrackingPatch.kt) | Stops Google Analytics on the app's pages. |
| <a id="instaddr-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/instaddr/ads/RemoveAdsPatch.kt) | Removes the banner and the ad consent form. |

---

## Internet Speed Meter Lite (com.internet.speed.meter.lite)

<img src="https://publicmetadata.co.uk/com.internet.speed.meter.lite" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.7.0-lite |
| :---: |

| Patch | Details |
|---|---|
| <a id="internet-speed-meter-lite-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/internetspeedmeter/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics and Sessions from collecting usage data. |
| <a id="internet-speed-meter-lite-fix-speed-missing-from-status-bar"></a>[**Fix speed missing from status bar**](patches/src/main/kotlin/app/morphe/patches/internetspeedmeter/statusbar/FixStatusBarSpeedPatch.kt) | Shows the speed in the status bar when Android hides silent notifications there, without sound or vibration. |
| <a id="internet-speed-meter-lite-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/internetspeedmeter/ads/RemoveAdsPatch.kt) | Removes ads and the prompts to allow them. |
| <a id="internet-speed-meter-lite-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/internetspeedmeter/premium/UnlockPremiumPatch.kt) | Unlocks the notification dialog, smart notifications, themes, notification accent and the starting hour of the day. On a mount install, the quick overview has no per-app usage. |

---

## IoToToy (com.hardcodedjoy.iototoy)

<img src="https://publicmetadata.co.uk/com.hardcodedjoy.iototoy" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.1.0 | 1.1.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="iototoy-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/iototoy/misc/tracking/DisableTrackingPatch.kt) | Stops the AppBrain SDK from starting, loading ads and reading the advertising ID. Disables ML Kit usage logging. |
| <a id="iototoy-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/iototoy/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium blocks, diagrams over 25 blocks and runs longer than 15 minutes. Removes ads. |

---

## IPTV Smart Player (com.iptv.smart.player)

<img src="https://publicmetadata.co.uk/com.iptv.smart.player" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.1.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="iptv-smart-player-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/iptvsmartplayer/misc/tracking/DisableTrackingPatch.kt) | Stops AppsFlyer, Firebase and Play Billing from collecting usage data and crash reports. |
| <a id="iptv-smart-player-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/iptvsmartplayer/ads/RemoveAdsPatch.kt) | Removes full-screen ads and the ad consent form. |
| <a id="iptv-smart-player-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/iptvsmartplayer/misc/premium/UnlockPremiumPatch.kt) | Unlocks unlimited playlists and playlist passcodes, and removes ads and upgrade screens. |

---

## iVoox (com.ivoox.app)

<img src="https://publicmetadata.co.uk/com.ivoox.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.4060 | 2.4070 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="ivoox-remove-rating-prompts"></a>[**Remove rating prompts**](patches/src/main/kotlin/app/morphe/patches/ivoox/misc/rate/RemoveRatingPromptsPatch.kt) | Removes the prompts asking for a rating. |
| <a id="ivoox-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/ivoox/misc/premium/UnlockPremiumPatch.kt) | Removes audio, banner, full-screen and splash screen ads, Premium and Plus offers, the player subscribe banner and Home alerts, and enables car mode, volume boost and up to 20 smart lists. |

---

## Joyn (de.prosiebensat1digital.seventv)

<img src="https://publicmetadata.co.uk/de.prosiebensat1digital.seventv" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.10.0-AOS-610020444 | 6.10.1-AOS-610148723 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="joyn-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/joyn/ads/HideAdsPatch.kt) | Removes ads before and during videos. Live TV is unavailable from outside Joyn's supported countries. |

---

## Joyn Austria (at.zappn)

<img src="https://publicmetadata.co.uk/at.zappn" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.9.2-AOS-JOYN_AT-2282180 | 6.10.1-AOS-JOYN_AT-2348723 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="joyn-austria-hide-ads"></a>**Hide ads** | Removes ads before and during videos. Live TV is unavailable from outside Joyn's supported countries. |

---

## Jujo (com.dev2a.junk_journal)

<img src="https://publicmetadata.co.uk/com.dev2a.junk_journal" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.3.0 | 1.3.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="jujo-gmscore-support"></a>[**GmsCore support**](patches/src/main/kotlin/app/morphe/patches/shared/misc/gms/GetCredentialGmsCoreSupportPatch.kt) | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="jujo-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/jujo/misc/premium/UnlockPremiumPatch.kt) | Unlocks unlimited journals and widgets, premium templates, brushes, papers, stamp options, HD video export without a watermark, more pictures per page, longer PDF imports and sync for every journal. |

---

## Jvdroid (ru.iiec.jvdroid)

<img src="https://publicmetadata.co.uk/ru.iiec.jvdroid" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.8 | 2.9 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="jvdroid-amoled-dark-theme"></a>**AMOLED dark theme** | Adds an AMOLED option to Settings &gt; Appearance &gt; Editor theme (dark). Applies only while the Dark theme is active. |
| <a id="jvdroid-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics from collecting usage data. |
| <a id="jvdroid-multi-select-files-in-open"></a>**Multi-select files in Open** | Adds multi-select to File &gt; Open. Long-press a file to start selecting, tap more files to add or remove them, then open them all at once in separate tabs. Select all and Clear appear in the toolbar, and Back cancels the selection. |
| <a id="jvdroid-unlock-premium"></a>**Unlock premium** | Unlocks premium and removes ads. |

---

## Keepa (com.keepa.mobile)

<img src="https://publicmetadata.co.uk/com.keepa.mobile" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.9.0 | 6.9.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="keepa-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/keepa/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="keepa-amazon-wishlist-sync"></a>[**Amazon wishlist sync**](patches/src/main/kotlin/app/morphe/patches/keepa/misc/wishlist/AmazonWishlistSyncPatch.kt) | Adds a sync button that tracks the products of an Amazon wishlist in Keepa. The wishlist is picked in Browse or from its public link and synced in hxreborn patches &gt; Amazon wishlist. |
| <a id="keepa-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/keepa/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics and Crashlytics from collecting usage data. |
| <a id="keepa-multiple-accounts"></a>[**Multiple accounts**](patches/src/main/kotlin/app/morphe/patches/keepa/misc/accounts/MultipleAccountsPatch.kt) | Signs in to several Keepa accounts at once and lists their price watches together. Accounts are added and removed in Settings &gt; Accounts. |
| <a id="keepa-show-offer-counts"></a>[**Show offer counts**](patches/src/main/kotlin/app/morphe/patches/keepa/misc/offercount/ShowOfferCountsPatch.kt) | Shows the new and used offer counts in the product overview. |
| <a id="keepa-unlock-price-increase-tracking"></a>[**Unlock price increase tracking**](patches/src/main/kotlin/app/morphe/patches/keepa/misc/priceincrease/UnlockPriceIncreaseTrackingPatch.kt) | Adds the rise option when creating or editing a price watch. |

---

## Kick (com.kick.mobile)

<img src="https://publicmetadata.co.uk/com.kick.mobile" width="48" height="48" align="top" alt="">

**Supported versions:**

| 40.35.4 | 40.35.11 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="kick-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. Disables over-the-air updates that would restore the original background. |
| <a id="kick-download-videos"></a>[**Download videos**](patches/src/main/kotlin/app/morphe/patches/kick/video/download/DownloadVideosPatch.kt) | Adds Download to the player settings of clips and past broadcasts. Saves the video in the chosen quality to the Movies folder. Disables over-the-air updates that would remove the change. |
| <a id="kick-keep-playing-over-other-apps"></a>[**Keep playing over other apps**](patches/src/main/kotlin/app/morphe/patches/kick/audio/KeepPlayingPatch.kt) | Keeps a stream playing when another app plays sound. Calls still pause it, and it resumes after the call. Disables over-the-air updates that would remove the change. |
| <a id="kick-remember-video-quality"></a>[**Remember video quality**](patches/src/main/kotlin/app/morphe/patches/kick/video/quality/RememberVideoQualityPatch.kt) | Keeps the chosen video quality in new streams and after a restart. Disables over-the-air updates that would remove the change. |

---

## Klassik Radio+ (de.klassikradio.app)

<img src="https://publicmetadata.co.uk/de.klassikradio.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| p5.12.4 | p5.12.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="klassik-radio-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/klassikradio/misc/premium/UnlockPremiumPatch.kt) | Unlocks the premium music channels, on-demand playback and unlimited track skipping, and hides the trial banner. Requires a signed-in account. |

---

## KWGT (org.kustom.widget)

<img src="https://publicmetadata.co.uk/org.kustom.widget" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.82b621115 |
| :---: |

| Patch | Details |
|---|---|
| <a id="kwgt-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="kwgt-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/kwgt/misc/premium/UnlockProPatch.kt) | Unlocks Pro features, including imported and third-party presets, and removes ads. |

---

## Lagguy Wallpapers (com.lagguy.wallpapers)

<img src="https://publicmetadata.co.uk/com.lagguy.wallpapers" width="48" height="48" align="top" alt="">

**Supported versions:**

| 40.0.44 |
| :---: |

| Patch | Details |
|---|---|
| <a id="lagguy-wallpapers-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="lagguy-wallpapers-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/lagguy/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro collections, wide walls, original-size downloads and unlimited saves. Requires a signed-in account. |

---

## LaunchBox (com.unbrokensoftware.launchbox)

<img src="https://www.launchbox-app.com/apple-touch-icon-120x120.png" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.23 |
| :---: |

| Patch | Details |
|---|---|
| <a id="launchbox-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/launchbox/misc/tracking/DisableTrackingPatch.kt) | Stops Sentry and App Center from sending crash reports, usage events and performance traces. |
| <a id="launchbox-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/launchbox/misc/premium/UnlockPremiumPatch.kt) | Removes the 100-game limit and the license prompts. |

---

## LED Blinker (com.ledblinker)

<img src="https://publicmetadata.co.uk/com.ledblinker" width="48" height="48" align="top" alt="">

**Supported versions:**

| 26.01.08 |
| :---: |

| Patch | Details |
|---|---|
| <a id="led-blinker-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/ledblinker/misc/premium/UnlockPremiumPatch.kt) | Unlocks pocket mode, notification history and statistics, removes ads and skips the ad consent form at start. |

---

## Liftoff (com.gymbros.app)

<img src="https://publicmetadata.co.uk/com.gymbros.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.18.7 | 2.19.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="liftoff-unlock-customizations"></a>[**Unlock customizations**](patches/src/main/kotlin/app/morphe/patches/liftoff/misc/customizations/UnlockCustomizationsPatch.kt) | Unlocks themes, profile borders and profile banners. |
| <a id="liftoff-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/liftoff/misc/premium/UnlockPremiumPatch.kt) | Unlocks rank analysis, bodygraph, full chart history and nutrition tools. Requires a Liftoff account. |

---

## LingoDeer (com.lingodeer)

<img src="https://publicmetadata.co.uk/com.lingodeer" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.99.428 | 2.99.434 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="lingodeer-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="lingodeer-skip-sign-in-prompt"></a>[**Skip sign-in prompt**](patches/src/main/kotlin/app/morphe/patches/lingodeer/misc/signin/SkipSignInPromptPatch.kt) | Opens lessons past the second unit without an account. |
| <a id="lingodeer-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/lingodeer/misc/premium/UnlockPremiumPatch.kt) | Unlocks every course, lesson and practice mode. |

---

## LocalSend (org.localsend.localsend_app)

<img src="https://publicmetadata.co.uk/org.localsend.localsend_app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.19.0 | 1.19.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="localsend-fix-file-and-folder-picker"></a>[**Fix file and folder picker**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/picker/FilePickingPatch.kt) | Fixes picking files and folders on phones whose file manager returns incomplete file details or refuses permanent access. Shows a message instead of crashing when no file manager is installed. |
| <a id="localsend-keep-received-file-prompt-open"></a>[**Keep received file prompt open**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/openfile/KeepOpenFilePromptPatch.kt) | Keeps the Open file prompt on screen after a Quick Save until you close it. LocalSend closes it after 5 seconds without this patch. |
| <a id="localsend-keep-screen-on-during-transfers"></a>[**Keep screen on during transfers**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/awake/KeepScreenOnPatch.kt) | Keeps the screen on while LocalSend sends or receives files. |
| <a id="localsend-notify-on-received-files"></a>[**Notify on received files**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/received/ReceivedFilesNotificationPatch.kt) | Shows a notification when a file arrives while LocalSend is closed. Tapping it opens the file and Share sends it on. Gallery photos and several files open LocalSend. |
| <a id="localsend-overwrite-files-with-same-name"></a>[**Overwrite files with same name**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/overwrite/ReplaceExistingFilesPatch.kt) | Saves a received file over a file with the same name instead of adding a number to its name. Applies to the Downloads folder and other folders on the phone's storage but not to a folder picked with the system file manager. |
| <a id="localsend-patches-menu-in-settings"></a>[**Patches menu in Settings**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/settings/PatchesRowPatch.kt) | Adds a "hxreborn patches" row to LocalSend's Settings tab that opens the patches menu. |
| <a id="localsend-receive-with-screen-off"></a>[**Receive with screen off**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/receive/ReceiveInBackgroundPatch.kt) | Adds a quick settings tile and an app icon shortcut that keep LocalSend receiving files with the screen off for a set time. A running session shows a notification with its stop time and IP address plus Stop now and Add 10 min. |
| <a id="localsend-share-over-hotspot"></a>[**Share over hotspot**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/hotspot/HotspotQrPatch.kt) | Starts a hotspot on this phone and shows a QR code that the other device scans to join. Two phones then share files where there is no Wi-Fi network. |
| <a id="localsend-share-text-and-clipboard"></a>[**Share text and clipboard**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/send/SendTextPatch.kt) | Adds Send with LocalSend to the text selection menu and Send clipboard to the app icon menu. Both open LocalSend with the text ready to send. |
| <a id="localsend-show-all-network-addresses"></a>[**Show all network addresses**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/network/NetworkAddressesPatch.kt) | Adds a row in hxreborn patches that lists each address of this device with its port and network name. Each address has a copy button. |
| <a id="localsend-show-full-ip-addresses"></a>[**Show full IP addresses**](patches/src/main/kotlin/app/morphe/patches/localsend/misc/address/FullIpAddressPatch.kt) | Shows each IP address of this device in full on the Receive tab with one address per line. |

---

## Magic Earth (com.generalmagic.magicearth)

<img src="https://publicmetadata.co.uk/com.generalmagic.magicearth" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.1.26.47.015A35DD.EB1E568B5 | 7.1.26.51.D5F62698.A7C6B3389 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="magic-earth-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/magicearth/misc/premium/UnlockPremiumPatch.kt) | Unlocks offline maps, real-time traffic and weather, elevation maps, activity recording, vehicle profiles, personalized voices and Android Auto. |

---

## Magic Poser (com.magicposernew)

<img src="https://publicmetadata.co.uk/com.magicposernew" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="magic-poser-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/magicposer/misc/tracking/DisableTrackingPatch.kt) | Stops analytics events, sessions and crash reports from being sent. |
| <a id="magic-poser-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/magicposer/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro and Master features. The server enforces cloud storage limits. |

---

## MangaTime (net.mangatime.app)

<img src="https://publicmetadata.co.uk/net.mangatime.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.27.2 | 1.28.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="mangatime-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="mangatime-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/mangatime/misc/premium/UnlockPremiumPatch.kt) | Removes ads and chapter limits, and unlocks reading history, binge mode and section settings. AI recommendation refresh and custom explore views are not unlocked. |

---

## Margins (app.margins.margins)

<img src="https://publicmetadata.co.uk/app.margins.margins" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2026.11.12 | 2026.12.04 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="margins-hide-home-cards"></a>[**Hide home cards**](patches/src/main/kotlin/app/morphe/patches/margins/layout/home/HideHomeCardsPatch.kt) | Hides Search by Vibes, You Might Also Like and Book clubs from the Home tab. Each card has its own option. Disables OTA updates.<br><sub>Options: Hide Search by Vibes, Hide You Might Also Like, Hide Book clubs</sub> |
| <a id="margins-unlock-member"></a>[**Unlock member**](patches/src/main/kotlin/app/morphe/patches/margins/misc/member/UnlockMemberPatch.kt) | Unlocks Member color themes and extra days for logging past reading sessions. |

---

## May: Beautiful Bullet Journal (com.azeravn.bulletjournal)

<img src="https://publicmetadata.co.uk/com.azeravn.bulletjournal" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.0.216 |
| :---: |

| Patch | Details |
|---|---|
| <a id="may-beautiful-bullet-journal-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/bulletjournal/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium features. |

---

## MBC Shahid (net.mbc.shahid)

<img src="https://publicmetadata.co.uk/net.mbc.shahid" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.14.0 | 8.15.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="mbc-shahid-android-tv-support"></a>[**Android TV support**](patches/src/main/kotlin/app/morphe/patches/shahid/misc/tv/AndroidTvSupportPatch.kt) | Opens the app on Android TV in the phone layout. |
| <a id="mbc-shahid-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/shahid/misc/tracking/DisableTrackingPatch.kt) | Stops AppsFlyer, mParticle, CleverTap, NPAW, Bugsnag, Firebase Analytics and Facebook from collecting usage data. |
| <a id="mbc-shahid-fix-sign-in"></a>[**Fix sign-in**](patches/src/main/kotlin/app/morphe/patches/shahid/misc/signin/FixSignInPatch.kt) | Fixes signing in with an email, phone number or social account. |
| <a id="mbc-shahid-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="mbc-shahid-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/shahid/ads/RemoveAdsPatch.kt) | Removes video ads, pause ads and sponsored cards on the home, show and Shorts pages. |
| <a id="mbc-shahid-remove-root-detection"></a>[**Remove root detection**](patches/src/main/kotlin/app/morphe/patches/shahid/misc/root/RemoveRootDetectionPatch.kt) | Opens the app and plays videos on rooted devices. |
| <a id="mbc-shahid-unlock-full-hd"></a>[**Unlock Full HD**](patches/src/main/kotlin/app/morphe/patches/shahid/misc/premium/UnlockPremiumPatch.kt) | Unlocks Full HD playback. VIP titles require a subscription. |

---

## Medal (tv.medal.recorder)

<img src="https://publicmetadata.co.uk/tv.medal.recorder" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.8.0 | 7.10.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="medal-remove-feed-promotion"></a>[**Remove feed promotion**](patches/src/main/kotlin/app/morphe/patches/medal/ads/RemoveFeedPromotionPatch.kt) | Removes the Premium promotion from the clips feed. |
| <a id="medal-remove-watermark"></a>[**Remove watermark**](patches/src/main/kotlin/app/morphe/patches/medal/download/RemoveWatermarkPatch.kt) | Saves downloaded clips without the Medal logo, creator tag or closing card. |

---

## MedicNEET (com.halalfire.medicneet)

<img src="https://publicmetadata.co.uk/com.halalfire.medicneet" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.5.138 |
| :---: |

| Patch | Details |
|---|---|
| <a id="medicneet-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="medicneet-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/medicneet/misc/premium/UnlockPremiumPatch.kt) | Unlocks the AIMTS test series, the PYQ generator, video lectures and tier 1 and 2 questions in every topic. Tier 3 questions and flashcards are not included. |

---

## MemoNeet (com.adithya.memoneet)

<img src="https://publicmetadata.co.uk/com.adithya.memoneet" width="48" height="48" align="top" alt="">

**Supported versions:**

| 63.3 | 64.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="memoneet-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="memoneet-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/memoneet/misc/premium/UnlockPremiumPatch.kt) | Unlocks the premium question banks, notes, test series, previous-year papers and shop plans, with no energy cost or ads. Signing in requires GmsCore support. |

---

## Metronome Beats (com.andymstone.metronome)

<img src="https://publicmetadata.co.uk/com.andymstone.metronome" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.7.2 |
| :---: |

| Patch | Details |
|---|---|
| <a id="metronome-beats-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/metronomebeats/misc/tracking/DisableTrackingPatch.kt) | Stops the app from recording and uploading usage sessions. |
| <a id="metronome-beats-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/metronomebeats/ads/RemoveAdsPatch.kt) | Removes the banner ad and the ad consent prompt. |
| <a id="metronome-beats-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/metronomebeats/misc/premium/UnlockProPatch.kt) | Unlocks drum kits, saved presets, songs, setlists and exercises, bar muting, voice counting, bar and beat counters, tempo percentages, key mappings, import and export, and removes ads. |

---

## MiniShare (com.omniashare.minishare)

<img src="https://publicmetadata.co.uk/com.omniashare.minishare" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.6.6 |
| :---: |

| Patch | Details |
|---|---|
| <a id="minishare-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/minishare/misc/theme/AmoledThemePatch.kt) | Replaces the light theme with a pure black dark theme. |

---

## Monet Launcher (com.klevico.monet)

<img src="https://publicmetadata.co.uk/com.klevico.monet" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.1.8 | 1.1.10 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="monet-launcher-increase-displayed-cards-limit"></a>[**Increase displayed cards limit**](patches/src/main/kotlin/app/morphe/patches/monet/layout/cards/IncreaseCardLimitPatch.kt) | Raises the maximum number of cards in media rows from 20 to 100. |
| <a id="monet-launcher-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/monet/misc/premium/UnlockPremiumPatch.kt) | Unlocks Monet Premium. |

---

## Moon+ Reader (com.flyersoft.moonreader)

<img src="https://publicmetadata.co.uk/com.flyersoft.moonreader" width="48" height="48" align="top" alt="">

**Supported versions:**

| 10.8 | 🧪&nbsp;11.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="moon-reader-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/moonreader/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics from collecting usage data and the Google Mobile Ads SDK from starting at launch. |
| <a id="moon-reader-fix-transparent-menu-bars"></a>[**Fix transparent menu bars**](patches/src/main/kotlin/app/morphe/patches/moonreader/misc/menubars/FixTransparentMenuBarsPatch.kt) | Keeps the menu bars and their icons visible when you return to an open book after Android ended the app in the background. |
| <a id="moon-reader-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/moonreader/ads/HideAdsPatch.kt) | Hides full-screen ads and the Remove ads button in the side menu. |
| <a id="moon-reader-unlock-pro"></a>[**Unlock pro**](patches/src/main/kotlin/app/morphe/patches/moonreader/misc/premium/UnlockProPatch.kt) | Unlocks Pro features, including PDF annotations and form filling, WebDAV and FTP sync, text-to-speech controls, the home screen widget and extra toolbar and shelf options. The home screen widget needs version 10.8 and is not available on a mount install. |

---

## Motu (com.rabpaulo.motu)

<img src="https://publicmetadata.co.uk/com.rabpaulo.motu" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.3.6 | 1.3.13 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="motu-unlock-gold"></a>[**Unlock Gold**](patches/src/main/kotlin/app/morphe/patches/motu/misc/premium/UnlockGoldPatch.kt) | Unlocks Motu Gold, including unlimited alerts, quick replies, calendar, fonts and shapes. Disables OTA updates. |

---

## MovieBox (com.community.oneroom)

<img src="https://publicmetadata.co.uk/com.community.oneroom" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.0.03.1020.03 |
| :---: |

| Patch | Details |
|---|---|
| <a id="moviebox-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="moviebox-choose-subtitle-search-languages"></a>[**Choose subtitle search languages**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/subtitles/ChooseSubtitleSearchLanguagesPatch.kt) | Adds Persian to the player's subtitle search. You can hide the other languages in hxreborn patches. |
| <a id="moviebox-copy-debug-info"></a>[**Copy debug info**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/debuginfo/CopyDebugInfoPatch.kt) | Adds a Debug info button to the player's top bar and, with Save downloads to phone, a Copy debug info row to Save to phone in Downloads. The report copies app, device and network details plus the source and server of each stream and download quality, leaves out IP addresses and opens the share sheet. |
| <a id="moviebox-default-subtitle-language"></a>[**Default subtitle language**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/subtitles/DefaultSubtitleLanguagePatch.kt) | Adds a subtitle language to choose in hxreborn patches, or Off. New videos start with it, and with English when a video lacks it. |
| <a id="moviebox-disable-update-prompts"></a>[**Disable update prompts**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/update/DisableUpdatePromptsPatch.kt) | Removes update prompts and forced updates. |
| <a id="moviebox-hide-buzzbox"></a>[**Hide BuzzBox**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/buzzbox/HideBuzzBoxPatch.kt) | Removes the BuzzBox tabs from the bottom navigation bar and the home screen. |
| <a id="moviebox-hide-home-categories-and-rows"></a>[**Hide Home categories and rows**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/homeitems/HideHomeItemsPatch.kt) | Hides the Home categories, Home rows and the ShortTV and NovelHub tabs you pick in the patches menu. |
| <a id="moviebox-hide-midnight-tab"></a>[**Hide Midnight tab**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/midnight/HideMidnightTabPatch.kt) | Removes the Midnight 18+ tab from the home screen. |
| <a id="moviebox-hide-permanent-notification"></a>[**Hide permanent notification**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/permanentnotification/HidePermanentNotificationPatch.kt) | Hides the permanent notification. |
| <a id="moviebox-open-subtitle-files"></a>[**Open subtitle files**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/subtitles/OpenSubtitleFilesPatch.kt) | Adds Open .srt file below the player's subtitle list. It loads a subtitle file from the phone, and MovieBox keeps it for that video. |
| <a id="moviebox-portrait-quality-menu"></a>[**Portrait quality menu**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/quality/PortraitQualityMenuPatch.kt) | Adds a button to the portrait player that opens the quality list of the fullscreen player. |
| <a id="moviebox-reduce-background-activity"></a>[**Reduce background activity**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/background/ReduceBackgroundActivityPatch.kt) | Stops the push poller, the network report and the notification refresh service from waking MovieBox in the background. Downloads keep running. |
| <a id="moviebox-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/moviebox/ads/RemoveAdsPatch.kt) | Removes ads. |
| <a id="moviebox-save-downloads-to-phone"></a>[**Save downloads to phone**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/downloads/SaveDownloadsPatch.kt) | Adds Save to phone to Downloads. It copies finished movies and episodes to Movies/MovieBox or a folder you pick, where any video player can open them. |
| <a id="moviebox-spoof-idle-data-sharing"></a>[**Spoof idle data sharing**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/idledata/SpoofIdleDataSharingPatch.kt) | Tells MovieBox servers that Idle Data Sharing is on while the proxy service behind it never loads, so no one else's traffic goes through your connection. |
| <a id="moviebox-sync-subtitles-by-line"></a>[**Sync subtitles by line**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/subtitles/SyncSubtitlesByLinePatch.kt) | Adds Pick the line you hear to Subtitle Delay in the player. It lists the subtitle lines, and tapping the one being spoken sets the delay while the video keeps playing. |
| <a id="moviebox-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/moviebox/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium, unlimited playback time, unlimited downloads, every resolution and the Laboratory menu, and removes membership offers. Adds settings for how many videos download at once and how fast each one loads. |

---

## MovieBox TV (com.community.mbox.tv)

<img src="https://publicmetadata.co.uk/com.community.mbox.tv" width="48" height="48" align="top" alt="">

**Supported versions:**

| [1.2.5.1228.03](https://apk.aoneroom.com/apk/moviebox/release/1.2.5.1228/50040024/com.community.mbox.tv-release-1.2.5.1228-of-50040024.apk "Download stock APK") | [1.2.4.1214.03](https://apk.aoneroom.com/apk/moviebox/release/1.2.4.1214/50040023/com.community.mbox.tv-release-1.2.4.1214-of-50040023.apk "Download stock APK") |
| :---: | :---: |

Always verify the downloaded APK's SHA-256 against a trusted checksum before patching.

| Patch | Details |
|---|---|
| <a id="moviebox-tv-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="moviebox-tv-custom-skip-length"></a>[**Custom skip length**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/seek/CustomSkipLengthPatch.kt) | Adds skip lengths from 10 seconds to 10 minutes to the player's speed settings. |
| <a id="moviebox-tv-disable-update-prompts"></a>[**Disable update prompts**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/update/DisableUpdatePromptsPatch.kt) | Removes update prompts and forced updates. |
| <a id="moviebox-tv-download-videos"></a>[**Download videos**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/downloads/DownloadVideosPatch.kt) | Adds a Download button to the page of a movie or episode. It saves the chosen quality to Movies/MovieBox. |
| <a id="moviebox-tv-fix-empty-search-results"></a>[**Fix empty search results**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/search/FixEmptySearchResultsPatch.kt) | Finds movies and series that the search leaves out, such as titles with the word "classroom". |
| <a id="moviebox-tv-fix-quality-selection"></a>[**Fix quality selection**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/quality/FixQualitySelectionPatch.kt) | Makes the quality choices in the player switch the stream to 480p, 720p or 1080p, by remote or by touch. |
| <a id="moviebox-tv-fix-region-selection"></a>[**Fix region selection**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/region/FixRegionSelectionPatch.kt) | Makes a new Region setting show its titles without a restart, also on devices with a SIM card. |
| <a id="moviebox-tv-prefer-highest-resolution"></a>[**Prefer highest resolution**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/quality/PreferHighestResolutionPatch.kt) | Starts videos at the highest available quality until you pick one in the player. |
| <a id="moviebox-tv-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/ads/RemoveAdsPatch.kt) | Removes ads. |
| <a id="moviebox-tv-search-with-system-keyboard"></a>[**Search with system keyboard**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/search/SystemKeyboardSearchPatch.kt) | Opens the device's keyboard when you press OK on the search box. The on-screen letters still work. |
| <a id="moviebox-tv-skip-sign-in-prompt"></a>[**Skip sign-in prompt**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/signin/SkipSignInPromptPatch.kt) | Opens Settings without the sign-in window. The Log in button still opens it. |
| <a id="moviebox-tv-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/movieboxtv/misc/premium/UnlockPremiumPatch.kt) | Unlocks full-length playback and VIP titles, and removes region blocks and the Premium button, card and promo banner on Home. |

---

## MuscleWiki (com.musclewiki.macro)

<img src="https://publicmetadata.co.uk/com.musclewiki.macro" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.2.9 | 3.3.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="musclewiki-clone-app"></a>[**Clone app**](patches/src/main/kotlin/app/morphe/patches/musclewiki/misc/clone/CloneAppPatch.kt) | Installs MuscleWiki as a separate app alongside the original, with its own account and settings. Each copy needs a different clone number.<br><sub>Options: Package name, App name</sub> |
| <a id="musclewiki-clone-routines"></a>[**Clone routines**](patches/src/main/kotlin/app/morphe/patches/musclewiki/misc/clone/CloneRoutinesPatch.kt) | Add Duplicate to the routine list and routine detail menus. |
| <a id="musclewiki-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="musclewiki-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/musclewiki/misc/premium/UnlockPremiumPatch.kt) | Unlocks MuscleWiki Premium and removes ads. Requires a signed-in account. |

---

## Music Cutter (com.fragileheart.musiccutter)

<img src="https://publicmetadata.co.uk/com.fragileheart.musiccutter" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.7.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="music-cutter-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="music-cutter-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Musicolet (in.krosbits.musicolet)

<img src="https://publicmetadata.co.uk/in.krosbits.musicolet" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.14.1 build540 |
| :---: |

| Patch | Details |
|---|---|
| <a id="musicolet-hide-queues-tab"></a>[**Hide Queues tab**](patches/src/main/kotlin/app/morphe/patches/musicolet/layout/navigation/HideQueuesTabPatch.kt) | Lets you turn off the Queues tab in the app's Arrange tabs setting. You can still open queues from the widget and notification. |
| <a id="musicolet-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/musicolet/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro features. |

---

## Musixmatch (com.musixmatch.android.lyrify)

<img src="https://publicmetadata.co.uk/com.musixmatch.android.lyrify" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.5.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="musixmatch-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/musixmatch/misc/premium/UnlockPremiumPatch.kt) | Unlocks offline lyrics, animated backgrounds and Android Auto lyrics. |

---

## Muviz Widgets (com.sparkine.widgets)

<img src="https://publicmetadata.co.uk/com.sparkine.widgets" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.1.7.0 | 1.1.8.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="muviz-widgets-fix-clock"></a>[**Fix clock**](patches/src/main/kotlin/app/morphe/patches/muvizwidgets/misc/clock/FixClockPatch.kt) | Keeps clock widgets on time after the phone restarts or Android stops the app. |
| <a id="muviz-widgets-fix-weather"></a>[**Fix weather**](patches/src/main/kotlin/app/morphe/patches/muvizwidgets/misc/weather/FixWeatherPatch.kt) | Loads weather and finds the current city in the weather widgets. Fetches weather from Open-Meteo and the current city from BigDataCloud. |
| <a id="muviz-widgets-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/muvizwidgets/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro widgets and styles and removes ads. |

---

## My APK (com.andatsoft.myapk.fwa)

<img src="https://publicmetadata.co.uk/com.andatsoft.myapk.fwa" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.1.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="my-apk-remove-rate-prompt"></a>[**Remove rate prompt**](patches/src/main/kotlin/app/morphe/patches/myapk/misc/rating/RemoveRatePromptPatch.kt) | Removes the rate prompt that opens on its own after a few app starts. |
| <a id="my-apk-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/myapk/premium/UnlockPremiumPatch.kt) | Unlocks premium and removes ads. |

---

## Mydealz (com.tippingcanoe.mydealz)

<img src="https://publicmetadata.co.uk/com.tippingcanoe.mydealz" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.22.05 | 8.23.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="mydealz-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="mydealz-compact-deal-cards"></a>**Compact deal cards** | Shrinks deal cards and their loading placeholders to a density you pick in the patches menu. |
| <a id="mydealz-disable-analytics"></a>**Disable analytics** | Stops usage, crash and engagement reports. |
| <a id="mydealz-disable-browsing-history"></a>**Disable browsing history** | Stops visited, shared and seen deals from being recorded on your account. |
| <a id="mydealz-disable-tracking-vendor-startup"></a>**Disable tracking vendor startup** | Stops the Vungle, Adjust and Facebook Audience Network startup providers and Google's background event upload jobs from running. |
| <a id="mydealz-disable-tracking-vendors"></a>**Disable tracking vendors** | Blocks optional tracking vendors and SDKs, keeps their privacy switches off and withholds the advertising ID. |
| <a id="mydealz-enable-debug-menu"></a>**Enable debug menu** | Shows the hidden developer menu in the main screen. |
| <a id="mydealz-exact-times"></a>**Exact times** | Shows the date and time on deals, discussions and comments instead of how long ago they were posted. |
| <a id="mydealz-filter-deals"></a>**Filter deals** | Hides deals by keyword, store, member, category, price, temperature, expiry or in-store availability, using rules you set in the patches menu. |
| <a id="mydealz-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="mydealz-hide-club-popups"></a>**Hide Club popups** | Removes the Club points popups after voting and the visit challenge popup on the home screen. |
| <a id="mydealz-hide-deal-page-prompts"></a>**Hide deal page prompts** | Removes the Never miss a deal alert suggestions and the vote prompt from deal pages. |
| <a id="mydealz-hide-deal-suggestions"></a>**Hide deal suggestions** | Removes the You may also like section from deal pages. |
| <a id="mydealz-keep-event-icon"></a>**Keep event icon** | Keeps the selected event icon after the event ends. |
| <a id="mydealz-local-keyword-alerts"></a>**Local keyword alerts** | Keeps keyword alerts on the device and notifies you about new matching deals. Add and manage them from the main screen menu. Requires a standard install. |
| <a id="mydealz-mark-alerts-read-on-open"></a>**Mark alerts read on open** | Marks the Alerts list as read each time you open it, as its Mark all as read button does. |
| <a id="mydealz-material-3-loading-indicator"></a>**Material 3 loading indicator** | Shows morphing Material 3 Expressive shapes while pages and lists load. |
| <a id="mydealz-material-3-switches"></a>**Material 3 switches** | Styles in-app switches as Material 3 switches. |
| <a id="mydealz-material-you-accent"></a>**Material You accent** | Adds an accent colour setting to use your system palette on Android 12 and later. |
| <a id="mydealz-open-deal-links-directly"></a>**Open deal links directly** | Opens the store page without the deal redirect and drops affiliate tags. |
| <a id="mydealz-randomize-hardware-id"></a>**Randomize hardware ID** | Replaces the device-derived Pepper ID with one random ID per app installation. |
| <a id="mydealz-remove-ads"></a>**Remove ads** | Removes ad placements and sponsored deals. |
| <a id="mydealz-remove-deal-link-identifiers"></a>**Remove deal link identifiers** | Removes user and device identifiers from deal links and shares deals as plain page links. |
| <a id="mydealz-show-event-icons"></a>**Show event icons** | Shows event icons in the app icon picker. |
| <a id="mydealz-show-price-with-shipping"></a>**Show price with shipping** | Adds the total with shipping next to a deal's shipping cost. |
| <a id="mydealz-skip-consent-screen"></a>**Skip consent screen** | Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, because the app turns on several optional vendors when the screen is skipped. |
| <a id="mydealz-start-on-alerts-tab"></a>**Start on Alerts tab** | Opens the Alerts tab instead of Home when you start the app from the launcher. Links and notifications open their own screen. |
| <a id="mydealz-unlock-tier-icons"></a>**Unlock tier icons** | Unlocks membership tier icons in the app icon picker. |

---

## MyMoveset (com.soulbreakers.mymoveset)

<img src="https://publicmetadata.co.uk/com.soulbreakers.mymoveset" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.5.0 | 2.0.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="mymoveset-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/mymoveset/misc/tracking/DisableTrackingPatch.kt) | Stops the install identifier from reaching Expo and usage events from reaching Google. Disables OTA updates. |
| <a id="mymoveset-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/mymoveset/misc/premium/UnlockPremiumPatch.kt) | Unlocks unlimited move views, goals and move cards, manual sync, earlier library updates and card customization. Disables OTA updates. |

---

## MyScript Math (com.myscript.math)

<img src="https://publicmetadata.co.uk/com.myscript.math" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.0.2 | 2.0.3 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="myscript-math-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/myscriptmath/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Firebase Sessions and Survicate surveys from collecting usage data. |
| <a id="myscript-math-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/myscriptmath/misc/premium/UnlockPremiumPatch.kt) | Unlocks all features after the free trial ends. |

---

## MyScript Notes (com.myscript.nebo)

<img src="https://publicmetadata.co.uk/com.myscript.nebo" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.4.10 | 7.5.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="myscript-notes-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/myscriptnotes/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Firebase Sessions and Survicate surveys from collecting usage data. |
| <a id="myscript-notes-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/myscriptnotes/misc/premium/UnlockPremiumPatch.kt) | Unlocks unlimited notes and pages, text conversion, shape and scratch-out gestures, PDF import and AI tools. |

---

## Nara Baby (com.naraorganics.nara)

<img src="https://publicmetadata.co.uk/com.naraorganics.nara" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.9.0 | 2.10.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="nara-baby-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/narababy/misc/tracking/DisableTrackingPatch.kt) | Stops Google Analytics, Crashlytics, Facebook App Events, Kochava and Klaviyo from collecting usage data. |
| <a id="nara-baby-remove-forced-update"></a>[**Remove forced update**](patches/src/main/kotlin/app/morphe/patches/narababy/misc/update/RemoveForcedUpdatePatch.kt) | Removes the update screen that blocks the app when a newer build is published. |
| <a id="nara-baby-remove-rating-prompts"></a>[**Remove rating prompts**](patches/src/main/kotlin/app/morphe/patches/narababy/misc/rate/RemoveRatingPromptsPatch.kt) | Removes the prompts asking for a rating. |
| <a id="nara-baby-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/narababy/misc/premium/UnlockPremiumPatch.kt) | Unlocks Nara Lifetime for every family the account belongs to. |

---

## NEETprep (com.lernr.app)

<img src="https://publicmetadata.co.uk/com.lernr.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 15.0.93 |
| :---: |

| Patch | Details |
|---|---|
| <a id="neetprep-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/neetprep/misc/tracking/DisableTrackingPatch.kt) | Stops Sentry, Microsoft Clarity, CleverTap, Firebase Analytics and Crashlytics from collecting usage data, screenshots and crash reports. |
| <a id="neetprep-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="neetprep-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/neetprep/misc/premium/UnlockPremiumPatch.kt) | Unlocks question and test explanations, Ask AI and attempt deletion. |

---

## NEETprep Essential (com.gooded.essential)

<img src="https://publicmetadata.co.uk/com.gooded.essential" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.2.95 |
| :---: |

| Patch | Details |
|---|---|
| <a id="neetprep-essential-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="neetprep-essential-remove-screenshot-restriction"></a>[**Remove screenshot restriction**](patches/src/main/kotlin/app/morphe/patches/neetprepessential/misc/screenshot/RemoveScreenshotRestrictionPatch.kt) | Allows screenshots and screen recording on every screen. |
| <a id="neetprep-essential-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/neetprepessential/misc/premium/UnlockPremiumPatch.kt) | Unlocks all chapters, practice sets, flashcards, hardest questions, mock tests and PYQ Marked NCERT questions. |

---

## Network Analyzer (net.techet.netanalyzerlite.an)

<img src="https://publicmetadata.co.uk/net.techet.netanalyzerlite.an" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="network-analyzer-bonjour-browser"></a>[**Bonjour browser**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/bonjour/BonjourBrowserPatch.kt) | Lists the Bonjour services announced on the Wi-Fi network, grouped by type, with each service's host, address, port and TXT records. |
| <a id="network-analyzer-common-ports-list"></a>[**Common ports list**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/commonports/CommonPortsPatch.kt) | Adds an editor for the ports the Common port scan checks. |
| <a id="network-analyzer-custom-device-names"></a>[**Custom device names**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/devicenames/CustomDeviceNamesPatch.kt) | Adds custom names for Wi-Fi networks and LAN devices, shown in the Wi-Fi and LAN lists. |
| <a id="network-analyzer-export-results"></a>[**Export results**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/export/ExportResultsPatch.kt) | Adds an export menu to Ping, Traceroute, Port Scan, DNS, Whois, LAN Scan, Wi-Fi Signal and Information, with plain text and CSV output. |
| <a id="network-analyzer-external-ip-details"></a>[**External IP details**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/externalip/ExternalIpDetailsPatch.kt) | Adds a Details button to the External IP rows that shows the address's hostname, network operator and location. |
| <a id="network-analyzer-host-details"></a>[**Host details**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/hostdetails/HostDetailsPatch.kt) | Adds a details page for each ping reply and traceroute hop with its address, hostname, round-trip times, TTL, AS and location. |
| <a id="network-analyzer-lan-device-details"></a>[**LAN device details**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/lan/LanDeviceDetailsPatch.kt) | Adds a details page for each device in the LAN scan with its names, Wake on LAN, Bonjour and UPnP services and web interface. |
| <a id="network-analyzer-lan-scan-history"></a>[**LAN scan history**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/lanhistory/LanScanHistoryPatch.kt) | Saves each finished LAN scan and its devices, lets you star, delete or clear saved scans, and scans a custom IP range. |
| <a id="network-analyzer-ping-statistics"></a>[**Ping statistics**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/pingstatistics/PingStatisticsPatch.kt) | Adds a bar chart of the current or last ping's round-trip times with min, median, max and lost packets. |
| <a id="network-analyzer-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/ads/RemoveAdsPatch.kt) | Removes the banner ads, the ad consent prompt and the Pro upgrade prompts. |
| <a id="network-analyzer-settings"></a>[**Settings**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/settings/SettingsPatch.kt) | Adds a Settings screen with the theme, Wi-Fi scan frequency and 6 GHz scan options. |
| <a id="network-analyzer-speed-test"></a>[**Speed test**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/speedtest/SpeedTestPatch.kt) | Adds an internet speed test with download and upload charts and a test history. |
| <a id="network-analyzer-tool-options"></a>[**Tool options**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/tooloptions/ToolOptionsPatch.kt) | Adds ping protocol, TCP ping, probe delay, payload size, don't fragment and audible ping, traceroute and port scan delays, whois and RDAP servers, and DNS flags. |
| <a id="network-analyzer-tools-history"></a>[**Tools history**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/toolshistory/ToolsHistoryPatch.kt) | Lists the hosts queried in Tools with their last options, and lets you star or delete them. Tapping an entry opens it in Tools. |
| <a id="network-analyzer-upnp-browser"></a>[**UPnP browser**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/upnp/UpnpBrowserPatch.kt) | Lists the UPnP devices on the Wi-Fi network with their model, manufacturer, embedded devices and services. |
| <a id="network-analyzer-visual-traceroute"></a>[**Visual traceroute**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/visualtraceroute/VisualTraceroutePatch.kt) | Shows the hops of the current or last traceroute on an OpenStreetMap map. Map tiles load from tile.openstreetmap.org. |
| <a id="network-analyzer-wi-fi-channel-usage"></a>[**Wi-Fi channel usage**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/channelusage/ChannelUsagePatch.kt) | Adds a chart of how busy each Wi-Fi channel is, stacking the networks that share it. |
| <a id="network-analyzer-wi-fi-network-details"></a>[**Wi-Fi network details**](patches/src/main/kotlin/app/morphe/patches/netanalyzer/misc/wifidetails/WifiDetailsPatch.kt) | Adds a details page for each network in the Signal list with its channel range, utilization, beamforming support, maximum speed and modulation. |

---

## Network Manager (com.eakteam.networkmanager.pro)

<img src="https://publicmetadata.co.uk/com.eakteam.networkmanager.pro" width="48" height="48" align="top" alt="">

**Supported versions:**

| 32.0.1-PRO |
| :---: |

| Patch | Details |
|---|---|
| <a id="network-manager-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/networkmanager/misc/ads/RemoveAdsPatch.kt) | Removes ads and the ad consent form. |
| <a id="network-manager-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/networkmanager/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium tools such as Network Change Tracer, Bonjour scanner and backup. Tools the app downloads from Play, such as Nmap and the VPN clients, can't download on a standard install. |

---

## NetworkFlow (com.evozi.network)

<img src="https://publicmetadata.co.uk/com.evozi.network" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.1.0 | 3.2.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="networkflow-unlock-pro"></a>[**Unlock pro**](patches/src/main/kotlin/app/morphe/patches/networkflow/misc/premium/UnlockProPatch.kt) | Unlocks the full app ranking, all usage periods and date ranges, the Total Speed notification layout, colourful Home cards and unlimited data plans. Removes ads. Requires an arm64 device. |

---

## Nextdoor (com.nextdoor)

<img src="https://publicmetadata.co.uk/com.nextdoor" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.41.7 | 5.42.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="nextdoor-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/nextdoor/misc/tracking/DisableTrackingPatch.kt) | Stops Sentry error reporting and session replay, Datadog logs and traces, Firebase Analytics and Mapbox telemetry from collecting usage data. |
| <a id="nextdoor-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="nextdoor-open-feed-on-recent"></a>[**Open feed on Recent**](patches/src/main/kotlin/app/morphe/patches/nextdoor/feed/OpenFeedOnRecentPatch.kt) | Opens the main feed on Recent. You can still pick another feed under Filter by. |
| <a id="nextdoor-remove-sponsored-posts"></a>[**Remove sponsored posts**](patches/src/main/kotlin/app/morphe/patches/nextdoor/ads/RemoveSponsoredPostsPatch.kt) | Removes sponsored posts from the feed, ads from post comments, and For Sale ads from listings and search results. |
| <a id="nextdoor-sanitize-sharing-links"></a>[**Sanitize sharing links**](patches/src/main/kotlin/app/morphe/patches/nextdoor/misc/sharing/SanitizeSharingLinksPatch.kt) | Removes utm parameters, your account ID and the share ID from post and alert links. |

---

## Notein (com.orion.notein.global)

<img src="https://publicmetadata.co.uk/com.orion.notein.global" width="48" height="48" align="top" alt="">

**Supported versions:**

| v2.1.80.0 | v2.1.107.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="notein-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Google Drive sync works only with this patch. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="notein-raise-pen-and-color-limits"></a>[**Raise pen and color limits**](patches/src/main/kotlin/app/morphe/patches/notein/misc/limits/RaiseFavoriteLimitsPatch.kt) | Raises the favorite pen limit from 20 to 100 and the custom paper color limit from 10 to 50. |
| <a id="notein-remove-google-play-services-prompt"></a>[**Remove Google Play services prompt**](patches/src/main/kotlin/app/morphe/patches/notein/misc/gms/RemoveGooglePlayServicesPromptPatch.kt) | Removes the prompt to enable or update Google Play services. |
| <a id="notein-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/notein/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro features and removes the notebook limit. AI is not included. |

---

## Notesnook (com.streetwriters.notesnook)

<img src="https://publicmetadata.co.uk/com.streetwriters.notesnook" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.4.17 | 3.4.18 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="notesnook-material-you-theme"></a>[**Material You theme**](patches/src/main/kotlin/app/morphe/patches/notesnook/theme/MaterialYouThemePatch.kt) | Applies the system accent colours to the default light and dark themes. Colours refresh when the app restarts, and start from the second launch. Requires Android 12 or later. |
| <a id="notesnook-unlock-pro"></a>[**Unlock pro**](patches/src/main/kotlin/app/morphe/patches/notesnook/misc/premium/UnlockProPatch.kt) | Unlocks task lists, callouts, app lock, and the notebook, tag, colour and reminder limits. Requires a signed-in account. The server still enforces storage, attachment size, monographs and SMS 2FA. |

---

## OK (ru.ok.android)

<img src="https://publicmetadata.co.uk/ru.ok.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 26.10.15 | 26.12.17 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="ok-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/okru/ads/RemoveAdsPatch.kt) | Removes sponsored posts, video and clip ads, and ads in messages, notifications, discussions, games, music and Dzen. |

---

## OldRoll (com.accordion.analogcam)

<img src="https://publicmetadata.co.uk/com.accordion.analogcam" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.9.0 | 7.0.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="oldroll-unlock-vip"></a>[**Unlock VIP**](patches/src/main/kotlin/app/morphe/patches/oldroll/misc/premium/UnlockVipPatch.kt) | Unlocks VIP cameras, filters and editing features, and removes ads. |

---

## one sec (wtf.riedel.onesec)

<img src="https://publicmetadata.co.uk/wtf.riedel.onesec" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.1.0 | 3.2.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="one-sec-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/onesec/misc/premium/UnlockProPatch.kt) | Unlocks Pro features, including blocking more than one app. |

---

## One4Home Launcher (com.one4studio.one4home)

<img src="https://publicmetadata.co.uk/com.one4studio.one4home" width="48" height="48" align="top" alt="">

**Supported versions:**

| 0.5.359 | 0.5.371 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="one4home-launcher-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/one4home/misc/premium/UnlockPremiumPatch.kt) | Unlocks One4Home Pro and the collector Pals. |

---

## Opal (com.withopal.opal)

<img src="https://publicmetadata.co.uk/com.withopal.opal" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.22.0 | 4.25.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="opal-skip-sign-in"></a>[**Skip sign-in**](patches/src/main/kotlin/app/morphe/patches/opal/misc/signin/SkipSignInPatch.kt) | Skips sign-in and runs Opal without an account. Features that need the Opal server are unavailable. |
| <a id="opal-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/opal/misc/premium/UnlockPremiumPatch.kt) | Unlocks Opal Pro. |

---

## Oto Music (com.piyush.music)

<img src="https://publicmetadata.co.uk/com.piyush.music" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.1.8 |
| :---: |

| Patch | Details |
|---|---|
| <a id="oto-music-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/otomusic/misc/premium/UnlockPremiumPatch.kt) | Unlocks Oto Music+ features and disables the signature checks that close the app and lower AutoEq gain. |

---

## Outlook (com.microsoft.office.outlook)

<img src="https://publicmetadata.co.uk/com.microsoft.office.outlook" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.2649.2 | 5.2649.3 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="outlook-add-custom-themes"></a>[**Add custom themes**](patches/src/main/kotlin/app/morphe/patches/outlook/misc/theme/CustomThemesPatch.kt) | Adds Custom color and Custom picture to Outlook's theme picker. Pick any color on a color wheel or any photo from the gallery. |
| <a id="outlook-add-unread-shortcut"></a>[**Add unread shortcut**](patches/src/main/kotlin/app/morphe/patches/outlook/misc/shortcut/AddUnreadShortcutPatch.kt) | Adds an Unread shortcut to the Outlook icon that opens unread mail from every account. |
| <a id="outlook-fix-sign-in"></a>[**Fix sign-in**](patches/src/main/kotlin/app/morphe/patches/outlook/misc/fix/signin/FixSignInPatch.kt) | Fixes signing in with Microsoft accounts. |
| <a id="outlook-floating-navigation-bar"></a>[**Floating navigation bar**](patches/src/main/kotlin/app/morphe/patches/outlook/layout/navigationbar/FloatingNavigationBarPatch.kt) | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="outlook-gmscore-support"></a>[**GmsCore support**](patches/src/main/kotlin/app/morphe/patches/outlook/misc/gms/GmsCoreSupportPatch.kt) | Signs in to Google accounts through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="outlook-hide-copilot"></a>[**Hide Copilot**](patches/src/main/kotlin/app/morphe/patches/outlook/misc/copilot/HideCopilotPatch.kt) | Hides Copilot chat, summaries, scheduling and writing help on all accounts, regardless of the Copilot setting in Outlook. |
| <a id="outlook-hide-navigation-buttons"></a>[**Hide navigation buttons**](patches/src/main/kotlin/app/morphe/patches/outlook/layout/navigation/HideNavigationButtonsPatch.kt) | Hides Calendar, Apps or the whole bottom bar. Choose which in the patches menu. |
| <a id="outlook-improve-email-printing"></a>[**Improve email printing**](patches/src/main/kotlin/app/morphe/patches/outlook/mail/printing/ImproveEmailPrintingPatch.kt) | Moves Print to the top of an email's three-dot menu and prints across the full page, with dark text in dark mode too. |
| <a id="outlook-keep-messages-unread"></a>[**Keep messages unread**](patches/src/main/kotlin/app/morphe/patches/outlook/mail/unread/KeepMessagesUnreadPatch.kt) | Leaves messages unread after opening them, or flagging or moving them from the reading pane. |
| <a id="outlook-keep-notifications-dismissed"></a>[**Keep notifications dismissed**](patches/src/main/kotlin/app/morphe/patches/outlook/mail/notifications/KeepNotificationsDismissedPatch.kt) | Stops new mail notifications from coming back after you swipe them away. |
| <a id="outlook-material-3-loading-indicator"></a>[**Material 3 loading indicator**](patches/src/main/kotlin/app/morphe/patches/outlook/layout/loading/LoadingIndicatorPatch.kt) | Shows morphing Material 3 Expressive shapes in place of loading spinners and the pull to refresh ring. |
| <a id="outlook-move-action-buttons-to-top"></a>[**Move action buttons to top**](patches/src/main/kotlin/app/morphe/patches/outlook/layout/actionbar/MoveActionButtonsToTopPatch.kt) | Moves Delete, Archive and the other action buttons from the bottom to the top when reading or selecting emails. |
| <a id="outlook-open-email-templates"></a>[**Open email templates**](patches/src/main/kotlin/app/morphe/patches/outlook/misc/templates/OpenEmailTemplatesPatch.kt) | Opens .oft template attachments as new drafts without a Microsoft 365 subscription. |
| <a id="outlook-remove-inbox-ads"></a>[**Remove inbox ads**](patches/src/main/kotlin/app/morphe/patches/outlook/ads/RemoveInboxAdsPatch.kt) | Removes sponsored messages from Focused and Other, and Microsoft 365 offers from the inbox and Settings. |
| <a id="outlook-select-multiple-search-results"></a>[**Select multiple search results**](patches/src/main/kotlin/app/morphe/patches/outlook/search/bulkactions/SelectMultipleSearchResultsPatch.kt) | Long-press search results to select several, then mark, move or delete them together. Mail tab of search only. |
| <a id="outlook-summarize-messages-with-ai-byok"></a>[**Summarize messages with AI (BYOK)**](patches/src/main/kotlin/app/morphe/patches/outlook/mail/summarize/SummarizeMessagesPatch.kt) | Adds Summarize with AI to the three-dot menu of an open email and to the menus that appear when you select emails in the inbox. The panel summarizes one email, or several selected emails together, and answers follow-up questions with any OpenAI-compatible provider and your own API key. Set the provider, model, key and custom instructions in Outlook settings, hxreborn patches, AI summary. |
| <a id="outlook-unlock-dynamic-colors-theme"></a>[**Unlock Dynamic Colors theme**](patches/src/main/kotlin/app/morphe/patches/outlook/misc/theme/UnlockDynamicColorsThemePatch.kt) | Adds Dynamic Colors to Outlook's theme picker, with colors that follow the system wallpaper. Requires Android 14 or later. |

---

## OverPeak (com.rusergames.overpeak)

<img src="https://publicmetadata.co.uk/com.rusergames.overpeak" width="48" height="48" align="top" alt="">

**Supported versions:**

| 0.71 | 0.72 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="overpeak-faster-side-quest-progress"></a>[**Faster side quest progress**](patches/src/main/kotlin/app/morphe/patches/overpeak/misc/quests/FasterSideQuestProgressPatch.kt) | Each side quest fills at least 20% of the bar that unlocks the next story mission. Can be set to 35%, 50% or 100%.<br><sub>Options: Gain per side quest</sub> |
| <a id="overpeak-max-skills"></a>[**Max skills**](patches/src/main/kotlin/app/morphe/patches/overpeak/misc/skills/MaxSkillsPatch.kt) | Unlocks every skill at its highest level. |
| <a id="overpeak-play-offline"></a>[**Play offline**](patches/src/main/kotlin/app/morphe/patches/overpeak/misc/offline/PlayOfflinePatch.kt) | Starts and plays the game without an internet connection. |
| <a id="overpeak-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/overpeak/misc/ads/RemoveAdsPatch.kt) | Removes interstitial and rewarded ads and the ad blocker notice. Rewards that need an ad are granted at once. |
| <a id="overpeak-skip-cutscenes"></a>[**Skip cutscenes**](patches/src/main/kotlin/app/morphe/patches/overpeak/misc/cutscenes/SkipCutscenesPatch.kt) | Shows a Skip button during the first 5 seconds of each cutscene. |
| <a id="overpeak-skip-tutorials"></a>[**Skip tutorials**](patches/src/main/kotlin/app/morphe/patches/overpeak/misc/tutorials/SkipTutorialsPatch.kt) | Hides the tutorial pop-ups, such as Movement Tutorial. |
| <a id="overpeak-unlimited-credits"></a>[**Unlimited credits**](patches/src/main/kotlin/app/morphe/patches/overpeak/misc/credits/UnlimitedCreditsPatch.kt) | Sets credits to 999,999 and makes purchases free. |
| <a id="overpeak-unlimited-energy"></a>[**Unlimited energy**](patches/src/main/kotlin/app/morphe/patches/overpeak/misc/energy/UnlimitedEnergyPatch.kt) | Flight and every ability use no energy. |
| <a id="overpeak-unlimited-health"></a>[**Unlimited health**](patches/src/main/kotlin/app/morphe/patches/overpeak/misc/health/UnlimitedHealthPatch.kt) | Peak takes no damage. |
| <a id="overpeak-unlock-suits"></a>[**Unlock suits**](patches/src/main/kotlin/app/morphe/patches/overpeak/misc/suits/UnlockSuitsPatch.kt) | Unlocks every suit without spending credits. |

---

## Patreon (com.patreon.android)

<img src="https://publicmetadata.co.uk/com.patreon.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 126.49.0.14 | 126.51.0.15 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="patreon-disable-quips-and-autoplay"></a>[**Disable Quips and autoplay**](patches/src/main/kotlin/app/morphe/patches/patreon/layout/quips/DisableQuipsAndAutoplayPatch.kt) | Removes Quip cards and the Quip button, and stops feed videos from autoplaying or preloading. |
| <a id="patreon-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/patreon/misc/tracking/DisableTrackingPatch.kt) | Disables Amplitude, AppsFlyer, Sentry, Sift and Mux data collection. |
| <a id="patreon-hide-home-tab"></a>[**Hide Home tab**](patches/src/main/kotlin/app/morphe/patches/patreon/layout/launcher/HideHomeTabPatch.kt) | Removes the Home tab and starts on Memberships. Accounts without memberships keep the tab. |
| <a id="patreon-hide-navigation-buttons"></a>[**Hide navigation buttons**](patches/src/main/kotlin/app/morphe/patches/patreon/layout/navigation/HideNavigationButtonsPatch.kt) | Removes chosen tabs from the bottom bar.<br><sub>Options: Hide Feed, Hide Library, Hide Quip, +2 more</sub> |
| <a id="patreon-hide-recommended-creators"></a>[**Hide recommended creators**](patches/src/main/kotlin/app/morphe/patches/patreon/layout/home/HideRecommendedCreatorsPatch.kt) | Limits Home and the posts under a post to creators you're a member of. |
| <a id="patreon-hide-search-suggestions"></a>[**Hide search suggestions**](patches/src/main/kotlin/app/morphe/patches/patreon/layout/search/HideSearchSuggestionsPatch.kt) | Removes suggested creators and topics from Explore. |
| <a id="patreon-hide-upgrade-promotions"></a>[**Hide upgrade promotions**](patches/src/main/kotlin/app/morphe/patches/patreon/layout/promotions/HideUpgradePromotionsPatch.kt) | Removes upgrade, rejoin and gift banners, upsell sheets, social proof and the in-feed survey. |
| <a id="patreon-remove-app-prompts"></a>[**Remove app prompts**](patches/src/main/kotlin/app/morphe/patches/patreon/misc/prompts/RemoveAppPromptsPatch.kt) | Removes the rating prompt and the in-app update prompt. |
| <a id="patreon-stop-automatic-playback"></a>[**Stop automatic playback**](patches/src/main/kotlin/app/morphe/patches/patreon/misc/playback/StopAutomaticPlaybackPatch.kt) | Opens posts without playing them and stops the next item from starting by itself. |

---

## PCAPdroid (com.emanuelef.remote_capture)

<img src="https://publicmetadata.co.uk/com.emanuelef.remote_capture" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.0.5 |
| :---: |

| Patch | Details |
|---|---|
| <a id="pcapdroid-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/pcapdroid/misc/premium/UnlockPremiumPatch.kt) | Unlocks the firewall, malware detection and Pcapng format. Hides paid feature and donation links. |

---

## PepPedia (org.peppedia.peppedia)

<img src="https://publicmetadata.co.uk/org.peppedia.peppedia" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.2.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="peppedia-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/peppedia/misc/tracking/DisableTrackingPatch.kt) | Stops PostHog and Google Analytics from collecting usage data. |
| <a id="peppedia-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/peppedia/misc/premium/UnlockPremiumPatch.kt) | Unlocks unlimited protocols and inventory, the active level chart, saved calculations and data export. The server still locks the audit log, AI insights, lab reports, Protocol Builder and progress photos. |

---

## Pepper (com.pepperdeals)

<img src="https://publicmetadata.co.uk/com.pepperdeals" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.22.05 | 8.23.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="pepper-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="pepper-compact-deal-cards"></a>**Compact deal cards** | Shrinks deal cards and their loading placeholders to a density you pick in the patches menu. |
| <a id="pepper-disable-analytics"></a>**Disable analytics** | Stops usage, crash and engagement reports. |
| <a id="pepper-disable-browsing-history"></a>**Disable browsing history** | Stops visited, shared and seen deals from being recorded on your account. |
| <a id="pepper-disable-tracking-vendor-startup"></a>**Disable tracking vendor startup** | Stops the Vungle, Adjust and Facebook Audience Network startup providers and Google's background event upload jobs from running. |
| <a id="pepper-disable-tracking-vendors"></a>**Disable tracking vendors** | Blocks optional tracking vendors and SDKs, keeps their privacy switches off and withholds the advertising ID. |
| <a id="pepper-enable-debug-menu"></a>**Enable debug menu** | Shows the hidden developer menu in the main screen. |
| <a id="pepper-exact-times"></a>**Exact times** | Shows the date and time on deals, discussions and comments instead of how long ago they were posted. |
| <a id="pepper-filter-deals"></a>**Filter deals** | Hides deals by keyword, store, member, category, price, temperature, expiry or in-store availability, using rules you set in the patches menu. |
| <a id="pepper-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="pepper-hide-club-popups"></a>**Hide Club popups** | Removes the Club points popups after voting and the visit challenge popup on the home screen. |
| <a id="pepper-hide-deal-page-prompts"></a>**Hide deal page prompts** | Removes the Never miss a deal alert suggestions and the vote prompt from deal pages. |
| <a id="pepper-hide-deal-suggestions"></a>**Hide deal suggestions** | Removes the You may also like section from deal pages. |
| <a id="pepper-keep-event-icon"></a>**Keep event icon** | Keeps the selected event icon after the event ends. |
| <a id="pepper-local-keyword-alerts"></a>**Local keyword alerts** | Keeps keyword alerts on the device and notifies you about new matching deals. Add and manage them from the main screen menu. Requires a standard install. |
| <a id="pepper-mark-alerts-read-on-open"></a>**Mark alerts read on open** | Marks the Alerts list as read each time you open it, as its Mark all as read button does. |
| <a id="pepper-material-3-loading-indicator"></a>**Material 3 loading indicator** | Shows morphing Material 3 Expressive shapes while pages and lists load. |
| <a id="pepper-material-3-switches"></a>**Material 3 switches** | Styles in-app switches as Material 3 switches. |
| <a id="pepper-material-you-accent"></a>**Material You accent** | Adds an accent colour setting to use your system palette on Android 12 and later. |
| <a id="pepper-open-deal-links-directly"></a>**Open deal links directly** | Opens the store page without the deal redirect and drops affiliate tags. |
| <a id="pepper-randomize-hardware-id"></a>**Randomize hardware ID** | Replaces the device-derived Pepper ID with one random ID per app installation. |
| <a id="pepper-remove-ads"></a>**Remove ads** | Removes ad placements and sponsored deals. |
| <a id="pepper-remove-deal-link-identifiers"></a>**Remove deal link identifiers** | Removes user and device identifiers from deal links and shares deals as plain page links. |
| <a id="pepper-show-event-icons"></a>**Show event icons** | Shows event icons in the app icon picker. |
| <a id="pepper-show-price-with-shipping"></a>**Show price with shipping** | Adds the total with shipping next to a deal's shipping cost. |
| <a id="pepper-skip-consent-screen"></a>**Skip consent screen** | Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, because the app turns on several optional vendors when the screen is skipped. |
| <a id="pepper-start-on-alerts-tab"></a>**Start on Alerts tab** | Opens the Alerts tab instead of Home when you start the app from the launcher. Links and notifications open their own screen. |
| <a id="pepper-unlock-tier-icons"></a>**Unlock tier icons** | Unlocks membership tier icons in the app icon picker. |

---

## Pepper NL (com.tippingcanoe.peppernl)

<img src="https://publicmetadata.co.uk/com.tippingcanoe.peppernl" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.22.05 | 8.23.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="pepper-nl-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="pepper-nl-compact-deal-cards"></a>**Compact deal cards** | Shrinks deal cards and their loading placeholders to a density you pick in the patches menu. |
| <a id="pepper-nl-disable-analytics"></a>**Disable analytics** | Stops usage, crash and engagement reports. |
| <a id="pepper-nl-disable-browsing-history"></a>**Disable browsing history** | Stops visited, shared and seen deals from being recorded on your account. |
| <a id="pepper-nl-disable-tracking-vendor-startup"></a>**Disable tracking vendor startup** | Stops the Vungle, Adjust and Facebook Audience Network startup providers and Google's background event upload jobs from running. |
| <a id="pepper-nl-disable-tracking-vendors"></a>**Disable tracking vendors** | Blocks optional tracking vendors and SDKs, keeps their privacy switches off and withholds the advertising ID. |
| <a id="pepper-nl-enable-debug-menu"></a>**Enable debug menu** | Shows the hidden developer menu in the main screen. |
| <a id="pepper-nl-exact-times"></a>**Exact times** | Shows the date and time on deals, discussions and comments instead of how long ago they were posted. |
| <a id="pepper-nl-filter-deals"></a>**Filter deals** | Hides deals by keyword, store, member, category, price, temperature, expiry or in-store availability, using rules you set in the patches menu. |
| <a id="pepper-nl-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="pepper-nl-hide-club-popups"></a>**Hide Club popups** | Removes the Club points popups after voting and the visit challenge popup on the home screen. |
| <a id="pepper-nl-hide-deal-page-prompts"></a>**Hide deal page prompts** | Removes the Never miss a deal alert suggestions and the vote prompt from deal pages. |
| <a id="pepper-nl-hide-deal-suggestions"></a>**Hide deal suggestions** | Removes the You may also like section from deal pages. |
| <a id="pepper-nl-keep-event-icon"></a>**Keep event icon** | Keeps the selected event icon after the event ends. |
| <a id="pepper-nl-local-keyword-alerts"></a>**Local keyword alerts** | Keeps keyword alerts on the device and notifies you about new matching deals. Add and manage them from the main screen menu. Requires a standard install. |
| <a id="pepper-nl-mark-alerts-read-on-open"></a>**Mark alerts read on open** | Marks the Alerts list as read each time you open it, as its Mark all as read button does. |
| <a id="pepper-nl-material-3-loading-indicator"></a>**Material 3 loading indicator** | Shows morphing Material 3 Expressive shapes while pages and lists load. |
| <a id="pepper-nl-material-3-switches"></a>**Material 3 switches** | Styles in-app switches as Material 3 switches. |
| <a id="pepper-nl-material-you-accent"></a>**Material You accent** | Adds an accent colour setting to use your system palette on Android 12 and later. |
| <a id="pepper-nl-open-deal-links-directly"></a>**Open deal links directly** | Opens the store page without the deal redirect and drops affiliate tags. |
| <a id="pepper-nl-randomize-hardware-id"></a>**Randomize hardware ID** | Replaces the device-derived Pepper ID with one random ID per app installation. |
| <a id="pepper-nl-remove-ads"></a>**Remove ads** | Removes ad placements and sponsored deals. |
| <a id="pepper-nl-remove-deal-link-identifiers"></a>**Remove deal link identifiers** | Removes user and device identifiers from deal links and shares deals as plain page links. |
| <a id="pepper-nl-show-event-icons"></a>**Show event icons** | Shows event icons in the app icon picker. |
| <a id="pepper-nl-show-price-with-shipping"></a>**Show price with shipping** | Adds the total with shipping next to a deal's shipping cost. |
| <a id="pepper-nl-skip-consent-screen"></a>**Skip consent screen** | Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, because the app turns on several optional vendors when the screen is skipped. |
| <a id="pepper-nl-start-on-alerts-tab"></a>**Start on Alerts tab** | Opens the Alerts tab instead of Home when you start the app from the launcher. Links and notifications open their own screen. |
| <a id="pepper-nl-unlock-tier-icons"></a>**Unlock tier icons** | Unlocks membership tier icons in the app icon picker. |

---

## Pepper PL (com.tippingcanoe.pepperpl)

<img src="https://publicmetadata.co.uk/com.tippingcanoe.pepperpl" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.22.05 | 8.23.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="pepper-pl-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="pepper-pl-compact-deal-cards"></a>**Compact deal cards** | Shrinks deal cards and their loading placeholders to a density you pick in the patches menu. |
| <a id="pepper-pl-disable-analytics"></a>**Disable analytics** | Stops usage, crash and engagement reports. |
| <a id="pepper-pl-disable-browsing-history"></a>**Disable browsing history** | Stops visited, shared and seen deals from being recorded on your account. |
| <a id="pepper-pl-disable-tracking-vendor-startup"></a>**Disable tracking vendor startup** | Stops the Vungle, Adjust and Facebook Audience Network startup providers and Google's background event upload jobs from running. |
| <a id="pepper-pl-disable-tracking-vendors"></a>**Disable tracking vendors** | Blocks optional tracking vendors and SDKs, keeps their privacy switches off and withholds the advertising ID. |
| <a id="pepper-pl-enable-debug-menu"></a>**Enable debug menu** | Shows the hidden developer menu in the main screen. |
| <a id="pepper-pl-exact-times"></a>**Exact times** | Shows the date and time on deals, discussions and comments instead of how long ago they were posted. |
| <a id="pepper-pl-filter-deals"></a>**Filter deals** | Hides deals by keyword, store, member, category, price, temperature, expiry or in-store availability, using rules you set in the patches menu. |
| <a id="pepper-pl-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="pepper-pl-hide-club-popups"></a>**Hide Club popups** | Removes the Club points popups after voting and the visit challenge popup on the home screen. |
| <a id="pepper-pl-hide-deal-page-prompts"></a>**Hide deal page prompts** | Removes the Never miss a deal alert suggestions and the vote prompt from deal pages. |
| <a id="pepper-pl-hide-deal-suggestions"></a>**Hide deal suggestions** | Removes the You may also like section from deal pages. |
| <a id="pepper-pl-keep-event-icon"></a>**Keep event icon** | Keeps the selected event icon after the event ends. |
| <a id="pepper-pl-local-keyword-alerts"></a>**Local keyword alerts** | Keeps keyword alerts on the device and notifies you about new matching deals. Add and manage them from the main screen menu. Requires a standard install. |
| <a id="pepper-pl-mark-alerts-read-on-open"></a>**Mark alerts read on open** | Marks the Alerts list as read each time you open it, as its Mark all as read button does. |
| <a id="pepper-pl-material-3-loading-indicator"></a>**Material 3 loading indicator** | Shows morphing Material 3 Expressive shapes while pages and lists load. |
| <a id="pepper-pl-material-3-switches"></a>**Material 3 switches** | Styles in-app switches as Material 3 switches. |
| <a id="pepper-pl-material-you-accent"></a>**Material You accent** | Adds an accent colour setting to use your system palette on Android 12 and later. |
| <a id="pepper-pl-open-deal-links-directly"></a>**Open deal links directly** | Opens the store page without the deal redirect and drops affiliate tags. |
| <a id="pepper-pl-randomize-hardware-id"></a>**Randomize hardware ID** | Replaces the device-derived Pepper ID with one random ID per app installation. |
| <a id="pepper-pl-remove-ads"></a>**Remove ads** | Removes ad placements and sponsored deals. |
| <a id="pepper-pl-remove-deal-link-identifiers"></a>**Remove deal link identifiers** | Removes user and device identifiers from deal links and shares deals as plain page links. |
| <a id="pepper-pl-show-event-icons"></a>**Show event icons** | Shows event icons in the app icon picker. |
| <a id="pepper-pl-show-price-with-shipping"></a>**Show price with shipping** | Adds the total with shipping next to a deal's shipping cost. |
| <a id="pepper-pl-skip-consent-screen"></a>**Skip consent screen** | Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, because the app turns on several optional vendors when the screen is skipped. |
| <a id="pepper-pl-start-on-alerts-tab"></a>**Start on Alerts tab** | Opens the Alerts tab instead of Home when you start the app from the launcher. Links and notifications open their own screen. |
| <a id="pepper-pl-unlock-tier-icons"></a>**Unlock tier icons** | Unlocks membership tier icons in the app icon picker. |

---

## Pepper SE (se.pepperdeals)

<img src="https://publicmetadata.co.uk/se.pepperdeals" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.22.05 | 8.23.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="pepper-se-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="pepper-se-compact-deal-cards"></a>**Compact deal cards** | Shrinks deal cards and their loading placeholders to a density you pick in the patches menu. |
| <a id="pepper-se-disable-analytics"></a>**Disable analytics** | Stops usage, crash and engagement reports. |
| <a id="pepper-se-disable-browsing-history"></a>**Disable browsing history** | Stops visited, shared and seen deals from being recorded on your account. |
| <a id="pepper-se-disable-tracking-vendor-startup"></a>**Disable tracking vendor startup** | Stops the Vungle, Adjust and Facebook Audience Network startup providers and Google's background event upload jobs from running. |
| <a id="pepper-se-disable-tracking-vendors"></a>**Disable tracking vendors** | Blocks optional tracking vendors and SDKs, keeps their privacy switches off and withholds the advertising ID. |
| <a id="pepper-se-enable-debug-menu"></a>**Enable debug menu** | Shows the hidden developer menu in the main screen. |
| <a id="pepper-se-exact-times"></a>**Exact times** | Shows the date and time on deals, discussions and comments instead of how long ago they were posted. |
| <a id="pepper-se-filter-deals"></a>**Filter deals** | Hides deals by keyword, store, member, category, price, temperature, expiry or in-store availability, using rules you set in the patches menu. |
| <a id="pepper-se-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="pepper-se-hide-club-popups"></a>**Hide Club popups** | Removes the Club points popups after voting and the visit challenge popup on the home screen. |
| <a id="pepper-se-hide-deal-page-prompts"></a>**Hide deal page prompts** | Removes the Never miss a deal alert suggestions and the vote prompt from deal pages. |
| <a id="pepper-se-hide-deal-suggestions"></a>**Hide deal suggestions** | Removes the You may also like section from deal pages. |
| <a id="pepper-se-keep-event-icon"></a>**Keep event icon** | Keeps the selected event icon after the event ends. |
| <a id="pepper-se-local-keyword-alerts"></a>**Local keyword alerts** | Keeps keyword alerts on the device and notifies you about new matching deals. Add and manage them from the main screen menu. Requires a standard install. |
| <a id="pepper-se-mark-alerts-read-on-open"></a>**Mark alerts read on open** | Marks the Alerts list as read each time you open it, as its Mark all as read button does. |
| <a id="pepper-se-material-3-loading-indicator"></a>**Material 3 loading indicator** | Shows morphing Material 3 Expressive shapes while pages and lists load. |
| <a id="pepper-se-material-3-switches"></a>**Material 3 switches** | Styles in-app switches as Material 3 switches. |
| <a id="pepper-se-material-you-accent"></a>**Material You accent** | Adds an accent colour setting to use your system palette on Android 12 and later. |
| <a id="pepper-se-open-deal-links-directly"></a>**Open deal links directly** | Opens the store page without the deal redirect and drops affiliate tags. |
| <a id="pepper-se-randomize-hardware-id"></a>**Randomize hardware ID** | Replaces the device-derived Pepper ID with one random ID per app installation. |
| <a id="pepper-se-remove-ads"></a>**Remove ads** | Removes ad placements and sponsored deals. |
| <a id="pepper-se-remove-deal-link-identifiers"></a>**Remove deal link identifiers** | Removes user and device identifiers from deal links and shares deals as plain page links. |
| <a id="pepper-se-show-event-icons"></a>**Show event icons** | Shows event icons in the app icon picker. |
| <a id="pepper-se-show-price-with-shipping"></a>**Show price with shipping** | Adds the total with shipping next to a deal's shipping cost. |
| <a id="pepper-se-skip-consent-screen"></a>**Skip consent screen** | Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, because the app turns on several optional vendors when the screen is skipped. |
| <a id="pepper-se-start-on-alerts-tab"></a>**Start on Alerts tab** | Opens the Alerts tab instead of Home when you start the app from the launcher. Links and notifications open their own screen. |
| <a id="pepper-se-unlock-tier-icons"></a>**Unlock tier icons** | Unlocks membership tier icons in the app icon picker. |

---

## Period Tracker and Calendar (com.lbrc.PeriodCalendar)

<img src="https://publicmetadata.co.uk/com.lbrc.PeriodCalendar" width="48" height="48" align="top" alt="">

**Supported versions:**

| 13.7.0 | 13.8.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="period-tracker-and-calendar-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/periodcalendar/misc/premium/UnlockPremiumPatch.kt) | Unlocks Premium and the cycle synchronization workbook. Removes ads. |

---

## Perplexity (ai.perplexity.app.android)

<img src="https://publicmetadata.co.uk/ai.perplexity.app.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.107.0 | 2.109.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="perplexity-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/perplexity/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="perplexity-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/perplexity/misc/tracking/DisableTrackingPatch.kt) | Stops usage events, crash reports and performance data from reaching Perplexity, Singular and Firebase. |
| <a id="perplexity-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="perplexity-hide-discover-button"></a>[**Hide Discover button**](patches/src/main/kotlin/app/morphe/patches/perplexity/layout/home/HideDiscoverButtonPatch.kt) | Hides the Discover button on the Home screen and turns off the swipe that opens the news page. Links and the widget still open it. |
| <a id="perplexity-hide-assistant-promotions"></a>[**Hide assistant promotions**](patches/src/main/kotlin/app/morphe/patches/perplexity/layout/home/HideAssistantPromotionsPatch.kt) | Hides the Perplexity Assistant banner and the assistant setup card from the Home screen. |
| <a id="perplexity-hide-search-mode-and-model-buttons"></a>[**Hide search mode and model buttons**](patches/src/main/kotlin/app/morphe/patches/perplexity/layout/composer/HideModeAndModelButtonsPatch.kt) | Hides the search mode switch and the model picker below the ask box. Keeps the plus, microphone, voice mode and Send buttons. |
| <a id="perplexity-hide-upgrade-promotions"></a>[**Hide upgrade promotions**](patches/src/main/kotlin/app/morphe/patches/perplexity/misc/upselling/HideUpgradePromotionsPatch.kt) | Hides the subscription offer after signing in, the Upgrade plan banner, home screen promotions and upgrade cards in answers. Plan limits still apply. |
| <a id="perplexity-hide-voice-buttons"></a>[**Hide voice buttons**](patches/src/main/kotlin/app/morphe/patches/perplexity/layout/composer/HideVoiceButtonsPatch.kt) | Hides the microphone and voice mode buttons in the ask box and the Home header. Keeps the plus, search mode, model and Send buttons. |

---

## Phonto (com.youthhr.phonto)

<img src="https://publicmetadata.co.uk/com.youthhr.phonto" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.7.145 |
| :---: |

| Patch | Details |
|---|---|
| <a id="phonto-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/phonto/ads/RemoveAdsPatch.kt) | Removes the banner, the full-screen ads and the ad consent form. |
| <a id="phonto-remove-rating-prompt"></a>[**Remove rating prompt**](patches/src/main/kotlin/app/morphe/patches/phonto/rating/RemoveRatingPromptPatch.kt) | Removes the Google Play rating sheet that appears after saving a picture. |

---

## Photo Editor Pro (photo.editor.photoeditor.photoeditorpro)

<img src="https://publicmetadata.co.uk/photo.editor.photoeditor.photoeditorpro" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.823.268 | 1.842.271 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="photo-editor-pro-disable-push-notifications"></a>[**Disable push notifications**](patches/src/main/kotlin/app/morphe/patches/photoeditorpro/misc/notifications/DisablePushNotificationsPatch.kt) | Blocks push notifications and the prompt asking to allow them. |
| <a id="photo-editor-pro-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/photoeditorpro/ads/HideAdsPatch.kt) | Removes banner, interstitial, app-open and rewarded ads, and skips the ad consent form at start. |
| <a id="photo-editor-pro-hide-share-options"></a>[**Hide share options**](patches/src/main/kotlin/app/morphe/patches/photoeditorpro/layout/HideShareOptionsPatch.kt) | Removes share buttons from the save screen and centers the saved photo. |
| <a id="photo-editor-pro-inspect-ai-requests"></a>[**Inspect AI requests**](patches/src/main/kotlin/app/morphe/patches/photoeditorpro/diagnostics/TraceAiRequestsPatch.kt) | Shows the network calls an AI tool makes, such as HTTP requests and Firebase uploads. Keeps a log of them. |
| <a id="photo-editor-pro-show-ai-progress"></a>[**Show AI progress**](patches/src/main/kotlin/app/morphe/patches/photoeditorpro/aitools/ShowAiProgressPatch.kt) | Shows the current stage of AI Remove and Enhance on their loading screens. |
| <a id="photo-editor-pro-speed-up-ai-tools"></a>[**Speed up AI tools**](patches/src/main/kotlin/app/morphe/patches/photoeditorpro/aitools/SpeedUpAiToolsPatch.kt) | Shortens the AI tool wait by polling for the result more often and uploading the photo in larger chunks. |
| <a id="photo-editor-pro-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/photoeditorpro/misc/premium/UnlockPremiumPatch.kt) | Unlocks pro tools and removes export watermarks and upgrade prompts. |

---

## Photone (io.lightray.photone)

<img src="https://publicmetadata.co.uk/io.lightray.photone" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.5.4 | 1.6.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="photone-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/photone/misc/premium/UnlockPremiumPatch.kt) | Unlocks all light sources, extended PAR, Pro guides, Pro settings and the full toolbox. Pro support is not included. |

---

## Pixel 4D Live Wallpapers (helectronsoft.com.live.wallpaper.pixel4d)

<img src="https://publicmetadata.co.uk/helectronsoft.com.live.wallpaper.pixel4d" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.4.12 |
| :---: |

| Patch | Details |
|---|---|
| <a id="pixel-4d-live-wallpapers-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="pixel-4d-live-wallpapers-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Pixlr (com.pixlr.express)

<img src="https://publicmetadata.co.uk/com.pixlr.express" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.9.4 | 3.9.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="pixlr-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/pixlr/misc/tracking/DisableTrackingPatch.kt) | Disables Firebase Analytics, Singular, Facebook App Events, Crashlytics and the app's own usage events. |
| <a id="pixlr-hide-home-sections"></a>[**Hide home sections**](patches/src/main/kotlin/app/morphe/patches/pixlr/layout/home/HideHomeSectionsPatch.kt) | Hides the selected sections from the home screen.<br><sub>Options: Hide featured carousel, Hide AI Create, Hide AI Tools, +1 more</sub> |
| <a id="pixlr-keep-doodle-dots"></a>**Keep Doodle dots** | Keeps dots and short taps made with the Doodle brush in the picture. |
| <a id="pixlr-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/pixlr/ads/RemoveAdsPatch.kt) | Removes ads and the advertising consent prompt. |
| <a id="pixlr-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/pixlr/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium stickers and effects. Removes ads, subscription screens, the daily save limit and the video watermark. AI tools need account credits. |

---

## PlayerPro (com.tbig.playerprotrial)

<img src="https://publicmetadata.co.uk/com.tbig.playerprotrial" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.2 |
| :---: |

| Patch | Details |
|---|---|
| <a id="playerpro-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/playerpro/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics and Firebase Sessions from collecting usage data. |
| <a id="playerpro-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Google Drive backup and restore work only with this patch. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="playerpro-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/playerpro/ads/RemoveAdsPatch.kt) | Removes the banner, video player and full-screen ads, the ad consent form and the trial expired dialog. |
| <a id="playerpro-remove-rating-prompt"></a>[**Remove rating prompt**](patches/src/main/kotlin/app/morphe/patches/playerpro/misc/rating/RemoveRatingPromptPatch.kt) | Removes the dialog that asks for a 5-star rating. |

---

## Pleco (com.pleco.chinesesystem)

<img src="https://publicmetadata.co.uk/com.pleco.chinesesystem" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.2.101 | 3.2.102 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="pleco-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/pleco/misc/tracking/DisableTrackingPatch.kt) | Stops device identifiers and usage counters from reaching Pleco's servers and usage events from reaching Google. |
| <a id="pleco-unlock-add-ons"></a>[**Unlock add-ons**](patches/src/main/kotlin/app/morphe/patches/pleco/misc/addons/UnlockAddOnsPatch.kt) | Unlocks the Flashcard System, Document Reader, Optical Character Recognizer and Enhanced Handwriting Recognizer. Excludes paid dictionaries, audio and voices. |

---

## Pocket Whip (com.greenstone.pocketwhip)

<img src="https://publicmetadata.co.uk/com.greenstone.pocketwhip" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.3 |
| :---: |

| Patch | Details |
|---|---|
| <a id="pocket-whip-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/pocketwhip/ads/HideAdsPatch.kt) | Hides the banner and stops ads from loading. |
| <a id="pocket-whip-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/pocketwhip/misc/premium/UnlockPremiumPatch.kt) | Unlocks all whips. |

---

## Podcast Republic (com.itunestoppodcastplayer.app)

<img src="https://publicmetadata.co.uk/com.itunestoppodcastplayer.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 26.11.28R | 26.12.28R |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="podcast-republic-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/podcastrepublic/misc/ads/RemoveAdsPatch.kt) | Removes in-app ads and frees up banner space. |

---

## Poe (com.poe.android)

<img src="https://publicmetadata.co.uk/com.poe.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| a3.80.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="poe-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/poe/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Sessions and Performance Monitoring from collecting usage data. |
| <a id="poe-spoof-signature"></a>[**Spoof signature**](patches/src/main/kotlin/app/morphe/patches/poe/misc/fix/signature/SpoofSignaturePatch.kt) | Enables push notifications. |

---

## Poweramp Equalizer (com.maxmpz.equalizer)

<img src="https://publicmetadata.co.uk/com.maxmpz.equalizer" width="48" height="48" align="top" alt="">

**Supported versions:**

| 🧪&nbsp;build-1033-bundle-play | build-1035-bundle-play |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="poweramp-equalizer-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/powerampequalizer/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium features and removes the time-limited trial. |

---

## Prayer Times and Qibla (com.reworewo.prayertimes)

<img src="https://publicmetadata.co.uk/com.reworewo.prayertimes" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.8.3 | 1.3.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="prayer-times-and-qibla-fix-stopped-prayer-alarms"></a>[**Fix stopped prayer alarms**](patches/src/main/kotlin/app/morphe/patches/prayertimes/misc/alarm/FixStoppedPrayerAlarmsPatch.kt) | Schedules the next prayer alarm even when the current one fails to start. |
| <a id="prayer-times-and-qibla-remove-app-protection"></a>[**Remove app protection**](patches/src/main/kotlin/app/morphe/patches/prayertimes/misc/protection/RemoveAppProtectionPatch.kt) | Lets a patched build of the Wear OS app start. Syncing with the phone app requires both apps patched with the same signing key. |
| <a id="prayer-times-and-qibla-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/prayertimes/misc/premium/UnlockPremiumPatch.kt) | Unlocks random Adhan, unlimited personal reminders, theme colors and other Pro settings. |

---

## Precise Volume 2.0 + Equalizer (com.phascinate.precisevolume)

<img src="https://publicmetadata.co.uk/com.phascinate.precisevolume" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.0.0-beta-17a |
| :---: |

| Patch | Details |
|---|---|
| <a id="precise-volume-2-0-equalizer-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/precisevolume/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics from collecting usage data. |
| <a id="precise-volume-2-0-equalizer-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/precisevolume/misc/premium/UnlockProPatch.kt) | Unlocks unlimited volume presets, automation, volume shortcuts and the reverb and virtualizer effects, and removes ads and the automatic rating prompt. |

---

## PrecisEQ (com.yokodev.preciseqpro)

<img src="https://publicmetadata.co.uk/com.yokodev.preciseqpro" width="48" height="48" align="top" alt="">

**Supported versions:**

| 0.9.6 |
| :---: |

| Patch | Details |
|---|---|
| <a id="preciseq-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/preciseq/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics from collecting usage data. |

---

## Preisjäger (com.preisjaeger)

<img src="https://publicmetadata.co.uk/com.preisjaeger" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.22.05 | 8.23.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="preisj-ger-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="preisj-ger-compact-deal-cards"></a>**Compact deal cards** | Shrinks deal cards and their loading placeholders to a density you pick in the patches menu. |
| <a id="preisj-ger-disable-analytics"></a>**Disable analytics** | Stops usage, crash and engagement reports. |
| <a id="preisj-ger-disable-browsing-history"></a>**Disable browsing history** | Stops visited, shared and seen deals from being recorded on your account. |
| <a id="preisj-ger-disable-tracking-vendor-startup"></a>**Disable tracking vendor startup** | Stops the Vungle, Adjust and Facebook Audience Network startup providers and Google's background event upload jobs from running. |
| <a id="preisj-ger-disable-tracking-vendors"></a>**Disable tracking vendors** | Blocks optional tracking vendors and SDKs, keeps their privacy switches off and withholds the advertising ID. |
| <a id="preisj-ger-enable-debug-menu"></a>**Enable debug menu** | Shows the hidden developer menu in the main screen. |
| <a id="preisj-ger-exact-times"></a>**Exact times** | Shows the date and time on deals, discussions and comments instead of how long ago they were posted. |
| <a id="preisj-ger-filter-deals"></a>**Filter deals** | Hides deals by keyword, store, member, category, price, temperature, expiry or in-store availability, using rules you set in the patches menu. |
| <a id="preisj-ger-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="preisj-ger-hide-club-popups"></a>**Hide Club popups** | Removes the Club points popups after voting and the visit challenge popup on the home screen. |
| <a id="preisj-ger-hide-deal-page-prompts"></a>**Hide deal page prompts** | Removes the Never miss a deal alert suggestions and the vote prompt from deal pages. |
| <a id="preisj-ger-hide-deal-suggestions"></a>**Hide deal suggestions** | Removes the You may also like section from deal pages. |
| <a id="preisj-ger-keep-event-icon"></a>**Keep event icon** | Keeps the selected event icon after the event ends. |
| <a id="preisj-ger-local-keyword-alerts"></a>**Local keyword alerts** | Keeps keyword alerts on the device and notifies you about new matching deals. Add and manage them from the main screen menu. Requires a standard install. |
| <a id="preisj-ger-mark-alerts-read-on-open"></a>**Mark alerts read on open** | Marks the Alerts list as read each time you open it, as its Mark all as read button does. |
| <a id="preisj-ger-material-3-loading-indicator"></a>**Material 3 loading indicator** | Shows morphing Material 3 Expressive shapes while pages and lists load. |
| <a id="preisj-ger-material-3-switches"></a>**Material 3 switches** | Styles in-app switches as Material 3 switches. |
| <a id="preisj-ger-material-you-accent"></a>**Material You accent** | Adds an accent colour setting to use your system palette on Android 12 and later. |
| <a id="preisj-ger-open-deal-links-directly"></a>**Open deal links directly** | Opens the store page without the deal redirect and drops affiliate tags. |
| <a id="preisj-ger-randomize-hardware-id"></a>**Randomize hardware ID** | Replaces the device-derived Pepper ID with one random ID per app installation. |
| <a id="preisj-ger-remove-ads"></a>**Remove ads** | Removes ad placements and sponsored deals. |
| <a id="preisj-ger-remove-deal-link-identifiers"></a>**Remove deal link identifiers** | Removes user and device identifiers from deal links and shares deals as plain page links. |
| <a id="preisj-ger-show-event-icons"></a>**Show event icons** | Shows event icons in the app icon picker. |
| <a id="preisj-ger-show-price-with-shipping"></a>**Show price with shipping** | Adds the total with shipping next to a deal's shipping cost. |
| <a id="preisj-ger-skip-consent-screen"></a>**Skip consent screen** | Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, because the app turns on several optional vendors when the screen is skipped. |
| <a id="preisj-ger-start-on-alerts-tab"></a>**Start on Alerts tab** | Opens the Alerts tab instead of Home when you start the app from the launcher. Links and notifications open their own screen. |
| <a id="preisj-ger-unlock-tier-icons"></a>**Unlock tier icons** | Unlocks membership tier icons in the app icon picker. |

---

## Privacy Notes (app.privacynotes)

<img src="https://publicmetadata.co.uk/app.privacynotes" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.0.17 | 1.0.95 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="privacy-notes-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/privacynotes/premium/UnlockPremiumPatch.kt) | Unlocks Pro features, unlimited devices and larger file uploads. The server still blocks note history and caps storage at 50 MB. |

---

## PromoDescuentos (com.tippingcanoe.promodescuentos)

<img src="https://publicmetadata.co.uk/com.tippingcanoe.promodescuentos" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.22.05 | 8.23.02 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="promodescuentos-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black. |
| <a id="promodescuentos-compact-deal-cards"></a>**Compact deal cards** | Shrinks deal cards and their loading placeholders to a density you pick in the patches menu. |
| <a id="promodescuentos-disable-analytics"></a>**Disable analytics** | Stops usage, crash and engagement reports. |
| <a id="promodescuentos-disable-browsing-history"></a>**Disable browsing history** | Stops visited, shared and seen deals from being recorded on your account. |
| <a id="promodescuentos-disable-tracking-vendor-startup"></a>**Disable tracking vendor startup** | Stops the Vungle, Adjust and Facebook Audience Network startup providers and Google's background event upload jobs from running. |
| <a id="promodescuentos-disable-tracking-vendors"></a>**Disable tracking vendors** | Blocks optional tracking vendors and SDKs, keeps their privacy switches off and withholds the advertising ID. |
| <a id="promodescuentos-enable-debug-menu"></a>**Enable debug menu** | Shows the hidden developer menu in the main screen. |
| <a id="promodescuentos-exact-times"></a>**Exact times** | Shows the date and time on deals, discussions and comments instead of how long ago they were posted. |
| <a id="promodescuentos-filter-deals"></a>**Filter deals** | Hides deals by keyword, store, member, category, price, temperature, expiry or in-store availability, using rules you set in the patches menu. |
| <a id="promodescuentos-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="promodescuentos-hide-club-popups"></a>**Hide Club popups** | Removes the Club points popups after voting and the visit challenge popup on the home screen. |
| <a id="promodescuentos-hide-deal-page-prompts"></a>**Hide deal page prompts** | Removes the Never miss a deal alert suggestions and the vote prompt from deal pages. |
| <a id="promodescuentos-hide-deal-suggestions"></a>**Hide deal suggestions** | Removes the You may also like section from deal pages. |
| <a id="promodescuentos-keep-event-icon"></a>**Keep event icon** | Keeps the selected event icon after the event ends. |
| <a id="promodescuentos-local-keyword-alerts"></a>**Local keyword alerts** | Keeps keyword alerts on the device and notifies you about new matching deals. Add and manage them from the main screen menu. Requires a standard install. |
| <a id="promodescuentos-mark-alerts-read-on-open"></a>**Mark alerts read on open** | Marks the Alerts list as read each time you open it, as its Mark all as read button does. |
| <a id="promodescuentos-material-3-loading-indicator"></a>**Material 3 loading indicator** | Shows morphing Material 3 Expressive shapes while pages and lists load. |
| <a id="promodescuentos-material-3-switches"></a>**Material 3 switches** | Styles in-app switches as Material 3 switches. |
| <a id="promodescuentos-material-you-accent"></a>**Material You accent** | Adds an accent colour setting to use your system palette on Android 12 and later. |
| <a id="promodescuentos-open-deal-links-directly"></a>**Open deal links directly** | Opens the store page without the deal redirect and drops affiliate tags. |
| <a id="promodescuentos-randomize-hardware-id"></a>**Randomize hardware ID** | Replaces the device-derived Pepper ID with one random ID per app installation. |
| <a id="promodescuentos-remove-ads"></a>**Remove ads** | Removes ad placements and sponsored deals. |
| <a id="promodescuentos-remove-deal-link-identifiers"></a>**Remove deal link identifiers** | Removes user and device identifiers from deal links and shares deals as plain page links. |
| <a id="promodescuentos-show-event-icons"></a>**Show event icons** | Shows event icons in the app icon picker. |
| <a id="promodescuentos-show-price-with-shipping"></a>**Show price with shipping** | Adds the total with shipping next to a deal's shipping cost. |
| <a id="promodescuentos-skip-consent-screen"></a>**Skip consent screen** | Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, because the app turns on several optional vendors when the screen is skipped. |
| <a id="promodescuentos-start-on-alerts-tab"></a>**Start on Alerts tab** | Opens the Alerts tab instead of Home when you start the app from the launcher. Links and notifications open their own screen. |
| <a id="promodescuentos-unlock-tier-icons"></a>**Unlock tier icons** | Unlocks membership tier icons in the app icon picker. |

---

## Proton Authenticator (proton.android.authenticator)

<img src="https://publicmetadata.co.uk/proton.android.authenticator" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.3.10 | 1.4.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="proton-authenticator-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/protonauthenticator/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black and can dim menus, bars and buttons. |
| <a id="proton-authenticator-custom-accent-color"></a>[**Custom accent color**](patches/src/main/kotlin/app/morphe/patches/protonauthenticator/misc/theme/AccentColorPatch.kt) | Changes the accent color. Choose a color in the patches menu. |
| <a id="proton-authenticator-hide-layout-components"></a>[**Hide layout components**](patches/src/main/kotlin/app/morphe/patches/protonauthenticator/misc/layout/HideLayoutComponentsPatch.kt) | Adds settings to hide the Spread the word section, the Discover Proton section and the Proton Pass banner. |
| <a id="proton-authenticator-m3e-loading-indicator"></a>[**M3E loading indicator**](patches/src/main/kotlin/app/morphe/patches/protonauthenticator/misc/loadingindicator/LoadingIndicatorPatch.kt) | Shows the pull to refresh indicator as the Material 3 Expressive shape-morphing loading indicator. |
| <a id="proton-authenticator-material-3-switches"></a>[**Material 3 switches**](patches/src/main/kotlin/app/morphe/patches/protonauthenticator/misc/theme/MaterialSwitchesPatch.kt) | Adds check and close icons to switches. |

---

## Proton Lumo (me.proton.android.lumo)

<img src="https://publicmetadata.co.uk/me.proton.android.lumo" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.2.0-gms | 2.2.0-nogms | 2.2.1-nogms |
| :---: | :---: | :---: |

| Patch | Details |
|---|---|
| <a id="proton-lumo-fix-input-spacing"></a>[**Fix input spacing**](patches/src/main/kotlin/app/morphe/patches/lumo/misc/inputspacing/FixInputSpacingPatch.kt) | Removes excess space above the text input. |
| <a id="proton-lumo-material-3-switches"></a>[**Material 3 switches**](patches/src/main/kotlin/app/morphe/patches/lumo/misc/materialswitch/MaterialSwitchesPatch.kt) | Shows switches in the Material 3 style with check and close icons. |
| <a id="proton-lumo-remove-tap-highlight"></a>[**Remove tap highlight**](patches/src/main/kotlin/app/morphe/patches/lumo/misc/taphighlight/RemoveWebTapHighlightPatch.kt) | Removes the highlight flash on tapped buttons and links. |
| <a id="proton-lumo-store-encryption-key-in-tee"></a>[**Store encryption key in TEE**](patches/src/main/kotlin/app/morphe/patches/lumo/misc/strongbox/StoreKeyInTeePatch.kt) | Stores the local encryption key in the TEE instead of StrongBox. Prevents the Encryption error on devices whose StrongBox rejects the key. |
| <a id="proton-lumo-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/lumo/misc/premium/UnlockPremiumPatch.kt) | Unlocks unlimited projects and removes upgrade prompts. Usage limits for models, messages and images still apply. |

---

## Proton Mail (ch.protonmail.android)

<img src="https://publicmetadata.co.uk/ch.protonmail.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.12.14 | 7.12.16 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="proton-mail-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black and can dim menus, bars and buttons. |
| <a id="proton-mail-always-show-entire-message"></a>[**Always show entire message**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/conversation/AlwaysShowEntireMessagePatch.kt) | Opens long messages in full, without tapping View entire message. |
| <a id="proton-mail-choose-launcher-icon"></a>[**Choose launcher icon**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/launchericon/ChooseLauncherIconPatch.kt) | Adds Dark, Purple and Black Proton Mail icons to the patches menu. Unavailable while the discreet app icon is on. |
| <a id="proton-mail-custom-accent-color"></a>[**Custom accent color**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/theme/AccentColorPatch.kt) | Changes the accent color. Choose a color in the patches menu. |
| <a id="proton-mail-gmscore-support"></a>**GmsCore support** | Receives push notifications through MicroG. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="proton-mail-hide-layout-components"></a>[**Hide layout components**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/layout/HideLayoutComponentsPatch.kt) | Adds settings to hide the Subscription and Report a problem sidebar entries, the Unread button and the sender pictures in the message list. |
| <a id="proton-mail-hide-upgrade-promotions"></a>[**Hide upgrade promotions**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/upselling/HideUpgradePromotionsPatch.kt) | Hides upgrade buttons, sidebar promotions, upgrade banners and promotional screens. |
| <a id="proton-mail-keep-list-position"></a>[**Keep list position**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/listposition/KeepListPositionPatch.kt) | Keeps the message list in place when selecting emails and shows Select All in the toolbar. |
| <a id="proton-mail-keep-text-size-while-writing"></a>[**Keep text size while writing**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/composer/KeepTextSizeWhileWritingPatch.kt) | Keeps one text size when you join two lines in an email you are writing. |
| <a id="proton-mail-m3e-loading-indicator"></a>[**M3E loading indicator**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/loadingindicator/LoadingIndicatorPatch.kt) | Shows pull to refresh and loading spinners as the Material 3 Expressive shape-morphing loading indicator. |
| <a id="proton-mail-material-3-switches"></a>[**Material 3 switches**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/materialswitch/MaterialSwitchesPatch.kt) | Shows switches in the Material 3 style with check and close icons. |
| <a id="proton-mail-per-account-notifications"></a>[**Per-account notifications**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/notifications/AccountNotificationsPatch.kt) | Turns off new mail notifications for chosen signed-in accounts, with a switch for each account in the patches menu. |
| <a id="proton-mail-remove-sent-from-signature"></a>[**Remove 'Sent from' signature**](patches/src/main/kotlin/app/morphe/patches/protonmail/signature/RemoveSentFromSignaturePatch.kt) | Removes the 'Sent from Proton Mail' signature and unlocks the mobile signature setting. |
| <a id="proton-mail-remove-free-accounts-limit"></a>[**Remove free accounts limit**](patches/src/main/kotlin/app/morphe/patches/protonmail/account/RemoveFreeAccountsLimitPatch.kt) | Removes the limit on signed-in free accounts. |
| <a id="proton-mail-scheduled-trash-and-spam-deletion"></a>[**Scheduled Trash and Spam deletion**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/scheduleddeletion/ScheduledDeletionPatch.kt) | Deletes all messages in Trash and Spam on separate configurable schedules, also while the app is closed. Deleted messages cannot be recovered. |
| <a id="proton-mail-show-newest-message-first"></a>[**Show newest message first**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/conversation/ShowNewestMessageFirstPatch.kt) | Shows the newest message at the top of a conversation. Turn it on in the patches menu. |
| <a id="proton-mail-swipe-to-switch-accounts"></a>[**Swipe to switch accounts**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/accountswipe/SwipeToSwitchAccountsPatch.kt) | Switches between signed-in accounts by swiping up or down on the account avatar. |
| <a id="proton-mail-unlock-custom-time-picker"></a>[**Unlock custom time picker**](patches/src/main/kotlin/app/morphe/patches/protonmail/misc/scheduling/UnlockCustomTimePickerPatch.kt) | Enables picking a custom date and time when snoozing conversations and scheduling messages. |

---

## Proton Pass (proton.android.pass)

<img src="https://publicmetadata.co.uk/proton.android.pass" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.42.1 | 1.43.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="proton-pass-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/protonpass/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black and can dim bars, cards, banners and sheets. |
| <a id="proton-pass-custom-accent-color"></a>[**Custom accent color**](patches/src/main/kotlin/app/morphe/patches/protonpass/misc/theme/AccentColorPatch.kt) | Changes the accent color. Choose a color in the patches menu. |
| <a id="proton-pass-floating-navigation-bar"></a>[**Floating navigation bar**](patches/src/main/kotlin/app/morphe/patches/protonpass/misc/navigationbar/FloatingNavigationBarPatch.kt) | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="proton-pass-hide-layout-components"></a>[**Hide layout components**](patches/src/main/kotlin/app/morphe/patches/protonpass/misc/layout/HideLayoutComponentsPatch.kt) | Adds settings to hide the Help center, Spread the word and About sections. |
| <a id="proton-pass-hide-navigation-bar-on-scroll"></a>[**Hide navigation bar on scroll**](patches/src/main/kotlin/app/morphe/patches/protonpass/misc/navigationbar/HideNavigationBarOnScrollPatch.kt) | Hides the bottom navigation bar on scroll down and shows it on scroll up. |
| <a id="proton-pass-hide-promotional-messages"></a>[**Hide promotional messages**](patches/src/main/kotlin/app/morphe/patches/protonpass/misc/inappmessages/HidePromotionalMessagesPatch.kt) | Hides promotional banners, offers and pop-up messages. |
| <a id="proton-pass-hide-upgrade-promotions"></a>[**Hide upgrade promotions**](patches/src/main/kotlin/app/morphe/patches/protonpass/misc/upselling/HideUpgradePromotionsPatch.kt) | Hides the Upgrade buttons, upgrade prompts and the welcome offer after signing in. Plan limits still apply. |
| <a id="proton-pass-m3e-loading-indicator"></a>[**M3E loading indicator**](patches/src/main/kotlin/app/morphe/patches/protonpass/misc/loadingindicator/LoadingIndicatorPatch.kt) | Shows the pull to refresh indicator as the Material 3 Expressive shape-morphing loading indicator. |
| <a id="proton-pass-material-3-switches"></a>[**Material 3 switches**](patches/src/main/kotlin/app/morphe/patches/protonpass/misc/theme/MaterialSwitchesPatch.kt) | Shows switches in the Material 3 style with check and close icons. |
| <a id="proton-pass-never-save-in-chosen-apps"></a>[**Never save in chosen apps**](patches/src/main/kotlin/app/morphe/patches/protonpass/autofill/NeverSaveInChosenAppsPatch.kt) | Stops asking to save logins in the apps you choose in the patches menu. Filling in saved logins keeps working. Browsers can't be chosen. |
| <a id="proton-pass-remove-free-accounts-limit"></a>[**Remove free accounts limit**](patches/src/main/kotlin/app/morphe/patches/protonpass/account/RemoveFreeAccountsLimitPatch.kt) | Removes the limit on signed-in free accounts. |
| <a id="proton-pass-skip-autofill-confirmation"></a>[**Skip autofill confirmation**](patches/src/main/kotlin/app/morphe/patches/protonpass/autofill/SkipAutofillConfirmationPatch.kt) | Autofills website logins into apps without the confirmation dialog. Turn it on in the patches menu. Apps posing as a known browser still ask. |

---

## Proton Pass (F-Droid) (proton.android.pass.fdroid)

<img src="https://publicmetadata.co.uk/proton.android.pass.fdroid" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.41.5 | 1.43.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="proton-pass-f-droid-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black and can dim bars, cards, banners and sheets. |
| <a id="proton-pass-f-droid-custom-accent-color"></a>**Custom accent color** | Changes the accent color. Choose a color in the patches menu. |
| <a id="proton-pass-f-droid-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="proton-pass-f-droid-hide-layout-components"></a>**Hide layout components** | Adds settings to hide the Help center, Spread the word and About sections. |
| <a id="proton-pass-f-droid-hide-navigation-bar-on-scroll"></a>**Hide navigation bar on scroll** | Hides the bottom navigation bar on scroll down and shows it on scroll up. |
| <a id="proton-pass-f-droid-hide-promotional-messages"></a>**Hide promotional messages** | Hides promotional banners, offers and pop-up messages. |
| <a id="proton-pass-f-droid-hide-upgrade-promotions"></a>**Hide upgrade promotions** | Hides the Upgrade buttons, upgrade prompts and the welcome offer after signing in. Plan limits still apply. |
| <a id="proton-pass-f-droid-m3e-loading-indicator"></a>**M3E loading indicator** | Shows the pull to refresh indicator as the Material 3 Expressive shape-morphing loading indicator. |
| <a id="proton-pass-f-droid-material-3-switches"></a>**Material 3 switches** | Shows switches in the Material 3 style with check and close icons. |
| <a id="proton-pass-f-droid-never-save-in-chosen-apps"></a>**Never save in chosen apps** | Stops asking to save logins in the apps you choose in the patches menu. Filling in saved logins keeps working. Browsers can't be chosen. |
| <a id="proton-pass-f-droid-remove-free-accounts-limit"></a>**Remove free accounts limit** | Removes the limit on signed-in free accounts. |
| <a id="proton-pass-f-droid-skip-autofill-confirmation"></a>**Skip autofill confirmation** | Autofills website logins into apps without the confirmation dialog. Turn it on in the patches menu. Apps posing as a known browser still ask. |

---

## Proton VPN (ch.protonvpn.android)

<img src="https://publicmetadata.co.uk/ch.protonvpn.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.22.3.0 | 5.22.38.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="proton-vpn-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black and can dim menus, bars and buttons. |
| <a id="proton-vpn-connect-on-wi-fi"></a>[**Connect on Wi-Fi**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/wifi/ConnectOnWifiPatch.kt) | Connects the VPN when the phone joins a Wi-Fi network, even with the app closed. Can be limited to networks without a password on Android 12 and later. Off until turned on in the patches menu. |
| <a id="proton-vpn-custom-accent-color"></a>[**Custom accent color**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/theme/AccentColorPatch.kt) | Changes the accent color. Choose a color in the patches menu. |
| <a id="proton-vpn-disable-telemetry"></a>[**Disable telemetry**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/telemetry/DisableTelemetryPatch.kt) | Stops sending usage statistics, crash reports and the install source. |
| <a id="proton-vpn-enable-guest-mode"></a>[**Enable guest mode**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/guest/EnableGuestModePatch.kt) | Adds Continue as guest to the welcome screen and the Android TV sign-in screen, and moves the human check puzzle piece with remote arrow keys. |
| <a id="proton-vpn-floating-navigation-bar"></a>[**Floating navigation bar**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/navigationbar/FloatingNavigationBarPatch.kt) | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="proton-vpn-hide-country"></a>[**Hide country**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/country/HideCountryPatch.kt) | Hides your own country on Home and the map. A second switch hides the country and server you are connected to. The empty map can be a globe you can spin, a drifting map or a tour of other countries. |
| <a id="proton-vpn-hide-real-ip-address"></a>[**Hide real IP address**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/ipaddress/HideRealIpAddressPatch.kt) | Shows dots instead of your real IP address while disconnected or connecting. |
| <a id="proton-vpn-hide-update-and-feedback-prompts"></a>[**Hide update and feedback prompts**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/prompts/HideUpdateAndFeedbackPromptsPatch.kt) | Hides update prompts, review requests, the connection feedback card and What's new. |
| <a id="proton-vpn-hide-upgrade-promotions"></a>[**Hide upgrade promotions**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/upselling/HideUpgradePromotionsPatch.kt) | Hides settings that need a paid plan, upgrade banners, the Discover VPN Plus carousel, special offers and surveys. |
| <a id="proton-vpn-material-3-switches"></a>[**Material 3 switches**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/theme/MaterialSwitchesPatch.kt) | Adds check and close icons to switches. |
| <a id="proton-vpn-pause-vpn"></a>[**Pause VPN**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/pause/PauseVpnPatch.kt) | Adds a Pause button to the connection card. A tap disconnects for the default time, and holding it shows other times. A notification counts down to the reconnect and has a Resume button. The VPN reconnects to the same location when the time is up. |
| <a id="proton-vpn-reconnect-when-stuck"></a>[**Reconnect when stuck**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/reconnect/ReconnectWhenStuckPatch.kt) | Connects again when the VPN hangs on Connecting for 20 seconds, up to three times per network. Traffic may bypass the VPN for about a second each time. |
| <a id="proton-vpn-remove-server-change-delay"></a>[**Remove server change delay**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/delay/RemoveServerChangeDelayPatch.kt) | Removes the wait between server changes on free plans. |
| <a id="proton-vpn-show-free-server-locations"></a>[**Show free server locations**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/freeservers/ShowFreeServerLocationsPatch.kt) | Lists free server locations in Countries and Search and connects to the one you pick. Applies only to free plans. |
| <a id="proton-vpn-sort-servers-by-latency"></a>[**Sort servers by latency**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/serversorting/SortServersByLatencyPatch.kt) | Shows latency, load and server features in the lists of countries, cities and servers, sorted by latency, load or both with a tap on the titles. Measures latency by connecting to the listed servers, only while the VPN is off. |
| <a id="proton-vpn-split-tunneling-rules"></a>[**Split tunneling rules**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/splittunneling/SplitTunnelingRulesPatch.kt) | Adds category and keyword rules that include or exclude matching apps in split tunneling, new installs included. Reconnect to apply a change. |
| <a id="proton-vpn-unlock-lan-connections"></a>[**Unlock LAN connections**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/lan/UnlockLanConnectionsPatch.kt) | Unlocks LAN connections on free plans. |
| <a id="proton-vpn-unlock-netshield"></a>[**Unlock NetShield**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/netshield/UnlockNetShieldPatch.kt) | Unlocks NetShield ad and tracker blocking on free plans. |
| <a id="proton-vpn-unlock-connection-preferences"></a>[**Unlock connection preferences**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/connectionpreferences/UnlockConnectionPreferencesPatch.kt) | Unlocks the default connection, recent connections and excluded locations on free plans. |
| <a id="proton-vpn-unlock-custom-dns"></a>[**Unlock custom DNS**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/customdns/UnlockCustomDnsPatch.kt) | Unlocks custom DNS on free plans. |
| <a id="proton-vpn-unlock-profiles"></a>[**Unlock profiles**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/profiles/UnlockProfilesPatch.kt) | Unlocks profiles on free plans and limits them to free locations. Profiles for other locations are hidden. |
| <a id="proton-vpn-unlock-split-tunneling"></a>[**Unlock split tunneling**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/splittunneling/UnlockSplitTunnelingPatch.kt) | Unlocks split tunneling on free plans. |
| <a id="proton-vpn-warn-when-vpn-disconnects"></a>[**Warn when VPN disconnects**](patches/src/main/kotlin/app/morphe/patches/protonvpn/misc/disconnect/WarnWhenVpnDisconnectsPatch.kt) | Warns you if the VPN ends by itself. The notification has a sound and a Reconnect button. |

---

## Proton VPN (F-Droid) (ch.protonvpn.android.reproducible)

<img src="https://publicmetadata.co.uk/ch.protonvpn.android.reproducible" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.22.3.0 | 5.22.38.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="proton-vpn-f-droid-amoled-dark-theme"></a>**AMOLED dark theme** | Replaces the dark theme background with pure black and can dim menus, bars and buttons. |
| <a id="proton-vpn-f-droid-connect-on-wi-fi"></a>**Connect on Wi-Fi** | Connects the VPN when the phone joins a Wi-Fi network, even with the app closed. Can be limited to networks without a password on Android 12 and later. Off until turned on in the patches menu. |
| <a id="proton-vpn-f-droid-custom-accent-color"></a>**Custom accent color** | Changes the accent color. Choose a color in the patches menu. |
| <a id="proton-vpn-f-droid-disable-telemetry"></a>**Disable telemetry** | Stops sending usage statistics, crash reports and the install source. |
| <a id="proton-vpn-f-droid-enable-guest-mode"></a>**Enable guest mode** | Adds Continue as guest to the welcome screen and the Android TV sign-in screen, and moves the human check puzzle piece with remote arrow keys. |
| <a id="proton-vpn-f-droid-floating-navigation-bar"></a>**Floating navigation bar** | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="proton-vpn-f-droid-hide-country"></a>**Hide country** | Hides your own country on Home and the map. A second switch hides the country and server you are connected to. The empty map can be a globe you can spin, a drifting map or a tour of other countries. |
| <a id="proton-vpn-f-droid-hide-real-ip-address"></a>**Hide real IP address** | Shows dots instead of your real IP address while disconnected or connecting. |
| <a id="proton-vpn-f-droid-hide-update-and-feedback-prompts"></a>**Hide update and feedback prompts** | Hides update prompts, review requests, the connection feedback card and What's new. |
| <a id="proton-vpn-f-droid-hide-upgrade-promotions"></a>**Hide upgrade promotions** | Hides settings that need a paid plan, upgrade banners, the Discover VPN Plus carousel, special offers and surveys. |
| <a id="proton-vpn-f-droid-material-3-switches"></a>**Material 3 switches** | Adds check and close icons to switches. |
| <a id="proton-vpn-f-droid-pause-vpn"></a>**Pause VPN** | Adds a Pause button to the connection card. A tap disconnects for the default time, and holding it shows other times. A notification counts down to the reconnect and has a Resume button. The VPN reconnects to the same location when the time is up. |
| <a id="proton-vpn-f-droid-reconnect-when-stuck"></a>**Reconnect when stuck** | Connects again when the VPN hangs on Connecting for 20 seconds, up to three times per network. Traffic may bypass the VPN for about a second each time. |
| <a id="proton-vpn-f-droid-remove-server-change-delay"></a>**Remove server change delay** | Removes the wait between server changes on free plans. |
| <a id="proton-vpn-f-droid-show-free-server-locations"></a>**Show free server locations** | Lists free server locations in Countries and Search and connects to the one you pick. Applies only to free plans. |
| <a id="proton-vpn-f-droid-sort-servers-by-latency"></a>**Sort servers by latency** | Shows latency, load and server features in the lists of countries, cities and servers, sorted by latency, load or both with a tap on the titles. Measures latency by connecting to the listed servers, only while the VPN is off. |
| <a id="proton-vpn-f-droid-split-tunneling-rules"></a>**Split tunneling rules** | Adds category and keyword rules that include or exclude matching apps in split tunneling, new installs included. Reconnect to apply a change. |
| <a id="proton-vpn-f-droid-unlock-lan-connections"></a>**Unlock LAN connections** | Unlocks LAN connections on free plans. |
| <a id="proton-vpn-f-droid-unlock-netshield"></a>**Unlock NetShield** | Unlocks NetShield ad and tracker blocking on free plans. |
| <a id="proton-vpn-f-droid-unlock-connection-preferences"></a>**Unlock connection preferences** | Unlocks the default connection, recent connections and excluded locations on free plans. |
| <a id="proton-vpn-f-droid-unlock-custom-dns"></a>**Unlock custom DNS** | Unlocks custom DNS on free plans. |
| <a id="proton-vpn-f-droid-unlock-profiles"></a>**Unlock profiles** | Unlocks profiles on free plans and limits them to free locations. Profiles for other locations are hidden. |
| <a id="proton-vpn-f-droid-unlock-split-tunneling"></a>**Unlock split tunneling** | Unlocks split tunneling on free plans. |
| <a id="proton-vpn-f-droid-warn-when-vpn-disconnects"></a>**Warn when VPN disconnects** | Warns you if the VPN ends by itself. The notification has a sound and a Reconnect button. |

---

## Psiphon (com.psiphon3.subscription)

<img src="https://publicmetadata.co.uk/com.psiphon3.subscription" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.5.13 | 2.5.18 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="psiphon-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/psiphon/premium/UnlockPremiumPatch.kt) | Unlocks all regions. Removes ads and the upgrade button. |

---

## Public (com.cardfeed.video_public)

<img src="https://publicmetadata.co.uk/com.cardfeed.video_public" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.4.5 | 3.4.7 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="public-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/publicvideos/tracking/DisableTrackingPatch.kt) | Stops AppsFlyer, Flurry, comScore, Firebase Analytics and Facebook from collecting usage data. |
| <a id="public-disable-trailer-autoplay"></a>[**Disable trailer autoplay**](patches/src/main/kotlin/app/morphe/patches/publicvideos/misc/trailer/DisableTrailerAutoplayPatch.kt) | Stops the trailers that play on their own at the top of the Local Drama page. Only thumbnails load. |
| <a id="public-disable-video-preloading"></a>[**Disable video preloading**](patches/src/main/kotlin/app/morphe/patches/publicvideos/misc/preload/DisableVideoPreloadingPatch.kt) | Stops preloading upcoming videos in the feed and in dramas. |
| <a id="public-follow-system-theme"></a>[**Follow system theme**](patches/src/main/kotlin/app/morphe/patches/publicvideos/misc/theme/FollowSystemThemePatch.kt) | Switches the app between light and dark with the system theme. The app's Night Mode setting has no effect. |
| <a id="public-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="public-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/publicvideos/ads/HideAdsPatch.kt) | Removes ads from the feed and under posts, plus app open, interstitial and rewarded placements and the sponsor banner on the launch screen. |
| <a id="public-load-videos-on-tap"></a>[**Load videos on tap**](patches/src/main/kotlin/app/morphe/patches/publicvideos/misc/thumbnails/LoadVideosOnTapPatch.kt) | Loads feed videos only after a tap when Autoplay is set to Off in the app's settings. YouTube videos are not affected. |
| <a id="public-remove-feed-cards"></a>[**Remove feed cards**](patches/src/main/kotlin/app/morphe/patches/publicvideos/feed/RemoveFeedCardsPatch.kt) | Removes follow suggestion cards and custom cards from the For You feed. |
| <a id="public-remove-promotions"></a>[**Remove promotions**](patches/src/main/kotlin/app/morphe/patches/publicvideos/promotions/RemovePromotionsPatch.kt) | Removes advertiser banners under posts, the VIP package and advertising offers on the profile, and the pop-ups over bottom bar tabs. |
| <a id="public-remove-screenshot-restriction"></a>[**Remove screenshot restriction**](patches/src/main/kotlin/app/morphe/patches/publicvideos/misc/screenshot/RemoveScreenshotRestrictionPatch.kt) | Allows screenshots and screen recording on every screen. |
| <a id="public-remove-startup-animation"></a>[**Remove startup animation**](patches/src/main/kotlin/app/morphe/patches/publicvideos/misc/splash/RemoveStartupAnimationPatch.kt) | Opens the app without playing the animated logo on launch. |

---

## Punto (com.meloni.punto.app)

<img src="https://publicmetadata.co.uk/com.meloni.punto.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.1 | 9.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="punto-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/punto/misc/premium/UnlockPremiumPatch.kt) | Removes ads, the premium card and the premium pop-up, puts Restore Purchases in place of the Rate row in Settings, and unlocks all colors and the Golden Theme. |

---

## Pydroid 3 (ru.iiec.pydroid3)

<img src="https://publicmetadata.co.uk/ru.iiec.pydroid3" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.6_arm64 | 8.72_arm64 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="pydroid-3-amoled-dark-theme"></a>**AMOLED dark theme** | Adds an AMOLED option to Settings &gt; Appearance &gt; Editor theme (dark). Applies only while the Dark theme is active. |
| <a id="pydroid-3-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics from collecting usage data. |
| <a id="pydroid-3-multi-select-files-in-open"></a>**Multi-select files in Open** | Adds multi-select to File &gt; Open. Long-press a file to start selecting, tap more files to add or remove them, then open them all at once in separate tabs. Select all and Clear appear in the toolbar, and Back cancels the selection. |
| <a id="pydroid-3-unlock-premium"></a>**Unlock premium** | Unlocks premium and removes ads. |

---

## QR & Barcode Scanner (com.gamma.scan)

<img src="https://publicmetadata.co.uk/com.gamma.scan" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.2.227 | 2.2.229 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="qr-barcode-scanner-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/gammascan/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics from collecting usage data. |
| <a id="qr-barcode-scanner-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/gammascan/ads/HideAdsPatch.kt) | Disables banner and native ads, skips the ad consent form at start, and removes the Remove ads row from the side menu. |
| <a id="qr-barcode-scanner-quick-settings-tile"></a>[**Quick Settings tile**](patches/src/main/kotlin/app/morphe/patches/gammascan/quicksettings/QuickSettingsTilePatch.kt) | Adds a Scan tile to Quick Settings that opens the scanner. |
| <a id="qr-barcode-scanner-remove-rating-prompt"></a>[**Remove rating prompt**](patches/src/main/kotlin/app/morphe/patches/gammascan/rating/RemoveRatingPromptPatch.kt) | Removes the "How do you like this app?" dialog. |

---

## Quick Cursor (com.quickcursor)

<img src="https://publicmetadata.co.uk/com.quickcursor" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.4.3 | 3.5.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="quick-cursor-unlock-pro"></a>[**Unlock pro**](patches/src/main/kotlin/app/morphe/patches/quickcursor/misc/premium/UnlockProPatch.kt) | Unlocks trigger, tracker and edge actions, floating tracker and cursor customization. |

---

## Quitzilla (com.despdev.quitzilla)

<img src="https://publicmetadata.co.uk/com.despdev.quitzilla" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.0.2 |
| :---: |

| Patch | Details |
|---|---|
| <a id="quitzilla-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/quitzilla/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="quitzilla-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/quitzilla/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics and Firebase Sessions from collecting usage data. |
| <a id="quitzilla-quick-reset"></a>[**Quick reset**](patches/src/main/kotlin/app/morphe/patches/quitzilla/reset/QuickResetPatch.kt) | Resets the timer when you hold Reset Timer, with Undo for 10 seconds. A tap still opens the form. |
| <a id="quitzilla-remove-nags"></a>[**Remove nags**](patches/src/main/kotlin/app/morphe/patches/quitzilla/misc/nags/RemoveNagsPatch.kt) | Removes the rating prompts, the trial and upgrade screens at the end of onboarding, and the Go Premium, Follow us on Instagram, Recommended for You, Send Feedback and More apps entries in Settings. |
| <a id="quitzilla-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/quitzilla/premium/UnlockPremiumPatch.kt) | Unlocks premium features and removes ads. |

---

## Quranify (com.mchutov.Quranify)

<img src="https://publicmetadata.co.uk/com.mchutov.Quranify" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.4.0 | 2.4.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="quranify-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/quranify/misc/premium/UnlockPremiumPatch.kt) | Unlocks downloading every surah, lyrics and tafsir, Android Auto, background playback controls, and insights. Removes the Free Premium challenge section from Settings. |

---

## Radio Javan (com.radiojavan.androidradio)

<img src="https://publicmetadata.co.uk/com.radiojavan.androidradio" width="48" height="48" align="top" alt="">

**Supported versions:**

| 11.24.0 | 11.27.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="radio-javan-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/radiojavan/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics and Firebase Sessions from collecting usage data. |
| <a id="radio-javan-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/radiojavan/misc/ads/HideAdsPatch.kt) | Removes banner, interstitial, app open and podcast audio ads, the launch promo video and the ad consent form. |
| <a id="radio-javan-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/radiojavan/misc/premium/UnlockPremiumPatch.kt) | Unlocks RJ Premium downloads, high quality audio, lyrics, unlimited skips and song selection, and hides ads. Requires a signed-in account. |

---

## Raindrop.io (io.raindrop.raindropio)

<img src="https://publicmetadata.co.uk/io.raindrop.raindropio" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.8.1 | 4.8.3 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="raindrop-io-accent-color"></a>[**Accent color**](patches/src/main/kotlin/app/morphe/patches/raindrop/theme/AccentColorPatch.kt) | Replaces the accent color with the wallpaper color on Android 12 and later, or with a chosen color. A new wallpaper color applies after the app restarts.<br><sub>Options: Material You, Accent color</sub> |
| <a id="raindrop-io-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="raindrop-io-hide-ai-assistant"></a>[**Hide AI assistant**](patches/src/main/kotlin/app/morphe/patches/raindrop/layout/ai/HideAiAssistantPatch.kt) | Hides the AI assistant button on the home screen, in collections and in the reader. |
| <a id="raindrop-io-hide-settings-links"></a>[**Hide Settings links**](patches/src/main/kotlin/app/morphe/patches/raindrop/layout/settings/HideSettingsLinksPatch.kt) | Hides the Web and Desktop app, Blog, Help and Support links in Settings. |
| <a id="raindrop-io-hide-upgrade-promotions"></a>[**Hide upgrade promotions**](patches/src/main/kotlin/app/morphe/patches/raindrop/misc/upselling/HideUpgradePromotionsPatch.kt) | Hides the Go Pro entry in Settings. |
| <a id="raindrop-io-unlock-pro"></a>[**Unlock pro**](patches/src/main/kotlin/app/morphe/patches/raindrop/misc/premium/UnlockProPatch.kt) | Unlocks reminders and highlight notes. Adds duplicate and broken link filters, collection and tag suggestions, full-text search of saved pages, Wayback Machine copies and a weekly bookmark export to Downloads. Requires a signed-in account. |

---

## RateGlance (com.sry.rateglance)

<img src="https://publicmetadata.co.uk/com.sry.rateglance" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.19.3 | 1.19.4 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="rateglance-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/rateglance/misc/premium/UnlockPremiumPatch.kt) | Unlocks all premium features. |

---

## Rdio Scanner (solutions.saubeo.rdioScanner)

<img src="https://publicmetadata.co.uk/solutions.saubeo.rdioScanner" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.15.5 |
| :---: |

| Patch | Details |
|---|---|
| <a id="rdio-scanner-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/rdioscanner/ads/RemoveAdsPatch.kt) | Removes the banner ad and the ad consent form at start. |

---

## ReadEra (org.readera)

<img src="https://publicmetadata.co.uk/org.readera" width="48" height="48" align="top" alt="">

**Supported versions:**

| 26.11.06+2360 | 26.12.04+2380 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="readera-accent-color"></a>[**Accent color**](patches/src/main/kotlin/app/morphe/patches/readera/misc/accent/AccentColorPatch.kt) | Replaces ReadEra's yellow with the wallpaper color on Android 12 and later, or green below 12. Another color can be picked in the patches menu. |
| <a id="readera-app-theme"></a>[**App theme**](patches/src/main/kotlin/app/morphe/patches/readera/misc/theme/AppThemePatch.kt) | Adds a black AMOLED theme for the library, menus and Settings, picked in the patches menu. Book pages keep their own colors. |
| <a id="readera-background-listening"></a>[**Background listening**](patches/src/main/kotlin/app/morphe/patches/readera/misc/background/BackgroundListeningPatch.kt) | Keeps Read aloud playing after switching apps or turning the screen off. |
| <a id="readera-clock-and-battery-page-indicators"></a>[**Clock and battery page indicators**](patches/src/main/kotlin/app/morphe/patches/readera/misc/progress/ClockAndBatteryProgressPatch.kt) | Adds Clock and Battery to the Indicator of pages choices, next to line, page number, percent and off. |
| <a id="readera-colored-quotes"></a>[**Colored quotes**](patches/src/main/kotlin/app/morphe/patches/readera/misc/highlightcolors/ColoredQuotesPatch.kt) | Saves selected text as a quote in one of five colors, picked from the text selection menu. |
| <a id="readera-copy-with-source"></a>[**Copy with source**](patches/src/main/kotlin/app/morphe/patches/readera/misc/selection/CopyWithSourcePatch.kt) | Copies selected text with the book title and author. Found under More in the text selection menu. |
| <a id="readera-custom-fonts"></a>[**Custom fonts**](patches/src/main/kotlin/app/morphe/patches/readera/misc/fonts/CustomFontsPatch.kt) | Adds reading fonts from a folder on the device. The folder is picked on ReadEra's Fonts screen. |
| <a id="readera-dictionary-section"></a>[**Dictionary section**](patches/src/main/kotlin/app/morphe/patches/readera/misc/dictionary/DictionarySectionPatch.kt) | Adds a side menu page with the words saved from every book. |
| <a id="readera-dictionary-word-colors"></a>[**Dictionary word colors**](patches/src/main/kotlin/app/morphe/patches/readera/misc/highlightcolors/DictionaryWordColorsPatch.kt) | Saves a selected word to Dictionary in one of five colors. |
| <a id="readera-full-book-descriptions"></a>[**Full book descriptions**](patches/src/main/kotlin/app/morphe/patches/readera/misc/descriptions/FullBookDescriptionsPatch.kt) | Shows the whole book description in About document, including very short and very long ones. |
| <a id="readera-import-log-named-text-files"></a>[**Import log-named text files**](patches/src/main/kotlin/app/morphe/patches/readera/misc/logtext/ImportLogNamedTextFilesPatch.kt) | Adds .txt files to the library even when their name ends in log.txt or json.txt, or they sit in a logs folder. |
| <a id="readera-library-full-screen"></a>[**Library full screen**](patches/src/main/kotlin/app/morphe/patches/readera/misc/fullscreen/LibraryFullScreenPatch.kt) | Hides the status bar and navigation bar in the library, as full-screen mode does in the reader. Turned on in the patches menu. |
| <a id="readera-library-view-modes"></a>[**Library view modes**](patches/src/main/kotlin/app/morphe/patches/readera/misc/viewmode/LibraryViewModesPatch.kt) | Adds Full, Brief, Thumbnails and Grid layouts for book lists to the library menu. |
| <a id="readera-lock-screen-on-read-chapter-aloud"></a>**Lock screen on Read chapter aloud** | Locks the phone when Read chapter aloud starts, and the chapter keeps playing. Turned on in the patches menu. Needs device admin access. |
| <a id="readera-material-3-controls"></a>[**Material 3 controls**](patches/src/main/kotlin/app/morphe/patches/readera/misc/materialcontrols/MaterialControlsPatch.kt) | Gives switches, checkboxes and radio buttons in Settings and dialogs the Material 3 look. |
| <a id="readera-more-sleep-timer-choices"></a>[**More sleep timer choices**](patches/src/main/kotlin/app/morphe/patches/readera/misc/sleeptimer/MoreSleepTimerChoicesPatch.kt) | Adds 5 and 10 minute options to the Read aloud sleep timer, plus Own value for any time from 1 to 60 minutes. |
| <a id="readera-omit-words-and-symbols"></a>[**Omit words and symbols**](patches/src/main/kotlin/app/morphe/patches/readera/misc/speechfilter/OmitWordsAndSymbolsPatch.kt) | Makes Read aloud skip the words and symbols on a list, without changing the book. The list is edited in the patches menu. |
| <a id="readera-open-only-books-and-documents"></a>**Open only books and documents** | Offers ReadEra only for books and documents when you open a file in another app. ZIP and RAR archives no longer open in ReadEra from other apps. FB2, FB3 and AZW books open only when the other app passes on the file name. |
| <a id="readera-page-counter-in-long-chapters"></a>[**Page counter in long chapters**](patches/src/main/kotlin/app/morphe/patches/readera/misc/pagecounter/PageCounterInLongChaptersPatch.kt) | Keeps the page counter next to the chapter title in chapters of 1,000 pages or more. |
| <a id="readera-page-thumbnails"></a>[**Page thumbnails**](patches/src/main/kotlin/app/morphe/patches/readera/misc/minipages/PageThumbnailsPatch.kt) | Adds a button next to the page slider that shows the book's pages as thumbnails. |
| <a id="readera-pause-read-aloud-for-short-sounds"></a>[**Pause Read aloud for short sounds**](patches/src/main/kotlin/app/morphe/patches/readera/misc/audiofocus/PauseReadAloudForShortSoundsPatch.kt) | Pauses Read aloud while another app plays a short sound, such as a notification, and resumes it afterwards. |
| <a id="readera-quotes-and-notes-section"></a>[**Quotes and notes section**](patches/src/main/kotlin/app/morphe/patches/readera/misc/notes/QuotesAndNotesPatch.kt) | Adds a side menu page with the quotes, bookmarks and reviews from every book. Tapping one opens the book at that spot. The top share button sends all listed quotes and reviews. |
| <a id="readera-read-aloud-from-selection"></a>[**Read aloud from selection**](patches/src/main/kotlin/app/morphe/patches/readera/misc/selection/ReadAloudFromSelectionPatch.kt) | Starts Read aloud from the selected text. Found under More in the text selection menu. |
| <a id="readera-read-aloud-notification-controls"></a>[**Read aloud notification controls**](patches/src/main/kotlin/app/morphe/patches/readera/misc/notification/ReadAloudNotificationControlsPatch.kt) | Adds Stop, Previous and Next buttons to the Read aloud notification. On Android 7 to 10 it also counts down the sleep timer. On Android 13 and later a sleep timer button shows the current timer and switches it between Off, 15, 30, 45 and 60 minutes. |
| <a id="readera-read-chapter-aloud"></a>[**Read chapter aloud**](patches/src/main/kotlin/app/morphe/patches/readera/misc/chapterspeech/ReadChapterAloudPatch.kt) | Reads one chapter aloud and stops at its end. Long-press the chapter in Contents to start. |
| <a id="readera-read-footnotes-aloud"></a>[**Read footnotes aloud**](patches/src/main/kotlin/app/morphe/patches/readera/misc/footnotes/ReadFootnotesAloudPatch.kt) | Reads each footnote aloud where the book refers to it, in place of its number. Works in EPUB, FB2 and MOBI books. |
| <a id="readera-remove-nags"></a>[**Remove nags**](patches/src/main/kotlin/app/morphe/patches/readera/misc/nags/RemoveNagsPatch.kt) | Removes the rate-the-app and promotion pop-ups, the Go to Premium button and the Premium rows in the Text to speech and Backup &amp; Restore settings. |
| <a id="readera-search-bookmarks-and-quotes"></a>[**Search bookmarks and quotes**](patches/src/main/kotlin/app/morphe/patches/readera/misc/listsearch/SearchBookmarksAndQuotesPatch.kt) | Adds a search field to the Bookmarks and Quotes tabs inside a book. The tab then lists only rows whose text or note contains what you type. |
| <a id="readera-search-selection-in-book"></a>[**Search selection in book**](patches/src/main/kotlin/app/morphe/patches/readera/misc/selection/SearchSelectionInBookPatch.kt) | Searches the book for the selected text and lists every match. Found under More in the text selection menu. |
| <a id="readera-skip-headers-and-footers"></a>[**Skip headers and footers**](patches/src/main/kotlin/app/morphe/patches/readera/misc/skipheaders/SkipHeadersPatch.kt) | Makes Read aloud skip page headers, footers and page numbers in PDF and DjVu files. |
| <a id="readera-speech-pitch-slider"></a>[**Speech pitch slider**](patches/src/main/kotlin/app/morphe/patches/readera/misc/speechpitch/SpeechPitchSliderPatch.kt) | Adds a voice pitch slider from 0.5x to 2x to Settings &gt; Text to speech (TTS). |
| <a id="readera-speech-rate-slider"></a>[**Speech rate slider**](patches/src/main/kotlin/app/morphe/patches/readera/misc/speechrate/SpeechRateSliderPatch.kt) | Sets Read aloud speed from 0.1x to 4x with a slider on the Speech rate screen. |
| <a id="readera-spoken-sentence-highlight-color"></a>[**Spoken sentence highlight color**](patches/src/main/kotlin/app/morphe/patches/readera/misc/speechhighlight/SpokenSentenceHighlightColorPatch.kt) | Adds a Spoken sentence highlight color row to the hxreborn patches menu. Read aloud paints the sentence it speaks in Stock, Yellow, Green, Blue or Pink. |
| <a id="readera-stop-read-aloud-at-book-end"></a>[**Stop Read aloud at book end**](patches/src/main/kotlin/app/morphe/patches/readera/misc/bookend/StopReadAloudAtBookEndPatch.kt) | Stops Read aloud and removes its notification when the book ends. |

---

## Realme Link (com.realme.link)

<img src="https://publicmetadata.co.uk/com.realme.link" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.8.811.2814 |
| :---: |

| Patch | Details |
|---|---|
| <a id="realme-link-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/realmelink/theme/AmoledThemePatch.kt) | Replaces the light theme with a pure black dark theme. Requires Android 13 or later. |
| <a id="realme-link-bypass-session-expiry"></a>[**Bypass session expiry**](patches/src/main/kotlin/app/morphe/patches/realmelink/session/BypassSessionExpiryPatch.kt) | Stops the session expired prompt and toast. |

---

## RedReader (org.quantumbadger.redreader)

<img src="https://publicmetadata.co.uk/org.quantumbadger.redreader" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.27 |
| :---: |

| Patch | Details |
|---|---|
| <a id="redreader-filter-posts"></a>[**Filter posts**](patches/src/main/kotlin/app/morphe/patches/redreader/layout/filter/FilterPostsPatch.kt) | Filters posts by title keyword, subreddit name, post flair, author or link domain, with regular expression support. |
| <a id="redreader-fix-login"></a>[**Fix login**](patches/src/main/kotlin/app/morphe/patches/redreader/misc/login/FixLoginPatch.kt) | Enables Reddit login without entering a client ID. |

---

## RedReader Alpha (org.quantumbadger.redreaderalpha)

<img src="https://raw.githubusercontent.com/QuantumBadger/RedReader/master/src/main/res/mipmap-xxxhdpi/icon_inv.png" width="48" height="48" align="top" alt="">

**Supported versions:**

| Alpha 375 |
| :---: |

| Patch | Details |
|---|---|
| <a id="redreader-alpha-filter-posts"></a>**Filter posts** | Filters posts by title keyword, subreddit name, post flair, author or link domain, with regular expression support. |
| <a id="redreader-alpha-fix-login"></a>**Fix login** | Enables Reddit login without entering a client ID. |

---

## Resprite (com.fengeon.resprite_desktop)

<img src="https://publicmetadata.co.uk/com.fengeon.resprite_desktop" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.33.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="resprite-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/resprite/misc/premium/UnlockPremiumPatch.kt) | Unlocks every premium feature, including the export limit, symmetry, outline, filters, text, timelapse and custom brushes.<br><sub>Options: Hide Get Premium</sub> |

---

## Ridmik Keyboard (ridmik.keyboard)

<img src="https://publicmetadata.co.uk/ridmik.keyboard" width="48" height="48" align="top" alt="">

**Supported versions:**

| 20.0.0 | 21.1.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="ridmik-keyboard-disable-cut-and-paste-on-long-press"></a>[**Disable cut and paste on long press**](patches/src/main/kotlin/app/morphe/patches/ridmik/misc/longpress/DisableLongPressEditingPatch.kt) | Stops the X, C and V keys from cutting, copying and pasting text when held. |
| <a id="ridmik-keyboard-disable-space-bar-cursor-control"></a>[**Disable space bar cursor control**](patches/src/main/kotlin/app/morphe/patches/ridmik/misc/spacebar/DisableSpaceBarCursorPatch.kt) | Stops the space bar from vibrating and moving the cursor when held. Starts after you turn it on in the Patches menu. |
| <a id="ridmik-keyboard-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/ridmik/ads/RemoveAdsPatch.kt) | Removes banner, full-screen and app-open ads from the keyboard and the app, and sponsored results in GIF search. |

---

## Ringtone Maker (ringtonemaker.musiccutter.customringtones.freeringtonemaker)

<img src="https://publicmetadata.co.uk/ringtonemaker.musiccutter.customringtones.freeringtonemaker" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.02.04.1124 |
| :---: |

| Patch | Details |
|---|---|
| <a id="ringtone-maker-remove-rating-prompts"></a>[**Remove rating prompts**](patches/src/main/kotlin/app/morphe/patches/ringtonemaker/misc/rate/RemoveRatingPromptsPatch.kt) | Removes the prompts asking for a rating. |
| <a id="ringtone-maker-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/ringtonemaker/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium, removes ads, and skips the upgrade screens and the ad consent form at start. |

---

## RISE Sleep Tracker (com.risesci.nyx)

<img src="https://publicmetadata.co.uk/com.risesci.nyx" width="48" height="48" align="top" alt="">

**Supported versions:**

| Android V1.79.4 | Android V1.79.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="rise-sleep-tracker-disable-telemetry"></a>[**Disable telemetry**](patches/src/main/kotlin/app/morphe/patches/rise/misc/telemetry/DisableTelemetryPatch.kt) | Stops crash and error reports from reaching Sentry. |
| <a id="rise-sleep-tracker-disable-usage-tracking"></a>[**Disable usage tracking**](patches/src/main/kotlin/app/morphe/patches/rise/misc/telemetry/DisableUsageTrackingPatch.kt) | Stops app usage events from being uploaded. Local usage tracking remains enabled. |
| <a id="rise-sleep-tracker-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/rise/misc/premium/UnlockPremiumPatch.kt) | Unlocks the energy schedule, habit tools, smart alarm and progress insights. Requires a RISE account. |

---

## RPG Companion App (com.blastervla.rpgcompanion.rpg_companion_app)

<img src="https://publicmetadata.co.uk/com.blastervla.rpgcompanion.rpg_companion_app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.6.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="rpg-companion-app-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/rpgcompanion/misc/ads/RemoveAdsPatch.kt) | Removes banner, interstitial and rewarded video ads and the ad consent form. Cosmetics that cost ad credits can only be bought. |

---

## Rubber Bands (app.rubberbands.fit)

<img src="https://publicmetadata.co.uk/app.rubberbands.fit" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.22 | 4.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="rubber-bands-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/rubberbands/misc/premium/UnlockPremiumPatch.kt) | Unlocks running and logging workouts, progress tracking and personal records. AI workout generation is not included. |

---

## Serializd (com.serializdmobile)

<img src="https://publicmetadata.co.uk/com.serializdmobile" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.1002 | 1.1003 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="serializd-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/serializd/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics and the Playwire advertising SDK from collecting usage data and the advertising ID. |
| <a id="serializd-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/serializd/ads/RemoveAdsPatch.kt) | Removes ad placements and the advertising consent prompt. |
| <a id="serializd-sharpen-launcher-icon"></a>[**Sharpen launcher icon**](patches/src/main/kotlin/app/morphe/patches/serializd/misc/icon/SharpenLauncherIconPatch.kt) | Sharpens the default launcher icon. Alternate icons are unchanged. |

---

## Sheytoon (com.triovent.datingapp)

<img src="https://publicmetadata.co.uk/com.triovent.datingapp" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.8 |
| :---: |

| Patch | Details |
|---|---|
| <a id="sheytoon-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/sheytoon/misc/premium/UnlockPremiumPatch.kt) | Unlocks Sheytoon Select: unlimited likes, superlikes and quick notes, incognito mode, Second Look, and unblurred photos of the people who liked or viewed you. |

---

## Shotsy - GLP-1 Tracker (com.shotsy.app)

<img src="https://publicmetadata.co.uk/com.shotsy.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.9.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="shotsy-glp-1-tracker-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/shotsy/misc/tracking/DisableTrackingPatch.kt) | Stops AppsFlyer, Crashlytics and Firebase Sessions from collecting usage data. |
| <a id="shotsy-glp-1-tracker-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="shotsy-glp-1-tracker-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/shotsy/misc/premium/UnlockPremiumPatch.kt) | Enables Shotsy+ and medication level charts. |

---

## Showly (com.michaldrabik.showly2)

<img src="https://publicmetadata.co.uk/com.michaldrabik.showly2" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.72.0 | 3.73.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="showly-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/showly/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="showly-disable-analytics"></a>[**Disable analytics**](patches/src/main/kotlin/app/morphe/patches/showly/misc/analytics/DisableAnalyticsPatch.kt) | Stops analytics, crash reports, Firebase Remote Config, Play Store update checks and the developer's news notifications. Purchases still connect to Qonversion, without the device ID. Removes the Privacy switches from Settings. |
| <a id="showly-floating-navigation-bar"></a>[**Floating navigation bar**](patches/src/main/kotlin/app/morphe/patches/showly/layout/navigationbar/FloatingNavigationBarPatch.kt) | Shows the bottom tabs in a floating glass bar over the page, with an option for a glass search bar. Blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="showly-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/showly/misc/premium/UnlockPremiumPatch.kt) | Unlocks ad removal, light theme, custom images, list view types, quick ratings, transparent widgets, and the News feed. |

---

## Showly OSS (com.michaldrabik.showly_oss)

<img src="https://raw.githubusercontent.com/1RandomDev/showly-oss/master/app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.28.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="showly-oss-backup-and-restore"></a>[**Backup and restore**](patches/src/main/kotlin/app/morphe/patches/showly/misc/backup/BackupAndRestorePatch.kt) | Adds Export backup and Import backup to Settings. The file holds shows, movies, watched episodes, lists, ratings and settings, without the Trakt sign-in. Showly from Google Play and IzzyOnDroid can read it, and you can import their backups here. |

---

## Shreddit (com.palmtronix.shreddit.v1)

<img src="https://publicmetadata.co.uk/com.palmtronix.shreddit.v1" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.56.261125 |
| :---: |

| Patch | Details |
|---|---|
| <a id="shreddit-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/shreddit/misc/pro/UnlockProPatch.kt) | Unlocks Shreddit Pro Lifetime: all 16 erase standards with up to 7 passes, erase verification, external and OTG storage, file-system metadata erasure, simultaneous and background jobs, passcode and biometric lock, and the dark theme. Removes ads and the Google Play billing connection. |
| <a id="shreddit-work-offline"></a>[**Work offline**](patches/src/main/kotlin/app/morphe/patches/shreddit/misc/offline/WorkOfflinePatch.kt) | Skips the remote settings download and the recovery email upload to the developer's server at launch. Passcode recovery by email still needs a connection. Includes Unlock Pro, which removes ads. |

---

## SHTTPS Marketless (com.phlox.simpleserver.marketless)

<img src="https://publicmetadata.co.uk/com.phlox.simpleserver.marketless" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.4.7 | 3.5.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="shttps-marketless-unlock-plus"></a>[**Unlock PLUS**](patches/src/main/kotlin/app/morphe/patches/shttps/misc/premium/UnlockPlusPatch.kt) | Unlocks remote screen control, control from external apps and auto-shutdown timeouts over 6 hours or off. |

---

## Simkl Lists (com.simkl.lists)

<img src="https://publicmetadata.co.uk/com.simkl.lists" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.6.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="simkl-lists-open-imdb-and-tmdb-links"></a>[**Open IMDb and TMDB links**](patches/src/main/kotlin/app/morphe/patches/simkl/links/OpenImdbAndTmdbLinksPatch.kt) | Offers Simkl for IMDb and TMDB movie and show links and opens the title's search result. |

---

## Simple Calendar (com.simplemobiletools.calendar)

<img src="https://publicmetadata.co.uk/com.simplemobiletools.calendar" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.1.6 |
| :---: |

| Patch | Details |
|---|---|
| <a id="simple-calendar-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="simple-calendar-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Simple Camera (com.simplemobiletools.camera)

<img src="https://publicmetadata.co.uk/com.simplemobiletools.camera" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.1.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="simple-camera-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="simple-camera-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Simple Contacts (com.simplemobiletools.contacts)

<img src="https://publicmetadata.co.uk/com.simplemobiletools.contacts" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.1.5.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="simple-contacts-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="simple-contacts-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Simple File Manager (com.simplemobiletools.filemanager)

<img src="https://publicmetadata.co.uk/com.simplemobiletools.filemanager" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.4.8 |
| :---: |

| Patch | Details |
|---|---|
| <a id="simple-file-manager-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="simple-file-manager-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Simple Flashlight (com.simplemobiletools.flashlight)

<img src="https://publicmetadata.co.uk/com.simplemobiletools.flashlight" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.1.3 |
| :---: |

| Patch | Details |
|---|---|
| <a id="simple-flashlight-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="simple-flashlight-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Simple Gallery (com.simplemobiletools.gallery)

<img src="https://publicmetadata.co.uk/com.simplemobiletools.gallery" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.1.16 |
| :---: |

| Patch | Details |
|---|---|
| <a id="simple-gallery-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="simple-gallery-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Simple Music Player (com.simplemobiletools.musicplayer)

<img src="https://publicmetadata.co.uk/com.simplemobiletools.musicplayer" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.1.3 |
| :---: |

| Patch | Details |
|---|---|
| <a id="simple-music-player-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="simple-music-player-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Simple Voice Recorder (com.simplemobiletools.voicerecorder)

<img src="https://publicmetadata.co.uk/com.simplemobiletools.voicerecorder" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.1.6.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="simple-voice-recorder-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="simple-voice-recorder-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## Siro: Data Usage Monitor (com.mosh.siro)

<img src="https://publicmetadata.co.uk/com.mosh.siro" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.0.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="siro-data-usage-monitor-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/siro/misc/premium/UnlockProPatch.kt) | Unlocks Siro Pro, including all widget styles and themes. |

---

## Smart Voice Recorder (com.andrwq.recorder)

<img src="https://publicmetadata.co.uk/com.andrwq.recorder" width="48" height="48" align="top" alt="">

**Supported versions:**

| 14.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="smart-voice-recorder-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/smartvoicerecorder/ads/RemoveAdsPatch.kt) | Removes the recorder banner, the ad on the recording preview and the ad consent form. |

---

## Snapseed (com.niksoftware.snapseed)

<img src="https://publicmetadata.co.uk/com.niksoftware.snapseed" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.2.6.1046503647 |
| :---: |

| Patch | Details |
|---|---|
| <a id="snapseed-disable-analytics"></a>[**Disable analytics**](patches/src/main/kotlin/app/morphe/patches/snapseed/misc/analytics/DisableAnalyticsPatch.kt) | Stops usage, performance and crash reports to Google. |
| <a id="snapseed-disable-prompts"></a>[**Disable prompts**](patches/src/main/kotlin/app/morphe/patches/snapseed/misc/prompts/DisablePromptsPatch.kt) | Removes update screens, the age survey, Google Play rating requests and the release notes banner. |
| <a id="snapseed-export-folder"></a>[**Export folder**](patches/src/main/kotlin/app/morphe/patches/snapseed/misc/export/ExportFolderPatch.kt) | Saves edited photos, camera shots and layouts to a folder under Pictures that you choose in the patches menu. |
| <a id="snapseed-file-browser"></a>[**File browser**](patches/src/main/kotlin/app/morphe/patches/snapseed/misc/files/FileBrowserPatch.kt) | Opens the file browser when you add photos, with every folder and SD card. |
| <a id="snapseed-more-crop-ratios"></a>[**More crop ratios**](patches/src/main/kotlin/app/morphe/patches/snapseed/misc/crop/CropRatiosPatch.kt) | Adds crop ratios 65:24 (XPan), 20:9 and 8:7, each in landscape and portrait. |
| <a id="snapseed-more-export-sizes"></a>[**More export sizes**](patches/src/main/kotlin/app/morphe/patches/snapseed/misc/export/ExportSizesPatch.kt) | Adds 2500 px and 3000 px to Image sizing. Choose others from 1080 px to 8000 px in the patches menu. |
| <a id="snapseed-plain-font"></a>[**Plain font**](patches/src/main/kotlin/app/morphe/patches/snapseed/misc/font/PlainFontPatch.kt) | Replaces the typewriter font in menus and tools with the app's plain font. |
| <a id="snapseed-restore-missing-features"></a>[**Restore missing features**](patches/src/main/kotlin/app/morphe/patches/snapseed/misc/features/RestoreMissingFeaturesPatch.kt) | Brings back features that patched apps lose, such as Layouts, Denoise, camera RAW, tool sorting, screen density and the language picker. |
| <a id="snapseed-unlock-hidden-features"></a>[**Unlock hidden features**](patches/src/main/kotlin/app/morphe/patches/snapseed/misc/features/UnlockHiddenFeaturesPatch.kt) | Adds a one-tap Auto button, more Layouts tools, camera focus peaking and denoise, recent photos, star ratings, frames outside the photo, color palettes, export settings, last edits for several photos and full HEIC photo data. |

---

## Spike Stats - Valorant Tracker (crocusgames.com.spikestats)

<img src="https://publicmetadata.co.uk/crocusgames.com.spikestats" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.0.554 |
| :---: |

| Patch | Details |
|---|---|
| <a id="spike-stats-valorant-tracker-remove-banner-ads"></a>[**Remove banner ads**](patches/src/main/kotlin/app/morphe/patches/spikestats/ads/RemoveBannerAdsPatch.kt) | Removes banner ads from match summaries and details. |
| <a id="spike-stats-valorant-tracker-remove-full-screen-ads"></a>[**Remove full-screen ads**](patches/src/main/kotlin/app/morphe/patches/spikestats/ads/RemoveFullScreenAdsPatch.kt) | Removes the full-screen ads shown when opening a match. |

---

## SQCOM (com.sqcom.shangqing)

<img src="https://publicmetadata.co.uk/com.sqcom.shangqing" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.1.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="sqcom-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="sqcom-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/sqcom/ads/HideAdsPatch.kt) | Removes splash, banner, native, interstitial and rewarded ads, and the ad consent prompt. |

---

## STEEZY (co.steezy.app)

<img src="https://publicmetadata.co.uk/co.steezy.app" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.23.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="steezy-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/steezy/misc/tracking/DisableTrackingPatch.kt) | Stops RudderStack, Branch, Firebase Sessions and Crashlytics from collecting usage data. |
| <a id="steezy-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="steezy-hide-upgrade-promotions"></a>[**Hide upgrade promotions**](patches/src/main/kotlin/app/morphe/patches/steezy/misc/upselling/HideUpgradePromotionsPatch.kt) | Skips the subscription offer shown after sign-up. |
| <a id="steezy-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/steezy/misc/premium/UnlockPremiumPatch.kt) | Unlocks all classes and programs. Requires a STEEZY account. |

---

## Storywise (com.storywise.storywise)

<img src="https://publicmetadata.co.uk/com.storywise.storywise" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.0.3 | 1.0.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="storywise-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="storywise-remove-forced-update"></a>[**Remove forced update**](patches/src/main/kotlin/app/morphe/patches/storywise/misc/update/RemoveForcedUpdatePatch.kt) | Removes the update screen that blocks the app when a newer build is published. |
| <a id="storywise-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/storywise/misc/premium/UnlockPremiumPatch.kt) | Unlocks locked lessons, quizzes and the full Report Card without a pass. The server caps the AI tutor at five questions a day and withholds lectures and live sessions. Signing in requires GmsCore support. |

---

## Sygic (com.sygic.aura)

<img src="https://publicmetadata.co.uk/com.sygic.aura" width="48" height="48" align="top" alt="">

**Supported versions:**

| 26.7.2-123554 | 26.8.1-124997 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="sygic-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="sygic-remove-unit-switch-prompts"></a>[**Remove unit switch prompts**](patches/src/main/kotlin/app/morphe/patches/sygic/misc/units/RemoveUnitSwitchPromptsPatch.kt) | Keeps the chosen distance units without asking to switch to the units of the current country. |
| <a id="sygic-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/sygic/misc/premium/UnlockPremiumPatch.kt) | Unlocks Premium+ features, including live traffic, speed cameras and Motorbike mode. Removes ads, upgrade banners and full-screen promotions. |

---

## Symfonium (app.symfonik.music.player)

<img src="https://publicmetadata.co.uk/app.symfonik.music.player" width="48" height="48" align="top" alt="">

**Supported versions:**

| 15.1.0 | 16.0.0 | [15.1.0 TV](https://www.apkmirror.com/apk/tolriq/symfonium-music-player-cast-android-tv/symfonium-music-player-cast-android-tv-15-1-0-tv-release/ "Download stock APK") | 16.0.0 TV |
| :---: | :---: | :---: | :---: |

Always verify the downloaded APK's SHA-256 against a trusted checksum before patching.

| Patch | Details |
|---|---|
| <a id="symfonium-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/symfonium/misc/premium/UnlockPremiumPatch.kt) | Unlocks all premium features. |

---

## TeraBox (com.dubox.drive)

<img src="https://publicmetadata.co.uk/com.dubox.drive" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.31.0 | 4.32.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="terabox-clone-app"></a>[**Clone app**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/clone/CloneAppPatch.kt) | Installs TeraBox as a separate app alongside the original, with its own account. Each copy needs a different clone number.<br><sub>Options: Package name, App name</sub> |
| <a id="terabox-download-generated-files"></a>[**Download generated files**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/ai/DownloadAiFilesPatch.kt) | Downloads files generated in TeraBox chat to the Downloads folder. |
| <a id="terabox-fix-google-login"></a>[**Fix Google login**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/login/FixGoogleLoginPatch.kt) | Restores signing in with a Google account. |
| <a id="terabox-fix-transfers-over-vpn"></a>[**Fix transfers over VPN**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/fix/vpn/FixTransfersOverVpnPatch.kt) | Runs uploads, downloads and saves from shared links while a VPN is active. |
| <a id="terabox-gmscore-support"></a>[**GmsCore support**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/gms/GmsCoreSupportPatch.kt) | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="terabox-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/terabox/ads/HideAdsPatch.kt) | Removes feed, banner and video ads, plus interstitial and app-open ads. Rewarded ads still play when requested from Benefits. |
| <a id="terabox-hide-consent-form"></a>[**Hide consent form**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/consent/HideConsentFormPatch.kt) | Hides the ad consent form shown at startup. |
| <a id="terabox-hide-home-feed"></a>[**Hide home feed**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/homefeed/HideHomeFeedPatch.kt) | Removes recommended videos from Home and suggested titles from the search box. |
| <a id="terabox-hide-home-shortcuts"></a>[**Hide home shortcuts**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/shortcuts/HideHomeShortcutsPatch.kt) | Removes the Trending and Short Drama icons from Home and More, and Translate where it appears. Options hide the Creative Generation, Signature, PDF Encryption and Add Watermark icons too.<br><sub>Options: Hide Creative Generation, Hide Translate, Hide Signature, +4 more</sub> |
| <a id="terabox-hide-navigation-buttons"></a>[**Hide navigation buttons**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/navigation/HideNavigationButtonsPatch.kt) | Removes Home, Tera AI or Discover from the bottom bar. Without Home, TeraBox opens on Files.<br><sub>Options: Hide Home, Hide Tera AI, Hide Discover</sub> |
| <a id="terabox-hide-pending-backup-card"></a>[**Hide pending backup card**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/backup/HidePendingBackupCardPatch.kt) | Removes the pending backup card and the camera upload prompt from the top of the Transfer List. |
| <a id="terabox-hide-promotions"></a>[**Hide promotions**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/promotions/HidePromotionsPatch.kt) | Removes Premium and sale offers, plus prize and campaign cards, speed-up prompts, floating invites, coupon popups, rating prompts and the import banner on Files. |
| <a id="terabox-hide-reminders-and-toolbar"></a>[**Hide reminders and toolbar**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/notifications/HideRemindersPatch.kt) | Removes the permanent toolbar and the photo, video, storage and widget reminders from notifications. Android 11 and older keep a plain silent notification. |
| <a id="terabox-hide-video-recommendations"></a>[**Hide video recommendations**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/recommendations/HideVideoRecommendationsPatch.kt) | Removes recommendations below the player. |
| <a id="terabox-multi-line-file-names"></a>[**Multi-line file names**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/filenames/MultiLineFileNamesPatch.kt) | Shows long file names on up to three lines in Files and search results. |
| <a id="terabox-remove-recent-panel"></a>[**Remove recent panel**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/recent/RemoveRecentPanelPatch.kt) | Removes Recent, Starred and Offline from Home. |
| <a id="terabox-show-backup-count"></a>[**Show backup count**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/backup/ShowBackupCountPatch.kt) | Shows remaining files on Home and Photos, including paused backups. |
| <a id="terabox-sort-by-original-date"></a>[**Sort by original date**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/sort/SortByOriginalDatePatch.kt) | Sorts and displays files by their original modification dates. |
| <a id="terabox-start-page"></a>[**Start page**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/startpage/StartPagePatch.kt) | Opens TeraBox on Home or Files.<br><sub>Options: Start page</sub> |
| <a id="terabox-unlock-premium-plus"></a>[**Unlock Premium Plus**](patches/src/main/kotlin/app/morphe/patches/terabox/misc/premium/UnlockPremiumPatch.kt) | Unlocks HD, 3x speed and uploads, with HD up to original quality. HD buffers faster over parallel connections. |

---

## The Wonder Weeks - Baby Leaps (org.twisevictory.apps.ex)

<img src="https://publicmetadata.co.uk/org.twisevictory.apps.ex" width="48" height="48" align="top" alt="">

**Supported versions:**

| 14.0.3 | 14.1.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="the-wonder-weeks-baby-leaps-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/wonderweeks/misc/premium/UnlockPremiumPatch.kt) | Opens leap content without a subscription. Community needs a server-side subscription. |

---

## TradingView (com.tradingview.tradingviewapp)

<img src="https://publicmetadata.co.uk/com.tradingview.tradingviewapp" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.20.87.2.1002610 | 1.20.89.0.1002655 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="tradingview-disable-analytics"></a>[**Disable analytics**](patches/src/main/kotlin/app/morphe/patches/tradingview/misc/analytics/DisableAnalyticsPatch.kt) | Disables Firebase Analytics and Sessions, Snowplow, network telemetry and the advertising ID. |
| <a id="tradingview-fix-google-sign-in"></a>[**Fix Google sign-in**](patches/src/main/kotlin/app/morphe/patches/tradingview/misc/signin/FixGoogleSignInPatch.kt) | Signs in with Google through a web page. |
| <a id="tradingview-floating-navigation-bar"></a>[**Floating navigation bar**](patches/src/main/kotlin/app/morphe/patches/tradingview/layout/navigationbar/FloatingNavigationBarPatch.kt) | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. Starts after you turn it on in the Patches menu. |
| <a id="tradingview-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="tradingview-hide-buy-and-sell-bar"></a>[**Hide Buy and Sell bar**](patches/src/main/kotlin/app/morphe/patches/tradingview/layout/buysellbar/HideBuySellBarPatch.kt) | Hides the Buy and Sell bar below the chart until you prepare an order. Needs TradingView 1.20.87.2. Starts after you turn it on in the Patches menu. |
| <a id="tradingview-hide-community-tab"></a>[**Hide Community tab**](patches/src/main/kotlin/app/morphe/patches/tradingview/layout/community/HideCommunityTabPatch.kt) | Hides the Community tab from the bottom bar. Starts after you turn it on in the Patches menu. |
| <a id="tradingview-hide-minds-and-ideas-tabs"></a>[**Hide Minds and Ideas tabs**](patches/src/main/kotlin/app/morphe/patches/tradingview/layout/symbol/HideMindsIdeasTabsPatch.kt) | Hides the Minds and Ideas tabs on symbol pages. Starts after you turn it on in the Patches menu. |
| <a id="tradingview-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/tradingview/ads/HideAdsPatch.kt) | Hides the ads and upgrade cards in the Ideas and Community feeds. |
| <a id="tradingview-hide-broker-ui"></a>[**Hide broker UI**](patches/src/main/kotlin/app/morphe/patches/tradingview/misc/brokers/HideBrokerUiPatch.kt) | Hides Trade actions, broker entry points and connect prompts across Explore, symbol pages and the chart. |
| <a id="tradingview-hide-referral-and-rating-rows"></a>[**Hide referral and rating rows**](patches/src/main/kotlin/app/morphe/patches/tradingview/layout/menu/HideMenuRowsPatch.kt) | Hides Refer a friend and Rate us in the Menu tab. |
| <a id="tradingview-hide-upgrade-promotions"></a>[**Hide upgrade promotions**](patches/src/main/kotlin/app/morphe/patches/tradingview/misc/upselling/HideUpgradePromotionsPatch.kt) | Hides the Upgrade button, plan banners, subscription card, full-screen sale offers and paywalls. Shows a short message when your plan blocks an action. Extra indicators, watchlists, flag colors, alerts, second and tick intervals, and intraday replay are not unlocked. |
| <a id="tradingview-hide-watchlist-bar"></a>[**Hide watchlist bar**](patches/src/main/kotlin/app/morphe/patches/tradingview/layout/watchlist/HideWatchlistBarPatch.kt) | Hides Add list on free and signed-out accounts, and the watchlist bar when only one watchlist exists. Paid plans keep the bar. Starts after you turn it on in the Patches menu. |
| <a id="tradingview-material-you-colors"></a>[**Material You colors**](patches/src/main/kotlin/app/morphe/patches/tradingview/misc/theme/MaterialYouColorsPatch.kt) | Adds Neutral, Balance and Vivid color styles that follow your wallpaper. Requires Android 12 or later. Starts after you pick a style in the Patches menu. |
| <a id="tradingview-remove-rating-prompt"></a>[**Remove rating prompt**](patches/src/main/kotlin/app/morphe/patches/tradingview/misc/rating/RemoveRatingPromptPatch.kt) | Removes the star rating dialog that opens at launch. |
| <a id="tradingview-show-ultimate-badge"></a>[**Show Ultimate badge**](patches/src/main/kotlin/app/morphe/patches/tradingview/layout/badge/ShowUltimateBadgePatch.kt) | Shows the Ultimate badge next to your username in the Menu tab and on your profile. Only you see it, and it unlocks nothing. Starts after you turn it on in the Patches menu. |
| <a id="tradingview-skip-chart-tour"></a>[**Skip chart tour**](patches/src/main/kotlin/app/morphe/patches/tradingview/chart/tutorial/SkipChartTourPatch.kt) | Skips the toolbar tour that covers the chart on first use and after app updates. |
| <a id="tradingview-skip-sign-up-screen"></a>[**Skip sign-up screen**](patches/src/main/kotlin/app/morphe/patches/tradingview/misc/onboarding/SkipSignUpPatch.kt) | Opens the app without signing in. Sign in later from the menu. |
| <a id="tradingview-spoof-signature"></a>[**Spoof signature**](patches/src/main/kotlin/app/morphe/patches/tradingview/misc/fix/signature/SpoofSignaturePatch.kt) | Enables push notifications for alerts. |
| <a id="tradingview-start-tab"></a>[**Start tab**](patches/src/main/kotlin/app/morphe/patches/tradingview/layout/starttab/StartTabPatch.kt) | Opens the app on the tab you choose in the Patches menu. Watchlist until you change it. |
| <a id="tradingview-unlock-chart-features"></a>[**Unlock chart features**](patches/src/main/kotlin/app/morphe/patches/tradingview/chart/UnlockChartFeaturesPatch.kt) | Unlocks layouts with up to 8 charts, more than 3 indicators and 30 drawings per chart, bar replay on intraday timeframes and the Renko, Kagi, Point &amp; Figure, Line break, Range, Volume candles and HLC area chart types. Any minute or hour interval works, such as 2 minutes or 7 hours, with most built-in indicators. Alerts, watchlists, profile indicators and second or tick intervals follow your plan. Live charts refresh every second, or at a slower speed you pick in the Patches menu. |

---

## Trainline (com.thetrainline)

<img src="https://publicmetadata.co.uk/com.thetrainline" width="48" height="48" align="top" alt="">

**Supported versions:**

| 443.0.0.186294 | 445.0.0.187228 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="trainline-disable-ad-sdks"></a>[**Disable ad SDKs**](patches/src/main/kotlin/app/morphe/patches/trainline/ads/DisableAdSdksPatch.kt) | Stops Google Mobile Ads and OpenWrap from starting with the app. |
| <a id="trainline-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/trainline/tracking/DisableTrackingPatch.kt) | Stops Branch and Firebase Crashlytics from sending data. |
| <a id="trainline-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/trainline/ads/HideAdsPatch.kt) | Removes the adverts shown between search results. |
| <a id="trainline-show-24-hour-times"></a>[**Show 24-hour times**](patches/src/main/kotlin/app/morphe/patches/trainline/times/Show24HourTimesPatch.kt) | Shows an afternoon train as 15:49 when the phone uses the 12-hour clock. |

---

## Transparent clock & weather (com.droid27.transparentclockweather)

<img src="https://publicmetadata.co.uk/com.droid27.transparentclockweather" width="48" height="48" align="top" alt="">

**Supported versions:**

| 9.19.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="transparent-clock-weather-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/transparentclock/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics and Singular from collecting usage data, and disables Crashlytics. |
| <a id="transparent-clock-weather-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/transparentclock/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium features and removes ads. Premium themes and widgets downloaded from Google Play are not included. |

---

## TunnelDOOM VPN (com.tunneldoom.http)

<img src="https://publicmetadata.co.uk/com.tunneldoom.http" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.3.8 | 4.4.1 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="tunneldoom-vpn-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/tunneldoom/misc/ads/RemoveAdsPatch.kt) | Removes app open, banner, interstitial and rewarded ads and the ad consent form. |
| <a id="tunneldoom-vpn-remove-time-limit"></a>[**Remove time limit**](patches/src/main/kotlin/app/morphe/patches/tunneldoom/misc/time/RemoveTimeLimitPatch.kt) | Keeps the VPN connected without adding time by watching ads. |

---

## U Dictionary (com.youdao.hindict)

<img src="https://publicmetadata.co.uk/com.youdao.hindict" width="48" height="48" align="top" alt="">

**Supported versions:**

| 6.7.7 |
| :---: |

| Patch | Details |
|---|---|
| <a id="u-dictionary-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/udictionary/misc/tracking/DisableTrackingPatch.kt) | Stops AppsFlyer, Firebase Analytics and Crashlytics from collecting usage and crash data. |
| <a id="u-dictionary-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/udictionary/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro features and removes ads. |

---

## Ultimate Guitar (com.ultimateguitar.tabs)

<img src="https://publicmetadata.co.uk/com.ultimateguitar.tabs" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.3.38 |
| :---: |

| Patch | Details |
|---|---|
| <a id="ultimate-guitar-disable-ad-sdks"></a>[**Disable ad SDKs**](patches/src/main/kotlin/app/morphe/patches/ultimateguitar/misc/ads/DisableAdSdksPatch.kt) | Stops AdMob, AppLovin, Unity Ads, Vungle and Facebook Audience Network from starting with the app. |
| <a id="ultimate-guitar-fix-silent-audio"></a>[**Fix silent audio**](patches/src/main/kotlin/app/morphe/patches/ultimateguitar/misc/fix/audio/FixSilentAudioPatch.kt) | Keeps strumming patterns audible after a long pause on phones where they go silent until the app is restarted. |
| <a id="ultimate-guitar-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="ultimate-guitar-skip-feature-tours"></a>[**Skip feature tours**](patches/src/main/kotlin/app/morphe/patches/ultimateguitar/misc/tour/SkipFeatureToursPatch.kt) | Skips the feature tours with skill questions and offers that open with the app. The first start keeps its tour. |
| <a id="ultimate-guitar-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/ultimateguitar/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro, Sing and Practice features and removes ads. Paid course lessons and Songbooks are not unlocked. |

---

## ULTIMEA (com.dynanic.ultimea)

<img src="https://publicmetadata.co.uk/com.dynanic.ultimea" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.4.4 | 1.4.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="ultimea-accent-color"></a>[**Accent color**](patches/src/main/kotlin/app/morphe/patches/ultimea/misc/theme/AccentColorPatch.kt) | Changes accent colors with a chosen color or Material You. |
| <a id="ultimea-dark-theme"></a>[**Dark theme**](patches/src/main/kotlin/app/morphe/patches/ultimea/misc/theme/DarkThemePatch.kt) | Adds dark and AMOLED themes with light text and controls. |
| <a id="ultimea-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/ultimea/misc/tracking/DisableTrackingPatch.kt) | Disables Firebase Analytics, Crashlytics, Logan and usage event uploads. |
| <a id="ultimea-fine-equalizer"></a>[**Fine equalizer**](patches/src/main/kotlin/app/morphe/patches/ultimea/misc/equalizer/FineEqualizerPatch.kt) | Adds 0.1 dB bands, band values and Undo to the equalizer screen. On a mount install, presets are shared as text instead of a file. |
| <a id="ultimea-local-equalizer-presets"></a>[**Local equalizer presets**](patches/src/main/kotlin/app/morphe/patches/ultimea/misc/presets/LocalEqualizerPresetsPatch.kt) | Adds named local curves with duplicate, export and import actions. |
| <a id="ultimea-remove-distractions"></a>[**Remove distractions**](patches/src/main/kotlin/app/morphe/patches/ultimea/misc/distractions/RemoveDistractionsPatch.kt) | Removes community, message and support entries. |
| <a id="ultimea-remove-popups"></a>[**Remove popups**](patches/src/main/kotlin/app/morphe/patches/ultimea/misc/popups/RemovePopupsPatch.kt) | Removes promotional and rating popups. |
| <a id="ultimea-stop-firmware-reminders"></a>[**Stop firmware reminders**](patches/src/main/kotlin/app/morphe/patches/ultimea/misc/firmware/StopFirmwareRemindersPatch.kt) | Stops automatic firmware reminders. Keeps manual update checks. |
| <a id="ultimea-xupmix"></a>[**Xupmix**](patches/src/main/kotlin/app/morphe/patches/ultimea/misc/controls/XupmixPatch.kt) | Enables Xupmix control on Poseidon D80. |

---

## UPTCL (com.ufoneselfcare)

<img src="https://publicmetadata.co.uk/com.ufoneselfcare" width="48" height="48" align="top" alt="">

**Supported versions:**

| 11.0.42 | 11.0.41 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="uptcl-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/uptcl/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Firebase Sessions, Facebook, TikTok and the app's own event reporting from collecting usage data. |
| <a id="uptcl-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/uptcl/ads/HideAdsPatch.kt) | Hides banner, native and full-screen ads. |
| <a id="uptcl-hide-launch-promotion"></a>[**Hide launch promotion**](patches/src/main/kotlin/app/morphe/patches/uptcl/misc/promotion/HideLaunchPromotionPatch.kt) | Hides the promotional banner and video on the launch splash screen and the full-screen offer on the home screen. |
| <a id="uptcl-match-system-bar-color"></a>[**Match system bar color**](patches/src/main/kotlin/app/morphe/patches/uptcl/misc/systembars/MatchSystemBarColorPatch.kt) | Colors the status bar and navigation bar white to match the app's screens. |
| <a id="uptcl-remove-forced-update"></a>[**Remove forced update**](patches/src/main/kotlin/app/morphe/patches/uptcl/misc/update/RemoveForcedUpdatePatch.kt) | Removes the update prompts that block the app at launch. |

---

## USA VPN (vpn.usa_tap2free)

<img src="https://publicmetadata.co.uk/vpn.usa_tap2free" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.176 |
| :---: |

| Patch | Details |
|---|---|
| <a id="usa-vpn-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/usavpn/misc/premium/UnlockPremiumPatch.kt) | Unlocks PRO servers and removes ads and the connection time limit. |

---

## Viber (com.viber.voip)

<img src="https://publicmetadata.co.uk/com.viber.voip" width="48" height="48" align="top" alt="">

**Supported versions:**

| 29.11.2.0 | 29.9.0.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="viber-change-header"></a>[**Change header**](patches/src/main/kotlin/app/morphe/patches/viber/layout/header/ChangeHeaderPatch.kt) | Replaces the Rakuten Viber logo in the top bar with the word Viber. The patches menu also offers the Viber icon with or without the word, and the original logo. |
| <a id="viber-chat-backup-to-file"></a>[**Chat backup to file**](patches/src/main/kotlin/app/morphe/patches/viber/misc/chatbackup/ChatBackupToFilePatch.kt) | Adds a Chat backups screen to the patches menu. Back up chats saves messages to a file you choose and Restore chats reads them back, without Google Drive. Scheduled backups save to a folder on a timer while Viber is open. |
| <a id="viber-clone-app"></a>[**Clone app**](patches/src/main/kotlin/app/morphe/patches/viber/misc/clone/CloneAppPatch.kt) | Installs Viber as a separate app with its own data. The copy starts as a linked device when Link as secondary device is included. Also applies Spoof signature.<br><sub>Options: Package name, App name</sub> |
| <a id="viber-compact-chatgpt-replies"></a>[**Compact ChatGPT replies**](patches/src/main/kotlin/app/morphe/patches/viber/layout/ai/CompactChatGptRepliesPatch.kt) | Shows ChatGPT text replies in chats as one line with an Expand link that opens the reply, the quoted message and the rating buttons, all in the normal message bubble. |
| <a id="viber-disable-ai-features"></a>[**Disable AI features**](patches/src/main/kotlin/app/morphe/patches/viber/layout/ai/DisableAiFeaturesPatch.kt) | Removes AI, Viber's bot chats, Dailies and inline Translate, and hides ChatGPT replies in chats behind a Show reply link. |
| <a id="viber-disable-analytics"></a>[**Disable analytics**](patches/src/main/kotlin/app/morphe/patches/viber/misc/analytics/DisableAnalyticsPatch.kt) | Stops Viber's own analytics, Mixpanel, Adjust, Braze, Firebase, Crashlytics and Snap Kit from collecting and sending usage data, and stops Meta Audience Network from starting with the app. |
| <a id="viber-disable-update-prompts"></a>[**Disable update prompts**](patches/src/main/kotlin/app/morphe/patches/viber/misc/updates/DisableUpdatePromptsPatch.kt) | Stops the Google Play update dialog, the suggested and required upgrade dialogs and the update request on links this version can't open. Viber's servers can still stop serving an old version. |
| <a id="viber-disappearing-media-privacy"></a>[**Disappearing media privacy**](patches/src/main/kotlin/app/morphe/patches/viber/layout/mediaprivacy/DisappearingMediaPrivacyPatch.kt) | Stops screenshot alerts and opening reports for disappearing messages. Opening reports resume once you read a newer message in that chat. |
| <a id="viber-enable-viber-plus-features"></a>[**Enable Viber Plus features**](patches/src/main/kotlin/app/morphe/patches/viber/misc/premium/UnlockViberPlusPatch.kt) | Enables Viber Plus app icons and the typing privacy switch. The Plus badge and Invisible Mode need a paid subscription. |
| <a id="viber-explain-google-drive-errors"></a>[**Explain Google Drive errors**](patches/src/main/kotlin/app/morphe/patches/viber/misc/drive/ExplainDriveErrorsPatch.kt) | Shows how to fix Google Drive backup and restore errors when GmsCore support is not applied. |
| <a id="viber-export-contact-photos"></a>[**Export contact photos**](patches/src/main/kotlin/app/morphe/patches/viber/misc/contactphotos/ExportContactPhotosPatch.kt) | Saves your contacts' Viber photos to a folder you choose, named by phone number. |
| <a id="viber-filter-business-chats"></a>[**Filter business chats**](patches/src/main/kotlin/app/morphe/patches/viber/layout/business/FilterBusinessChatsPatch.kt) | Filters selected business chats after reading and removes inbox discovery prompts. Shows unread chats and verification-code chats. |
| <a id="viber-fix-chat-time-after-draft"></a>[**Fix chat time after draft**](patches/src/main/kotlin/app/morphe/patches/viber/misc/drafttime/FixDraftChatTimePatch.kt) | Restores a chat's last message time and list position when you delete its draft. |
| <a id="viber-floating-navigation-bar"></a>[**Floating navigation bar**](patches/src/main/kotlin/app/morphe/patches/viber/layout/navigation/FloatingNavigationBarPatch.kt) | Shows the bottom tabs in a floating bar over the page, as Liquid glass or Material 3. Glass blur requires Android 12 or later, and the glass lens requires Android 13 or later. |
| <a id="viber-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Google Drive backup and restore work only with this patch. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="viber-hide-more-screen-items"></a>[**Hide More screen items**](patches/src/main/kotlin/app/morphe/patches/viber/layout/more/HideMoreItemsPatch.kt) | Hides selected entries from the main screen and More screen.<br><sub>Options: Hide About and FAQ, Hide Business Account, Hide Caller ID, +12 more</sub> |
| <a id="viber-hide-polish-message"></a>[**Hide Polish message**](patches/src/main/kotlin/app/morphe/patches/viber/layout/polish/HidePolishMessagePatch.kt) | Hides the AI Polish message button above the message input. |
| <a id="viber-hide-viber-dating"></a>[**Hide Viber Dating**](patches/src/main/kotlin/app/morphe/patches/viber/layout/dating/HideViberDatingPatch.kt) | Hides the Viber Dating entry in Settings and the Start dating banner in Chats, and sets the top bar dating icon to Hide by default. |
| <a id="viber-hide-viber-out-and-channel-promotions"></a>[**Hide Viber Out and channel promotions**](patches/src/main/kotlin/app/morphe/patches/viber/layout/promotions/HidePromotionsPatch.kt) | Hides the Viber Out banners and intro on the Calls tab and keypad, and the channel and bot suggestions in the chat list. |
| <a id="viber-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/viber/ads/HideAdsPatch.kt) | Hides ads in the chat list, the More screen, Explore, search and after calls. |
| <a id="viber-hide-foldered-groups"></a>[**Hide foldered groups**](patches/src/main/kotlin/app/morphe/patches/viber/layout/folderedgroups/HideFolderedGroupsPatch.kt) | Hides groups and communities in your folders from the All tab. Turn it on in the patches menu. |
| <a id="viber-hide-image-remix"></a>[**Hide image remix**](patches/src/main/kotlin/app/morphe/patches/viber/layout/remix/HideImageRemixPatch.kt) | Hides Remix actions and the Remix introduction popup on images. |
| <a id="viber-hide-navigation-buttons"></a>[**Hide navigation buttons**](patches/src/main/kotlin/app/morphe/patches/viber/layout/navigation/HideNavigationButtonsPatch.kt) | Hides the chosen tabs from the bottom bar. |
| <a id="viber-ignore-accents-in-contact-search"></a>[**Ignore accents in contact search**](patches/src/main/kotlin/app/morphe/patches/viber/misc/contactsearch/IgnoreAccentsInContactSearchPatch.kt) | Matches accented contact names when the search has no accents. |
| <a id="viber-keep-deleted-messages"></a>[**Keep deleted messages**](patches/src/main/kotlin/app/morphe/patches/viber/misc/keepdeleted/KeepDeletedMessagesPatch.kt) | Keeps incoming messages the sender deleted for everyone and marks them as deleted. Wins over Remove deleted message notices for those messages. |
| <a id="viber-keep-edit-history"></a>[**Keep edit history**](patches/src/main/kotlin/app/morphe/patches/viber/misc/edithistory/KeepEditHistoryPatch.kt) | Keeps earlier versions of messages that you or other people edit and adds Edit history to the message menu. Saves the versions on this device, outside Viber backups. |
| <a id="viber-link-as-secondary-device"></a>[**Link as secondary device**](patches/src/main/kotlin/app/morphe/patches/viber/misc/secondary/LinkAsSecondaryDevicePatch.kt) | Starts a Clone app copy as a device linked to your main Viber phone. Viber hides Add contact and Hide chat on linked devices.<br><sub>Options: Link without Clone app</sub> |
| <a id="viber-mute-business-chats"></a>[**Mute business chats**](patches/src/main/kotlin/app/morphe/patches/viber/misc/businessmute/MuteBusinessChatsPatch.kt) | Adds Viber's own Mute item to the chat list menus of business chats and shows its full chat info page with the Mute chat switch. Blocking the business replaces the Receive messages switch there. |
| <a id="viber-mute-reaction-sound"></a>[**Mute reaction sound**](patches/src/main/kotlin/app/morphe/patches/viber/misc/reactionsound/MuteReactionSoundPatch.kt) | Turns off the sound when you react to a message. Other sounds keep playing. |
| <a id="viber-raise-folder-limit"></a>[**Raise folder limit**](patches/src/main/kotlin/app/morphe/patches/viber/layout/folders/RaiseFolderLimitPatch.kt) | Allows up to 10 chat folders. |
| <a id="viber-remove-caller-id-prompts"></a>[**Remove Caller ID prompts**](patches/src/main/kotlin/app/morphe/patches/viber/layout/callerid/RemoveCallerIdPromptsPatch.kt) | Removes Caller ID introduction sheets and the Calls tab banner. |
| <a id="viber-remove-chat-payment-actions"></a>[**Remove chat payment actions**](patches/src/main/kotlin/app/morphe/patches/viber/layout/payments/RemoveChatPaymentsPatch.kt) | Removes payment actions from chat menus. |
| <a id="viber-remove-deleted-message-notices"></a>[**Remove deleted message notices**](patches/src/main/kotlin/app/morphe/patches/viber/misc/deletedmessages/RemoveDeletedMessagesPatch.kt) | Makes Delete for everyone leave no notice on either side and clears deleted message notices from chats. Hides Viber's own Delete without a trace option. |
| <a id="viber-remove-list-gaps"></a>[**Remove list gaps**](patches/src/main/kotlin/app/morphe/patches/viber/layout/gaps/RemoveListGapsPatch.kt) | Removes list gaps and extra scrolling. |
| <a id="viber-remove-locked-plus-items"></a>[**Remove locked Plus items**](patches/src/main/kotlin/app/morphe/patches/viber/layout/lockedplus/RemoveLockedPlusItemsPatch.kt) | Removes Invisible status options, Plus badge settings and locked Plus entries. |
| <a id="viber-remove-online-status-limit"></a>[**Remove online status limit**](patches/src/main/kotlin/app/morphe/patches/viber/misc/onlinestatus/RemoveOnlineStatusLimitPatch.kt) | Removes the 24-hour wait between online status changes. |
| <a id="viber-remove-typing-privacy-banner"></a>[**Remove typing privacy banner**](patches/src/main/kotlin/app/morphe/patches/viber/layout/typingbanner/RemoveTypingPrivacyBannerPatch.kt) | Removes typing privacy promotions. |
| <a id="viber-save-disappearing-media"></a>[**Save disappearing media**](patches/src/main/kotlin/app/morphe/patches/viber/layout/media/SaveDisappearingMediaPatch.kt) | Shows Save to gallery for disappearing photos and videos. |
| <a id="viber-send-any-file-type"></a>[**Send any file type**](patches/src/main/kotlin/app/morphe/patches/viber/misc/filetypes/SendAnyFileTypePatch.kt) | Lets you pick and send files of any type, such as APK files, from the Send file browser and from other apps. |
| <a id="viber-show-who-called-in-groups"></a>[**Show who called in groups**](patches/src/main/kotlin/app/morphe/patches/viber/layout/calls/ShowWhoCalledInGroupsPatch.kt) | Shows the caller's name under missed and answered calls in group chats. |
| <a id="viber-snooze-chats-forever"></a>[**Snooze chats forever**](patches/src/main/kotlin/app/morphe/patches/viber/misc/snooze/SnoozeChatsForeverPatch.kt) | Keeps snoozed groups, communities and channels muted at the bottom of the chat list until you unsnooze them. |
| <a id="viber-spoof-signature"></a>[**Spoof signature**](patches/src/main/kotlin/app/morphe/patches/viber/misc/fix/signature/SpoofSignaturePatch.kt) | Lets the app send and receive messages and get its push token. |
| <a id="viber-start-folder"></a>[**Start folder**](patches/src/main/kotlin/app/morphe/patches/viber/layout/startfolder/StartFolderPatch.kt) | Opens Chats in the selected folder. |
| <a id="viber-unfiled-chats"></a>[**Unfiled chats**](patches/src/main/kotlin/app/morphe/patches/viber/layout/unfiled/UnfiledChatsPatch.kt) | Adds a folder tab for chats outside your custom folders. |

**Google Drive backup and restore** need **GmsCore support**. Without it, Google refuses Drive access to the patched
Viber, and the backup and restore error dialogs say "Google Drive backup and restore need the GmsCore support patch."

1. Install [MicroG 8](https://morphe.software/microg) (`app.morphe.android.gms`) and sign in to the
   Google account that holds the backup. To use MicroG 7 (`app.revanced.android.gms`), set the patch's **MicroG version**
   option to MicroG 7.
2. In Morphe Manager, turn on Settings → Patching → Expert mode, enable **GmsCore support** in Viber's patch list,
   then patch and install over the current copy. Manager keeps this selection for later repatches while expert mode
   is on.
3. In Viber, open Settings → Account → Viber Backup, tap the account row and pick the account that holds the
   backup.

Viber offers restore right after activation on the primary device, the phone registered with the Viber number.

Questions about Drive backup and restore go to [Q&A #1052](https://github.com/hxreborn/morphe-patches/discussions/1052).

---

## Video Editor (videoeditor.videomaker.videoeditorforyoutube)

<img src="https://publicmetadata.co.uk/videoeditor.videomaker.videoeditorforyoutube" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.631.200.I |
| :---: |

| Patch | Details |
|---|---|
| <a id="video-editor-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/videoeditor/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro features. |

---

## Video MP3 Converter (com.fundevs.app.mediaconverter)

<img src="https://publicmetadata.co.uk/com.fundevs.app.mediaconverter" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.8.1 | 2.8.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="video-mp3-converter-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/videomp3converter/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics and Firebase Sessions from collecting usage data. |
| <a id="video-mp3-converter-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/videomp3converter/ads/RemoveAdsPatch.kt) | Removes ads and skips the ad consent form at start. |
| <a id="video-mp3-converter-skip-data-sharing-question"></a>[**Skip data sharing question**](patches/src/main/kotlin/app/morphe/patches/videomp3converter/privacy/SkipDataSharingQuestionPatch.kt) | Answers the data sharing question with no, removes the location request and stops the CellRebel and Umlaut network measurements. |

---

## VLLO (com.darinsoft.vimo)

<img src="https://publicmetadata.co.uk/com.darinsoft.vimo" width="48" height="48" align="top" alt="">

**Supported versions:**

| 14.0.2 |
| :---: |

| Patch | Details |
|---|---|
| <a id="vllo-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/vllo/misc/tracking/DisableTrackingPatch.kt) | Stops AppsFlyer, Firebase Analytics, and Facebook from collecting usage data. |
| <a id="vllo-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/vllo/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium editing features, removes ads and the export watermark, and skips the ad before importing audio. Hides the store button. The AI tools are not included. |

---

## VoCat - My Own Vocabulary (kr.co.devstory.vocat)

<img src="https://publicmetadata.co.uk/kr.co.devstory.vocat" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.2.4 | 5.3.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="vocat-my-own-vocabulary-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/vocat/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics and Firebase Sessions from collecting usage data. |
| <a id="vocat-my-own-vocabulary-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/vocat/misc/premium/UnlockPremiumPatch.kt) | Unlocks FSRS review, review sorting, FSRS statistics and widgets, and removes banner ads. |

---

## Volume Booster for Android (com.abrar.volumeboost)

<img src="https://publicmetadata.co.uk/com.abrar.volumeboost" width="48" height="48" align="top" alt="">

**Supported versions:**

| 13.3.12 |
| :---: |

| Patch | Details |
|---|---|
| <a id="volume-booster-for-android-disable-tracking"></a>**Disable tracking** | Stops Firebase Analytics, Crashlytics and Singular from collecting usage data and crash reports. |
| <a id="volume-booster-for-android-unlock-premium"></a>**Unlock premium** | Unlocks paid features and removes ads and automatic rating prompts. |

---

## VPN India (india.vpn_tap2free)

<img src="https://publicmetadata.co.uk/india.vpn_tap2free" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.175 |
| :---: |

| Patch | Details |
|---|---|
| <a id="vpn-india-unlock-premium"></a>**Unlock premium** | Unlocks PRO servers and removes ads and the connection time limit. |

---

## VPN Super Unlimited Proxy (com.free.vpn.super.hotspot.open)

<img src="https://publicmetadata.co.uk/com.free.vpn.super.hotspot.open" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.36.0 | 2.38.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="vpn-super-unlimited-proxy-disconnect-from-notification"></a>[**Disconnect from notification**](patches/src/main/kotlin/app/morphe/patches/vpnsuper/misc/notification/DisconnectFromNotificationPatch.kt) | Skips opening the app when Disconnect is tapped in the notification. Doesn't work on Android TV. |
| <a id="vpn-super-unlimited-proxy-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="vpn-super-unlimited-proxy-hide-setup-banner"></a>[**Hide setup banner**](patches/src/main/kotlin/app/morphe/patches/vpnsuper/layout/checklist/HideSetupBannerPatch.kt) | Hides the Finish your setup banner on the home screen. |
| <a id="vpn-super-unlimited-proxy-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/vpnsuper/premium/UnlockPremiumPatch.kt) | Unlocks premium servers and removes ads, upgrade banners, the launch paywall and the Android TV sign-in screen. |

---

## vpnify (com.vpn.free.hotspot.secure.vpnify)

<img src="https://publicmetadata.co.uk/com.vpn.free.hotspot.secure.vpnify" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.3.2 | 2.3.3 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="vpnify-disable-rating-prompt"></a>[**Disable rating prompt**](patches/src/main/kotlin/app/morphe/patches/vpnify/misc/review/DisableRatingPromptPatch.kt) | Stops the Google Play rating prompt from appearing. |
| <a id="vpnify-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/vpnify/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium, removes ads and the free session time limit. |

---

## Wallmaa (com.wallmaa.minimal.wallpapers)

<img src="https://publicmetadata.co.uk/com.wallmaa.minimal.wallpapers" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.0.4 |
| :---: |

| Patch | Details |
|---|---|
| <a id="wallmaa-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/wallmaa/misc/tracking/DisableTrackingPatch.kt) | Stops the LevelPlay ad mediation SDK and its ad networks from starting. Ads no longer load. |
| <a id="wallmaa-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/wallmaa/misc/premium/UnlockPremiumPatch.kt) | Unlocks every collection and removes ads and the download and apply limits. |

---

## WalP (com.stresscodes.wallp)

<img src="https://publicmetadata.co.uk/com.stresscodes.wallp" width="48" height="48" align="top" alt="">

**Supported versions:**

| 10.2.6 |
| :---: |

| Patch | Details |
|---|---|
| <a id="walp-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/walp/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro filters and wallpaper rotation from categories, and removes ads. |

---

## Walpy - Wallpapers (com.feresr.walpy)

<img src="https://publicmetadata.co.uk/com.feresr.walpy" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.1.7 |
| :---: |

| Patch | Details |
|---|---|
| <a id="walpy-wallpapers-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/walpy/premium/UnlockPremiumPatch.kt) | Unlocks unlimited favorites, featured topics, filters and history. |

---

## WATCH IT (com.watchit.vod)

<img src="https://publicmetadata.co.uk/com.watchit.vod" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.30.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="watch-it-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/watchit/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Facebook app events and Brightcove video analytics from collecting usage data. |
| <a id="watch-it-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/watchit/ads/RemoveAdsPatch.kt) | Removes video ads, pause ads, sponsor overlays, interactive ads and advertiser logos. |

---

## Wattpad (wp.wattpad)

<img src="https://publicmetadata.co.uk/wp.wattpad" width="48" height="48" align="top" alt="">

**Supported versions:**

| 11.45.0 | 11.46.0 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="wattpad-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/wattpad/misc/theme/AmoledThemePatch.kt) | Replaces the dark theme background with pure black. |
| <a id="wattpad-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/wattpad/misc/tracking/DisableTrackingPatch.kt) | Stops Crashlytics, Firebase Sessions, AppsFlyer, comScore and Play Billing logging from collecting usage data. |
| <a id="wattpad-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="wattpad-hide-social-feed"></a>[**Hide Social Feed**](patches/src/main/kotlin/app/morphe/patches/wattpad/layout/socialfeed/HideSocialFeedPatch.kt) | Removes the Social Feed tab from Updates, which then opens on Notifications. |
| <a id="wattpad-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/wattpad/ads/HideAdsPatch.kt) | Hides ads in the library, story pages, reader and comments. Rewarded videos for coins still play. |
| <a id="wattpad-keep-long-dashes"></a>[**Keep long dashes**](patches/src/main/kotlin/app/morphe/patches/wattpad/misc/dashes/KeepLongDashesPatch.kt) | Stops long dashes in your chapters from turning into hyphens when you save or publish. |
| <a id="wattpad-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/wattpad/misc/premium/UnlockPremiumPatch.kt) | Unlocks Premium+ with unlimited offline stories, reading themes and no interstitials in the reader. Paid stories still cost coins. |

---

## weather24 (com.wetter.androidclient)

<img src="https://publicmetadata.co.uk/com.wetter.androidclient" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.78.2 |
| :---: |

| Patch | Details |
|---|---|
| <a id="weather24-hide-forecast-videos"></a>[**Hide forecast videos**](patches/src/main/kotlin/app/morphe/patches/weather24/forecast/HideForecastVideosPatch.kt) | Hides the video headline, the Video button and the pollen video on the forecast page. |
| <a id="weather24-hide-ski-areas"></a>[**Hide ski areas**](patches/src/main/kotlin/app/morphe/patches/weather24/forecast/HideSkiAreasPatch.kt) | Hides the ski areas and the ski button on the forecast page. |
| <a id="weather24-remember-forecast-list"></a>[**Remember forecast list**](patches/src/main/kotlin/app/morphe/patches/weather24/forecast/RememberForecastListPatch.kt) | Opens the forecast details on the list you chose last: 48 hours, 7 days or 16 days. A tapped hour or day opens as usual, and links open 48 hours. |
| <a id="weather24-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/weather24/misc/premium/UnlockPremiumPatch.kt) | Removes banner, interstitial and video ads and unlocks the premium weather icons. |

---

## Weekly Calendar (net.brilliantseasons.weeklycalendar_notes)

<img src="https://publicmetadata.co.uk/net.brilliantseasons.weeklycalendar_notes" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.31 |
| :---: |

| Patch | Details |
|---|---|
| <a id="weekly-calendar-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/weeklycalendar/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics, Firebase Sessions and Play Billing diagnostics from sending usage data. |
| <a id="weekly-calendar-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/weeklycalendar/misc/premium/UnlockPremiumPatch.kt) | Unlocks all color categories, statuses and progress levels, event times, longer recurrences, search, sorting, app themes, 24-hour format, and note export and import. Removes the rating dialog and the Rate menu item. |

---

## what3words (com.what3words.android)

<img src="https://publicmetadata.co.uk/com.what3words.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.11 | 5.12 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="what3words-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/what3words/misc/premium/UnlockPremiumPatch.kt) | Unlocks Live Scan, photo import and navigation. Chat and Voice AI are not included. |
| <a id="what3words-use-mapbox-map"></a>[**Use Mapbox map**](patches/src/main/kotlin/app/morphe/patches/what3words/misc/map/UseMapboxMapPatch.kt) | Draws the map with Mapbox instead of Google Maps. |

---

## Widget Pro (com.ayman.widget)

<img src="https://publicmetadata.co.uk/com.ayman.widget" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.0.2 |
| :---: |

| Patch | Details |
|---|---|
| <a id="widget-pro-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/widgetpro/misc/premium/UnlockProPatch.kt) | Unlocks Pro widget designs and elements, the shared background for all widgets, photo sliders, the prayer-time background and weather alerts. |

---

## Word Finder (com.uluza.wordmachine.android)

<img src="https://publicmetadata.co.uk/com.uluza.wordmachine.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.4.1+fdc365c4 |
| :---: |

| Patch | Details |
|---|---|
| <a id="word-finder-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/wordmachine/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics and Firebase Sessions from collecting usage data. |
| <a id="word-finder-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/morphe/patches/wordmachine/misc/ads/RemoveAdsPatch.kt) | Removes banner, full-screen and rewarded video ads, the ad consent form, Market offers, the Rate App entry and the review prompt. Start on the Ghost Mode page opens Ghost Mode for 15 minutes without a video. Restore Purchases replaces Market in the menu. |

---

## Write It! - Learn Languages (com.jernung.writeit.android)

<img src="https://publicmetadata.co.uk/com.jernung.writeit.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2026.11.7 | 2026.12.5 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="write-it-learn-languages-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/writeit/misc/tracking/DisableTrackingPatch.kt) | Turns off Firebase Analytics, Crashlytics, Performance Monitoring and Sentry, and stops sending your user ID, premium state, study language and screens. |
| <a id="write-it-learn-languages-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/writeit/misc/premium/UnlockPremiumPatch.kt) | Unlocks every deck and language, custom reviews, entry notes and word status controls, and removes ads. |

---

## X-plore File Manager (com.lonelycatgames.Xplore)

<img src="https://publicmetadata.co.uk/com.lonelycatgames.Xplore" width="48" height="48" align="top" alt="">

**Supported versions:**

| 4.56.06 | 4.54.00 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="x-plore-file-manager-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/xplore/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics, Crashlytics and Firebase Sessions from collecting usage data. |
| <a id="x-plore-file-manager-fix-folder-shortcuts"></a>[**Fix folder shortcuts**](patches/src/main/kotlin/app/morphe/patches/xplore/misc/shortcut/FixFolderShortcutsPatch.kt) | Opens the chosen folder from its home screen shortcut when Single pane is on. |
| <a id="x-plore-file-manager-gmscore-support"></a>**GmsCore support** | Signs in through MicroG instead of Google Play Services. Requires MicroG 8, or MicroG 7 if selected in the options.<br><sub>Options: MicroG version</sub> |
| <a id="x-plore-file-manager-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/xplore/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium features and removes ads. |

---

## Xianyu (com.taobao.idlefish)

<img src="https://publicmetadata.co.uk/com.taobao.idlefish" width="48" height="48" align="top" alt="">

**Supported versions:**

| 7.28.86.1 | 7.29.52.2 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="xianyu-allow-sharing-without-login"></a>[**Allow sharing without login**](patches/src/main/kotlin/app/morphe/patches/idlefish/misc/share/ShareWithoutLoginPatch.kt) | Shares a public listing link through the Android share sheet when signed out. |
| <a id="xianyu-skip-login-prompts"></a>[**Skip login prompts**](patches/src/main/kotlin/app/morphe/patches/idlefish/misc/login/SkipLoginPromptsPatch.kt) | Skips login screens that open at launch, on search and listing taps and during background requests. |

---

## Xtream Player (me.aap.fermatamod.dear.google.why.bingo2.rec)

<img src="https://publicmetadata.co.uk/me.aap.fermatamod.dear.google.why.bingo2.rec" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2.0.10 | 2.6.22 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="xtream-player-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/xtreamplayer/misc/tracking/DisableTrackingPatch.kt) | Disables ML Kit usage reporting. |
| <a id="xtream-player-full-android-auto-screen"></a>[**Full Android Auto screen**](patches/src/main/kotlin/app/morphe/patches/xtreamplayer/misc/androidauto/AndroidAutoSupportPatch.kt) | Shows full app in Android Auto while parked. Requires Android 15 or newer and Unknown sources in Android Auto developer settings. Xtream's own driving screens, with Video in motion, show instead when Android records Google Play as the installer. Install as Play Store in Morphe Manager does not set that on Android 15 and 17. |
| <a id="xtream-player-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/xtreamplayer/misc/premium/UnlockPremiumPatch.kt) | Unlocks premium media features and visualizers. |

---

## Yanosik (pl.neptis.yanosik.mobi.android)

<img src="https://publicmetadata.co.uk/pl.neptis.yanosik.mobi.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 26.10.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="yanosik-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/yanosik/misc/premium/UnlockPremiumPatch.kt) | Removes ads and enables the floating widget, dynamic island, route editing and tab customization. Points, quests and rankings are not included. |

---

## Yi iot (com.yunyi.smartcamera)

<img src="https://publicmetadata.co.uk/com.yunyi.smartcamera" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.2.2_20261124 | 5.2.3_20261208 |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="yi-iot-hide-ads"></a>[**Hide ads**](patches/src/main/kotlin/app/morphe/patches/yiiot/ads/HideAdsPatch.kt) | Removes splash, interstitial, banner and native ads. Hides promotional cards and popups on Home and Highlights. Keeps the optional ad that unlocks an alarm video. |

---

## Yuka (io.yuka.android)

<img src="https://publicmetadata.co.uk/io.yuka.android" width="48" height="48" align="top" alt="">

**Supported versions:**

| 5.9.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="yuka-hide-search-tab"></a>[**Hide Search tab**](patches/src/main/kotlin/app/morphe/patches/yuka/layout/navigation/HideSearchTabPatch.kt) | Hides the Search tab from the bottom bar. |
| <a id="yuka-sign-in-token"></a>[**Sign-in token**](patches/src/main/kotlin/app/morphe/patches/yuka/misc/signin/SignInTokenPatch.kt) | Signs in with an App Check token. Get one from the token bot, or copy it from Yuka installed from Google Play on a rooted phone. Steps are in the Yuka section of PATCHES.md.<br><sub>Options: App Check token</sub> |
| <a id="yuka-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/yuka/misc/premium/UnlockPremiumPatch.kt) | Unlocks food preferences, diet alerts and the full history. Search and offline downloads don't work. Signing in needs Sign-in token, except on a root mount install. |

**Sign-in token** needs an App Check token from Yuka installed from Google Play on a rooted phone. Yuka uses
the token only to sign in. You need a new one only if you sign out or clear Yuka's data. A root mount install
signs in without a token.

If you don't have a rooted phone, a rooted friend, or any friend at all, you can try my experimental Telegram bot [@hxreborn_yukatoken_bot](https://t.me/hxreborn_yukatoken_bot): send it `/token` and paste what it sends into the **App Check token** option. Use it at your own risk.

To make your own on a rooted phone:

1. On the rooted phone, open Yuka, go to the sign-in screen, enter any email address and tap **Continue**. You
   don't need to enter a password.
2. In [Termux](https://f-droid.org/packages/com.termux), run this command and allow root. It prints one long
   line starting with `eyJ`.

   ```sh
   su --mount-master -c "grep -o 'eyJ[A-Za-z0-9_.-]*' /data/data/io.yuka.android/shared_prefs/com.google.firebase.appcheck.store.*.xml"
   ```

   `No such file or directory` means Yuka hasn't fetched a token yet. Repeat step 1, then run the command again.

   With [Termux:API](https://f-droid.org/packages/com.termux.api) and `pkg install termux-api`, add
   `| termux-clipboard-set` to copy the token straight to the clipboard.

3. Paste the line into the **App Check token** option in Morphe Manager, then patch, install and sign in on
   the same day.

---

## ZArchiver (ru.zdevs.zarchiver)

<img src="https://publicmetadata.co.uk/ru.zdevs.zarchiver" width="48" height="48" align="top" alt="">

**Supported versions:**

| 1.0.10 |
| :---: |

| Patch | Details |
|---|---|
| <a id="zarchiver-archive-image-thumbnails"></a>[**Archive image thumbnails**](patches/src/main/kotlin/app/morphe/patches/zarchiver/archives/ArchiveImageThumbnailsPatch.kt) | Enables the option to show image thumbnails inside archives. |
| <a id="zarchiver-edit-files-in-archives"></a>[**Edit files in archives**](patches/src/main/kotlin/app/morphe/patches/zarchiver/archives/EditArchiveFilesPatch.kt) | Saves changes to files in local ZIP, 7z, and TAR archives. Requires Android 6.0 or later. |
| <a id="zarchiver-saved-passwords"></a>[**Saved passwords**](patches/src/main/kotlin/app/morphe/patches/zarchiver/passwords/SavedPasswordsPatch.kt) | Saves and reuses archive passwords. Requires Android 6.0 or later. |
| <a id="zarchiver-unlock-themes"></a>[**Unlock themes**](patches/src/main/kotlin/app/morphe/patches/zarchiver/theme/UnlockThemesPatch.kt) | Enables six color themes in settings. |

---

## Zero Cleaner: clear cache (com.redsoft.zerocleaner)

<img src="https://publicmetadata.co.uk/com.redsoft.zerocleaner" width="48" height="48" align="top" alt="">

**Supported versions:**

| 26.11.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="zero-cleaner-clear-cache-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/zerocleaner/misc/premium/UnlockPremiumPatch.kt) | Removes ads and upgrade prompts, and enables Turbo Mode and color customization. |

---

## zFont 3 - Emoji & Font Changer (com.htetznaing.zfont2)

<img src="https://publicmetadata.co.uk/com.htetznaing.zfont2" width="48" height="48" align="top" alt="">

**Supported versions:**

| 3.9.2.2 | 3.9.2.5-sideload |
| :---: | :---: |

| Patch | Details |
|---|---|
| <a id="zfont-3-emoji-font-changer-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/morphe/patches/zfont/misc/premium/UnlockProPatch.kt) | Unlocks Pro features, removes ads and skips the ad consent form at start. |

---

## µTorrent (com.utorrent.client)

<img src="https://publicmetadata.co.uk/com.utorrent.client" width="48" height="48" align="top" alt="">

**Supported versions:**

| 8.3.20 |
| :---: |

| Patch | Details |
|---|---|
| <a id="torrent-amoled-dark-theme"></a>[**AMOLED dark theme**](patches/src/main/kotlin/app/morphe/patches/utorrent/misc/theme/AmoledThemePatch.kt) | Adds an option to make dark surfaces pure black. |
| <a id="torrent-disable-tracking"></a>[**Disable tracking**](patches/src/main/kotlin/app/morphe/patches/utorrent/misc/tracking/DisableTrackingPatch.kt) | Stops Firebase Analytics from collecting usage data and keeps Crashlytics and Firebase Sessions off. |
| <a id="torrent-fix-screen-insets"></a>[**Fix screen insets**](patches/src/main/kotlin/app/morphe/patches/utorrent/layout/insets/FixScreenInsetsPatch.kt) | Keeps main screens and settings clear of system bars and display cutouts on Android 17. |
| <a id="torrent-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/utorrent/misc/premium/UnlockPremiumPatch.kt) | Unlocks Pro features and removes ads. |

---

## Universal

| Patch | Details |
|---|---|
| <a id="universal-disable-play-store-updates"></a>[**Disable Play Store updates**](patches/src/main/kotlin/app/morphe/patches/all/misc/updates/DisablePlayStoreUpdatesPatch.kt) | Stops the Play Store from updating the app. Ported from Morphe Patches. |
| <a id="universal-override-certificate-pinning"></a>[**Override certificate pinning**](patches/src/main/kotlin/app/morphe/patches/all/misc/network/OverrideCertificatePinningPatch.kt) | Lets a proxy inspect the app's network traffic. Requires the proxy's certificate installed on the device. |
