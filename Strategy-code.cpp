#include <cmath>
#include <complex>

extern "C" {
    __declspec(dllexport) double euler_freq_amp(const double* samples, int len, double freq, double rate) {
        std::complex<double> sum(0.0, 0.0);
        const double PI = 3.14159265358979323846;
        for (int n = 0; n < len; ++n) {
            double theta = -2.0 * PI * freq * n / rate;
            sum += samples[n] * std::complex<double>(std::cos(theta), std::sin(theta));
        }
        return std::abs(sum) / len;
    }

    __declspec(dllexport) double calc_hide_sec(double amp, double prev_amp, double dt, int is_ambush) {
        if (amp < 0.02) return 99.0;
        double dist = 1.0 / std::sqrt(amp + 1e-6);
        double vel = (amp - prev_amp) / (dt > 0.0 ? dt : 0.05);
        double spd = is_ambush ? 1.45 : 1.0;
        double tti = (dist / (std::abs(vel) * 10.0 + 1.5)) / spd;
        return (tti - 1.2 > 0.0) ? (tti - 1.2) : 0.0;
    }
}
