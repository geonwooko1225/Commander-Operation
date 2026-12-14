import os, random
from flask import Flask, request, jsonify, Response

app = Flask(__name__)

AZ_PASS = "oxfordstareliet001"
notice = "LIVE: COMMANDER OPERATION v0.6.0 — DEFENSE · HIDE & SEEK · DOORS"
featured_game = "TDS / FORSAKEN / DOORS"

DEF_PY = "import tkinter as tk\nr=tk.Tk();r.title('OPERATOR CODE');r.geometry('380x200');r.configure(bg='#06080b');r.attributes('-topmost',True)\ntk.Label(r,text='OPERATOR CODE // QUANT HUD',fg='#10B981',bg='#06080b',font=('Consolas',11,'bold')).pack(pady=20)\ntk.Label(r,text='[READY] 72% Skip & SUP 2.0x',fg='#00E5FF',bg='#06080b',font=('Consolas',10)).pack(pady=10)\nr.mainloop()\n"
SUR_PY = "import tkinter as tk\nr=tk.Tk();r.title('HIDE & SEEK // SURVIVALIST');r.geometry('400x210');r.configure(bg='#06080b');r.attributes('-topmost',True)\ntk.Label(r,text='HIDE & SEEK // SURVIVALIST HUD',fg='#00E5FF',bg='#06080b',font=('Consolas',11,'bold')).pack(pady=20)\ntk.Label(r,text='Forsaken & Die of Death (105 Roles) Ready',fg='#10B981',bg='#06080b',font=('Consolas',10)).pack(pady=10)\nr.mainloop()\n"
DOORS_PY = "import tkinter as tk\nr=tk.Tk();r.title('STRATEGY CODE // DOORS');r.geometry('440x240');r.configure(bg='#06080b');r.attributes('-topmost',True)\ntk.Label(r,text='DOORS STRATEGY-HORROR HUD',fg='#EF4444',bg='#06080b',font=('Consolas',11,'bold')).pack(pady=15)\ntk.Label(r,text='[EULER AUDIO] SAFE | HOTEL HELL 150% DB LOADED',fg='#10B981',bg='#06080b',font=('Consolas',9)).pack(pady=10)\nr.mainloop()\n"

HTML_CODE = r"""<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>COMMANDER OPERATION // TACTICAL TERMINAL</title>
  <style>
    :root { --bg:#06080b; --panel:#0d1117; --border:#1f2937; --amber:#ff8c00; --cyan:#00e5ff; --green:#10b981; --red:#ef4444; --text:#e5e7eb; }
    * { box-sizing:border-box; margin:0; padding:0; }
    body { background:var(--bg); color:var(--text); font-family:'Consolas','Segoe UI',sans-serif; overflow-x:hidden; }
    .top-nav { position:fixed; top:0; left:0; width:100%; height:64px; background:rgba(6,8,11,0.95); border-bottom:1px solid var(--amber); display:flex; justify-content:space-between; align-items:center; padding:0 28px; z-index:2000; }
    .logo { font-size:20px; font-weight:bold; color:#fff; letter-spacing:1.5px; cursor:pointer; }
    .logo span { color:var(--amber); }
    .nav-actions { display:flex; gap:10px; align-items:center; }
    .nav-btn { background:#111827; border:1px solid #374151; color:#e5e7eb; padding:7px 14px; border-radius:6px; font-size:12px; font-weight:bold; cursor:pointer; font-family:inherit; }
    .nav-btn-admin { border-color:var(--amber); color:var(--amber); }
    #funnelViewport { width:100vw; overflow:hidden; }
    #funnelTrack { display:flex; width:400vw; transition:transform 0.55s cubic-bezier(0.22, 1, 0.36, 1); }
    .funnel-slide { width:100vw; min-height:100vh; flex-shrink:0; }
    .hero-sec { position:relative; width:100%; height:100vh; overflow:hidden; display:flex; justify-content:center; align-items:center; }
    .video-bg { position:absolute; top:50%; left:50%; width:120vw; height:120vh; transform:translate(-50%, -50%); pointer-events:none; z-index:1; }
    .video-bg iframe { width:100%; height:100%; }
    .hero-overlay { position:relative; z-index:10; width:100%; height:100%; background:radial-gradient(circle, rgba(6,8,11,0.45) 0%, rgba(6,8,11,0.92) 100%); display:flex; flex-direction:column; justify-content:center; align-items:center; text-align:center; padding:20px; }
    .hero-overlay h1 { font-size:44px; color:#fff; letter-spacing:2px; margin-bottom:14px; text-shadow:0 0 25px rgba(0,229,255,0.4); }
    .hero-overlay h1 span { color:var(--amber); }
    .cta-btn { background:var(--amber); color:#000; border:none; padding:16px 44px; font-size:17px; font-weight:bold; border-radius:8px; cursor:pointer; box-shadow:0 0 25px rgba(255,140,0,0.45); font-family:inherit; }
    .scroll-sec { max-width:1050px; margin:0 auto; padding:80px 20px; }
    .sec-title { font-size:24px; color:var(--amber); margin-bottom:16px; border-left:4px solid var(--amber); padding-left:14px; }
    .intro-box { background:var(--panel); border:1px solid var(--border); border-radius:10px; padding:26px; line-height:1.8; color:#d1d5db; font-size:15px; }
    .prog-wrapper { position:relative; background:var(--panel); border:1px solid var(--cyan); border-radius:12px; overflow:hidden; margin-top:20px; }
    .prog-track { display:flex; width:300%; transition:transform 0.45s ease; }
    .prog-item { width:33.3333%; padding:44px 70px; min-height:240px; display:flex; flex-direction:column; justify-content:center; }
    .prog-item h3 { font-size:24px; margin-bottom:12px; }
    .arrow-btn { position:absolute; top:50%; transform:translateY(-50%); background:rgba(6,8,11,0.9); border:1px solid var(--cyan); color:var(--cyan); width:42px; height:42px; border-radius:50%; font-size:18px; font-weight:bold; cursor:pointer; z-index:20; }
    .arrow-left { left:14px; } .arrow-right { right:14px; }
    .sub-page { padding:100px 20px 60px; max-width:1120px; margin:0 auto; }
    .track-switch { display:flex; justify-content:center; gap:12px; margin:20px 0; }
    .track-btn { padding:10px 22px; border-radius:20px; border:1px solid var(--border); background:var(--panel); color:#9ca3af; font-weight:bold; cursor:pointer; font-family:inherit; }
    .track-btn.active { border-color:var(--cyan); color:var(--cyan); background:rgba(0,229,255,0.12); }
    .plan-grid { display:grid; grid-template-columns:repeat(auto-fit, minmax(195px, 1fr)); gap:16px; margin-top:20px; }
    .plan-pill { background:var(--panel); border:2px solid var(--border); border-radius:36px; padding:26px 18px; text-align:center; cursor:pointer; transition:0.25s; display:flex; flex-direction:column; justify-content:space-between; min-height:260px; }
    .plan-pill:hover { border-color:var(--amber); transform:translateY(-5px); }
    .plan-tier { font-size:20px; font-weight:bold; margin-bottom:6px; }
    .plan-price { font-size:24px; font-weight:bold; color:#fff; margin-bottom:14px; }
    .plan-desc { font-size:12px; color:#9ca3af; line-height:1.6; }
    .pay-methods { display:grid; grid-template-columns:repeat(3, 1fr); gap:10px; margin:16px 0; }
    .pay-opt { background:#06080b; border:1px solid var(--border); color:#fff; padding:12px; border-radius:8px; text-align:center; font-weight:bold; font-size:13px; cursor:pointer; }
    .pay-opt.active { border-color:var(--green); background:rgba(16,185,129,0.15); color:var(--green); }
    .pay-input { width:100%; background:#06080b; border:1px solid var(--border); color:#fff; padding:12px; border-radius:6px; margin-bottom:12px; font-family:inherit; }
    #dashboardView { display:none; padding:90px 20px 40px; max-width:1200px; margin:0 auto; }
    .modal { display:none; position:fixed; top:0; left:0; width:100%; height:100%; background:rgba(0,0,0,0.85); justify-content:center; align-items:center; z-index:3000; }
    .modal-body { background:var(--panel); border:1px solid var(--amber); border-radius:8px; padding:24px; width:90%; max-width:440px; }
  </style>
</head>
<body>
  <header class="top-nav">
    <div class="logo" onclick="goSlide(0)">■ COMMANDER <span>OPERATION</span></div>
    <div class="nav-actions">
      <button class="nav-btn" onclick="toggleLang()" id="langBtn">🌐 KO / EN</button>
      <button class="nav-btn nav-btn-admin" onclick="document.getElementById('azModal').style.display='flex'" id="adminBtn">🔑 어드민 인증</button>
      <button class="nav-btn" id="logoutBtn" style="display:none; border-color:var(--red); color:var(--red);" onclick="logoutUser()">LOGOUT</button>
    </div>
  </header>
"""
HTML_CODE_2 = r"""
  <div id="funnelViewport">
    <div id="funnelTrack">
      <div class="funnel-slide">
        <section class="hero-sec">
          <div class="video-bg">
            <iframe width="560" height="315" src="https://youtube.com" title="YouTube video player" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin" allowfullscreen></iframe>
          </div>
          <div class="hero-overlay">
            <h1>Welcome to <span>Commander Operation</span></h1>
            <p style="color:#d1d5db; max-width:620px; margin-bottom:28px;">Real-Time C++ & Python Tactical Intelligence Terminal // 100% ROBLOX ToS SAFE</p>
            <button class="cta-btn" onclick="goSlide(1)" id="topJoinBtn">가입하기</button>
          </div>
        </section>

        <section class="scroll-sec">
          <h2 class="sec-title">01. 사이트 소개 (ABOUT COMMANDER OPERATION)</h2>
          <div class="intro-box">
            <b>COMMANDER OPERATION</b>은 디펜스(Defense), 하이드앤시크(Hide & Seek), 전략 호러(DOORS) 장르를 위한 실시간 전술 퀀트 플랫폼입니다.<br>
            메모리 변조 없는 순수 화면 스캔과 오일러 공식 음향 거리 알고리즘을 통해 플레이어에게 최적의 판단 타이밍을 제공합니다.
          </div>
        </section>

        <section class="scroll-sec" style="padding-top:10px;">
          <h2 class="sec-title">02. 프로그램 종류 (TACTICAL MODULES)</h2>
          <div class="prog-wrapper">
            <button class="arrow-btn arrow-left" onclick="moveProg(-1)">&lt;</button>
            <button class="arrow-btn arrow-right" onclick="moveProg(1)">&gt;</button>
            <div class="prog-track" id="progTrack">
              <div class="prog-item">
                <h3 style="color:var(--green);">Operation Code (Defense)</h3>
                <p style="color:#9ca3af;">TDS, TDX, TTD, RTD, LTD 5종 디펜스 전용 HUD. 서포트(SUP 2.0x) 우선순위 레이더([M]), 실시간 DPS 및 72% 보스 웨이브 스킵 타이머([V]) 제공.</p>
              </div>
              <div class="prog-item">
                <h3 style="color:var(--cyan);">Hide & Seek Code (Forsaken / DoD)</h3>
                <p style="color:#9ca3af;">Forsaken 및 Die of Death(105 시너지) 공식 위키 실시간 동기화 데이터와 살인마 M1 쿨타임 0.250s 이하 진입 시 100% 가드 패링 레이더 제공.</p>
              </div>
              <div class="prog-item">
                <h3 style="color:var(--red);">Strategy Code (DOORS)</h3>
                <p style="color:#9ca3af;">DOORS 전 스테이지(호텔, 광산, 백도어, 아웃도어, 계단통, 아카이브) 및 Hotel Hell(150%) 공략 DB, 유튜브 공략 학습, C++ 오일러 음향 거리/숨기 타이밍 알림.</p>
              </div>
            </div>
          </div>
          <div style="text-align:center; margin-top:44px;">
            <button class="cta-btn" onclick="goSlide(1)" id="bottomJoinBtn">가입하기</button>
          </div>
        </section>
      </div>

      <div class="funnel-slide">
        <div class="sub-page">
          <button class="nav-btn" onclick="goSlide(0)" style="margin-bottom:14px;">&lt; 뒤로가기</button>
          <h2 class="sec-title">SELECT COMMANDER CLEARANCE TIER</h2>
          <div class="track-switch">
            <button class="track-btn active" id="trkDef" onclick="setTrack('DEF')">🛡 디펜스 트랙 (Operation 메인)</button>
            <button class="track-btn" id="trkSur" onclick="setTrack('SUR')">👁 하이드앤시크 트랙 (포세이큰 메인)</button>
          </div>
          <div class="plan-grid" id="planGrid"></div>
        </div>
      </div>

      <div class="funnel-slide">
        <div class="sub-page" style="max-width:560px;">
          <button class="nav-btn" onclick="goSlide(1)" style="margin-bottom:14px;">&lt; 등급 다시 선택</button>
          <div style="background:var(--panel); border:1px solid var(--cyan); border-radius:12px; padding:26px;">
            <h2 style="color:var(--cyan); margin-bottom:6px;">PAYMENT GATEWAY</h2>
            <p style="font-size:13px; color:#9ca3af; margin-bottom:14px;">선택 등급: <b id="selectedPlanTxt" style="color:var(--amber);">HC ($13.99)</b></p>
            <div class="pay-methods">
              <div class="pay-opt active" onclick="pickPay(this, '토스페이')">토스페이</div>
              <div class="pay-opt" onclick="pickPay(this, 'MasterCard')">MasterCard</div>
              <div class="pay-opt" onclick="pickPay(this, 'Visa')">Visa</div>
              <div class="pay-opt" onclick="pickPay(this, 'JP Morgan')">JP Morgan</div>
              <div class="pay-opt" onclick="pickPay(this, 'Samsung Pay')">Samsung Pay</div>
              <div class="pay-opt" onclick="pickPay(this, 'Apple Pay')">Apple Pay</div>
            </div>
            <input class="pay-input" id="cardNumInp" placeholder="카드번호 16자리 또는 계좌번호 입력...">
            <input class="pay-input" id="cvcInp" type="password" maxlength="4" placeholder="CVC 3자리 (무료 플랜은 000)">
            <button class="cta-btn" style="width:100%; background:var(--green);" onclick="submitPayment()">결제하기 (Pay)</button>
          </div>
        </div>
      </div>

      <div class="funnel-slide">
        <div class="sub-page" style="max-width:540px; text-align:center; padding-top:150px;">
          <div style="background:var(--panel); border:2px solid var(--green); border-radius:14px; padding:40px 28px;">
            <div style="font-size:48px; color:var(--green); margin-bottom:12px;">✔</div>
            <h1 style="color:#fff; font-size:30px; margin-bottom:12px;">체결되었습니다.</h1>
            <p style="color:#9ca3af; font-size:14px; margin-bottom:24px;" id="receiptTxt">승인 완료</p>
            <button class="cta-btn" style="width:100%; background:var(--cyan);" onclick="enterTerminal()">터미널 입장하기</button>
          </div>
        </div>
      </div>
    </div>
  </div>

  <main id="dashboardView">
    <div style="background:#0d1117; border-left:4px solid var(--green); padding:12px 18px; border-radius:6px; display:flex; justify-content:space-between; margin-bottom:20px; font-size:13px;">
      <div><b style="color:var(--green);">[ONLINE]</b> COMMANDER OPERATION ACTIVE</div>
      <div>ACTIVE TIER: <b id="activeTierBadge" style="color:var(--amber);">HC</b></div>
    </div>
    <div style="display:grid; grid-template-columns:repeat(auto-fit, minmax(280px, 1fr)); gap:18px;">
      <div style="background:var(--panel); border:1px solid var(--border); padding:22px; border-radius:8px;">
        <h3 style="color:var(--green); margin-bottom:8px;">01. OPERATOR CODE</h3>
        <button class="cta-btn" style="width:100%; padding:12px; font-size:13px; background:var(--green);" onclick="location.href='/api/install/defend'">다운로드 (.PY)</button>
      </div>
      <div style="background:var(--panel); border:1px solid var(--border); padding:22px; border-radius:8px;">
        <h3 style="color:var(--cyan); margin-bottom:8px;">02. HIDE & SEEK CODE</h3>
        <button class="cta-btn" style="width:100%; padding:12px; font-size:13px; background:var(--cyan);" onclick="location.href='/api/install/survivalist'">다운로드 (.PY)</button>
      </div>
      <div style="background:var(--panel); border:1px solid var(--border); padding:22px; border-radius:8px;">
        <h3 style="color:var(--red); margin-bottom:8px;">03. STRATEGY CODE (DOORS)</h3>
        <button class="cta-btn" style="width:100%; padding:12px; font-size:13px; background:var(--red); color:#fff;" onclick="location.href='/api/install/doors'">다운로드 (.PY)</button>
      </div>
    </div>
  </main>

  <div class="modal" id="azModal">
    <div class="modal-body">
      <h3 style="color:var(--amber); margin-bottom:12px;">ADMIN AUTHENTICATION</h3>
      <input class="pay-input" id="azPw" type="password" placeholder="ACCESS KEY 입력...">
      <button class="cta-btn" style="width:100%; padding:12px; font-size:14px;" onclick="adminLogin()">어드민 즉시 입장</button>
      <button class="nav-btn" style="width:100%; margin-top:8px;" onclick="document.getElementById('azModal').style.display='none'">닫기</button>
    </div>
  </div>

  <script>
    let progIdx = 0, track = 'DEF', chosenPlan = 'HC', chosenPrice = '$13.99', chosenMethod = '토스페이', lang = 'KO';
    const PLANS = {
      DEF: [
        { t:'ECON-F', p:'FREE', c:'#9ca3af', d:'무료버전: Operation Code의 <b>[M] 단축키</b>만 제공' },
        { t:'CI', p:'$3.99', c:'#10b981', d:'Operation Code의 <b>DPS, 웨이브 정보 스탯</b>까지 제공' },
        { t:'AC', p:'$7.99', c:'#00e5ff', d:'Operation Code <b>풀 제공</b> + Hide & Seek <b>30%만</b> 제공' },
        { t:'HC', p:'$13.99', c:'#ff8c00', d:'<b>최고 버전</b>: 모든 코드(Operation + Hide & Seek + DOORS) 능력 사용' },
        { t:'PRO-CLAN', p:'$24.99', c:'#ef4444', d:'클랜 멀티 기기 라이선스 + 모든 코드 풀 기능 무제한' }
      ],
      SUR: [
        { t:'ECON-F', p:'FREE', c:'#9ca3af', d:'무료버전: Hide & Seek의 <b>기본 생존자 팁</b>만 제공' },
        { t:'CI', p:'$3.99', c:'#10b981', d:'Hide & Seek의 <b>살인마 M1 쿨타임 카운터</b>까지 제공' },
        { t:'AC', p:'$7.99', c:'#00e5ff', d:'Hide & Seek <b>풀 제공</b> + Operation Code <b>30%만</b> 제공' },
        { t:'HC', p:'$13.99', c:'#ff8c00', d:'<b>최고 버전</b>: 모든 코드(Hide & Seek + Operation + DOORS) 능력 사용' },
        { t:'PRO-CLAN', p:'$24.99', c:'#ef4444', d:'클랜 멀티 기기 라이선스 + 모든 코드 풀 기능 무제한' }
      ]
    };

    function renderPlans() {
      document.getElementById('planGrid').innerHTML = PLANS[track].map(x => `
        <div class="plan-pill" style="border-color:${x.t==='HC'?'#ff8c00':'#1f2937'}" onclick="selectPlan('${x.t}','${x.p}')">
          <div><div class="plan-tier" style="color:${x.c}">${x.t}</div><div class="plan-price">${x.p}</div><div class="plan-desc">${x.d}</div></div>
          <div style="color:${x.c}; font-size:12px; font-weight:bold;">선택하기 &gt;</div>
        </div>`).join('');
    }
    function setTrack(t) {
      track = t;
      document.getElementById('trkDef').classList.toggle('active', t==='DEF');
      document.getElementById('trkSur').classList.toggle('active', t==='SUR');
      renderPlans();
    }
    function goSlide(i) {
      document.getElementById('funnelTrack').style.transform = `translateX(-${i*100}vw)`;
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    function moveProg(direction) {
      progIdx = Math.max(0, Math.min(2, progIdx + direction));
      document.getElementById('progTrack').style.transform = `translateX(-${progIdx * 33.3333}%)`;
    }

    function selectPlan(tier, price) {
      chosenPlan = tier;
      chosenPrice = price;
      document.getElementById('selectedPlanTxt').textContent = `${tier} (${price})`;
      goSlide(2);
    }

    function pickPay(element, method) {
      chosenMethod = method;
      document.querySelectorAll('.pay-opt').forEach(option => option.classList.remove('active'));
      element.classList.add('active');
    }

    function submitPayment() {
      if (chosenPrice !== 'FREE') {
        const cardNumber = document.getElementById('cardNumInp').value.trim();
        const cvc = document.getElementById('cvcInp').value.trim();
        if (!cardNumber || !cvc) {
          alert('결제 정보를 입력해 주세요.');
          return;
        }
      }

      document.getElementById('receiptTxt').textContent = `${chosenMethod} · ${chosenPlan} · ${chosenPrice}`;
      goSlide(3);
    }

    function enterTerminal() {
      document.getElementById('funnelViewport').style.display = 'none';
      document.getElementById('dashboardView').style.display = 'block';
      document.getElementById('activeTierBadge').textContent = chosenPlan;
      document.getElementById('logoutBtn').style.display = 'inline-block';
    }

    function logoutUser() {
      document.getElementById('dashboardView').style.display = 'none';
      document.getElementById('funnelViewport').style.display = 'block';
      document.getElementById('logoutBtn').style.display = 'none';
      goSlide(0);
    }

    async function adminLogin() {
      const password = document.getElementById('azPw').value;
      const response = await fetch('/api/admin', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ password })
      });

      if (response.ok) {
        document.getElementById('azModal').style.display = 'none';
        chosenPlan = 'ADMIN';
        enterTerminal();
      } else {
        alert('인증 키가 올바르지 않습니다.');
      }
    }

    function toggleLang() {
      lang = lang === 'KO' ? 'EN' : 'KO';
      document.getElementById('langBtn').textContent = lang === 'KO' ? '🌐 KO / EN' : '🌐 EN / KO';
    }

    renderPlans();
  </script>
</body>
</html>
"""


@app.route('/')
def index():
    return Response(HTML_CODE + HTML_CODE_2, mimetype='text/html')


@app.route('/api/admin', methods=['POST'])
def admin_login():
    data = request.get_json(silent=True) or {}
    if data.get('password') == AZ_PASS:
        return jsonify({'ok': True})
    return jsonify({'ok': False}), 403


@app.route('/api/install/<module_name>')
def install_module(module_name):
    modules = {
        'defend': ('commander_operation.py', DEF_PY),
        'survivalist': ('hide_and_seek.py', SUR_PY),
        'doors': ('strategy_doors.py', DOORS_PY),
    }
    if module_name not in modules:
        return jsonify({'error': 'Unknown module'}), 404

    filename, content = modules[module_name]
    return Response(
        content,
        mimetype='text/x-python',
        headers={'Content-Disposition': f'attachment; filename="{filename}"'},
    )


if __name__ == '__main__':
    app.run(debug=False)
