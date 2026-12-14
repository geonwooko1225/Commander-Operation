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
