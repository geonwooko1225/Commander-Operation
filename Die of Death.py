import os
import time
import ctypes
import tkinter as tk

try:
    import importlib
    global_kb = importlib.import_module("pynput.keyboard")
    HAS_GLOBAL_INPUT = True
except ImportError:
    HAS_GLOBAL_INPUT = False

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
DLL_PATH = os.path.join(BASE_DIR, "DieOfDeathCore.dll")


class DodRoleResult(ctypes.Structure):
    _fields_ = [
        ("synergy_id", ctypes.c_int),
        ("max_hp", ctypes.c_int),
        ("max_sp", ctypes.c_int),
        ("neon_ring_active", ctypes.c_int),
        ("remaining_sec", ctypes.c_double),
        ("is_parry_window", ctypes.c_int),
    ]


class DodEngineBridge:
    def __init__(self):
        self.lib = None
        self.mode = "PYTHON FALLBACK"
        self._fb_end_tp = 0.0
        self._fb_cd = 1.000

        if os.path.exists(DLL_PATH):
            try:
                self.lib = ctypes.CDLL(DLL_PATH)
                self.lib.start_dod_m1_scan.argtypes = [ctypes.c_double]
                self.lib.start_dod_m1_scan.restype = None

                self.lib.evaluate_dod_telemetry.argtypes = [
                    ctypes.c_int, ctypes.c_int, ctypes.POINTER(DodRoleResult)
                ]
                self.lib.evaluate_dod_telemetry.restype = None
                self.mode = "C++ DieOfDeathCore.dll"
            except Exception:
                self.lib = None

    def start_m1(self, cd):
        self._fb_cd = cd
        if self.lib:
            self.lib.start_dod_m1_scan(cd)
        else:
            self._fb_end_tp = time.perf_counter() + cd

    def evaluate(self, idx1, idx2):
        res = DodRoleResult()
        if self.lib:
            self.lib.evaluate_dod_telemetry(idx1, idx2, ctypes.byref(res))
            return res

        pair = {idx1, idx2}
        if pair == {13, 5}:      # Revolver + Caretaker
            res.synergy_id, res.max_hp, res.max_sp = 1, 80, 100
        elif pair == {4, 5}:     # BonusPad + Caretaker
            res.synergy_id, res.max_hp, res.max_sp = 2, 70, 100
        elif pair == {10, 9}:    # Pie + Hotdog
            res.synergy_id, res.max_hp, res.max_sp = 3, 100, 100
        elif pair == {14, 3}:    # Taunt + Bugle
            res.synergy_id, res.max_hp, res.max_sp = 4, 85, 100
        else:
            res.synergy_id, res.max_hp, res.max_sp = 0, 100, 100

        res.neon_ring_active = 1 if (2 in pair or 11 in pair) else 0  # Block(2) or Punch(11)
        rem = max(0.0, round(self._fb_end_tp - time.perf_counter(), 3))
        res.remaining_sec = rem
        res.is_parry_window = 1 if (0.0 < rem <= 0.250) else 0
        return res


class DieOfDeathApp:
    def __init__(self, root):
        self.root = root
        self.root.title("COMMANDER OPERATION // DIE OF DEATH 105-ROLE RADAR")

        self.sw = self.root.winfo_screenwidth()
        self.sh = self.root.winfo_screenheight()
        self.root.geometry(f"{self.sw}x{self.sh}+0+0")
        self.root.overrideredirect(True)
        self.root.attributes("-topmost", True)
        self.root.attributes("-transparentcolor", "#010101")
        self.root.configure(bg="#010101")

        self.canvas = tk.Canvas(self.root, width=self.sw, height=self.sh, bg="#010101", highlightthickness=0)
        self.canvas.pack(fill="both", expand=True)

        # 15종 기본 능력 (C++ 비트마스크 인덱스와 1:1 일치)
        self.abilities = [
            "Adrenaline", "Banana Peel", "Block", "Bugle", "BonusPad",
            "Caretaker", "Cloak", "Dash", "Flashlight", "Hotdog",
            "Pie", "Punch", "Reroll", "Revolver", "Taunt"
        ]
        self.synergy_meta = {
            0: ("STANDARD LOADOUT", "선택된 2개 능력의 쿨타임을 교차 사용하여 생존 시간을 확보하세요."),
            1: ("★ LOVESHOT", "저체력(80 HP) 주의! 근접전 회피 및 리볼버 사격 적중으로 자가 회복 유도"),
            2: ("★ CAREPAD", "추격 루프 코너에 치유 패드(+1 HP/s) 설치 및 후방 팀원 지원 집중"),
            3: ("★ SWEETTOOTH", "고효율 회복 가능(사용 시 최대체력 -7) — 추격전 후반에 아껴 사용"),
            4: ("★ NOISEMAKER", "팀원 집결 시 버프 발동 -> 아군 쿨타임 가속 및 피해 저항 6% 부여")
        }
        self.killers = [
            ("Pursuer", 1.000),
            ("Badware", 1.200),
            ("Artful", 1.300),
            ("Harken", 1.150),
            ("Killdroid", 1.400)
        ]

        self.slot1_idx = 2   # 기본: Block
        self.slot2_idx = 11  # 기본: Punch
        self.killer_idx = 0
        self.force_ring_toggle = True
        self.is_running = True

        self.bridge = DodEngineBridge()
        self.bind_hotkeys()
        self.render_loop()

    def bind_hotkeys(self):
        if HAS_GLOBAL_INPUT:
            def on_press(key):
                try:
                    if hasattr(key, 'char') and key.char:
                        c = key.char.lower()
                        if c == 'f':
                            self.bridge.start_m1(self.killers[self.killer_idx][1])
                        elif c == '1':
                            self.slot1_idx = (self.slot1_idx + 1) % 15
                            if self.slot1_idx == self.slot2_idx:
                                self.slot1_idx = (self.slot1_idx + 1) % 15
                        elif c == '2':
                            self.slot2_idx = (self.slot2_idx + 1) % 15
                            if self.slot2_idx == self.slot1_idx:
                                self.slot2_idx = (self.slot2_idx + 1) % 15
                        elif c == 'k':
                            self.killer_idx = (self.killer_idx + 1) % len(self.killers)
                        elif c == 't':
                            self.force_ring_toggle = not self.force_ring_toggle
                    elif key == global_kb.Key.esc:
                        self.is_running = False
                        self.root.after(0, self.root.destroy)
                except Exception:
                    pass

            listener = global_kb.Listener(on_press=on_press)
            listener.daemon = True
            listener.start()

    def render_loop(self):
        if not self.is_running:
            return

        self.canvas.delete("all")
        res = self.bridge.evaluate(self.slot1_idx, self.slot2_idx)
        syn_name, syn_tip = self.synergy_meta.get(res.synergy_id, self.synergy_meta[0])
        k_name, k_cd = self.killers[self.killer_idx]

        a1_name = self.abilities[self.slot1_idx]
        a2_name = self.abilities[self.slot2_idx]

        # 상단 블룸버그 터미널 상태 바
        self.canvas.create_text(
            24, 22, anchor="nw",
            text=f"CMD > DIE OF DEATH [{self.bridge.mode}] | SLOTS: [{a1_name} + {a2_name}] -> {syn_name} ({res.max_hp}HP/{res.max_sp}SP)",
            fill="#FF8C00", font=("Consolas", 11, "bold")
        )
        self.canvas.create_text(
            24, 42, anchor="nw",
            text=f"KILLER: {k_name} ({k_cd:.3f}s) | {syn_tip} | [F]평타 [1/2]슬롯변경 [K]살인마 [T]원 [ESC]종료",
            fill="#00E5FF", font=("Consolas", 10, "bold")
        )

        # Block 또는 Punch 보유 시 0.001초 패링 네온 원 렌더링
        if self.force_ring_toggle and res.neon_ring_active == 1:
            r = 72
            rx, ry = self.sw // 2, (self.sh // 2) - 45

            if res.remaining_sec > 0.0:
                ratio = res.remaining_sec / k_cd if k_cd > 0 else 0.0
                color = "#FF0055" if res.is_parry_window == 1 else "#00FF66"
                label = "BLOCK NOW!" if res.is_parry_window == 1 else "SAFE (M1 CD)"
                self.canvas.create_oval(rx - r, ry - r, rx + r, ry + r, outline="#1F242D", width=3)
                self.canvas.create_arc(
                    rx - r, ry - r, rx + r, ry + r,
                    start=90, extent=360 * ratio,
                    style="arc", outline=color, width=5
                )
                self.canvas.create_text(rx, ry - 8, text=f"{res.remaining_sec:.3f}s", fill=color, font=("Consolas", 16, "bold"))
                self.canvas.create_text(rx, ry + 16, text=label, fill="#FFFFFF", font=("Consolas", 9, "bold"))
            else:
                self.canvas.create_oval(rx - r, ry - r, rx + r, ry + r, outline="#FF8C00", width=4)
                self.canvas.create_text(rx, ry - 8, text="0.000s", fill="#FF8C00", font=("Consolas", 16, "bold"))
                self.canvas.create_text(rx, ry + 16, text="M1 READY", fill="#FF4444", font=("Consolas", 9, "bold"))

        # 하단 COMMANDER OPERATION 브랜드 워터마크
        self.canvas.create_text(
            24, self.sh - 36, anchor="sw",
            text="■ COMMANDER OPERATION // SURVIVALIST CODE (105-COMBINATION ENGINE)",
            fill="#FF8C00", font=("Consolas", 10, "bold")
        )

        self.root.after(1, self.render_loop)


if __name__ == "__main__":
    root = tk.Tk()
    app = DieOfDeathApp(root)
    root.mainloop()
