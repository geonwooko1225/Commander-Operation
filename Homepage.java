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
    private static final List<String[]> defChats = Collections.synchronizedList(new ArrayList<>());
    private static final List<String[]> surChats = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws Exception {
        defChats.add(new String[]{"T.w.P", "PODO_Advisor [HC]", "TDS/TDX 보스 웨이브는 [V] 퀀트 스킵(72% 미만)이 핵심입니다."});
        surChats.add(new String[]{"Guest_Master [HC]", "Jason 평타(1.800s) 0.250s 이하 진입 시 가드(Block)로 패링하세요."});

        ScheduledExecutorService sch = Executors.newSingleThreadScheduledExecutor();
        final LocalDate[] lastDay = {LocalDate.now(ZoneId.of("Asia/Seoul"))};
        sch.scheduleAtFixedRate(() -> {
            LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
            if (!today.equals(lastDay[0])) {
                lastDay[0] = today;
                defChats.clear();
                surChats.clear();
                defChats.add(new String[]{"SYSTEM", "SYSTEM", "KST 00:00 자정 초기화 완료."});
                surChats.add(new String[]{"SYSTEM", "KST 00:00 자정 초기화 완료."});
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
        System.out.println("COMMANDER OPERATION ONLINE ON PORT " + PORT);
    }

    private static void serveHtml(HttpExchange ex) throws IOException {
        Path p = Files.exists(Paths.get("index2.html")) ? Paths.get("index2.html") : Paths.get("index.html");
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
            String[] g = {"TDS", "TDX", "TTD", "RTD", "LTD", "FORSAKEN", "DIE OF DEATH"};
            featuredGame = g[new Random().nextInt(g.length)];
        } else if ("reset_chat".equals(act)) { defChats.clear(); surChats.clear(); }
        sendJson(ex, "{\"ok\":true,\"notice\":\"" + esc(notice) + "\",\"game\":\"" + featuredGame + "\"}");
    }

    private static void serveInstaller(HttpExchange ex, boolean isDef) throws IOException {
        String fname = isDef ? "CommanderOperatorInstaller.py" : "CommanderSurvivalistInstaller.py";
        String dir = isDef ? "CommanderOperator" : "CommanderSurvivalist";
        String bat = isDef ? "Commander Operator.bat" : "Commander Survivalist.bat";
        String py = isDef ? "operator_app.py" : "survivalist_app.py";
        String appCode = isDef
            ? "import tkinter as tk\nr=tk.Tk();r.title('OPERATOR CODE');r.geometry('520x320');r.configure(bg='#0a0b0d');r.attributes('-topmost',True)\ntk.Label(r,text='COMMANDER OPERATION // OPERATOR CODE ACTIVE',fg='#FFD700',bg='#0a0b0d',font=('Segoe UI',12,'bold')).pack(pady=25)\ntk.Label(r,text='[M] Complex Plane Radar  |  [V] Wave Quant Skip Ready',fg='#00E5FF',bg='#0a0b0d',font=('Segoe UI',10)).pack(pady=10)\nr.mainloop()\n"
            : "import time,tkinter as tk\nr=tk.Tk();r.title('SURVIVALIST CODE');r.geometry('520x320');r.configure(bg='#0a0b0d');r.attributes('-topmost',True)\ntk.Label(r,text='SURVIVALIST CODE // 0.001s M1 PARRY RADAR ACTIVE',fg='#00E5FF',bg='#0a0b0d',font=('Segoe UI',12,'bold')).pack(pady=25)\ntk.Label(r,text='Forsaken & Die of Death (105 Roles) Zero-ESP Safe',fg='#10B981',bg='#0a0b0d',font=('Segoe UI',10)).pack(pady=10)\nr.mainloop()\n";

        String script = "import os,sys,subprocess\n"
            + "d=os.path.join(os.environ.get('LOCALAPPDATA',os.path.expanduser('~')),'CommanderOperation','" + dir + "')\n"
            + "os.makedirs(d,exist_ok=True);p=os.path.join(d,'" + py + "')\n"
            + "open(p,'w',encoding='utf-8').write(\"" + appCode.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\")\n"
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
            if (!m.isEmpty()) defChats.add(new String[]{"전략 & 컨설팅", param(b, "u").isEmpty() ? "Cmd" : param(b, "u"), m});
        }
        StringBuilder sb = new StringBuilder("[");
        synchronized (defChats) {
            for (int i = 0; i < defChats.size(); i++) {
                String[] c = defChats.get(i);
                sb.append("{\"r\":\"").append(esc(c[0])).append("\",\"u\":\"").append(esc(c[1])).append("\",\"m\":\"").append(esc(c[2])).append("\"}");
                if (i < defChats.size() - 1) sb.append(",");
            }
        }
        sendJson(ex, sb.append("]").toString());
    }

    private static void handleSurChat(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String b = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String m = param(b, "m");
            if (!m.isEmpty()) surChats.add(new String[]{param(b, "u").isEmpty() ? "Sur" : param(b, "u"), m});
        }
        StringBuilder sb = new StringBuilder("[");
        synchronized (surChats) {
            for (int i = 0; i < surChats.size(); i++) {
                String[] c = surChats.get(i);
                sb.append("{\"u\":\"").append(esc(c[0])).append("\",\"m\":\"").append(esc(c[1])).append("\"}");
                if (i < surChats.size() - 1) sb.append(",");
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
            String[] kv = p.split("=", 2);
            if (kv.length == 2 && kv[0].equals(k)) return URLDecoder.decode(kv[1], StandardCharsets.UTF_8).trim();
        }
        return "";
    }
}
