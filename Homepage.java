import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

public class Homepage {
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
        server.createContext("/", Homepage::serveHtmlPage);
        server.createContext("/api/chat", Homepage::handleDefendChat);
        server.createContext("/api/hs/chat", Homepage::handleSurvivalChat);
        server.createContext("/api/az/auth", Homepage::handleAzAuth);
        server.createContext("/api/az/action", Homepage::handleAzAction);
        server.createContext("/api/status", Homepage::handleStatus);
        server.createContext("/api/install/defend", e -> serveOneClickInstaller(e, "DEFEND"));
        server.createContext("/api/install/survivalist", e -> serveOneClickInstaller(e, "SURVIVALIST"));

        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("COMMANDER OPERATION ONLINE -> http://localhost:" + PORT);
    }

    private static void resetAllChats() {
        defendChats.clear();
        survivalChats.clear();
        defendChats.add(new String[]{"SYSTEM", "SYSTEM", "KST 00:00 자정(또는 관리자 명령)으로 대화 기록이 초기화되었습니다."});
        survivalChats.add(new String[]{"SYSTEM", "KST 00:00 자정(또는 관리자 명령)으로 서바이브리스트 대화 기록이 초기화되었습니다."});
    }

    private static void serveHtmlPage(HttpExchange ex) throws IOException {
        Path p = Paths.get("index2.html");
        if (!Files.exists(p)) {
            p = Paths.get("index.html");
        }
        byte[] b = Files.exists(p) ? Files.readAllBytes(p) : "<h1>HTML 파일을 같은 폴더에 넣어주세요.</h1>".getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(200, b.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(b);
        }
    }

    private static void handleDefendChat(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String cat = param(body, "cat");
            String user = param(body, "user");
            String msg = param(body, "msg");
            if (!msg.isEmpty()) {
                defendChats.add(new String[]{
                    cat.isEmpty() ? "일반" : cat,
                    user.isEmpty() ? "Anonymous" : user,
                    msg
                });
            }
            sendJson(ex, "{\"ok\":true}");
            return;
        }

        StringBuilder sb = new StringBuilder("[");
        synchronized (defendChats) {
            for (int i = 0; i < defendChats.size(); i++) {
                String[] c = defendChats.get(i);
                if (i > 0) sb.append(",");
                sb.append("{\"cat\":\"").append(esc(c[0]))
                  .append("\",\"user\":\"").append(esc(c[1]))
                  .append("\",\"msg\":\"").append(esc(c[2])).append("\"}");
            }
        }
        sb.append("]");
        sendJson(ex, sb.toString());
    }

    private static void handleSurvivalChat(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String user = param(body, "user");
            String msg = param(body, "msg");
            if (!msg.isEmpty()) {
                survivalChats.add(new String[]{
                    user.isEmpty() ? "Anonymous" : user,
                    msg
                });
            }
            sendJson(ex, "{\"ok\":true}");
            return;
        }

        StringBuilder sb = new StringBuilder("[");
        synchronized (survivalChats) {
            for (int i = 0; i < survivalChats.size(); i++) {
                String[] c = survivalChats.get(i);
                if (i > 0) sb.append(",");
                sb.append("{\"user\":\"").append(esc(c[0]))
                  .append("\",\"msg\":\"").append(esc(c[1])).append("\"}");
            }
        }
        sb.append("]");
        sendJson(ex, sb.toString());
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
            if (!n.isEmpty()) {
                systemNotice = n;
            }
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
