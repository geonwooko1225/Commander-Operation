import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

public class Homepage2 {
    private static final int PORT = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
    private static final String AZ_SECRET_PASS = "oxfordstareliet001";

    private static String systemNotice = "LIVE: Commander Operation v0.4.0 — Real-Time C++ & Python Tactical Intelligence";
    private static String hcdcFeaturedGame = "TDS";

    private static final List<String[]> defendChats = Collections.synchronizedList(new ArrayList<>());
    private static final List<String[]> survivalChats = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws Exception {
        defendChats.add(new String[]{"T.w.P", "PODO_Advisor [HC]", "TDS/TDX 보스 웨이브는 [V] 퀀트 스킵 타이머(72% 미만)가 핵심입니다."});
        defendChats.add(new String[]{"전략 & 컨설팅", "Tactician_K [AC]", "[M] 복소평면 레이더로 서포트(SUP) 2.0x 가중치 타워부터 올리세요."});

        survivalChats.add(new String[]{"Guest_Master [HC]", "Jason 평타(1.800s) 0.250s 이하 진입 시 가드(Block) 누르면 100% 패링됩니다."});
        survivalChats.add(new String[]{"DoD_Runner [AC]", "Die of Death에서 Revolver + Caretaker 조합 시 Loveshot(80HP)으로 자동 전환됩니다."});

        // 매일 KST 00:00 자정 채팅 자동 초기화
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        final LocalDate[] lastResetDate = {LocalDate.now(ZoneId.of("Asia/Seoul"))};
        scheduler.scheduleAtFixedRate(() -> {
            ZonedDateTime nowKst = ZonedDateTime.now(ZoneId.of("Asia/Seoul"));
            if (!nowKst.toLocalDate().equals(lastResetDate[0])) {
                lastResetDate[0] = nowKst.toLocalDate();
                resetAllChats();
            }
        }, 0, 30, TimeUnit.SECONDS);

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", Homepage2::serveIndex2Html);
        server.createContext("/api/chat", Homepage2::handleDefendChat);
        server.createContext("/api/hs/chat", Homepage2::handleSurvivalChat);
        server.createContext("/api/az/auth", Homepage2::handleAzAuth);
        server.createContext("/api/az/action", Homepage2::handleAzAction);
        server.createContext("/api/status", Homepage2::handleStatus);

        // 로블록스 플레이어 스타일 원클릭 자동 설치 + 바탕화면 아이콘 + 풀버전 오퍼레이터 즉시 실행
        server.createContext("/api/install/defend", e -> serveOneClickInstaller(e, "DEFEND"));
        server.createContext("/api/install/survivalist", e -> serveOneClickInstaller(e, "SURVIVALIST"));

        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("COMMANDER OPERATION (Homepage2) ONLINE -> http://localhost:" + PORT);
    }

    private static void resetAllChats() {
        defendChats.clear();
        survivalChats.clear();
        defendChats.add(new String[]{"SYSTEM", "SYSTEM", "KST 00:00 자정(또는 관리자 명령)으로 대화 기록이 초기화되었습니다."});
        survivalChats.add(new String[]{"SYSTEM", "KST 00:00 자정(또는 관리자 명령)으로 서바이브리스트 대화 기록이 초기화되었습니다."});
    }

    private static void serveIndex2Html(HttpExchange ex) throws IOException {
        Path p = Paths.get("index2.html");
        if (!Files.exists(p)) {
            p = Paths.get("index.html");
        }
        byte[] b = Files.exists(p) ? Files.readAllBytes(p) : "<h1>index2.html 파일을 같은 폴더에 넣어주세요.</h1>".getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(200, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }

    private static void handleAzAuth(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, "{\"ok\":false}");
            return;
        }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String pw = param(body, "pw");
        if (AZ_SECRET_PASS.equals(pw)) {
            sendJson(ex, "{\"ok\":true,\"notice\":\"" + esc(systemNotice) + "\",\"game\":\"" + hcdcFeaturedGame + "\"}");
        } else {
            sendJson(ex, "{\"ok\":false,\"error\":\"INVALID ACCESS KEY\"}");
        }
    }

    private static void handleAzAction(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, "{\"ok\":false}");
            return;
        }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String pw = param(body, "pw");
        if (!AZ_SECRET_PASS.equals(pw)) {
            sendJson(ex, "{\"ok\":false,\"error\":\"UNAUTHORIZED\"}");
            return;
        }

        String act = param(body, "act");
        if ("notice".equals(act)) {
            String n = param(body, "n");
            if (!n.isEmpty()) systemNotice = n;
        } else if ("roll".equals(act)) {
            String[] g = {"TDS", "TDX", "TTD", "RTD", "LTD", "FORSAKEN", "DIE OF DEATH"};
            hcdcFeaturedGame = g[new Random().nextInt(g.length)];
        } else if ("reset_chat".equals(act)) {
            resetAllChats();
        }
        sendJson(ex, "{\"ok\":true,\"notice\":\"" + esc(systemNotice) + "\",\"game\":\"" + hcdcFeaturedGame + "\"}");
    }

    private static void handleStatus(HttpExchange ex) throws IOException {
        sendJson(ex, "{\"notice\":\"" + esc(systemNotice) + "\",\"game\":\"" + hcdcFeaturedGame + "\"}");
    }

    private static void serveOneClickInstaller(HttpExchange ex, String moduleType) throws IOException {
        boolean isDefend = "DEFEND".equals(moduleType);
        String fileName = isDefend ? "CommanderOperatorInstaller.py" : "CommanderSurvivalistInstaller.py";
        String appFolder = isDefend ? "CommanderOperator" : "CommanderSurvivalist";
        String shortcutName = isDefend ? "Commander Operator (Defense).bat" : "Commander Survivalist (Hide & Seek).bat";
        String targetPy = isDefend ? "operator_app.py" : "survivalist_app.py";

        // 실제 작동하는 풀버전 전술 앱 코드 내장
        String embeddedAppCode = isDefend ? getFullDefenseAppCode() : getFullSurvivalistAppCode();

        String installerPy =
            "import os, sys, subprocess\n" +
            "print('==========================================================')\n" +
            "print('  COMMANDER OPERATION // AUTO-INSTALLER (ROBLOX STYLE)')\n" +
            "print('==========================================================')\n" +
            "local_app = os.environ.get('LOCALAPPDATA', os.path.expanduser('~'))\n" +
            "install_dir = os.path.join(local_app, 'CommanderOperation', '" + appFolder + "')\n" +
            "os.makedirs(install_dir, exist_ok=True)\n" +
            "app_path = os.path.join(install_dir, '" + targetPy + "')\n" +
            "with open(app_path, 'w', encoding='utf-8') as f:\n" +
            "    f.write(" + toPythonStringLiteral(embeddedAppCode) + ")\n" +
            "print('[1/3] 풀버전 전술 프로그램 설치 완료:', app_path)\n" +
            "subprocess.call([sys.executable, '-m', 'pip', 'install', 'pynput', 'pyttsx3'], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)\n" +
            "print('[2/3] 필수 전술 엔진 라이브러리 구성 완료')\n" +
            "desktop = os.path.join(os.path.expanduser('~'), 'Desktop')\n" +
            "if os.path.exists(desktop):\n" +
            "    shortcut_path = os.path.join(desktop, '" + shortcutName + "')\n" +
            "    with open(shortcut_path, 'w', encoding='utf-8') as sf:\n" +
            "        sf.write('@echo off\\nstart \"\" \"' + sys.executable + '\" \"' + app_path + '\"\\n')\n" +
            "    print('[3/3] 바탕화면 실행 아이콘 생성 완료:', shortcut_path)\n" +
            "print('전술 오퍼레이터를 즉시 실행합니다...')\n" +
            "subprocess.Popen([sys.executable, app_path])\n";

        byte[] bytes = installerPy.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/octet-stream");
        ex.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    // 풀버전 디펜스 오퍼레이터 (5대 게임 전환 + [M] 복소평면 레이더 + [V] 웨이브 스킵 퀀트 계산)
    private static String getFullDefenseAppCode() {
        return
            "import math, cmath, tkinter as tk\n" +
            "class DefenseOperatorApp:\n" +
            "    def __init__(self, root):\n" +
            "        self.root = root\n" +
            "        self.root.title('COMMANDER OPERATION // OPERATOR CODE v0.4.0')\n" +
            "        self.root.geometry('640x430')\n" +
            "        self.root.configure(bg='#0a0b0d')\n" +
            "        self.root.attributes('-topmost', True)\n" +
            "        self.game = 'TDS'\n" +
            "        self.db = {\n" +
            "            'TDS': {'boss': 12000, 'path': 38.0, 'towers': [('Accelerator', 'DPS', 4, 0), ('Accelerator', 'DPS', 1, 0), ('Commander', 'SUP', 2, 0)]},\n" +
            "            'TDX': {'boss': 25000, 'path': 42.0, 'towers': [('Golden Juggernaut', 'DPS', 5, 2), ('Golden Juggernaut', 'DPS', 1, 0), ('EDJ', 'SUP', 3, 0)]},\n" +
            "            'TTD': {'boss': 45000, 'path': 35.0, 'towers': [('Titan Clockman', 'DPS', 6, 0), ('DJ TV Man', 'SUP', 2, 0)]},\n" +
            "            'RTD': {'boss': 15000, 'path': 40.0, 'towers': [('Railgunner', 'DPS', 4, 0), ('Commander', 'SUP', 1, 0)]},\n" +
            "            'LTD': {'boss': 18000, 'path': 36.0, 'towers': [('Tesla', 'DPS', 4, 0), ('DJ', 'SUP', 1, 0)]}\n" +
            "        }\n" +
            "        top = tk.Frame(root, bg='#14161b', pady=8, padx=10)\n" +
            "        top.pack(fill='x')\n" +
