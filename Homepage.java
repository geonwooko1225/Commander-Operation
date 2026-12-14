import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public class Homepage {
    static final int PORT = Integer.parseInt(System.getenv().getOrDefault("PORT", "10000"));
    static final String AZ_PASS = "oxfordstareliet001";
    static String notice = "LIVE: Commander Operation v0.5.0 — Quant & DOORS Strategy Code";
    static String featuredGame = "DOORS (HOTEL HELL 150%)";
    static final List<List<String>> defChats = Collections.synchronizedList(new ArrayList<>());
    static final List<List<String>> surChats = Collections.synchronizedList(new ArrayList<>());
    static final String Q = String.valueOf((char) 34);

    static final String HTML_PAGE =
        "<!DOCTYPE html><html lang='ko'><head><meta charset='UTF-8'>" +
        "<meta name='viewport' content='width=device-width,initial-scale=1'>" +
        "<title>Commander Operation</title><style>" +
        "body{background:#090a0f;color:#fff;font-family:'Segoe UI',sans-serif;max-width:850px;margin:30px auto;padding:20px;}" +
        ".box{background:#131620;border:1px solid #2a3042;border-radius:12px;padding:20px;margin-bottom:20px;}" +
        "h1{color:#00E5FF;margin-top:0;}h3{color:#FFD700;margin-top:0;}" +
        "button{padding:12px 20px;border:none;border-radius:8px;font-weight:bold;font-size:15px;cursor:pointer;margin-right:10px;margin-bottom:10px;}" +
        ".btn-def{background:#10B981;color:#000;}.btn-sur{background:#EF4444;color:#fff;}.btn-send{background:#00E5FF;color:#000;padding:10px 18px;}" +
        ".chat{background:#090a0f;border:1px solid #222;padding:12px;border-radius:8px;height:160px;overflow-y:auto;margin:10px 0;line-height:1.6;}" +
        "input{padding:10px;width:70%;border-radius:6px;border:1px solid #333;background:#090a0f;color:#fff;}" +
        "</style></head><body>" +
        "<h1>COMMANDER OPERATION // QUANT TERMINAL</h1>" +
        "<div class='box' id='statusBox'>서버 연결 중...</div>" +
        "<div class='box'><h3>1. Roblox HUD & StrategyCode</h3>" +
        "<p style='color:#aaa;font-size:14px;'>버튼을 클릭해 모듈 실행 및 소개/설치 페이지로 이동합니다.</p>" +
        "<button class='btn-def' onclick=\"location.href='/api/install/defend'\">Operator Code HUD (Defense)</button>" +
        "<button class='btn-sur' onclick=\"location.href='/api/install/survivalist'\">Strategy-Horror Code (DOORS 소개 및 설치)</button></div>" +
        "<div class='box'><h3>2. Live Tactical Chat (DOORS & Defense)</h3>" +
        "<div class='chat' id='chatBox'>로딩 중...</div>" +
        "<input id='msgInput' placeholder='전략 메시지를 입력하세요...' onkeypress=\"if(event.key==='Enter')sendMsg()\"/> " +
        "<button class='btn-send' onclick='sendMsg()'>전송</button></div>" +
        "<script>" +
        "async function refresh(){try{" +
        "const s=await(await fetch('/api/status')).json();" +
        "document.getElementById('statusBox').innerHTML='<b style=\"color:#10B981;\">ONLINE</b> | '+s.notice+' | Featured: <b style=\"color:#FFD700;\">'+s.game+'</b>';" +
        "const d=await(await fetch('/api/chat')).json();const h=await(await fetch('/api/hs/chat')).json();" +
        "document.getElementById('chatBox').innerHTML=[...d,...h].map(x=>'<div><b style=\"color:#00E5FF;\">['+x.u+']</b> '+x.m+'</div>').join('');" +
        "}catch(e){}}" +
        "async function sendMsg(){const inp=document.getElementById('msgInput');if(!inp.value.trim())return;" +
        "await fetch('/api/hs/chat',{method:'POST',body:'u=Commander&m='+encodeURIComponent(inp.value)});inp.value='';refresh();}" +
        "refresh();setInterval(refresh,3000);</script></body></html>";

    static final String DEF_PY =
        "import tkinter as tk\nr=tk.Tk();r.title('OPERATOR CODE');r.geometry('380x200');r.configure(bg='#090a0f');r.attributes('-topmost',True)\n" +
        "tk.Label(r,text='OPERATOR CODE // QUANT HUD',fg='#10B981',bg='#090a0f',font=('Segoe UI',11,'bold')).pack(pady=15)\n" +
        "tk.Label(r,text='[READY] 72% Skip & SUP 2.0x',fg='#00E5FF',bg='#090a0f',font=('Segoe UI',10)).pack(pady=10)\nr.mainloop()\n";

    /**
     * @param args
     * @throws Exception
     */
    public static void main(String... args) throws Exception {
        defChats.add(Arrays.asList("PODO_Advisor [HC]", "TDS/TDX 보스 웨이브는 [V] 퀀트 스킵 타이머(72% 미만)가 핵심입니다."));
        surChats.add(Arrays.asList("Guest_Master [HC]", "[DOORS Hotel Hell] 시퀀스(N+1) 트래킹으로 듀프 차단 및 100층 우측 선반 우선 탐색."));

        HttpServer s = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
        s.createContext("/", e -> send(e, "text/html", HTML_PAGE.getBytes(StandardCharsets.UTF_8)));
        s.createContext("/api/chat", e -> chat(e, defChats));
        s.createContext("/api/hs/chat", e -> chat(e, surChats));
        s.createContext("/api/status", e -> json(e, "{" + Q + "notice" + Q + ":" + Q + esc(notice) + Q + "," + Q + "game" + Q + ":" + Q + esc(featuredGame) + Q + "}"));
        s.createContext("/api/install/defend", e -> {
            e.getResponseHeaders().set("Content-Disposition", "attachment; filename=" + Q + "operator_hud.py" + Q);
            send(e, "application/octet-stream", DEF_PY.getBytes(StandardCharsets.UTF_8));
        });
        s.createContext("/api/install/survivalist", e -> send(e, "text/html",
            "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>DOORS Strategy</title></head>" +
            "<body><h1>DOORS Strategy-Horror Code</h1><p>Strategy information and installation are currently unavailable.</p>" +
            "<a href='/install'>Installation details</a></body></html>".getBytes(StandardCharsets.UTF_8)));
        s.createContext("/install", e -> send(e, "text/html",
            "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Installer</title></head>" +
            "<body><h1>Installer unavailable</h1><p>The StrategyCode installer is not included in this application.</p></body></html>"
                .getBytes(StandardCharsets.UTF_8)));
        s.setExecutor(Executors.newCachedThreadPool());
        s.start();
        System.out.println("COMMANDER OPERATION ONLINE ON PORT " + PORT);
    }

    private static Object send(HttpExchange e, String ct, String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'send'");
    }

    static void chat(HttpExchange e, List<List<String>> list) throws IOException {
        if ("POST".equalsIgnoreCase(e.getRequestMethod())) {
            String b = body(e), m = param(b, "m"), u = param(b, "u");
            if (!m.isEmpty()) list.add(Arrays.asList(u.isEmpty() ? "Commander" : u, m));
            json(e, "{" + Q + "ok" + Q + ":true}"); return;
        }
        StringBuilder sb = new StringBuilder("[");
        synchronized (list) {
            for (int i = 0; i < list.size(); i++) {
                List<String> c = list.get(i);
                if (i > 0) sb.append(",");
                sb.append("{" + Q + "u" + Q + ":" + Q + esc(c.get(0)) + Q + "," + Q + "m" + Q + ":" + Q + esc(c.get(1)) + Q + "}");
            }
        }
        json(e, sb.append("]").toString());
    }

    static void json(HttpExchange e, String j) throws IOException { send(e, "application/json", j.getBytes(StandardCharsets.UTF_8)); }
    static void send(HttpExchange e, String ct, byte... d) throws IOException {
        try {
            e.getResponseHeaders().set("Content-Type", ct + "; charset=UTF-8");
            e.sendResponseHeaders(200, d.length);
            try (OutputStream os = e.getResponseBody()) { os.write(d); }
        } catch (Exception ex) { ex.printStackTrace(); }
    }
    static String body(HttpExchange e) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (int c; (c = e.getRequestBody().read()) != -1;) o.write(c);
        return o.toString("UTF-8");
    }
    static String param(String b, String k) {
        for (String p : b.split("&")) {
            List<String> kv = Arrays.asList(p.split("=", 2));
            if (kv.size() == 2 && kv.get(0).equals(k)) try { return URLDecoder.decode(kv.get(1), "UTF-8"); } catch (Exception ignored) {}
        }
        return "";
    }
    static String esc(String s) { return s == null ? "" : s.replace(String.valueOf((char) 92), "").replace(Q, "'").replace("\n", " "); }
}
