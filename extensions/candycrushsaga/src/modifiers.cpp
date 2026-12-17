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
#include "Redirects.h"

#include <android/log.h>
#include <dlfcn.h>
#include <jni.h>
#include <link.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include <unistd.h>

#include <array>
#include <atomic>
#include <cstdint>
#include <cstring>
#include <memory>
#include <limits>
#include <string>

namespace {

constexpr char LOG_TAG[] = "hxCandyCrush";
#if CANDY_CRUSH_SODA
constexpr char GAME_LIBRARY[] = "libstritz.so";
constexpr uintptr_t UNLOCK_SLOT = 12 * sizeof(uintptr_t);
#else
constexpr char GAME_LIBRARY[] = "libcandycrushsaga.so";
constexpr uintptr_t UNLOCK_SLOT = 3 * sizeof(uintptr_t);
#endif
#if defined(__aarch64__)
constexpr uintptr_t BUILD_ID_OFFSET = 0x2e0;
#else
constexpr uintptr_t BUILD_ID_OFFSET = 0x1fc;
#endif
constexpr jint UNLOCK_SLOTS = 1;
constexpr jint ADD_MOVES = 2;
constexpr jint SHOW_EVENTS_SWITCH = 4;
constexpr int EXTRA_MOVES = 5;
constexpr uint32_t EVENTS_FEATURE_ID = 0x6e766e74;
constexpr char EVENTS_FEATURE_KEY[] = "hxreborn_show_events";
constexpr char EVENTS_LABEL_KEY[] = "nav_bar_events_2";
constexpr char FEATURE_NAME_KEY[] = "FeatureName";
constexpr char FEATURE_ENABLED_EVENT[] = "FeatureSettings.FeatureEnabled";
constexpr char FEATURE_DISABLED_EVENT[] = "FeatureSettings.FeatureDisabled";
constexpr uintptr_t REGISTER_FEATURE_SLOT = 2 * sizeof(uintptr_t);
constexpr uintptr_t FEATURE_EVENT_SLOT = 2 * sizeof(uintptr_t);
constexpr uintptr_t READ_STRING_SLOT = 3 * sizeof(uintptr_t);
constexpr uintptr_t THUMB_BIT = 1;
std::atomic<uintptr_t> activeBase{0};

struct UnlockGetter {
    uintptr_t vtable;
    uintptr_t method;
};

#if CANDY_CRUSH_SODA && defined(__aarch64__)
constexpr std::array<UnlockGetter, 1> OLD_UNLOCK_GETTERS = {{
    {0x4f07c60, 0x2d7bc3c},
}};
constexpr std::array<UnlockGetter, 1> NEW_UNLOCK_GETTERS = {{
    {0x50a0ab0, 0x2e74600},
}};
#elif CANDY_CRUSH_SODA
constexpr std::array<UnlockGetter, 1> OLD_UNLOCK_GETTERS = {{
    {0x356dc90, 0x1bb5d2d},
}};
constexpr std::array<UnlockGetter, 1> NEW_UNLOCK_GETTERS = {{
    {0x3661e68, 0x1c399f9},
}};
#elif defined(__aarch64__)
constexpr std::array<UnlockGetter, 13> OLD_UNLOCK_GETTERS = {{
    {0x4ccf5e8, 0x21d1c94},
    {0x4ccf668, 0x21d1fd4},
    {0x4ccf6e8, 0x21d231c},
    {0x4ccf768, 0x21d265c},
    {0x4ccf7e8, 0x21d299c},
    {0x4ccf868, 0x21d2ce4},
    {0x4ccf8e8, 0x21d3024},
    {0x4ccf968, 0x21d336c},
    {0x4ccf9e8, 0x21d36b4},
    {0x4ccfa68, 0x21d39f4},
    {0x4ccfae8, 0x21d3cb0},
    {0x4ccfb80, 0x21d3cb0},
    {0x4ccfc00, 0x21d3ff0},
}};
constexpr std::array<UnlockGetter, 13> NEW_UNLOCK_GETTERS = {{
    {0x4e2ba58, 0x2266ba8},
    {0x4e2bad8, 0x2266ee8},
    {0x4e2bb58, 0x2267230},
    {0x4e2bbd8, 0x2267570},
    {0x4e2bc58, 0x22678b0},
    {0x4e2bcd8, 0x2267bf8},
    {0x4e2bd58, 0x2267f38},
    {0x4e2bdd8, 0x2268280},
    {0x4e2be58, 0x22685c8},
    {0x4e2bed8, 0x2268908},
    {0x4e2bf58, 0x2268bc4},
    {0x4e2bff0, 0x2268bc4},
    {0x4e2c070, 0x2268f04},
}};
#else
constexpr std::array<UnlockGetter, 13> OLD_UNLOCK_GETTERS = {{
    {0x32dc038, 0x12b6501},
    {0x32dc078, 0x12b6749},
    {0x32dc0b8, 0x12b6999},
    {0x32dc0f8, 0x12b6be5},
    {0x32dc138, 0x12b6e31},
    {0x32dc178, 0x12b7081},
    {0x32dc1b8, 0x12b72cd},
    {0x32dc1f8, 0x12b751d},
    {0x32dc238, 0x12b776d},
    {0x32dc278, 0x12b79b9},
    {0x32dc2b8, 0x12b7ba9},
    {0x32dc304, 0x12b7ba9},
    {0x32dc344, 0x12b7df5},
}};
constexpr std::array<UnlockGetter, 13> NEW_UNLOCK_GETTERS = {{
    {0x33c0270, 0x12fd081},
    {0x33c02b0, 0x12fd2c9},
    {0x33c02f0, 0x12fd519},
    {0x33c0330, 0x12fd765},
    {0x33c0370, 0x12fd9b1},
    {0x33c03b0, 0x12fdc01},
    {0x33c03f0, 0x12fde4d},
    {0x33c0430, 0x12fe09d},
    {0x33c0470, 0x12fe2ed},
    {0x33c04b0, 0x12fe539},
    {0x33c04f0, 0x12fe729},
    {0x33c053c, 0x12fe729},
    {0x33c057c, 0x12fe975},
}};
#endif

struct PatchedCode {
    uintptr_t offset;
    std::array<uint8_t, 14> bytes;
    size_t size;
};

struct GameProfile {
    size_t librarySize;
    std::array<uint8_t, 20> buildId;
    size_t buildIdSize;
    std::array<uintptr_t, 3> segmentAddresses;
    std::array<uintptr_t, 3> segmentSizes;
    const UnlockGetter *unlockGetters;
    size_t unlockGetterCount;
    uintptr_t moveLimitSlot;
    uintptr_t moveLimitGetter;
    uintptr_t moveLimitSetter;
    uintptr_t trackerMoveLimitReturn;
#if defined(__aarch64__)
    uintptr_t initializeMoves;
    uintptr_t adjustMoves;
    uintptr_t storeMoves;
    uintptr_t displayMoves;
    uintptr_t adjustDisplay;
    uintptr_t finishDisplay;
#else
    std::array<PatchedCode, 4> patchedMoves;
#endif
    uintptr_t featureRegistryVtable;
    uintptr_t registerFeature;
    uintptr_t featureNotificationsVtable;
    uintptr_t featureNotificationsEvent;
};

#if CANDY_CRUSH_SODA && defined(__aarch64__)
constexpr std::array<GameProfile, 2> GAME_PROFILES = {{
    {
        84765280,
        {0x45, 0x5f, 0x62, 0x63, 0x0a, 0x53, 0xc9, 0x01, 0x04, 0x2a,
                0x2f, 0x87, 0x86, 0x61, 0xff, 0x78, 0xf7, 0x0d, 0x95, 0x9c},
        20,
        {0, 0x4dda4c0, 0x50d2490},
        {0x4dd64c0, 0x2f4b40, 0x1eff00},
        OLD_UNLOCK_GETTERS.data(),
        OLD_UNLOCK_GETTERS.size(),
        0, 0, 0, 0,
        0x32a8d28, 0x7889b0, 0x1a95334, 0x27c04a0, 0x4dcde74, 0x4dcdeb4,
        0, 0, 0, 0,
    },
    {
        86468992,
        {0x90, 0x19, 0xe5, 0x41, 0x42, 0xdf, 0x50, 0xa0, 0xac, 0xfe,
                0x31, 0xf7, 0x0e, 0x0c, 0x82, 0xf5, 0x6a, 0x64, 0x16, 0xf1},
        20,
        {0, 0x4f6b130, 0x5272350},
        {0x4f67130, 0x303ed0, 0x1ea380},
        NEW_UNLOCK_GETTERS.data(),
        NEW_UNLOCK_GETTERS.size(),
        0, 0, 0, 0,
        0x3407e9c, 0x7af8b0, 0x1b40664, 0x289f104, 0x4f5eb04, 0x4f5eb44,
        0, 0, 0, 0,
    },
}};
#elif CANDY_CRUSH_SODA
constexpr std::array<GameProfile, 2> GAME_PROFILES = {{
    {
        57009020,
        {0xa6, 0xd2, 0xc9, 0xd1, 0xe1, 0x03, 0x7f, 0x95, 0x7e, 0xd9,
                0x06, 0xb5, 0x2d, 0xc8, 0x7f, 0x55, 0xfe, 0xda, 0x24, 0x71},
        20,
        {0, 0x34d47a0, 0x3658560},
        {0x34d37a0, 0x183860, 0x1a6249},
        OLD_UNLOCK_GETTERS.data(),
        OLD_UNLOCK_GETTERS.size(),
        0, 0, 0, 0,
        {{
            {0x206f05e, {0xfe, 0xf7, 0x58, 0xfa}, 4},
            {0x206d512, {0x4b, 0x1d, 0x05, 0x2b, 0xc8, 0xbf, 0x19, 0x46, 0x44, 0xf7, 0x07, 0xbf}, 12},
            {0x1743ea2, {0xfc, 0xf5, 0xa6, 0xfc}, 4},
            {0x15407f2, {0x88, 0x46, 0x4a, 0x1d, 0x05, 0x2a, 0xc8, 0xbf, 0x90, 0x46, 0x00, 0x23, 0x70, 0x47}, 14},
        }},
        0, 0, 0, 0,
    },
    {
        58023404,
        {0xb2, 0xcd, 0x6a, 0xb0, 0x97, 0xdb, 0x69, 0x7a, 0x45, 0x06,
                0x48, 0x93, 0x9d, 0xe3, 0x23, 0xcf, 0x11, 0xa9, 0xc5, 0xb7},
        20,
        {0, 0x35c44b0, 0x374ffa0},
        {0x35c34b0, 0x18ab50, 0x1a3049},
        NEW_UNLOCK_GETTERS.data(),
        NEW_UNLOCK_GETTERS.size(),
        0, 0, 0, 0,
        {{
            {0x2150ca2, {0xfe, 0xf7, 0x56, 0xfa}, 4},
            {0x214f152, {0x4b, 0x1d, 0x05, 0x2b, 0xc8, 0xbf, 0x19, 0x46, 0x2d, 0xf7, 0xfb, 0xb8}, 12},
            {0x17bc4a2, {0xd8, 0xf6, 0x9e, 0xfd}, 4},
            {0x1694fe2, {0x88, 0x46, 0x4a, 0x1d, 0x05, 0x2a, 0xc8, 0xbf, 0x90, 0x46, 0x00, 0x23, 0x70, 0x47}, 14},
        }},
        0, 0, 0, 0,
    },
}};
#elif defined(__aarch64__)
constexpr std::array<GameProfile, 2> GAME_PROFILES = {{
    {
        83963536,
        {0x85, 0x26, 0x5c, 0x8b, 0xa4, 0x5b, 0x0b, 0x97,
                0x9b, 0x90, 0xf7, 0xa0, 0xc4, 0x5c, 0x58, 0x0b},
        16,
        {0, 0x4c80000, 0x500b920},
        {0x4c7d930, 0x388000, 0x1adc98},
        OLD_UNLOCK_GETTERS.data(),
        OLD_UNLOCK_GETTERS.size(),
        0x4e26a00, 0x31bb6e0, 0x31bb758, 0x324a5ec,
        0, 0, 0, 0, 0, 0,
        0x4e7d7c0, 0x36bb238, 0x4e7e758, 0x36ca814,
    },
    {
        85487344,
        {0xf7, 0x69, 0x5d, 0xd5, 0xa2, 0xed, 0xfe, 0xf3,
                0xb7, 0xdd, 0xd6, 0x2e, 0x00, 0xbb, 0x27, 0x4e},
        16,
        {0, 0x4ddc000, 0x517f7d0},
        {0x4dd9860, 0x3a0000, 0x1b1a28},
        NEW_UNLOCK_GETTERS.data(),
        NEW_UNLOCK_GETTERS.size(),
        0x4f82898, 0x3243b5c, 0x3243bd4, 0x32d1c04,
        0, 0, 0, 0, 0, 0,
        0x4fd9a28, 0x374a228, 0x4fda9c0, 0x37598b8,
    },
}};
#else
constexpr std::array<GameProfile, 2> GAME_PROFILES = {{
    {
        55080712,
        {0xf6, 0x6e, 0xb4, 0x90, 0xe0, 0xc0, 0x1f, 0xb8,
                0xda, 0xfd, 0x0e, 0xe3, 0x5d, 0x44, 0xda, 0x35},
        16,
        {0, 0x32b4000, 0x34842f0},
        {0x32b22e0, 0x1d0000, 0x187ee0},
        OLD_UNLOCK_GETTERS.data(),
        OLD_UNLOCK_GETTERS.size(),
        0x338befc, 0x1f040ad, 0x1f04107, 0x1f6b529,
        {},
        0x33b7ccc, 0x22a7279, 0x33b84c4, 0x22b2f0d,
    },
    {
        56064448,
        {0x88, 0x2b, 0x7b, 0xb6, 0x6a, 0x33, 0x9c, 0xb4,
                0x8a, 0x05, 0x75, 0x65, 0x81, 0x6c, 0xa1, 0x74},
        16,
        {0, 0x3398000, 0x35744e0},
        {0x3394950, 0x1dc000, 0x18a0f0},
        NEW_UNLOCK_GETTERS.data(),
        NEW_UNLOCK_GETTERS.size(),
        0x346fe68, 0x1f4369d, 0x1f436f7, 0x1faa0b9,
        {},
        0x349be24, 0x22ec079, 0x349c61c, 0x22f7cb9,
    },
}};
#endif

std::atomic<const GameProfile *> activeProfile{nullptr};

struct FeatureRow {
    uint32_t id;
    std::string key;
    std::string label;
    bool enabled;
};

static_assert(sizeof(FeatureRow) == 8 * sizeof(uintptr_t), "FeatureRow must match the game's feature settings record");

using RegisterFeature = void (*)(void *, const FeatureRow *);
using FeatureEvent = void (*)(void *, const char *, const void *);
using ReadString = bool (*)(const void *, const char *, std::string *);

std::atomic<bool> eventsRowAdded{false};
std::atomic<bool> startEventsShown{false};
JavaVM *javaVm = nullptr;
jclass modifiersClass = nullptr;
jmethodID onEventsSwitchMethod = nullptr;

void registerFeatureWithEventsRow(void *registry, const FeatureRow *row) {
    const auto original = reinterpret_cast<RegisterFeature>(activeBase.load() + activeProfile.load()->registerFeature);
    original(registry, row);
    if (eventsRowAdded.exchange(true)) return;
    const FeatureRow events{EVENTS_FEATURE_ID, EVENTS_FEATURE_KEY, EVENTS_LABEL_KEY, startEventsShown.load()};
    original(registry, &events);
    __android_log_print(ANDROID_LOG_INFO, LOG_TAG, "Events switch added, shown=%d", events.enabled);
}

void notifyEventsSwitch(bool shown) {
    JNIEnv *env = nullptr;
    if (javaVm == nullptr || javaVm->GetEnv(reinterpret_cast<void **>(&env), JNI_VERSION_1_6) != JNI_OK) {
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "Events switch change not saved, thread has no Java environment");
        return;
    }
    env->CallStaticVoidMethod(modifiersClass, onEventsSwitchMethod, static_cast<jboolean>(shown));
    if (env->ExceptionCheck()) {
        env->ExceptionClear();
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "Events switch change not saved");
    }
}

void onFeatureEvent(void *listener, const char *event, const void *values) {
    const auto original = reinterpret_cast<FeatureEvent>(
            activeBase.load() + activeProfile.load()->featureNotificationsEvent);
    original(listener, event, values);
    if (!eventsRowAdded.load() || event == nullptr || values == nullptr) return;
    const bool shown = std::strcmp(event, FEATURE_ENABLED_EVENT) == 0;
    if (!shown && std::strcmp(event, FEATURE_DISABLED_EVENT) != 0) return;
    const auto readString = *reinterpret_cast<const ReadString *>(
            *reinterpret_cast<const uintptr_t *>(values) + READ_STRING_SLOT);
    std::string feature;
    if (!readString(values, FEATURE_NAME_KEY, &feature) || feature != EVENTS_FEATURE_KEY) return;
    notifyEventsSwitch(shown);
    __android_log_print(ANDROID_LOG_INFO, LOG_TAG, "Events switch changed, shown=%d", shown);
}

bool bindEventsSwitch(JNIEnv *env, jclass type) {
    if (modifiersClass != nullptr) return true;
    if (env->GetJavaVM(&javaVm) != JNI_OK) return false;
    const jmethodID method = env->GetStaticMethodID(type, "onEventsSwitch", "(Z)V");
    if (method == nullptr) {
        env->ExceptionClear();
        return false;
    }
    modifiersClass = static_cast<jclass>(env->NewGlobalRef(type));
    onEventsSwitchMethod = method;
    return modifiersClass != nullptr;
}

bool unlocked(const void *, const void *) {
    return true;
}

bool segmentsMatch(uintptr_t base, const GameProfile &profile) {
    struct Check {
        uintptr_t base;
        const GameProfile *profile;
        bool matches;
    } check = {base, &profile, false};
    dl_iterate_phdr([](dl_phdr_info *info, size_t, void *data) {
        auto &check = *static_cast<Check *>(data);
        if (info->dlpi_addr != check.base) return 0;
        constexpr std::array<uint32_t, 3> flags = {PF_R | PF_X, PF_R | PF_W, PF_R | PF_W};
        size_t count = 0;
        for (size_t index = 0; index < info->dlpi_phnum; index++) {
            const auto &header = info->dlpi_phdr[index];
            if (header.p_type != PT_LOAD) continue;
            if (count >= check.profile->segmentAddresses.size()
                    || header.p_vaddr != check.profile->segmentAddresses[count]
                    || header.p_memsz != check.profile->segmentSizes[count]
                    || header.p_flags != flags[count]) return 1;
            count++;
        }
        check.matches = count == check.profile->segmentAddresses.size();
        return 1;
    }, &check);
    return check.matches;
}

int moveLimit(void *state) {
    const uintptr_t caller = reinterpret_cast<uintptr_t>(__builtin_return_address(0));
    const uintptr_t base = activeBase.load();
    const GameProfile *profile = activeProfile.load();
    if (profile == nullptr) return 0;
    const int limit = reinterpret_cast<int (*)(void *)>(base + profile->moveLimitGetter)(state);
    if ((caller & ~THUMB_BIT) == ((base + profile->trackerMoveLimitReturn) & ~THUMB_BIT) && limit > 0
            && limit <= std::numeric_limits<int>::max() - EXTRA_MOVES) {
        reinterpret_cast<void (*)(void *, int)>(base + profile->moveLimitSetter)(state, limit + EXTRA_MOVES);
        __android_log_print(ANDROID_LOG_INFO, LOG_TAG, "Extra moves added, amount=%d", EXTRA_MOVES);
    }
    return limit;
}

Redirects redirects;

jint activate(JNIEnv *env, jclass type, jint features, jboolean shown) {
    if (redirects.pending) return redirects.recover();
    if (features == 0 || (features & ~(UNLOCK_SLOTS | ADD_MOVES | SHOW_EVENTS_SWITCH)) != 0) return -1;
    void *handle = dlopen(GAME_LIBRARY, RTLD_NOW | RTLD_NOLOAD);
    if (handle == nullptr) return 0;
    std::unique_ptr<void, decltype(&dlclose)> library(handle, &dlclose);
    void *symbol = dlsym(handle, "Java_com_king_http_HttpManager_on_1data");
    Dl_info info = {};
    struct stat file = {};
    if (symbol == nullptr || dladdr(symbol, &info) == 0 || info.dli_fbase == nullptr
            || info.dli_fname == nullptr || stat(info.dli_fname, &file) != 0) return -1;
    const GameProfile *profile = nullptr;
    for (const auto &candidate : GAME_PROFILES) {
        if (file.st_size == candidate.librarySize) profile = &candidate;
    }
    if (profile == nullptr) return -1;
    const uintptr_t base = reinterpret_cast<uintptr_t>(info.dli_fbase);
    if (!segmentsMatch(base, *profile)
            || std::memcmp(reinterpret_cast<void *>(base + BUILD_ID_OFFSET),
                    profile->buildId.data(), profile->buildIdSize) != 0) {
        return -1;
    }
    redirects = {};
    auto &changes = redirects.changes;
    auto &changeCount = redirects.changeCount;
    if ((features & UNLOCK_SLOTS) != 0) {
        for (size_t index = 0; index < profile->unlockGetterCount; index++) {
            const auto &getter = profile->unlockGetters[index];
            changes[changeCount++] = {base + getter.vtable + UNLOCK_SLOT,
                    base + getter.method, reinterpret_cast<uintptr_t>(&unlocked)};
        }
    }
    if ((features & ADD_MOVES) != 0) {
#if CANDY_CRUSH_SODA && !defined(__aarch64__)
        for (const auto &code : profile->patchedMoves) {
            if (std::memcmp(reinterpret_cast<void *>(base + code.offset), code.bytes.data(), code.size) != 0) return -1;
        }
#elif CANDY_CRUSH_SODA
        const auto branch = [](uintptr_t from, uintptr_t to, bool link = false) {
            const auto difference = static_cast<intptr_t>(to) - static_cast<intptr_t>(from);
            return static_cast<uint32_t>((link ? 0x94000000 : 0x14000000)
                    | ((difference / sizeof(uint32_t)) & 0x3ffffff));
        };
        const uint32_t callAdjustDisplay = branch(profile->displayMoves, profile->adjustDisplay, true);
        const std::array<uint32_t, 3> adjustDisplayCode = {
            0x31001433, 0x1a936033, branch(profile->adjustDisplay + 2 * sizeof(uint32_t), profile->finishDisplay),
        };
        constexpr std::array<uint32_t, 3> FINISH_DISPLAY_CODE = {0x7100003f, 0x1a81c273, 0xd65f03c0};
        const uint32_t branchToAdjustMoves = branch(profile->initializeMoves, profile->adjustMoves);
        const std::array<uint32_t, 4> adjustMovesCode = {
            0x31001428, 0x1a886028, 0x7100003f,
            branch(profile->adjustMoves + 3 * sizeof(uint32_t), profile->storeMoves),
        };
        const std::array<uint32_t, 3> storeMovesCode = {
            0x1a81c101, 0x29000401,
            branch(profile->storeMoves + 2 * sizeof(uint32_t), profile->initializeMoves + sizeof(uint32_t)),
        };
        if (*reinterpret_cast<uint32_t *>(base + profile->displayMoves) != callAdjustDisplay
                || std::memcmp(reinterpret_cast<void *>(base + profile->adjustDisplay),
                        adjustDisplayCode.data(), sizeof(adjustDisplayCode)) != 0
                || std::memcmp(reinterpret_cast<void *>(base + profile->finishDisplay),
                        FINISH_DISPLAY_CODE.data(), sizeof(FINISH_DISPLAY_CODE)) != 0
                || *reinterpret_cast<uint32_t *>(base + profile->initializeMoves) != branchToAdjustMoves
                || std::memcmp(reinterpret_cast<void *>(base + profile->adjustMoves),
                        adjustMovesCode.data(), sizeof(adjustMovesCode)) != 0
                || std::memcmp(reinterpret_cast<void *>(base + profile->storeMoves),
                        storeMovesCode.data(), sizeof(storeMovesCode)) != 0) return -1;
#else
        if (*reinterpret_cast<uintptr_t *>(base + profile->moveLimitSlot + sizeof(uintptr_t))
                != base + profile->moveLimitSetter) return -1;
        changes[changeCount++] = {base + profile->moveLimitSlot, base + profile->moveLimitGetter,
                reinterpret_cast<uintptr_t>(&moveLimit)};
#endif
    }
    if ((features & SHOW_EVENTS_SWITCH) != 0) {
        if (profile->featureRegistryVtable == 0 || !bindEventsSwitch(env, type)) return -1;
        startEventsShown.store(shown == JNI_TRUE);
        changes[changeCount++] = {base + profile->featureRegistryVtable + REGISTER_FEATURE_SLOT,
                base + profile->registerFeature, reinterpret_cast<uintptr_t>(&registerFeatureWithEventsRow)};
        changes[changeCount++] = {base + profile->featureNotificationsVtable + FEATURE_EVENT_SLOT,
                base + profile->featureNotificationsEvent, reinterpret_cast<uintptr_t>(&onFeatureEvent)};
    }
    const long pageSize = sysconf(_SC_PAGESIZE);
    if (pageSize <= 0) return -1;
    const auto pageMask = static_cast<uintptr_t>(pageSize) - 1;
    redirects.pageSize = static_cast<size_t>(pageSize);
    auto &pages = redirects.pages;
    auto &pageCount = redirects.pageCount;
    for (size_t index = 0; index < changeCount; index++) {
        auto &change = changes[index];
        const uintptr_t current = reinterpret_cast<std::atomic<uintptr_t> *>(change.slot)->load();
        if (current != change.expected && current != change.replacement) return -1;
        change.original = current;
        const uintptr_t page = change.slot & ~pageMask;
        bool found = false;
        for (size_t existing = 0; existing < pageCount; existing++) {
            if (pages[existing].address == page) found = true;
        }
        if (!found) {
            if (pageCount == pages.size()) return -1;
            const int protection = protectionAt(page, pageSize);
            if (protection < 0 || (protection & PROT_READ) == 0) return -1;
            pages[pageCount++] = {page, protection};
        }
    }
    activeBase.store(base);
    activeProfile.store(profile);
    const int result = redirects.install();
    if (result != 1) return result;
    if ((features & UNLOCK_SLOTS) != 0) {
        __android_log_print(ANDROID_LOG_INFO, LOG_TAG,
                "Booster slots unlocked, count=%zu", profile->unlockGetterCount);
    }
    if ((features & ADD_MOVES) != 0) {
        __android_log_print(ANDROID_LOG_INFO, LOG_TAG, "Extra moves enabled, amount=%d", EXTRA_MOVES);
    }
    if ((features & SHOW_EVENTS_SWITCH) != 0) {
        __android_log_print(ANDROID_LOG_INFO, LOG_TAG, "Events switch enabled, shown=%d", shown == JNI_TRUE);
    }
    return 1;
}

}

extern "C" JNIEXPORT jint JNICALL
Java_app_hxreborn_extension_candycrushsaga_modifiers_GameModifiers_activate(JNIEnv *env, jclass type, jint features,
        jboolean shown) {
    return activate(env, type, features, shown);
}
