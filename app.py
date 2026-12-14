import os
from flask import Flask, request, jsonify, Response # pyright: ignore[reportMissingImports]

app = Flask(__name__)

notice = "LIVE: Commander Operation v0.5.0 — Quant & DOORS Strategy Code"
featured_game = "DOORS (HOTEL HELL 150%)"

def_chats = [
    {"u": "PODO_Advisor [HC]", "m": "TDS/TDX 보스 웨이브는 [V] 퀀트 스킵 타이머(72% 미만)가 핵심입니다."}
]
sur_chats = [
    {"u": "Guest_Master [HC]", "m": "[DOORS Hotel Hell] 시퀀스(N+1) 트래킹으로 듀프 차단 및 100층 우측 선반 우선 탐색."}
]

MAIN_HTML = """<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width,initial-scale=1">
  <title>Commander Operation</title>
  <style>
    body{background:#090a0f;color:#fff;font-family:'Segoe UI',sans-serif;max-width:850px;margin:30px auto;padding:20px;}
    .box{background:#131620;border:1px solid #2a3042;border-radius:12px;padding:20px;margin-bottom:20px;}
    h1{color:#00E5FF;margin-top:0;} h3{color:#FFD700;margin-top:0;}
    button{padding:12px 20px;border:none;border-radius:8px;font-weight:bold;font-size:15px;cursor:pointer;margin-right:10px;margin-bottom:10px;}
    .btn-def{background:#10B981;color:#000;} .btn-sur{background:#EF4444;color:#fff;} .btn-send{background:#00E5FF;color:#000;padding:10px 18px;}
    .chat{background:#090a0f;border:1px solid #222;padding:12px;border-radius:8px;height:160px;overflow-y:auto;margin:10px 0;line-height:1.6;}
    input{padding:10px;width:70%;border-radius:6px;border:1px solid #333;background:#090a0f;color:#fff;}
  </style>
</head>
<body>
  <h1>COMMANDER OPERATION // QUANT TERMINAL</h1>
  <div class="box" id="statusBox">서버 연결 중...</div>
  <div class="box">
    <h3>1. Roblox HUD & StrategyCode</h3>
    <p style="color:#aaa;font-size:14px;">버튼을 클릭해 모듈 실행 및 소개/설치 페이지로 이동합니다.</p>
    <button class="btn-def" onclick="location.href='/api/install/defend'">Operator Code HUD (Defense)</button>
    <button class="btn-sur" onclick="location.href='/strategy'">Strategy-Horror Code (DOORS 소개 및 설치)</button>
  </div>
  <div class="box">
    <h3>2. Live Tactical Chat (DOORS & Defense)</h3>
    <div class="chat" id="chatBox">로딩 중...</div>
    <input id="msgInput" placeholder="전략 메시지를 입력하세요..." onkeypress="if(event.key==='Enter')sendMsg()">
    <button class="btn-send" onclick="sendMsg()">전송</button>
  </div>
  <script>
    async function refresh(){
      try{
        const s = await (await fetch('/api/status')).json();
        document.getElementById('statusBox').innerHTML = '<b style="color:#10B981;">ONLINE</b> | ' + s.notice + ' | Featured: <b style="color:#FFD700;">' + s.game + '</b>';
        const d = await (await fetch('/api/chat')).json();
        const h = await (await fetch('/api/hs/chat')).json();
        document.getElementById('chatBox').innerHTML = [...d, ...h].map(x => '<div><b style="color:#00E5FF;">[' + x.u + ']</b> ' + x.m + '</div>').join('');
      }catch(e){}
    }
    async function sendMsg(){
      const inp = document.getElementById('msgInput');
      if(!inp.value.trim()) return;
      await fetch('/api/hs/chat', {method:'POST', headers:{'Content-Type':'application/json'}, body:JSON.stringify({u:'Commander', m:inp.value})});
      inp.value = ''; refresh();
    }
    refresh(); setInterval(refresh, 3000);
  </script>
</body>
</html>"""

STRATEGY_HTML = """<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8"><title>STRATEGY CODE // DOORS EDITION</title>
  <style>
    body{background:#090a0f;color:#fff;font-family:'Segoe UI',sans-serif;max-width:850px;margin:30px auto;padding:20px;}
    .card{background:#131620;border:1px solid #ef4444;border-radius:12px;padding:24px;}
    h1{color:#ef4444;margin-top:0;} h3{color:#ffd700;} li{line-height:1.7;color:#d1d5db;}
    .btn{background:#ef4444;color:#fff;border:none;padding:14px 24px;border-radius:8px;font-weight:bold;font-size:15px;cursor:pointer;width:100%;margin-top:15px;}
  </style>
</head>
<body>
  <div class="card">
    <h1>STRATEGY CODE // DOORS QUANT & LORE ASSISTANT</h1>
    <h3>1. 지원 스테이지 및 서브플로어</h3>
    <ul><li>호텔(1~100층), 광산(101~200층), 백도어, 아웃도어, 계단통, 아카이브 전 구간 공략</li></ul>
    <h3>2. 고난도 모디파이어 뱃지 & 오일러 음향 엔진</h3>
    <ul><li>Hotel Hell (150%), Not Five Stars, A-1000 조합 가이드 및 Rush/Ambush 소리 크기 기반 숨기 타이밍 알림</li></ul>
    <button class="btn" onclick="location.href='/api/install/survivalist'">StrategyCode 설치 및 유튜브 학습기 다운로드 (.PY)</button>
    <button class="btn" style="background:#333;" onclick="location.href='/'">메인으로 돌아가기</button>
  </div>
</body>
</html>"""

DEF_PY = """import tkinter as tk
r=tk.Tk();r.title('OPERATOR CODE');r.geometry('380x200');r.configure(bg='#090a0f');r.attributes('-topmost',True)
tk.Label(r,text='OPERATOR CODE // QUANT HUD',fg='#10B981',bg='#090a0f',font=('Segoe UI',11,'bold')).pack(pady=15)
tk.Label(r,text='[READY] 72% Skip & SUP 2.0x',fg='#00E5FF',bg='#090a0f',font=('Segoe UI',10)).pack(pady=10)
r.mainloop()
"""

SUR_PY = """import os, json, time, urllib.request, urllib.parse, re
import tkinter as tk
from tkinter import ttk

DOORS_DB = {
    "The Hotel (1~100)": "50번 도서관 책 암호, 90~99번 온실 무신호 러쉬 10초 대기, 100번 차단기 우측 선반 우선",
    "The Mines (101~200)": "150번 그럼블 둥지 신호음 체크, 200번 댐 밸브 3단계 수위 조절",
    "The Backdoor (-50~-1)": "시간 레버 확보, Lookman 바닥 주시, Blitz 왕복 체크",
    "The Outdoors / Stairwell / Archive": "야외 함정(Snare) 주시, 계단통 배터리 배분, 아카이브 비밀 레버 해독",
    "[BADGE] Hotel Hell (150%)": "El Goblino Payday + Out Of My Way + Rent Due + Blitz Oh + Key Key Key Key"
}

r = tk.Tk(); r.title('STRATEGY CODE // DOORS HUD'); r.geometry('450x280'); r.configure(bg='#090a0f'); r.attributes('-topmost', True)
tk.Label(r, text='DOORS STRATEGY-HORROR HUD', fg='#EF4444', bg='#090a0f', font=('Consolas', 12, 'bold')).pack(pady=8)
tk.Label(r, text='[EULER AUDIO ENGINE] SAFE | ROOM: SCANNING...', fg='#10B981', bg='#090a0f', font=('Consolas', 10, 'bold')).pack(pady=4)
lb = tk.Listbox(r, bg='#131620', fg='#00E5FF', font=('Consolas', 9), width=58, height=10)
for k, v in DOORS_DB.items(): lb.insert(tk.END, f"[{k}] {v}")
lb.pack(pady=6)
r.mainloop()
"""

@app.route("/")
def index():
    return MAIN_HTML

@app.route("/strategy")
def strategy():
    return STRATEGY_HTML

@app.route("/api/status")
def status():
    return jsonify({"notice": notice, "game": featured_game})

@app.route("/api/chat")
def get_def_chat():
    return jsonify(def_chats)

@app.route("/api/hs/chat", methods=["GET", "POST"])
def handle_sur_chat():
    if request.method == "POST":
        data = request.get_json(silent=True) or {}
        m = str(data.get("m", "")).strip()
        u = str(data.get("u", "Commander")).strip()
        if m:
            sur_chats.append({"u": u, "m": m})
        return jsonify({"ok": True})
    return jsonify(sur_chats)

@app.route("/api/install/defend")
def install_def():
    return Response(DEF_PY, mimetype="application/octet-stream", headers={"Content-Disposition": "attachment; filename=operator_hud.py"})

@app.route("/api/install/survivalist")
def install_sur():
    return Response(SUR_PY, mimetype="application/octet-stream", headers={"Content-Disposition": "attachment; filename=StrategyCode.py"})

if __name__ == "__main__":
    port = int(os.environ.get("PORT", 10000))
    app.run(host="0.0.0.0", port=port)
