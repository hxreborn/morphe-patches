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
#include <android/log.h>
#include <dlfcn.h>
#include <jni.h>
#include <link.h>
#include <sys/stat.h>
#include <sys/uio.h>
#include <unistd.h>

#include <array>
#include <chrono>
#include <cstddef>
#include <cstdint>
#include <cstdio>
#include <cstring>
#include <memory>
#include <vector>

namespace {

constexpr char LOG_TAG[] = "hxCandyCrush";
constexpr size_t MAPS_LINE_SIZE = 512;
constexpr size_t PERMISSION_TEXT_SIZE = 5;
#if defined(__aarch64__)
constexpr uintptr_t BUILD_ID_OFFSET = 0x2e0;
constexpr uintptr_t POINTER_ADDRESS_MASK = 0x00ffffffffffffff;
#else
constexpr uintptr_t BUILD_ID_OFFSET = 0x1fc;
constexpr uintptr_t POINTER_ADDRESS_MASK = UINTPTR_MAX;
#endif
constexpr uintptr_t THUMB_BIT = 1;
constexpr size_t MAX_ITEMS = 16;
constexpr jint NOT_SUBMITTED = 0;
constexpr jint SUBMITTED = 1;
constexpr jint SUBMISSION_UNKNOWN = 2;
#if CANDY_CRUSH_SODA
constexpr char GAME_LIBRARY[] = "libstritz.so";
#else
constexpr char GAME_LIBRARY[] = "libcandycrushsaga.so";
constexpr uintptr_t DELIVERY_SLOT_OFFSET = 13 * sizeof(uintptr_t);
constexpr uint64_t REWARD_CONTEXT_VALUE = 0x3b;
#endif

struct GameProfile {
    uintptr_t librarySize;
    std::array<uint8_t, 20> buildId;
    size_t buildIdSize;
    std::array<uintptr_t, 3> segmentAddresses;
    std::array<uintptr_t, 3> segmentSizes;
    std::array<uint32_t, 8> deliverySignature;
    uintptr_t gameInstance;
    uintptr_t gameVtable;
    uintptr_t updaterVtable;
    uintptr_t deliveryVtable;
    uintptr_t deliveryMethod;
    uintptr_t gameUpdater;
    uintptr_t updaterSystem;
    uintptr_t deliveryMember;
#if CANDY_CRUSH_SODA
    uintptr_t boosterMember;
    uintptr_t livesMember;
    uintptr_t boosterVtable;
    uintptr_t livesVtable;
    uintptr_t boosterGetter;
#else
    uintptr_t handleVtable;
    uintptr_t systemVtable;
#endif
};

#if CANDY_CRUSH_SODA && defined(__aarch64__)
constexpr std::array<GameProfile, 2> GAME_PROFILES = {{
    {
        84765280,
        {0x45, 0x5f, 0x62, 0x63, 0x0a, 0x53, 0xc9, 0x01, 0x04, 0x2a, 0x2f, 0x87, 0x86, 0x61, 0xff, 0x78, 0xf7, 0x0d, 0x95, 0x9c},
        20,
        {0, 0x4dda4c0, 0x50d2490},
        {0x4dd64c0, 0x2f4b40, 0x1eff00},
        {0xa9ba7bfd, 0xa9016ffc, 0xa90267fa, 0xa9035ff8, 0xa90457f6, 0xa9054ff4, 0x910003fd, 0xd10ac3ff},
        0x50ff3e0, 0x4e350b0, 0x4df6a80, 0x4e63740, 0x237c240,
        0x290, 0xa8, 0x1548,
        0x1528, 0x14f0, 0x4f07c60, 0x4f09b38, 0x2d7b2dc,
    },
    {
        86468992,
        {0x90, 0x19, 0xe5, 0x41, 0x42, 0xdf, 0x50, 0xa0, 0xac, 0xfe, 0x31, 0xf7, 0x0e, 0x0c, 0x82, 0xf5, 0x6a, 0x64, 0x16, 0xf1},
        20,
        {0, 0x4f6b130, 0x5272350},
        {0x4f67130, 0x303ed0, 0x1ea380},
        {0xa9ba7bfd, 0xa9016ffc, 0xa90267fa, 0xa9035ff8, 0xa90457f6, 0xa9054ff4, 0x910003fd, 0xd10ac3ff},
        0x529df20, 0x4fc6ee0, 0x4f88b18, 0x4ff85a8, 0x2450320,
        0x278, 0xa8, 0x1558,
        0x1530, 0x14f8, 0x50a0ab0, 0x50a2978, 0x2e73c38,
    },
}};
#elif CANDY_CRUSH_SODA
constexpr std::array<GameProfile, 2> GAME_PROFILES = {{
    {
        57009020,
        {0xa6, 0xd2, 0xc9, 0xd1, 0xe1, 0x03, 0x7f, 0x95, 0x7e, 0xd9, 0x06, 0xb5, 0x2d, 0xc8, 0x7f, 0x55, 0xfe, 0xda, 0x24, 0x71},
        20,
        {0, 0x34d47a0, 0x3658560},
        {0x34d37a0, 0x183860, 0x1a6249},
        {0xaf03b5f0, 0x0f00e92d, 0xe9cdb0e5, 0x24002302, 0xf8df9005, 0xf8d70590, 0x4478b010, 0x68006800},
        0x3672594, 0x3502c50, 0x34e2d3c, 0x351a4a4, 0x13fac45,
        0x14c, 0x78, 0xacc,
        0xabc, 0xaa0, 0x356dc90, 0x356ec0c, 0x1bb5659,
    },
    {
        58023404,
        {0xb2, 0xcd, 0x6a, 0xb0, 0x97, 0xdb, 0x69, 0x7a, 0x45, 0x06, 0x48, 0x93, 0x9d, 0xe3, 0x23, 0xcf, 0x11, 0xa9, 0xc5, 0xb7},
        20,
        {0, 0x35c44b0, 0x374ffa0},
        {0x35c34b0, 0x18ab50, 0x1a3049},
        {0xaf03b5f0, 0x0f00e92d, 0xe9cdb0e5, 0x24002302, 0xf8df9005, 0xf8d70590, 0x4478b010, 0x68006800},
        0x37695d4, 0x35f34d0, 0x35d36c4, 0x360c5c4, 0x146f051,
        0x140, 0x78, 0xae0,
        0xacc, 0xab0, 0x3661e68, 0x3662ddc, 0x1c392d1,
    },
}};
#elif defined(__aarch64__)
constexpr std::array<GameProfile, 2> GAME_PROFILES = {{
    {
        83963536,
        {0x85, 0x26, 0x5c, 0x8b, 0xa4, 0x5b, 0x0b, 0x97, 0x9b, 0x90, 0xf7, 0xa0, 0xc4, 0x5c, 0x58, 0x0b},
        16,
        {0, 0x4c80000, 0x500b920},
        {0x4c7d930, 0x388000, 0x1adc98},
        {0xa9ba7bfd, 0xa9016ffc, 0xa90267fa, 0xa9035ff8, 0xa90457f6, 0xa9054ff4, 0xd10783ff, 0xd53bd048},
        0x5016d98, 0x4c84330, 0x4c84e18, 0x4e9dc98, 0x38652d0,
        0x70, 0x1d20, 0x48,
        0x4c837b0, 0x4e9da48,
    },
    {
        85487344,
        {0xf7, 0x69, 0x5d, 0xd5, 0xa2, 0xed, 0xfe, 0xf3, 0xb7, 0xdd, 0xd6, 0x2e, 0x00, 0xbb, 0x27, 0x4e},
        16,
        {0, 0x4ddc000, 0x517f7d0},
        {0x4dd9860, 0x3a0000, 0x1b1a28},
        {0xa9ba7bfd, 0xa9016ffc, 0xa90267fa, 0xa9035ff8, 0xa90457f6, 0xa9054ff4, 0xd10783ff, 0xd53bd048},
        0x518ae18, 0x4de0330, 0x4de0e18, 0x4ff8408, 0x38df900,
        0x70, 0x1cd8, 0x48,
        0x4ddf7b0, 0x4ff81b8,
    },
}};
#else
constexpr std::array<GameProfile, 2> GAME_PROFILES = {{
    {
        55080712,
        {0xf6, 0x6e, 0xb4, 0x90, 0xe0, 0xc0, 0x1f, 0xb8, 0xda, 0xfd, 0x0e, 0xe3, 0x5d, 0x44, 0xda, 0x35},
        16,
        {0, 0x32b4000, 0x34842f0},
        {0x32b22e0, 0x1d0000, 0x187ee0},
        {0x4ff0e92d, 0x9305b0d5, 0xf8df4606, 0x460d05fc, 0x44784614, 0x68006800, 0x6a319054, 0x68826808},
        0x348b548, 0x32b61a8, 0x32b6720, 0x33c82b0, 0x23e1a55,
        0x50, 0xe78, 0x28,
        0x32b5be4, 0x33c8184,
    },
    {
        56064448,
        {0x88, 0x2b, 0x7b, 0xb6, 0x6a, 0x33, 0x9c, 0xb4, 0x8a, 0x05, 0x75, 0x65, 0x81, 0x6c, 0xa1, 0x74},
        16,
        {0, 0x3398000, 0x35744e0},
        {0x3394950, 0x1dc000, 0x18a0f0},
        {0x4ff0e92d, 0x9305b0d5, 0xf8df4606, 0x460d05fc, 0x44784614, 0x68006800, 0x6a319054, 0x68826808},
        0x357b808, 0x339a1a8, 0x339a720, 0x34ab780, 0x2416dd5,
        0x50, 0xe5c, 0x28,
        0x3399be4, 0x34ab654,
    },
}};
#endif

struct Item {
    uint32_t id;
#if CANDY_CRUSH_SODA
    uint32_t padding;
    int64_t amount;
    int32_t scope;
    uint32_t trailingPadding;
#else
    uint32_t amount;
#endif
};

struct Reward {
    Item *begin;
    Item *end;
    Item *capacity;
    uintptr_t remaining[3];
};

struct Context {
    uint64_t value;
    uint8_t hasValue;
    uint8_t firstPadding[7];
    uint64_t gameRoundId;
    uint8_t hasGameRoundId;
    uint8_t secondPadding[7];
};

#if CANDY_CRUSH_SODA
static_assert(sizeof(Item) == 24);
static_assert(offsetof(Item, amount) == 8);
static_assert(offsetof(Item, scope) == 16);
#else
static_assert(sizeof(Item) == 8);
#endif
static_assert(sizeof(Reward) == 6 * sizeof(uintptr_t));
static_assert(sizeof(Context) == 0x20);
static_assert(offsetof(Context, gameRoundId) == 0x10);
static_assert(offsetof(Context, hasGameRoundId) == 0x18);

class ProcessMemory {
    struct Mapping {
        uintptr_t start;
        uintptr_t end;
        bool executable;
    };

    std::vector<Mapping> mappings;

public:
    ProcessMemory() {
        std::unique_ptr<FILE, decltype(&std::fclose)> maps(std::fopen("/proc/self/maps", "r"), &std::fclose);
        if (!maps) return;
        char line[MAPS_LINE_SIZE];
        while (std::fgets(line, sizeof(line), maps.get()) != nullptr) {
            unsigned long long start = 0;
            unsigned long long end = 0;
            char permissions[PERMISSION_TEXT_SIZE] = {};
            if (std::sscanf(line, "%llx-%llx %4s", &start, &end, permissions) == 3
                    && permissions[0] == 'r') {
                mappings.push_back({static_cast<uintptr_t>(start), static_cast<uintptr_t>(end), permissions[2] == 'x'});
            }
        }
        if (std::ferror(maps.get())) mappings.clear();
    }

    bool mapped(uintptr_t address, size_t size, bool executable) const {
        const uintptr_t untagged = address & POINTER_ADDRESS_MASK;
        if (size == 0 || untagged > UINTPTR_MAX - size) return false;
        for (const auto &mapping : mappings) {
            if (untagged >= mapping.start && untagged + size <= mapping.end
                    && (!executable || mapping.executable)) return true;
        }
        return false;
    }

    bool readMemory(uintptr_t address, void *output, size_t size) const {
        if (!mapped(address, size, false)) return false;
        iovec local = {output, size};
        iovec remote = {reinterpret_cast<void *>(address & POINTER_ADDRESS_MASK), size};
        return process_vm_readv(getpid(), &local, 1, &remote, 1, 0) == static_cast<ssize_t>(size);
    }

    bool readPointer(uintptr_t address, uintptr_t &value) const {
        return readMemory(address, &value, sizeof(value));
    }
};

bool mappedSegmentsMatch(uintptr_t base, const GameProfile &profile) {
    struct Segments {
        uintptr_t base;
        const GameProfile *profile;
        bool matched;
    } segments = {base, &profile, false};
    dl_iterate_phdr([](dl_phdr_info *info, size_t, void *data) {
        auto &result = *static_cast<Segments *>(data);
        if (info->dlpi_addr != result.base) return 0;
        constexpr std::array<uint32_t, 3> flags = {PF_R | PF_X, PF_R | PF_W, PF_R | PF_W};
        size_t count = 0;
        for (size_t index = 0; index < info->dlpi_phnum; index++) {
            const auto &header = info->dlpi_phdr[index];
            if (header.p_type != PT_LOAD) continue;
            if (count >= flags.size() || header.p_vaddr != result.profile->segmentAddresses[count]
                    || header.p_memsz != result.profile->segmentSizes[count]
                    || header.p_flags != flags[count]) return 1;
            count++;
        }
        result.matched = count == flags.size();
        return 1;
    }, &segments);
    return segments.matched;
}

uintptr_t gameBase(const ProcessMemory &memory, const GameProfile *&profile) {
    void *handle = dlopen(GAME_LIBRARY, RTLD_NOW | RTLD_NOLOAD);
    if (handle == nullptr) return 0;
    std::unique_ptr<void, decltype(&dlclose)> library(handle, &dlclose);
    void *symbol = dlsym(handle, "Java_com_king_http_HttpManager_on_1data");
    Dl_info info = {};
    struct stat file = {};
    if (symbol == nullptr || dladdr(symbol, &info) == 0 || info.dli_fbase == nullptr
            || info.dli_fname == nullptr || stat(info.dli_fname, &file) != 0) return 0;
    const GameProfile *match = nullptr;
    for (const auto &candidate : GAME_PROFILES) {
        if (static_cast<uintptr_t>(file.st_size) == candidate.librarySize) match = &candidate;
    }
    if (match == nullptr) return 0;
    const uintptr_t base = reinterpret_cast<uintptr_t>(info.dli_fbase);
    std::array<uint8_t, 20> id = {};
    std::array<uint32_t, 8> signature = {};
    if (!mappedSegmentsMatch(base, *match)
            || !memory.readMemory(base + BUILD_ID_OFFSET, id.data(), match->buildIdSize)
            || std::memcmp(id.data(), match->buildId.data(), match->buildIdSize) != 0
            || !memory.mapped((base + match->deliveryMethod) & ~THUMB_BIT, sizeof(signature), true)
            || !memory.readMemory((base + match->deliveryMethod) & ~THUMB_BIT, signature.data(), sizeof(signature))
            || signature != match->deliverySignature
#if !CANDY_CRUSH_SODA
            || !memory.mapped(base + match->handleVtable, sizeof(uintptr_t), false)
            || !memory.mapped(base + match->gameInstance, sizeof(uintptr_t), false)
            || !memory.mapped(base + match->gameVtable, sizeof(uintptr_t), false)
            || !memory.mapped(base + match->updaterVtable, sizeof(uintptr_t), false)
            || !memory.mapped(base + match->systemVtable, sizeof(uintptr_t), false)
            || !memory.mapped(base + match->deliveryVtable + DELIVERY_SLOT_OFFSET, sizeof(uintptr_t), false)
#endif
            ) return 0;
    profile = match;
    return base;
}

bool validObject(const ProcessMemory &memory, uintptr_t address, uintptr_t expectedVtable) {
    uintptr_t vtable = 0;
    return address != 0 && memory.readPointer(address, vtable) && vtable == expectedVtable;
}

#if CANDY_CRUSH_SODA
constexpr uintptr_t BOOSTER_QUANTITY_OFFSET = 4 * sizeof(uintptr_t);
constexpr uintptr_t LIVES_REPOSITORY_OFFSET = sizeof(uintptr_t);
constexpr uintptr_t IDENTITY_PROVIDER_OFFSET = 7 * sizeof(uintptr_t);
constexpr uintptr_t IDENTITY_GETTER_SLOT = 3 * sizeof(uintptr_t);
constexpr uintptr_t LIVES_REMAINING_SLOT = 13 * sizeof(uintptr_t);
constexpr uintptr_t LIVES_ACTIVE_SLOT = 14 * sizeof(uintptr_t);
constexpr uint32_t LIVES_ITEM_ID = 12299;
constexpr int SECONDS_PER_MINUTE = 60;
constexpr int REWARD_SOURCE = 24;
constexpr jint CONFIRMED = 3;
constexpr jint CONFIRMATION_PENDING = 0;
constexpr jint CONFIRMATION_FAILED = -1;
constexpr size_t REWARD_TYPES = 2;

struct PendingReward {
    uint64_t userId;
    std::array<uint32_t, MAX_ITEMS> ids;
    std::array<int64_t, MAX_ITEMS> expected;
    size_t count;
    std::chrono::steady_clock::time_point submitted;
};

std::array<PendingReward, REWARD_TYPES> pendingRewards = {};

bool readSodaServices(const ProcessMemory &memory, uintptr_t base, const GameProfile &profile,
        uintptr_t &services) {
    uintptr_t game = 0;
    uintptr_t updater = 0;
    return memory.readPointer(base + profile.gameInstance, game)
            && validObject(memory, game, base + profile.gameVtable)
            && memory.readPointer(game + profile.gameUpdater, updater)
            && validObject(memory, updater, base + profile.updaterVtable)
            && memory.readPointer(updater + profile.updaterSystem, services)
            && memory.mapped(services, profile.deliveryMember + sizeof(uintptr_t), false);
}

bool readSodaAmounts(const ProcessMemory &memory, uintptr_t base, const GameProfile &profile, uintptr_t services,
        PendingReward &reward, bool lives, bool &active) {
    uintptr_t owner = 0;
    if (!memory.readPointer(services + (lives ? profile.livesMember : profile.boosterMember), owner)
            || !validObject(memory, owner, base + (lives ? profile.livesVtable : profile.boosterVtable))) return false;
    uintptr_t delivery = 0;
    uintptr_t provider = 0;
    uintptr_t providerVtable = 0;
    uintptr_t identityGetter = 0;
    if (!memory.readPointer(services + profile.deliveryMember, delivery)
            || !validObject(memory, delivery, base + profile.deliveryVtable)
            || !memory.readPointer(delivery + IDENTITY_PROVIDER_OFFSET, provider)
            || !memory.readPointer(provider, providerVtable)
            || !memory.readPointer(providerVtable + IDENTITY_GETTER_SLOT, identityGetter)
            || !memory.mapped(identityGetter, sizeof(uint32_t), true)) return false;
    const uint64_t userId = reinterpret_cast<uint64_t (*)(void *)>(identityGetter)(reinterpret_cast<void *>(provider));
    if (userId == 0 || (reward.userId != 0 && reward.userId != userId)) return false;
    reward.userId = userId;
    if (lives) {
        uintptr_t repository = 0;
        uintptr_t vtable = 0;
        uintptr_t remaining = 0;
        uintptr_t enabled = 0;
        if (!memory.readPointer(owner + LIVES_REPOSITORY_OFFSET, repository)
                || !memory.readPointer(repository, vtable)
                || !memory.readPointer(vtable + LIVES_REMAINING_SLOT, remaining)
                || !memory.readPointer(vtable + LIVES_ACTIVE_SLOT, enabled)
                || !memory.mapped(remaining, sizeof(uint32_t), true)
                || !memory.mapped(enabled, sizeof(uint32_t), true)) return false;
        active = reinterpret_cast<bool (*)(void *)>(enabled)(reinterpret_cast<void *>(repository));
        reward.expected[0] = active
                ? reinterpret_cast<int (*)(void *)>(remaining)(reinterpret_cast<void *>(repository)) : 0;
        return reward.expected[0] >= 0;
    }
    auto getter = reinterpret_cast<void *(*)(void *, uint32_t)>(base + profile.boosterGetter);
    for (size_t index = 0; index < reward.count; index++) {
        const uintptr_t item = reinterpret_cast<uintptr_t>(getter(reinterpret_cast<void *>(owner), reward.ids[index]));
        if (item == 0 || !memory.readMemory(item + BOOSTER_QUANTITY_OFFSET,
                &reward.expected[index], sizeof(int64_t)) || reward.expected[index] < 0) return false;
    }
    return true;
}

jint submit(uintptr_t handle, const Item *items, size_t count) {
    const ProcessMemory memory;
    const GameProfile *profilePointer = nullptr;
    const uintptr_t base = gameBase(memory, profilePointer);
    if (base == 0 || handle == 0) return NOT_SUBMITTED;
    const GameProfile &profile = *profilePointer;
    uintptr_t services = 0;
    uintptr_t delivery = 0;
    if (!readSodaServices(memory, base, profile, services)
            || !memory.readPointer(services + profile.deliveryMember, delivery)
            || !validObject(memory, delivery, base + profile.deliveryVtable)) return NOT_SUBMITTED;
    const bool lives = count == 1 && items[0].id == LIVES_ITEM_ID;
    if (lives && items[0].amount > INT32_MAX / SECONDS_PER_MINUTE) return NOT_SUBMITTED;
    auto &pending = pendingRewards[lives ? 1 : 0];
    if (pending.count != 0) return SUBMISSION_UNKNOWN;
    PendingReward reward = {};
    reward.count = count;
    for (size_t index = 0; index < count; index++) reward.ids[index] = items[index].id;
    bool active = false;
    if (!readSodaAmounts(memory, base, profile, services, reward, lives, active)) return NOT_SUBMITTED;
    for (size_t index = 0; index < count; index++) {
        const int64_t amount = items[index].amount * (lives ? SECONDS_PER_MINUTE : 1);
        if (amount <= 0 || reward.expected[index] > INT64_MAX - amount) return NOT_SUBMITTED;
        reward.expected[index] += amount;
    }
    reward.submitted = std::chrono::steady_clock::now();
    pending = reward;
    auto *begin = const_cast<Item *>(items);
    Reward vector = {begin, begin + count, begin + count, {0, 0, 0}};
    auto deliver = reinterpret_cast<void (*)(void *, void *, const char *, int, int, const char *, bool)>(
            base + profile.deliveryMethod);
    try {
        deliver(reinterpret_cast<void *>(delivery), &vector, "", 0, REWARD_SOURCE, "", false);
    } catch (...) {
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "Reward submission result unknown");
        return SUBMISSION_UNKNOWN;
    }
    return SUBMITTED;
}

jint confirm(uint32_t firstId) {
    const bool lives = firstId == LIVES_ITEM_ID;
    const auto &pending = pendingRewards[lives ? 1 : 0];
    if (pending.count == 0 || pending.ids[0] != firstId) return CONFIRMATION_FAILED;
    const ProcessMemory memory;
    const GameProfile *profilePointer = nullptr;
    const uintptr_t base = gameBase(memory, profilePointer);
    uintptr_t services = 0;
    if (base == 0 || !readSodaServices(memory, base, *profilePointer, services)) return CONFIRMATION_FAILED;
    auto observed = pending;
    bool active = false;
    if (!readSodaAmounts(memory, base, *profilePointer, services, observed, lives, active)) return CONFIRMATION_FAILED;
    if (lives && !active) return CONFIRMATION_PENDING;
    const int64_t elapsed = std::chrono::duration_cast<std::chrono::seconds>(
            std::chrono::steady_clock::now() - pending.submitted).count();
    for (size_t index = 0; index < pending.count; index++) {
        const int64_t minimum = pending.expected[index] - (lives ? elapsed + 1 : 0);
        if (observed.expected[index] > pending.expected[index]) return CONFIRMATION_FAILED;
        if (observed.expected[index] < minimum) return CONFIRMATION_PENDING;
    }
    return CONFIRMED;
}
#else
jint submit(uintptr_t handle, const Item *items, size_t count) {
    const ProcessMemory memory;
    const GameProfile *profilePointer = nullptr;
    const uintptr_t base = gameBase(memory, profilePointer);
    if (base == 0) {
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "game library validation failed");
        return NOT_SUBMITTED;
    }
    const GameProfile &profile = *profilePointer;
    if (handle == 0) {
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "game handle is not ready");
        return NOT_SUBMITTED;
    }
    uintptr_t game = 0;
    uintptr_t updater = 0;
    uintptr_t system = 0;
    uintptr_t method = 0;
    if (!validObject(memory, handle, base + profile.handleVtable)) {
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "game handle target mismatch");
        return NOT_SUBMITTED;
    }
    if (!memory.readPointer(base + profile.gameInstance, game)
            || !validObject(memory, game, base + profile.gameVtable)) {
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "game singleton is not ready");
        return NOT_SUBMITTED;
    }
    if (!memory.readPointer(game + profile.gameUpdater, updater)
            || !validObject(memory, updater, base + profile.updaterVtable)) {
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "game updater is not ready");
        return NOT_SUBMITTED;
    }
    if (!memory.readPointer(updater + profile.updaterSystem, system)
            || !validObject(memory, system, base + profile.systemVtable)
            || !validObject(memory, system + profile.deliveryMember, base + profile.deliveryVtable)
            || !memory.readPointer(base + profile.deliveryVtable + DELIVERY_SLOT_OFFSET, method)
            || method != base + profile.deliveryMethod) {
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "game reward system is not ready");
        return NOT_SUBMITTED;
    }
    auto *begin = const_cast<Item *>(items);
    Reward reward = {begin, begin + count, begin + count, {0, 0, 0}};
    Context context = {REWARD_CONTEXT_VALUE, 1, {}, 0, 1, {}};
    auto deliver = reinterpret_cast<void (*)(void *, void *, int, void *)>(method);
    try {
        deliver(reinterpret_cast<void *>(system + profile.deliveryMember), &reward, 1, &context);
    } catch (...) {
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "reward submission result unknown");
        return SUBMISSION_UNKNOWN;
    }
    __android_log_print(ANDROID_LOG_INFO, LOG_TAG, "reward submitted items=%zu", count);
    return SUBMITTED;
}
#endif

}

extern "C" JNIEXPORT jint JNICALL
Java_app_hxreborn_extension_candycrushsaga_boosters_Boosters_grant(JNIEnv *env, jclass, jlong nativeHandle,
        jintArray itemIds, jint amount) {
    try {
        if (itemIds == nullptr || amount <= 0) return NOT_SUBMITTED;
        const jsize count = env->GetArrayLength(itemIds);
        if (count <= 0 || static_cast<size_t>(count) > MAX_ITEMS) return NOT_SUBMITTED;
        std::array<jint, MAX_ITEMS> ids = {};
        env->GetIntArrayRegion(itemIds, 0, count, ids.data());
        if (env->ExceptionCheck()) return NOT_SUBMITTED;
        std::array<Item, MAX_ITEMS> items = {};
        for (jsize index = 0; index < count; index++) {
            if (ids[index] <= 0) return NOT_SUBMITTED;
#if CANDY_CRUSH_SODA
            items[index] = {static_cast<uint32_t>(ids[index]), 0, amount, -1, 0};
#else
            items[index] = {static_cast<uint32_t>(ids[index]), static_cast<uint32_t>(amount)};
#endif
        }
        return submit(static_cast<uintptr_t>(nativeHandle), items.data(), static_cast<size_t>(count));
    } catch (...) {
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "reward submission failed");
        return NOT_SUBMITTED;
    }
}

extern "C" JNIEXPORT jstring JNICALL
Java_app_hxreborn_extension_candycrushsaga_boosters_Boosters_libraryPath(JNIEnv *env, jclass) {
    try {
        const ProcessMemory memory;
        const GameProfile *profilePointer = nullptr;
        const uintptr_t base = gameBase(memory, profilePointer);
        if (base == 0) return nullptr;
        Dl_info info = {};
        if (dladdr(reinterpret_cast<void *>(base + profilePointer->deliveryMethod), &info) == 0
                || info.dli_fname == nullptr) return nullptr;
        return env->NewStringUTF(info.dli_fname);
    } catch (...) {
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "game library lookup failed");
        return nullptr;
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_app_hxreborn_extension_candycrushsaga_boosters_Boosters_confirm(JNIEnv *, jclass, jint firstId) {
#if CANDY_CRUSH_SODA
    try {
        return confirm(static_cast<uint32_t>(firstId));
    } catch (...) {
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "Reward confirmation failed");
        return CONFIRMATION_FAILED;
    }
#else
    return -1;
#endif
}
