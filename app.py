import os
from flask import Flask, request, jsonify, Response

app = Flask(__name__)

AZ_PASS = "oxfordstareliet001"
notice = "LIVE: COMMANDER OPERATION v0.5.0 — QUANT & STRATEGY TACTICAL INTELLIGENCE"
featured_game = "DOORS (HOTEL HELL 150%)"

def_chats = [
    {"cat": "T.w.P", "u": "PODO_Advisor [HC]", "m": "TDS/TDX 보스 웨이브는 [V] 퀀트 스킵 타이머(72% 미만)가 핵심입니다."},
    {"cat": "전략 & 컨설팅", "u": "Tactician_K [AC]", "m": "[M] 복소평면 레이더로 서포트(SUP) 2.0x 가중치 타워부터 올리세요."}
]
sur_chats = [
    {"u": "Guest_Master [HC]", "m": "[DOORS Hotel Hell] 시퀀스(N+1) 트래킹으로 듀프 차단 및 100층 우측 선반 우선 탐색."},
    {"u": "DoD_Runner [AC]", "m": "Jason 평타(1.800s) 0.250s 이하 진입 시 가드(Block) 누르면 100% 패링됩니다."}
]

MAIN_HTML = """<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>COMMANDER OPERATION // TACTICAL TERMINAL</title>
  <style>
    :root { --bg:#06080b; --panel:#0d1117; --border:#1f2937; --amber:#ff8c00; --cyan:#00e5ff; --green:#10b981; --red:#ef4444; --text:#e5e7eb; }
    * { box-sizing:border-box; margin:0; padding:0; }
    body { background:var(--bg); color:var(--text); font-family:'Consolas','Segoe UI',sans-serif; line-height:1.5; }
    .ticker { background:#000; border-bottom:1px solid var(--amber); padding:10px 24px; display:flex; justify-content:space-between; align-items:center; font-size:13px; }
    .badge-live { background:rgba(16,185,129,0.15); color:var(--green); border:1px solid var(--green); padding:2px 8px; border-radius:4px; font-weight:bold; }
    .container { max-width:1200px; margin:28px auto; padding:0 20px; }
    .hero { background:linear-gradient(135deg, #0d1117 0%, #131a24 100%); border:1px solid var(--border); border-left:4px solid var(--amber); border-radius:8px; padding:28px; margin-bottom:24px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:16px; }
    .hero h1 { font-size:26px; color:#fff; letter-spacing:1px; }
    .hero h1 span { color:var(--amber); }
    .hero p { color:#9ca3af; font-size:14px; margin-top:6px; }
    .grid-3 { display:grid; grid-template-columns:repeat(auto-fit, minmax(320px, 1fr)); gap:18px; margin-bottom:24px; }
    .card { background:var(--panel); border:1px solid var(--border); border-radius:8px; padding:22px; display:flex; flex-direction:column; justify-content:space-between; transition:0.2s; }
    .card:hover { border-color:var(--cyan); transform:translateY(-2px); }
    .card-tag { font-size:11px; font-weight:bold; letter-spacing:1px; margin-bottom:8px; }
    .card h3 { font-size:18px; color:#fff; margin-bottom:10px; }
    .card p { font-size:13px; color:#9ca3af; margin-bottom:18px; }
    .btn { width:100%; padding:12px; border:none; border-radius:6px; font-weight:bold; font-size:13px; cursor:pointer; font-family:inherit; letter-spacing:0.5px; transition:0.2s; }
    .btn-green { background:var(--green); color:#000; } .btn-green:hover { background:#059669; }
    .btn-cyan { background:var(--cyan); color:#000; } .btn-cyan:hover { background:#0891b2; }
    .btn-red { background:var(--red); color:#fff; } .btn-red:hover { background:#dc2626; }
    .chat-grid { display:grid; grid-template-columns:1fr 1fr; gap:18px; margin-bottom:24px; }
    @media(max-width:768px){ .chat-grid { grid-template-columns:1fr; } }
    .chat-box { background:#06080b; border:1px solid var(--border); border-radius:6px; height:220px; overflow-y:auto; padding:12px; margin:12px 0; font-size:13px; }
    .chat-msg { margin-bottom:8px; border-bottom:1px solid #111827; padding-bottom:6px; }
    .input-row { display:flex; gap:8px; }
    input, select { background:#06080b; border:1px solid var(--border); color:#fff; padding:10px; border-radius:6px; font-family:inherit; font-size:13px; }
    input { flex:1; }
    .footer { border-top:1px solid var(--border); padding:18px 24px; display:flex; justify-content:space-between; align-items:center; font-size:12px; color:#6b7280; margin-top:40px; }
    .az-btn { background:transparent; border:1px solid #374151; color:#9ca3af; padding:4px 10px; border-radius:4px; cursor:pointer; font-size:11px; }
    .modal { display:none; position:fixed; top:0; left:0; width:100%; height:100%; background:rgba(0,0,0,0.8); justify-content:center; align-items:center; z-index:999; }
    .modal-body { background:var(--panel); border:1px solid var(--amber); border-radius:8px; padding:24px; width:90%; max-width:460px; }
  </style>
</head>
<body>
  <div class="ticker">
    <div><span class="badge-live">ONLINE</span> &nbsp;<span id="noticeTxt">LOADING...</span></div>
    <div>FEATURED TARGET: <b id="gameTxt" style="color:var(--amber);">...</b></div>
  </div>

  <div class="container">
    <div class="hero">
      <div>
        <h1>COMMANDER <span>OPERATION</span></h1>
        <p>REAL-TIME C++ & PYTHON TACTICAL INTELLIGENCE // 100% ROBLOX ToS SAFE</p>
      </div>
      <div style="text-align:right; font-size:12px; color:var(--cyan);">
        <div>ENGINE: EULER & QUANT CORE v0.5</div>
        <div>STATUS: ALL SYSTEMS OPERATIONAL</div>
      </div>
    </div>

    <div class="grid-3">
      <div class="card">
        <div>
          <div class="card-tag" style="color:var(--green);">MODULE 01 // DEFENSE QUANT</div>
          <h3>OPERATOR CODE HUD</h3>
          <p>TDS, TDX, TTD, RTD, LTD 5종 디펜스 실시간 서포트(SUP 2.0x) 우선순위 레이더 및 72% 웨이브 스킵 연산기.</p>
        </div>
        <button class="btn btn-green" onclick="location.href='/api/install/defend'">[DOWNLOAD] OPERATOR HUD (.PY)</button>
      </div>

      <div class="card">
        <div>
          <div class="card-tag" style="color:var(--cyan);">MODULE 02 // ASYMMETRIC HORROR</div>
          <h3>SURVIVALIST CODE</h3>
          <p>Forsaken & Die of Death (105 시너지) 공식 위키 동기화 데이터 및 0.001s M1 가드 패링 타이머.</p>
        </div>
        <button class="btn btn-cyan" onclick="location.href='/api/install/survivalist'">[DOWNLOAD] SURVIVALIST DB (.PY)</button>
      </div>

      <div class="card" style="border-color:rgba(239,68,68,0.5);">
        <div>
          <div class="card-tag" style="color:var(--red);">MODULE 03 // STRATEGY-HORROR</div>
          <h3>STRATEGY CODE (DOORS)</h3>
          <p>호텔·광산·백도어·아웃도어 전 스테이지 DB, Hotel Hell(150%) 공략 및 C++ 오일러 음향 거리 추적기.</p>
        </div>
        <button class="btn btn-red" onclick="location.href='/strategy'">[OPEN] 소개창 및 설치 이동</button>
      </div>
    </div>

    <div class="chat-grid">
      <div class="card">
        <h3 style="color:var(--green); font-size:15px;">DEFENSE TACTICAL CHANNEL</h3>
        <div class="chat-box" id="defBox"></div>
        <div class="input-row">
          <select id="defCat"><option>T.w.P</option><option>전략 & 컨설팅</option></select>
          <input id="defInp" placeholder="디펜스 전술 입력..." onkeypress="if(event.key==='Enter')sendDef()">
          <button class="btn btn-green" style="width:auto; padding:0 16px;" onclick="sendDef()">전송</button>
        </div>
      </div>

      <div class="card">
        <h3 style="color:var(--red); font-size:15px;">SURVIVAL & DOORS CHANNEL</h3>
        <div class="chat-box" id="surBox"></div>
        <div class="input-row">
          <input id="surInp" placeholder="DOORS / 서바이벌 정보 입력..." onkeypress="if(event.key==='Enter')sendSur()">
          <button class="btn btn-red" style="width:auto; padding:0 16px;" onclick="sendSur()">전송</button>
        </div>
      </div>
    </div>
  </div>

  <div class="footer">
    <div>■ COMMANDER OPERATION // QUANT & LORE INTELLIGENCE TERMINAL</div>
    <button class="az-btn" onclick="document.getElementById('azModal').style.display='flex'">AZ TERMINAL</button>
  </div>

  <div class="modal" id="azModal">
    <div class="modal-body">
      <h3 style="color:var(--amber); margin-bottom:12px;">AZ ADMIN OVERRIDE</h3>
      <input id="azPw" type="password" placeholder="ACCESS KEY 입력..." style="width:100%; margin-bottom:10px;">
      <input id="azNotice" placeholder="새 공지사항 입력 (선택)..." style="width:100%; margin-bottom:12px;">
      <div style="display:flex; gap:8px;">
        <button class="btn btn-cyan" onclick="azCmd('notice')">공지 변경</button>
        <button class="btn btn-green" onclick="azCmd('roll')">추천게임 변경</button>
        <button class="btn btn-red" onclick="azCmd('reset')">채팅 초기화</button>
      </div>
      <button class="btn" style="background:#374151; color:#fff; margin-top:10px;" onclick="document.getElementById('azModal').style.display='none'">닫기</button>
    </div>
  </div>

  <script>
    async function sync(){
      try{
        const s = await (await fetch('/api/status')).json();
        document.getElementById('noticeTxt').innerText = s.notice;
        document.getElementById('gameTxt').innerText = s.game;
        const d = await (await fetch('/api/chat')).json();
        document.getElementById('defBox').innerHTML = d.map(x => `<div class="chat-msg"><span style="color:var(--amber);">[${x.cat}]</span> <b style="color:var(--green);">${x.u}:</b> ${x.m}</div>`).join('');
        const h = await (await fetch('/api/hs/chat')).json();
        document.getElementById('surBox').innerHTML = h.map(x => `<div class="chat-msg"><b style="color:var(--cyan);">${x.u}:</b> ${x.m}</div>`).join('');
      }catch(e){}
    }
    async function sendDef(){
      const i = document.getElementById('defInp'), c = document.getElementById('defCat');
      if(!i.value.trim()) return;
      await fetch('/api/chat',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({cat:c.value,u:'Commander',m:i.value})});
      i.value=''; sync();
    }
    async function sendSur(){
      const i = document.getElementById('surInp');
      if(!i.value.trim()) return;
      await fetch('/api/hs/chat',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({u:'Commander',m:i.value})});
      i.value=''; sync();
    }
    async function azCmd(act){
      const pw = document.getElementById('azPw').value, n = document.getElementById('azNotice').value;
      const r = await (await fetch('/api/az/action',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({pw,act,n})})).json();
      if(!r.ok){ alert('ACCESS DENIED'); return; }
      sync();
    }
    sync();
  </script>
</body>
</html>
"""

import os, random
from flask import Flask, request, jsonify, Response, send_file

app = Flask(__name__)

AZ_PASS = "oxfordstareliet001"
notice = "LIVE: COMMANDER OPERATION v0.5.0 — DEFENSE · HIDE & SEEK · DOORS"
featured_game = "DOORS (HOTEL HELL 150%)"

def_chats = [{"cat": "T.w.P", "u": "PODO_Advisor [HC]", "m": "TDS/TDX 보스 웨이브는 [V] 퀀트 스킵 타이머(72% 미만)가 핵심입니다."}]
sur_chats = [{"u": "Guest_Master [HC]", "m": "Jason 평타(1.800s) 0.250s 이하 진입 시 가드(Block) 누르면 100% 패링됩니다."}]

DEF_PY = "import tkinter as tk\nr=tk.Tk();r.title('OPERATOR CODE');r.geometry('380x200');r.configure(bg='#06080b');r.attributes('-topmost',True)\ntk.Label(r,text='OPERATOR CODE // QUANT HUD',fg='#10B981',bg='#06080b',font=('Consolas',11,'bold')).pack(pady=20)\ntk.Label(r,text='[READY] 72% Skip & SUP 2.0x',fg='#00E5FF',bg='#06080b',font=('Consolas',10)).pack(pady=10)\nr.mainloop()\n"
SUR_PY = "import tkinter as tk\nr=tk.Tk();r.title('HIDE & SEEK // SURVIVALIST');r.geometry('400x210');r.configure(bg='#06080b');r.attributes('-topmost',True)\ntk.Label(r,text='HIDE & SEEK // SURVIVALIST HUD',fg='#00E5FF',bg='#06080b',font=('Consolas',11,'bold')).pack(pady=20)\ntk.Label(r,text='Forsaken & Die of Death (105 Roles) Ready',fg='#10B981',bg='#06080b',font=('Consolas',10)).pack(pady=10)\nr.mainloop()\n"
DOORS_PY = "import tkinter as tk\nr=tk.Tk();r.title('STRATEGY CODE // DOORS');r.geometry('440x240');r.configure(bg='#06080b');r.attributes('-topmost',True)\ntk.Label(r,text='DOORS STRATEGY-HORROR HUD',fg='#EF4444',bg='#06080b',font=('Consolas',11,'bold')).pack(pady=15)\ntk.Label(r,text='[EULER AUDIO] SAFE | HOTEL HELL 150% DB LOADED',fg='#10B981',bg='#06080b',font=('Consolas',9)).pack(pady=10)\nr.mainloop()\n"

@app.route("/")
def index():
    return send_file("index.html")

@app.route("/api/status")
def status():
    return jsonify({"notice": notice, "game": featured_game})

@app.route("/api/chat", methods=["GET", "POST"])
def handle_def():
    if request.method == "POST":
        d = request.get_json(silent=True) or {}
        if d.get("m"): def_chats.append({"cat": d.get("cat", "T.w.P"), "u": d.get("u", "Commander"), "m": d["m"]})
        return jsonify({"ok": True})
    return jsonify(def_chats)

@app.route("/api/hs/chat", methods=["GET", "POST"])
def handle_sur():
    if request.method == "POST":
        d = request.get_json(silent=True) or {}
        if d.get("m"): sur_chats.append({"u": d.get("u", "Commander"), "m": d["m"]})
        return jsonify({"ok": True})
    return jsonify(sur_chats)

@app.route("/api/az/action", methods=["POST"])
def az_action():
    global notice, featured_game
    d = request.get_json(silent=True) or {}
    if d.get("pw") != AZ_PASS: return jsonify({"ok": False})
    act = d.get("act")
    if act == "notice" and d.get("n"): notice = d["n"]
    elif act == "roll": featured_game = random.choice(["TDS", "TDX", "TTD", "FORSAKEN", "DIE OF DEATH", "DOORS (HOTEL HELL 150%)"])
    elif act == "reset": def_chats.clear(); sur_chats.clear()
    return jsonify({"ok": True})

@app.route("/api/install/defend")
def inst_def():
    return Response(DEF_PY, mimetype="application/octet-stream", headers={"Content-Disposition": "attachment; filename=OperatorCode.py"})

@app.route("/api/install/survivalist")
def inst_sur():
    return Response(SUR_PY, mimetype="application/octet-stream", headers={"Content-Disposition": "attachment; filename=SurvivalistCode.py"})

@app.route("/api/install/doors")
def inst_doors():
    return Response(DOORS_PY, mimetype="application/octet-stream", headers={"Content-Disposition": "attachment; filename=StrategyCode.py"})

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=int(os.environ.get("PORT", 10000)))
