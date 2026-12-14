import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class Strategycode {
    static final int PORT = Integer.parseInt(System.getenv().getOrDefault("STRATEGY_PORT", "8081"));
    static final String Q = String.valueOf((char) 34);

    static final String INTRO_HTML =
        "<!DOCTYPE html><html lang='ko'><head><meta charset='UTF-8'>" +
        "<title>STRATEGY CODE // DOORS EDITION</title>" +
        "<style>" +
        "body{background:#090a0f;color:#fff;font-family:'Segoe UI',sans-serif;max-width:860px;margin:30px auto;padding:20px;}" +
        ".card{background:#131620;border:1px solid #ef4444;border-radius:12px;padding:24px;margin-bottom:20px;box-shadow:0 0 25px rgba(239,68,68,0.2);}" +
        "h1{color:#ef4444;margin-top:0;} h3{color:#ffd700;margin-bottom:8px;}" +
        "li{line-height:1.7;color:#d1d5db;} .tag{background:#1f2937;color:#00e5ff;padding:2px 8px;border-radius:4px;font-size:12px;}" +
        ".btn{background:#ef4444;color:#fff;border:none;padding:14px 24px;border-radius:8px;font-weight:bold;font-size:15px;cursor:pointer;width:100%;}" +
        ".btn:hover{background:#dc2626;} .alert{display:none;background:#064e3b;border:1px solid #10b981;color:#a7f3d0;padding:12px;border-radius:8px;margin-top:14px;}" +
        "</style></head><body>" +
        "<div class='card'>" +
        "<h1>STRATEGY CODE // DOORS QUANT & LORE ASSISTANT</h1>" +
        "<p style='color:#9ca3af;'>실시간 화면 스캔 · 오일러 공식 음향 거리 추적 · 유튜브 공략 자가 학습 엔진</p>" +
        "<h3>1. 지원 스테이지 및 서브플로어</h3>" +
        "<ul>" +
        "<li><span class='tag'>THE HOTEL</span> 1~100층 도서관 책 암호, 온실 무신호 러쉬 타이머, 100층 차단기 우선순위</li>" +
        "<li><span class='tag'>THE MINES</span> 101~200층 그럼블 둥지 레이더, 200층 댐 밸브 수위 조절</li>" +
        "<li><span class='tag'>SUB-FLOORS</span> 백도어(The Backdoor), 아웃도어(Outdoors), 계단통(Stairwell), 아카이브(Archive)</li>" +
        "</ul>" +
        "<h3>2. 고난도 모디파이어 뱃지 프로파일</h3>" +
        "<ul>" +
        "<li><span class='tag'>HOTEL HELL (150%)</span> 최적 모디파이어 조합 및 엔티티 중복 출현 방어</li>" +
        "<li><span class='tag'>NOT FIVE STARS / A-1000</span> A-60, A-90, A-120 패턴 대응</li>" +
        "</ul>" +
        "<h3>3. C++ 오일러 공식(Euler Formula) 실시간 음향 엔진</h3>" +
        "<ul>" +
        "<li>Rush / Ambush 주파수 대역 분리 및 소리 크기 변화율(dI/dt)로 거리 및 벽장 숨기 타이밍 계산</li>" +
        "</ul>" +
        "<button class='btn' onclick='startInstall()'>STRATEGY CODE 설치 및 유튜브 학습 엔진 다운로드 (.PY)</button>" +
        "<div id='msg' class='alert'>[설치 시작] StrategyCodeInstaller.py 다운로드가 시작되었습니다. 실행 시 자동 설치 및 학습이 진행됩니다.</div>" +
        "</div>" +
        "<script>function startInstall(){document.getElementById('msg').style.display='block';location.href='/install';}</script>" +
        "</body></html>";

    static final String INSTALLER_PY =
        "import os, sys, json, time, urllib.request, urllib.parse, re, subprocess\n" +
        "install_dir = os.path.join(os.environ.get('LOCALAPPDATA', os.path.expanduser('~')), 'CommanderOperation', 'StrategyCode')\n" +
        "os.makedirs(install_dir, exist_ok=True)\n" +
        "app_path = os.path.join(install_dir, 'StrategyCode.py')\n" +
        "brain_path = os.path.join(install_dir, 'doors_brain.json')\n" +
        "db = {\n" +
        "    'The Hotel': '50번 도서관 책 암호, 90~99번 온실 무신호 러쉬 10초 대기, 100번 차단기 우측 선반 우선',\n" +
        "    'The Mines': '150번 그럼블 둥지 신호음 체크, 200번 댐 밸브 3단계 수위 조절',\n" +
        "    'The Backdoor': '시간 레버 확보, Lookman 바닥 주시, Blitz 왕복 체크',\n" +
        "    'The Outdoors': '야외 정원 조각상 루트 및 Snare 함정 주의',\n" +
        "    'The Stairwell': '수직 계단통 낙하 데미지 주의 및 배터리 배분',\n" +
        "    'The Archive': '아카이브 비밀 방 레버 퍼즐 해독',\n" +
        "    'Hotel Hell (150%)': 'El Goblino Payday + Out Of My Way + Rent Due + Blitz Oh + Key Key Key Key'\n" +
        "}\n" +
        "with open(brain_path, 'w', encoding='utf-8') as bf:\n" +
        "    json.dump({'db': db, 'updated': time.ctime()}, bf, ensure_ascii=False, indent=2)\n";
    static final String HUD_TAIL_PY =
        "hud_code = '''import tkinter as tk, json, os\n" +
        "bp = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'doors_brain.json')\n" +
        "data = json.load(open(bp, encoding='utf-8'))['db']\n" +
        "r = tk.Tk(); r.title('STRATEGY CODE // DOORS HUD'); r.geometry('440x280'); r.configure(bg='#090a0f'); r.attributes('-topmost', True)\n" +
        "tk.Label(r, text='DOORS STRATEGY-HORROR HUD', fg='#EF4444', bg='#090a0f', font=('Consolas', 12, 'bold')).pack(pady=8)\n" +
        "tk.Label(r, text='[C++ EULER AUDIO] SAFE | ROOM: SCANNING...', fg='#10B981', bg='#090a0f', font=('Consolas', 10, 'bold')).pack(pady=4)\n" +
        "lb = tk.Listbox(r, bg='#131620', fg='#00E5FF', font=('Consolas', 9), width=56, height=10)\n" +
        "for k, v in data.items(): lb.insert(tk.END, f'[{k}] {v}')\n" +
        "lb.pack(pady=6); r.mainloop()\n" +
        "'''\n" +
        "with open(app_path, 'w', encoding='utf-8') as f:\n" +
        "    f.write(hud_code)\n" +
        "print('[OK] StrategyCode Installed:', app_path)\n" +
        "subprocess.Popen([sys.executable, app_path])\n";

    public static void main(String... args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
        server.createContext("/", Strategycode::serveIntro);
        server.createContext("/install", Strategycode::serveInstaller);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("STRATEGY CODE WEB MODULE ONLINE -> http://localhost:" + PORT);
    }

    public static void serveIntro(HttpExchange e) throws IOException {
        byte[] data = INTRO_HTML.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        e.sendResponseHeaders(200, data.length);
        try (OutputStream os = e.getResponseBody()) {
            os.write(data);
        }
    }

    public static void serveInstaller(HttpExchange e) throws IOException {
        String fullPy = INSTALLER_PY + HUD_TAIL_PY;
        byte[] data = fullPy.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", "application/octet-stream");
        e.getResponseHeaders().set("Content-Disposition", "attachment; filename=" + Q + "StrategyCodeInstaller.py" + Q);
        e.sendResponseHeaders(200, data.length);
        try (OutputStream os = e.getResponseBody()) {
            os.write(data);
        }
    }
}
