import time
import threading
import importlib
import tkinter as tk

try:
    global_kb = importlib.import_module("pynput.keyboard")
    HAS_GLOBAL_INPUT = True
except ImportError:
    HAS_GLOBAL_INPUT = False


class NeonParryOverlay:
    def __init__(self, root):
        self.root = root
        self.root.title("COMMANDER // NEON M1 PARRY RADAR")
        
        # 전체 화면 투명 오버레이 설정 (Windows 기준)
        self.sw = self.root.winfo_screenwidth()
        self.sh = self.root.winfo_screenheight()
        self.root.geometry(f"{self.sw}x{self.sh}+0+0")
        self.root.overrideredirect(True)
        self.root.attributes("-topmost", True)
        self.root.attributes("-transparentcolor", "#010101")
        self.root.configure(bg="#010101")

        self.canvas = tk.Canvas(self.root, width=self.sw, height=self.sh, bg="#010101", highlightthickness=0)
        self.canvas.pack(fill="both", expand=True)

        # 술래별 기본 평타(M1) 쿨타임 (초)
        self.killers_m1 = {
            "Jason": 1.800,
            "c00lkidd": 1.700,
            "John Doe": 2.000,
            "1x1x1x1": 1.900
        }
        self.current_killer = "Jason"
        self.m1_cooldown = self.killers_m1[self.current_killer]

        # 타겟 네온 링 상태 (내 앞에 술래 포착 시 활성화)
        self.target_active = False
        self.target_x = self.sw // 2
        self.target_y = self.sh // 2 - 40

        # 0.001초(1ms) 정밀 평타 쿨타임 추적 변수
        self.m1_end_perf = 0.0
        self.is_running = True

        self.bind_controls()
        self.start_high_precision_loop()

    def toggle_target_lock(self):
        """[T] 술래가 내 앞에 나타났을 때 네온 원 표시 ON/OFF"""
        self.target_active = not self.target_active

    def trigger_m1_swing(self):
        """[F] 술래가 평타를 휘둘렀을 때 0.001초 단위 쿨타임 측정 시작"""
        self.target_active = True
        self.m1_end_perf = time.perf_counter() + self.m1_cooldown

    def cycle_killer(self):
        """[K] 술래 변경 (평타 쿨타임 프리셋 전환)"""
        keys = list(self.killers_m1.keys())
        idx = (keys.index(self.current_killer) + 1) % len(keys)
        self.current_killer = keys[idx]
        self.m1_cooldown = self.killers_m1[self.current_killer]
        self.m1_end_perf = 0.0

    def bind_controls(self):
        if HAS_GLOBAL_INPUT:
            def on_press(key):
                try:
                    if hasattr(key, 'char') and key.char:
                        c = key.char.lower()
                        if c == 't':
                            self.toggle_target_lock()
                        elif c == 'f':
                            self.trigger_m1_swing()
                        elif c == 'k':
                            self.cycle_killer()
                    elif key == global_kb.Key.esc:
                        self.is_running = False
                        self.root.after(0, self.root.destroy)
                except Exception:
                    pass

            listener = global_kb.Listener(on_press=on_press)
            listener.daemon = True
            listener.start()

    def start_high_precision_loop(self):
        """1ms(0.001초) 주기로 고해상도 타이머(perf_counter) 스캔 및 렌더링"""
        def _render():
            if not self.is_running:
                return

            self.canvas.delete("all")
            now = time.perf_counter()
            rem = max(0.0, self.m1_end_perf - now)

            # 좌측 상단 초소형 미니 상태 텍스트
            self.canvas.create_text(
                24, 24, anchor="nw",
                text=f"CMD // {self.current_killer} M1: {self.m1_cooldown:.3f}s | [T] 타겟원 [F] 평타스캔 [K] 술래변경 [ESC] 종료",
                fill="#00ffcc", font=("Consolas", 10, "bold")
            )

            # 내 앞에 술래 포착 시 네온 원 & 0.001초 평타 쿨타임 게이지 렌더링
            if self.target_active:
                r = 68  # 네온 원 반지름
                cx, cy = self.target_x, self.target_y

                if rem > 0.0:
                    ratio = rem / self.m1_cooldown
                    # 0.250초 이하로 남으면 가드(패링) 준비 경고색(네온 레드/마젠타)으로 전환
                    if rem <= 0.250:
                        neon_color = "#ff0055"
                        status_txt = "BLOCK NOW!"
                    else:
                        neon_color = "#00ff88"
                        status_txt = "SAFE (M1 CD)"

                    # 외곽 네온 원 & 쿨타임 호(Arc)
                    self.canvas.create_oval(cx - r, cy - r, cx + r, cy + r, outline="#1a332a", width=3)
                    self.canvas.create_arc(
                        cx - r, cy - r, cx + r, cy + r,
                        start=90, extent=360 * ratio,
                        style="arc", outline=neon_color, width=5
                    )
                    # 0.001초(소수점 3자리) 실시간 카운트다운 표시
                    self.canvas.create_text(cx, cy - 6, text=f"{rem:.3f}s", fill=neon_color, font=("Consolas", 15, "bold"))
                    self.canvas.create_text(cx, cy + 16, text=status_txt, fill="#ffffff", font=("Consolas", 9, "bold"))
                else:
                    # 평타 쿨타임 완료 상태 (언제든 휘두를 수 있음 -> 네온 시안/레드 대기)
                    neon_color = "#00e5ff"
                    self.canvas.create_oval(cx - r, cy - r, cx + r, cy + r, outline=neon_color, width=4)
                    self.canvas.create_text(cx, cy - 6, text="0.000s", fill=neon_color, font=("Consolas", 15, "bold"))
                    self.canvas.create_text(cx, cy + 16, text="M1 READY", fill="#ff4d4d", font=("Consolas", 9, "bold"))

            # 1ms(0.001초) 간격으로 재호출
            self.root.after(1, _render)

        self.root.after(1, _render)


if __name__ == "__main__":
    root = tk.Tk()
    app = NeonParryOverlay(root)
    root.mainloop()
