#include <chrono>
#include <cmath>

#ifdef _WIN32
  #define EXPORT_API __declspec(dllexport)
#else
  #define EXPORT_API __attribute__((visibility("default")))
#endif

namespace dod_detail {
    using Clock = std::chrono::steady_clock;

    static Clock::time_point dod_m1_end_tp = Clock::now();
    static double dod_active_m1_cd = 1.000;

    // 15종 기본 능력 비트 플래그 (0 ~ 14)
    enum AbilityBit {
        AB_ADRENALINE  = 1 << 0,
        AB_BANANA      = 1 << 1,
        AB_BLOCK       = 1 << 2,
        AB_BUGLE       = 1 << 3,
        AB_BONUSPAD    = 1 << 4,
        AB_CARETAKER   = 1 << 5,
        AB_CLOAK       = 1 << 6,
        AB_DASH        = 1 << 7,
        AB_FLASHLIGHT  = 1 << 8,
        AB_HOTDOG      = 1 << 9,
        AB_PIE         = 1 << 10,
        AB_PUNCH       = 1 << 11,
        AB_REROLL      = 1 << 12,
        AB_REVOLVER    = 1 << 13,
        AB_TAUNT       = 1 << 14
    };
}

extern "C" {

    struct DodRoleResult {
        int synergy_id;         // 0: 일반조합, 1: Loveshot, 2: CarePad, 3: SweetTooth, 4: Noisemaker
        int max_hp;             // 판별된 직업의 최대 체력
        int max_sp;             // 판별된 직업의 최대 스태미나
        int neon_ring_active;   // 1: Block 또는 Punch 보유 시 평타 패링 원 활성화
        double remaining_sec;   // 남은 평타 쿨타임 (0.001초 단위)
        int is_parry_window;    // 1: 0.250s 이하 패링 타이밍 (BLOCK NOW!)
    };

    // 살인마(Pursuer 1.0s ~ Killdroid 1.4s) 평타 발동 시 0.001초 타이머 시작
    EXPORT_API void start_dod_m1_scan(double killer_m1_cd) {
        using namespace dod_detail;
        dod_active_m1_cd = (killer_m1_cd > 0.0) ? killer_m1_cd : 1.000;
        auto duration_us = static_cast<long long>(dod_active_m1_cd * 1000000.0);
        dod_m1_end_tp = Clock::now() + std::chrono::microseconds(duration_us);
    }

    // 105가지 능력 조합 O(1) 비트마스크 즉시 판별 + 0.001초 M1 패링 상태 계산
    // ability_idx_1, ability_idx_2: 0 ~ 14 사이의 능력 인덱스
    EXPORT_API void evaluate_dod_telemetry(
        int ability_idx_1, int ability_idx_2,
        DodRoleResult* out_res
    ) {
        using namespace dod_detail;
        if (out_res == nullptr) return;

        int mask = 0;
        if (ability_idx_1 >= 0 && ability_idx_1 < 15) mask |= (1 << ability_idx_1);
        if (ability_idx_2 >= 0 && ability_idx_2 < 15) mask |= (1 << ability_idx_2);

        // 1. 4대 특수 시너지 판별 (O(1) 비트 연산)
        if (mask == (AB_REVOLVER | AB_CARETAKER)) {
            out_res->synergy_id = 1; // Loveshot
            out_res->max_hp = 80;
            out_res->max_sp = 100;
        } else if (mask == (AB_BONUSPAD | AB_CARETAKER)) {
            out_res->synergy_id = 2; // CarePad
            out_res->max_hp = 70;
            out_res->max_sp = 100;
        } else if (mask == (AB_PIE | AB_HOTDOG)) {
            out_res->synergy_id = 3; // SweetTooth
            out_res->max_hp = 100;
            out_res->max_sp = 100;
        } else if (mask == (AB_TAUNT | AB_BUGLE)) {
            out_res->synergy_id = 4; // Noisemaker
            out_res->max_hp = 85;
            out_res->max_sp = 100;
        } else {
            // 2. 나머지 101가지 일반 조합 기본 스탯
            out_res->synergy_id = 0;
            out_res->max_hp = 100;
            out_res->max_sp = 100;
        }

        // Block 또는 Punch가 포함된 경우에만 평타(M1) 네온 패링 레이더 활성화
        out_res->neon_ring_active = ((mask & (AB_BLOCK | AB_PUNCH)) != 0) ? 1 : 0;

        // 3. 0.001초(1ms) 정밀 M1 쿨타임 계산
        auto now = Clock::now();
        double rem = std::chrono::duration<double>(dod_m1_end_tp - now).count();
        if (rem < 0.0) rem = 0.0;
        rem = std::round(rem * 1000.0) / 1000.0;

        out_res->remaining_sec = rem;
        out_res->is_parry_window = (rem > 0.0 && rem <= 0.250) ? 1 : 0;
    }
}
