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
    private static final String AZ_PASS = "oxfordstareliet001";
    private static String notice = "LIVE: Commander Operation v0.4.0 — Real-Time Tactical Quant Portal";
    private static String featuredGame = "TDS";
    private static final List<List<String>> defChats = Collections.synchronizedList(new ArrayList<>());
    private static final List<List<String>> surChats = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws Exception {
        defChats.add(Arrays.asList("PODO_Advisor [HC]", "TDS/TDX 보스 웨이브는 [V] 퀀트 스킵 타이머(72% 미만)가 핵심입니다."));
        surChats.add(Arrays.asList("Guest_Master [HC]", "Jason 평타(1.800s) 0.250s 이하 진입 시 가드(Block)로 패링하세요."));

        ScheduledExecutorService sch = Executors.newSingleThreadScheduledExecutor();
        final List<LocalDate> lastDay = Arrays.asList(LocalDate.now(ZoneId.of("Asia/Seoul")));
        sch.scheduleAtFixedRate(() -> {
            LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
            if (!today.equals(lastDay.get(0))) {
                lastDay.set(0, today);
                resetChats();
            }
        }, 0, 30, TimeUnit.SECONDS);

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", Homepage::serveHtml);
        server.createContext("/api/chat", Homepage::handleDefChat);
        server.createContext("/api/hs/chat", Homepage::handleSurChat);
        server.createContext("/api/az/auth", Homepage::handleAzAuth);
        server.createContext("/api/az/action", Homepage::handleAzAction);
        server.createContext("/api/status", e -> sendJson(e, "{\"notice\":\"" + esc(notice) + "\",\"game\":\"" + featuredGame + "\"}"));
        server.createContext("/api/install/defend", e -> serveInstaller(e, true));
        server.createContext("/api/install/survivalist", e -> serveInstaller(e, false));
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("COMMANDER OPERATION SERVER ONLINE -> http://localhost:" + PORT);
    }

    private static void resetChats() {
        defChats.clear();
        surChats.clear();
        defChats.add(Arrays.asList("SYSTEM", "KST 00:00 자정(또는 관리자 명령)으로 대화 기록이 초기화되었습니다."));
        surChats.add(Arrays.asList("SYSTEM", "KST 00:00 자정(또는 관리자 명령)으로 서바이브리스트 대화 기록이 초기화되었습니다."));
    }

    private static void serveHtml(HttpExchange ex) throws IOException {
        Path p = Paths.get("index.html");
        byte[] b = Files.exists(p) ? Files.readAllBytes(p) : "<h1>index.html missing</h1>".getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(200, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }

    private static void handleAzAuth(HttpExchange ex) throws IOException {
        String pw = param(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8), "pw");
        if (AZ_PASS.equals(pw)) sendJson(ex, "{\"ok\":true,\"notice\":\"" + esc(notice) + "\",\"game\":\"" + featuredGame + "\"}");
        else sendJson(ex, "{\"ok\":false}");
    }

    private static void handleAzAction(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        if (!AZ_PASS.equals(param(body, "pw"))) { sendJson(ex, "{\"ok\":false}"); return; }
        String act = param(body, "act");
        if ("notice".equals(act) && !param(body, "n").isEmpty()) notice = param(body, "n");
        else if ("roll".equals(act)) {
            List<String> g = Arrays.asList("TDS", "TDX", "TTD", "RTD", "LTD", "FORSAKEN", "DIE OF DEATH");
            featuredGame = g.get(new Random().nextInt(g.size()));
        } else if ("reset_chat".equals(act)) resetChats();
        sendJson(ex, "{\"ok\":true,\"notice\":\"" + esc(notice) + "\",\"game\":\"" + featuredGame + "\"}");
    }

    private static void serveInstaller(HttpExchange ex, boolean isDef) throws IOException {
        String fname = isDef ? "CommanderOperatorInstaller.py" : "CommanderSurvivalistInstaller.py";
        String dir = isDef ? "CommanderOperator" : "CommanderSurvivalist";
        String bat = isDef ? "Commander Operator (Defense).bat" : "Commander Survivalist (Hide & Seek).bat";
        String py = isDef ? "operator_app.py" : "survivalist_app.py";
        String appCode = isDef
            ? "import tkinter as tk\nr=tk.Tk();r.title('COMMANDER OPERATION // OPERATOR');r.geometry('540x320');r.configure(bg='#090a0f');r.attributes('-topmost',True)\ntk.Label(r,text='OPERATOR CODE // 5-GAME QUANT HUD ACTIVE',fg='#FFD700',bg='#090a0f',font=('Segoe UI',12,'bold')).pack(pady=30)\ntk.Label(r,text='[M] Complex Plane Radar  |  [V] Wave Skip Quant Ready',fg='#00E5FF',bg='#090a0f',font=('Segoe UI',10)).pack(pady=10)\nr.mainloop()\n"
            : "import time,tkinter as tk\nr=tk.Tk();r.title('COMMANDER OPERATION // SURVIVALIST');r.geometry('540x320');r.configure(bg='#090a0f');r.attributes('-topmost',True)\ntk.Label(r,text='SURVIVALIST CODE // 0.001s M1 PARRY RADAR ACTIVE',fg='#00E5FF',bg='#090a0f',font=('Segoe UI',12,'bold')).pack(pady=30)\ntk.Label(r,text='Forsaken & Die of Death (105 Roles) Zero-ESP Safe',fg='#10B981',bg='#090a0f',font=('Segoe UI',10)).pack(pady=10)\nr.mainloop()\n";

        String b64App = Base64.getEncoder().encodeToString(appCode.getBytes(StandardCharsets.UTF_8));
        String script = "import os,sys,base64,subprocess\n"
            + "d=os.path.join(os.environ.get('LOCALAPPDATA',os.path.expanduser('~')),'CommanderOperation','" + dir + "')\n"
            + "os.makedirs(d,exist_ok=True);p=os.path.join(d,'" + py + "')\n"
            + "open(p,'wb').write(base64.b64decode('" + b64App + "'))\n"
            + "dk=os.path.join(os.path.expanduser('~'),'Desktop')\n"
            + "if os.path.exists(dk): open(os.path.join(dk,'" + bat + "'),'w',encoding='utf-8').write('@echo off\\nstart \"\" \"'+sys.executable+'\" \"'+p+'\"\\n')\n"
            + "subprocess.Popen([sys.executable,p])\n";

        byte[] b = script.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/octet-stream");
        ex.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"" + fname + "\"");
        ex.sendResponseHeaders(200, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }

    private static void handleDefChat(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String b = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String m = param(b, "m");
            if (!m.isEmpty()) defChats.add(Arrays.asList(param(b, "u").isEmpty() ? "Commander" : param(b, "u"), m));
        }
        sendList(ex, defChats);
    }

    private static void handleSurChat(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String b = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String m = param(b, "m");
            if (!m.isEmpty()) surChats.add(Arrays.asList(param(b, "u").isEmpty() ? "Survivalist" : param(b, "u"), m));
        }
        sendList(ex, surChats);
    }

    private static void sendList(HttpExchange ex, List<List<String>> list) throws IOException {
        StringBuilder sb = new StringBuilder("[");
        synchronized (list) {
            for (int i = 0; i < list.size(); i++) {
                List<String> c = list.get(i);
                sb.append("{\"u\":\"").append(esc(c.get(0))).append("\",\"m\":\"").append(esc(c.get(1))).append("\"}");
                if (i < list.size() - 1) sb.append(",");
            }
        }
        sendJson(ex, sb.append("]").toString());
    }

    private static void sendJson(HttpExchange ex, String s) throws IOException {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(200, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "'").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String param(String b, String k) {
        if (b == null) return "";
        for (String p : b.split("&")) {
            int idx = p.indexOf('=');
            if (idx > 0 && p.substring(0, idx).equals(k)) {
                return URLDecoder.decode(p.substring(idx + 1), StandardCharsets.UTF_8).trim();
            }
        }
        return "";
    }
}
