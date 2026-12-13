#include <chrono>
#include <cmath>

#ifdef _WIN32
  #define EXPORT_API __declspec(dllexport)
#else
  #define EXPORT_API __attribute__((visibility("default")))
#endif

namespace forsaken_detail {
    constexpr double PI = 3.14159265358979323846;
    using Clock = std::chrono::steady_clock;

    static Clock::time_point m1_end_tp = Clock::now();
    static double active_m1_cd = 1.800;

    inline int round_int(double v) {
        return (v >= 0.0) ? static_cast<int>(v + 0.5) : static_cast<int>(v - 0.5);
    }
}

extern "C" {

    struct ForsakenTelemetry {
        double remaining_sec;   // 남은 평타 쿨타임 (0.001초 단위)
        double progress_ratio;  // 0.0 ~ 1.0 진행률
        int is_parry_window;    // 1: 0.250s 이하 패링 골든타임 (BLOCK NOW!), 0: 대기/안전
        int is_m1_ready;        // 1: 살인마 평타 장전 완료 (0.000s), 0: 쿨타임 중
        int neon_ring_active;   // 1: 패링형 캐릭터(Guest/Shedletsky) 네온 원 활성화
        int ring_x;             // 복소평면 보정된 네온 원 X좌표
        int ring_y;             // 복소평면 보정된 네온 원 Y좌표
    };

    // 살인마 평타(M1) 발동 시 0.001초 정밀 타이머 시작
    EXPORT_API void start_forsaken_m1_scan(double killer_m1_cd) {
        using namespace forsaken_detail;
        active_m1_cd = (killer_m1_cd > 0.0) ? killer_m1_cd : 1.800;
        auto duration_us = static_cast<long long>(active_m1_cd * 1000000.0);
        m1_end_tp = Clock::now() + std::chrono::microseconds(duration_us);
    }

    // 1ms 루프마다 호출되어 패링 타이밍과 복소평면 네온 원 좌표를 계산
    // role_type: 0 = 패링/반격형(Guest 1337, Shedletsky), 1 = 도주/유틸형, 2 = 서포트형
    EXPORT_API void update_forsaken_telemetry(
        int role_type,
        double base_x, double base_y,
        double center_x, double center_y,
        double cam_zoom, double cam_angle_deg,
        double shift_x, double shift_y,
        ForsakenTelemetry* out_data
    ) {
        using namespace forsaken_detail;
        if (out_data == nullptr) return;

        auto now = Clock::now();
        double rem = std::chrono::duration<double>(m1_end_tp - now).count();
        if (rem < 0.0) rem = 0.0;

        // 0.001초(1ms) 단위 정밀 반올림
        rem = std::round(rem * 1000.0) / 1000.0;

        out_data->remaining_sec = rem;
        out_data->progress_ratio = (active_m1_cd > 0.0) ? (rem / active_m1_cd) : 0.0;
        out_data->is_parry_window = (rem > 0.0 && rem <= 0.250) ? 1 : 0;
        out_data->is_m1_ready = (rem == 0.0) ? 1 : 0;
        out_data->neon_ring_active = (role_type == 0) ? 1 : 0;

        // 복소평면 좌표 변환: z_new = z_c + (z_0 - z_c) * s * e^(i*theta) + delta_T
        double rad = cam_angle_deg * (PI / 180.0);
        double dx = base_x - center_x;
        double dy = base_y - center_y;
        double rot_x = (dx * std::cos(rad) - dy * std::sin(rad)) * cam_zoom;
        double rot_y = (dx * std::sin(rad) + dy * std::cos(rad)) * cam_zoom;

        out_data->ring_x = round_int(center_x + rot_x + shift_x);
        out_data->ring_y = round_int(center_y + rot_y + shift_y);
    }
}
