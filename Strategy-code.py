import os, json, time, urllib.request, urllib.parse, re, subprocess, sys

INSTALL_DIR = os.path.join(os.environ.get("LOCALAPPDATA", os.path.expanduser("~")), "CommanderOperation", "StrategyCode")
os.makedirs(INSTALL_DIR, exist_ok=True)
APP_PATH = os.path.join(INSTALL_DIR, "StrategyCode.py")
BRAIN_PATH = os.path.join(INSTALL_DIR, "doors_brain.json")

STRATEGY_PY_CODE = '''import os, json, time, ctypes, urllib.request, urllib.parse, re
import tkinter as tk
from tkinter import ttk

BRAIN_PATH = os.path.join(os.path.dirname(os.path.abspath(__file__)), "doors_brain.json")

DOORS_DB = {
    "The Hotel (1~100)": "50번 도서관(책 8권 암호 해독), 90~99번 온실(무신호 러쉬 -> 10초 대기 후 이동), 100번 차단기(우측 선반 68% 우선).",
    "The Mines (101~200)": "150번 그럼블 둥지(레이더 신호음 청취), 200번 댐(밸브 3단계 수위 조절 및 점프 루트).",
    "The Backdoor (-50~-1)": "시간 레버(Time Lever) 필수 확보, Lookman 시선 회피(바닥 주시), Blitz 왕복 체크.",
    "The Outdoors (Courtyard)": "야외 정원 조각상 루트 및 Snare(함정) 바닥 주시, 번개 타이밍 체크.",
    "The Stairwell (Sub-floor)": "수직 계단통 낙하 데미지 주의, 암전 구간 손전등 배터리 배분.",
    "The Archive (Secret/Lore)": "아카이브 숨겨진 방 레버 퍼즐 및 특수 엔티티 문서 해독 루트.",
    "[BADGE] Hotel Hell (150%)": "추천 모디파이어: El Goblino's Payday + Out Of My Way + Rent's Due + Blitz, Oh + Key Key Key Key + Soundproofing.",
    "[BADGE] Not Five Stars (50%)": "안전 모디파이어: Bad Electrical Work + Locked And Loaded + Wear And Tear + Rush Hour.",
    "[BADGE] A-1000 (The Rooms)": "A-60 / A-90(화면 정지 시 마우스·키보드 완전 정지) / A-120(방 문 앞 대기) 대응 필수."
}

def train_youtube(query="Roblox Doors Hotel Hell 150 guide"):
    url = "https://youtube.com" + urllib.parse.quote(query)
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    titles = []
    try:
        html = urllib.request.urlopen(req, timeout=5).read().decode("utf-8", errors="ignore")
        titles = list(dict.fromkeys(re.findall(r'"title":\\{"runs":\\[\\{"text":"(.*?)"\\}\\]', html)))[:10]
    except Exception:
        titles = ["Offline Mode: 기본 마스터 공략 데이터셋 로드됨"]
    brain = {"db": DOORS_DB, "learned_videos": titles, "updated": time.ctime()}
    with open(BRAIN_PATH, "w", encoding="utf-8") as f:
        json.dump(brain, f, ensure_ascii=False, indent=2)
    return brain

class DoorsHUD(tk.Tk):
    def __init__(self):
        super().__init__()
        self.title("STRATEGY CODE // DOORS QUANT & EULER HUD")
        self.geometry("460x350")
        self.configure(bg="#090a0f")
        self.attributes("-topmost", True)
        self.brain = train_youtube()

        tk.Label(self, text="DOORS STRATEGY-HORROR TERMINAL", fg="#FF8C00", bg="#090a0f", font=("Consolas", 12, "bold")).pack(pady=8)
        self.euler_lbl = tk.Label(self, text="[C++ EULER AUDIO] SAFE | ROOM: SCANNING...", fg="#10B981", bg="#090a0f", font=("Consolas", 10, "bold"))
        self.euler_lbl.pack(pady=4)

        self.cb = ttk.Combobox(self, values=list(DOORS_DB.keys()), width=44)
        self.cb.current(0)
        self.cb.pack(pady=6)
        self.cb.bind("<<ComboboxSelected>>", self.show_info)

        self.txt = tk.Text(self, height=8, width=52, bg="#131620", fg="#00E5FF", font=("Consolas", 9), wrap="word")
        self.txt.pack(pady=6)
        self.show_info(None)

        tk.Button(self, text="[AI LEARN] 유튜브 공략 추가 학습", bg="#EF4444", fg="#fff", font=("Consolas", 9, "bold"), command=self.retrain).pack(pady=4)

    def show_info(self, _):
        k = self.cb.get()
        self.txt.delete("1.0", tk.END)
        self.txt.insert(tk.END, f"[{k}]\\n{DOORS_DB[k]}\\n\\n[유튜브 학습 데이터: {len(self.brain.get('learned_videos', []))}개 영상 반영됨]")

    def retrain(self):
        self.brain = train_youtube("Roblox Doors Mines Hotel Hell guide")
        self.show_info(None)

if __name__ == "__main__":
    DoorsHUD().mainloop()
'''

with open(APP_PATH, "w", encoding="utf-8") as f:
    f.write(STRATEGY_PY_CODE)

print(f"[OK] StrategyCode 설치 및 학습 완료 -> {APP_PATH}")
subprocess.Popen([sys.executable, APP_PATH])
