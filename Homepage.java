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
    private static String notice = "LIVE: Commander Operation v0.5.0 — Defense Quant & DOORS Strategy-Horror Code";
    private static String featuredGame = "DOORS (HOTEL HELL 150%)";
    private static final List<List<String>> defChats = Collections.synchronizedList(new ArrayList<>());
    private static final List<List<String>> surChats = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws Exception {
        defChats.add(Arrays.asList("PODO_Advisor [HC]", "TDS/TDX 보스 웨이브는 [V] 퀀트 스킵 타이머(72% 미만)가 핵심입니다."));
        defChats.add(Arrays.asList("Tactician_K [AC]", "[M] 복소평면 레이더로 서포트(SUP) 2.0x 가중치 타워부터 올리세요."));
        surChats.add(Arrays.asList("Guest_Master [HC]", "[DOORS Hotel Hell] 시퀀스(N+1) 트래킹으로 듀프 차단 및 100층 우측 선반(68%) 우선 탐색."));

        ScheduledExecutorService sch = Executors.newSingleThreadScheduledExecutor();
        final List<LocalDate> lastDay = Arrays.asList(LocalDate.now(ZoneId.of("Asia/Seoul")));
        sch.scheduleAtFixedRate(() -> {
            LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
            if (!today.equals(lastDay.get(0))) {
                lastDay.set(0, today);
                resetChats();
            }
        }, 0, 30, TimeUnit.SECONDS);

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
        server.createContext("/", Homepage::serveHtml);
        server.createContext("/api/chat", Homepage::handleDefChat);
        server.createContext("/api/hs/chat", Homepage::handleSurChat);
        server.createContext("/api/az/auth", Homepage::handleAzAuth);
        server.createContext("/api/az/action", Homepage::handleAzAction);
        server.createContext("/api/status", e -> sendJson(e, "{\"notice\":\"" + esc(notice) + "\",\"game\":\"" + esc(featuredGame) + "\"}"));
        server.createContext("/api/install/defend", e -> serveInstaller(e, true));
        server.createContext("/api/install/survivalist", e -> serveInstaller(e, false));
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println("COMMANDER OPERATION ONLINE ON PORT: " + PORT);
    }

    private static void resetChats() {
        defChats.clear();
        surChats.clear();
        defChats.add(Arrays.asList("SYSTEM", "KST 00:00 자정으로 대화 기록이 초기화되었습니다."));
        surChats.add(Arrays.asList("SYSTEM", "KST 00:00 자정으로 DOORS 전술 로그가 초기화되었습니다."));
    }

    private static void serveHtml(HttpExchange ex) throws IOException {
        Path p = Paths.get("index.html");
        byte[] b = Files.exists(p) ? Files.readAllBytes(p) : getBuiltInHtml().getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(200, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }

    private static void handleAzAuth(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { sendJson(ex, "{\"ok\":false}"); return; }
        String pw = param(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8), "pw");
        if (AZ_PASS.equals(pw)) sendJson(ex, "{\"ok\":true,\"notice\":\"" + esc(notice) + "\",\"game\":\"" + esc(featuredGame) + "\"}");
        else sendJson(ex, "{\"ok\":false}");
    }

    private static void handleAzAction(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { sendJson(ex, "{\"ok\":false}"); return; }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        if (!AZ_PASS.equals(param(body, "pw"))) { sendJson(ex, "{\"ok\":false}"); return; }
        String act = param(body, "act");
        if ("notice".equals(act) && !param(body, "n").isEmpty()) notice = param(body, "n");
        else if ("roll".equals(act)) {
            List<String> g = Arrays.asList("TDS", "TDX", "TTD", "DOORS (HOTEL HELL 150%)", "DOORS (A-1000)", "FORSAKEN");
            featuredGame = g.get(new Random().nextInt(g.size()));
        } else if ("reset_chat".equals(act)) resetChats();
        sendJson(ex, "{\"ok\":true,\"notice\":\"" + esc(notice) + "\",\"game\":\"" + esc(featuredGame) + "\"}");
    }

    private static void serveInstaller(HttpExchange ex, boolean isDef) throws IOException {
        String fname = isDef ? "OperatorHUD.py" : "DoorsStrategyHUD.py";
        String appCode = isDef
            ? "import tkinter as tk\n"
              + "r=tk.Tk();r.title('OPERATOR CODE');r.geometry('380x210');r.configure(bg='#090a0f');r.attributes('-topmost',True)\n"
              + "tk.Label(r,text='OPERATOR CODE // QUANT HUD',fg='#10B981',bg='#090a0f',font=('Segoe UI',11,'bold')).pack(pady=12)\n"
              + "lbl=tk.Label(r,text='[READY] 72% Skip & SUP 2.0x 대기중',fg='#00E5FF',bg='#090a0f',font=('Segoe UI',10));lbl.pack(pady=8)\n"
              + "tk.Button(r,text='SKIP 72% CHECK',bg='#10B981',fg='#000',font=('Segoe UI',9,'bold'),command=lambda:lbl.config(text='[SKIP NOW] 72% 임계치 도달!')).pack(pady=5)\n"
              + "r.mainloop()\n"
            : "import tkinter as tk\n"
              + "room=[1]\n"
              + "r=tk.Tk();r.title('STRATEGY-HORROR CODE');r.geometry('380x230');r.configure(bg='#090a0f');r.attributes('-topmost',True)\n"
              + "tk.Label(r,text='DOORS HOTEL HELL (150%)',fg='#EF4444',bg='#090a0f',font=('Segoe UI',11,'bold')).pack(pady=10)\n"
              + "lbl=tk.Label(r,text='현재 방: 001 | 다음 정답 문: 002',fg='#FFD700',bg='#090a0f',font=('Segoe UI',11,'bold'));lbl.pack(pady=8)\n"
              + "def nxt(): room[0]+=1; lbl.config(text=f'현재 방: {room[0]:03d} | 다음 정답 문: {room[0]+1:03d}')\n"
              + "tk.Button(r,text='다음 방 (+1) [듀프 차단]',bg='#3B82F6',fg='#fff',font=('Segoe UI',9,'bold'),command=nxt).pack(pady=4)\n"
              + "tk.Button(r,text='100층 스위치 확률 보기',bg='#8B5CF6',fg='#fff',font=('Segoe UI',9,'bold'),command=lambda:lbl.config(text='100층 우선순위: 우측(68%) > 중앙(22%)')).pack(pady=4)\n"
              + "r.mainloop()\n";

        byte[] b = appCode.getBytes(StandardCharsets.UTF_8);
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
            if (!m.isEmpty()) surChats.add(Arrays.asList(param(b, "u").isEmpty() ? "Doors_Runner" : param(b, "u"), m));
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
        sb.append("]");
        sendJson(ex, sb.toString());
    }

    private static String param(String body, String key) {
        if (body == null || body.isEmpty()) return "";
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key)) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        return "";
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private static void sendJson(HttpExchange ex, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static String getBuiltInHtml() {    private static String getBuiltInHtml() {
        return "<!DOCTYPE html><html lang='ko'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Commander Operation</title>"
            + "<style>"
            + "body{background:#090a0f;color:#fff;font-family:'Segoe UI',sans-serif;max-width:850px;margin:30px auto;padding:20px;}"
            + ".box{background:#131620;border:1px solid #2a3042;border-radius:12px;padding:20px;margin-bottom:20px;}"
            + "h1{color:#00E5FF;margin-top:0;} h3{color:#FFD700;margin-top:0;}"
            + "button{padding:12px 20px;border:none;border-radius:8px;font-weight:bold;font-size:15px;cursor:pointer;margin-right:10px;margin-bottom:10px;}"
            + ".btn-def{background:#10B981;color:#000;} .btn-sur{background:#EF4444;color:#fff;} .btn-send{background:#00E5FF;color:#000;padding:10px 18px;}"
            + "button:active{transform:scale(0.97);}"
            + ".chat{background:#090a0f;border:1px solid #222;padding:12px;border-radius:8px;height:160px;overflow-y:auto;margin:10px 0;line-height:1.6;}"
            + "input{padding:10px;width:70%;border-radius:6px;border:1px solid #333;background:#090a0f;color:#fff;}"
            + "</style></head><body>"
            + "<h1>⚡ COMMANDER OPERATION // QUANT TERMINAL</h1>"
            + "<div class='box' id='statusBox'>서버 연결 중...</div>"
            + "<div class='box'><h3>1. 로블록스 전용 HUD 다운로드</h3>"
            + "<p style='color:#aaa;font-size:14px;'>다운받은 .py 파일을 실행하면 로블록스 창 모드(Alt+Enter) 화면 위에 항상 고정됩니다.</p>"
            + "<button class='btn-def' onclick=\"location.href='/api/install/defend'\">🟢 Operator Code HUD 받기 (Defense)</button>"
            + "<button class='btn-sur' onclick=\"location.href='/api/install/survivalist'\">🔴 Strategy-Horror Code HUD 받기 (DOORS)</button>"
            + "</div>"
            + "<div class='box'><h3>2. 실시간 전술 채팅 (DOORS & Defense)</h3>"
            + "<div class='chat' id='chatBox'>불러오는 중...</div>"
            + "<input id='msgInput' placeholder='전략 메시지를 입력하세요...' onkeypress=\"if(event.key==='Enter') sendMsg()\"/>"
            + "<button class='btn-send' onclick='sendMsg()'>전송</button></div>"
            + "<script>"
            + "async function refresh(){"
            + "  try{"
            + "    const s = await (await fetch('/api/status')).json();"
            + "    document.getElementById('statusBox').innerHTML = '<b style=\"color:#10B981;\">● ONLINE</b> | ' + s.notice + ' | 추천: <b style=\"color:#FFD700;\">' + s.game + '</b>';"
            + "    const d = await (await fetch('/api/chat')).json();"
            + "    const h = await (await fetch('/api/hs/chat')).json();"
            + "    const all = [...d, ...h];"
            + "    document.getElementById('chatBox').innerHTML = all.map(x => '<div><b style=\"color:#00E5FF;\">[' + x.u + ']</b> ' + x.m + '</div>').join('');"
            + "  }catch(e){}"
            + "}"
            + "async function sendMsg(){"
            + "  const inp = document.getElementById('msgInput');"
            + "  if(!inp.value.trim()) return;"
            + "  await fetch('/api/hs/chat', {method:'POST', body:'u=Commander&m=' + encodeURIComponent(inp.value)});"
            + "  inp.value = ''; refresh();"
            + "}"
            + "refresh(); setInterval(refresh, 3000);"
            + "</script></body></html>";
    }
}

        return "<!DOCTYPE html><html lang='ko'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Commander Operation</title>"
            + "<style>"
            + "body{background:#090a0f;color:#fff;font-family:'Segoe UI',sans-serif;max-width:850px;margin:30px auto;padding:20px;}"
            + ".box{background:#131620;border:1px solid #2a3042;border-radius:12px;padding:20px;margin-bottom:20px;}"
            + "h1{color:#00E5FF;margin-top:0;} h3{color:#FFD700;margin-top:0;}"
    }