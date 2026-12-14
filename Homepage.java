import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

public class Homepage {
    static final int PORT = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
    static final String AZ_PASS = "oxfordstareliet001";
    static String notice = "LIVE: Commander Operation v0.5.0 — Defense Quant & DOORS Strategy-Horror Code";
    static String featuredGame = "DOORS (HOTEL HELL 150%)";
    static final List<List<String>> defChats = Collections.synchronizedList(new ArrayList<>());
    static final List<List<String>> surChats = Collections.synchronizedList(new ArrayList<>());
    static final String Q = String.valueOf((char) 34);

    static final String HTML_B64 =
        "PCFET0NUWVBFIGh0bWw+PGh0bWwgbGFuZz0na28nPjxoZWFkPjxtZXRhIGNoYXJzZXQ9J1VURi04Jz48bWV0YSBuYW1lPSd2aWV3cG9ydCcgY29udGVudD0nd2lkdGg9ZGV2aWNlLXdpZHRoLGluaXRpYWwtc2NhbGU9MSc+PHRpdGxlPkNvbW1hbmRlciBPcGVyYXRpb248L3RpdGxlPjxzdHlsZT4=" +
        "Ym9keXtiYWNrZ3JvdW5kOiMwOTBhMGY7Y29sb3I6I2ZmZjtmb250LWZhbWlseTonU2Vnb2UgVUknLHNhbnMtc2VyaWY7bWF4LXdpZHRoOjg1MHB4O21hcmdpbjozMHB4IGF1dG87cGFkZGluZzoyMHB4O30=" +
        "LmJveHtiYWNrZ3JvdW5kOiMxMzE2MjA7Ym9yZGVyOjFweCBzb2xpZCAjMmEzMDQyO2JvcmRlci1yYWRpdXM6MTJweDtwYWRkaW5nOjIwcHg7bWFyZ2luLWJvdHRvbToyMHB4O30=" +
        "aDF7Y29sb3I6IzAwRTVGRjttYXJnaW4tdG9wOjA7fSBoM3tjb2xvcjojRkZENzAwO21hcmdpbi10b3A6MDt9" +
        "YnV0dG9ue3BhZGRpbmc6MTJweCAyMHB4O2JvcmRlcjpub25lO2JvcmRlci1yYWRpdXM6OHB4O2ZvbnQtd2VpZ2h0OmJvbGQ7Zm9udC1zaXplOjE1cHg7Y3Vyc29yOnBvaW50ZXI7bWFyZ2luLXJpZ2h0OjEwcHg7bWFyZ2luLWJvdHRvbToxMHB4O30=" +
        "LmJ0bi1kZWZ7YmFja2dyb3VuZDojMTBCOTgxO2NvbG9yOiMwMDA7fSAuYnRuLXN1cntiYWNrZ3JvdW5kOiNFRjQ0NDQ7Y29sb3I6I2ZmZjt9IC5idG4tc2VuZHtiYWNrZ3JvdW5kOiMwMEU1RkY7Y29sb3I6IzAwMDtwYWRkaW5nOjEwcHggMThweDt9" +
        "LmNoYXR7YmFja2dyb3VuZDojMDkwYTBmO2JvcmRlcjoxcHggc29saWQgIzIyMjtwYWRkaW5nOjEycHg7Ym9yZGVyLXJhZGl1czo4cHg7aGVpZ2h0OjE2MHB4O292ZXJmbG93LXk6YXV0bzttYXJnaW46MTBweCAwO2xpbmUtaGVpZ2h0OjEuNjt9" +
        "aW5wdXR7cGFkZGluZzoxMHB4O3dpZHRoOjcwJTtib3JkZXItcmFkaXVzOjZweDtib3JkZXI6MXB4IHNvbGlkICMzMzM7YmFja2dyb3VuZDojMDkwYTBmO2NvbG9yOiNmZmY7fTwvc3R5bGU+PC9oZWFkPjxib2R5Pg==" +
        "PGgxPkNPTU1BTkRFUiBPUEVSQVRJT04gLy8gUVVBTlQgVEVSTUlOQUw8L2gxPjxkaXYgY2xhc3M9J2JveCcgaWQ9J3N0YXR1c0JveCc+U2VydmVyIENvbm5lY3RpbmcuLi48L2Rpdj4=" +
        "PGRpdiBjbGFzcz0nYm94Jz48aDM+MS4gUm9ibG94IEhVRCBEb3dubG9hZDwvaDM+PHAgc3R5bGU9J2NvbG9yOiNhYWE7Zm9udC1zaXplOjE0cHg7Jz5Eb3dubG9hZCAucHkgYW5kIHJ1biB3aXRoIFJvYmxveCBXaW5kb3dlZCBtb2RlIChBbHQrRW50ZXIpLjwvcD4=" +
        "PGJ1dHRvbiBjbGFzcz0nYnRuLWRlZicgb25jbGljaz0ibG9jYXRpb24uaHJlZj0nL2FwaS9pbnN0YWxsL2RlZmVuZCciPk9wZXJhdG9yIENvZGUgSFVEIChEZWZlbnNlKTwvYnV0dG9uPg==" +
        "PGJ1dHRvbiBjbGFzcz0nYnRuLXN1cicgb25jbGljaz0ibG9jYXRpb24uaHJlZj0nL2FwaS9pbnN0YWxsL3N1cnZpdmFsaXN0JyI+U3RyYXRlZ3ktSG9ycm9yIENvZGUgSFVEIChET09SUyk8L2J1dHRvbj48L2Rpdj4=" +
        "PGRpdiBjbGFzcz0nYm94Jz48aDM+Mi4gTGl2ZSBUYWN0aWNhbCBDaGF0IChET09SUyAmIERlZmVuc2UpPC9oMz48ZGl2IGNsYXNzPSdjaGF0JyBpZD0nY2hhdEJveCc+TG9hZGluZy4uLjwvZGl2Pg==" +
        "PGlucHV0IGlkPSdtc2dJbnB1dCcgcGxhY2Vob2xkZXI9J1R5cGUgc3RyYXRlZ3kuLi4nIG9ua2V5cHJlc3M9ImlmKGV2ZW50LmtleT09PSdFbnRlcicpIHNlbmRNc2coKSIvPiA8YnV0dG9uIGNsYXNzPSdidG4tc2VuZCcgb25jbGljaz0nc2VuZE1zZygpJz5TZW5kPC9idXR0b24+PC9kaXY+" +
        "PHNjcmlwdD5hc3luYyBmdW5jdGlvbiByZWZyZXNoKCl7dHJ5e2NvbnN0IHM9YXdhaXQgKGF3YWl0IGZldGNoKCcvYXBpL3N0YXR1cycpKS5qc29uKCk7ZG9jdW1lbnQuZ2V0RWxlbWVudEJ5SWQoJ3N0YXR1c0JveCcpLmlubmVySFRNTD0nPGIgc3R5bGU9ImNvbG9yOiMxMEI5ODE7Ij5PTkxJTkU8L2I+IHwgJytzLm5vdGljZSsnIHwgRmVhdHVyZWQ6IDxiIHN0eWxlPSJjb2xvcjojRkZENzAwOyI+JytzLmdhbWUrJzwvYj4nOw==" +
        "Y29uc3QgZD1hd2FpdCAoYXdhaXQgZmV0Y2goJy9hcGkvY2hhdCcpKS5qc29uKCk7Y29uc3QgaD1hd2FpdCAoYXdhaXQgZmV0Y2goJy9hcGkvaHMvY2hhdCcpKS5qc29uKCk7Y29uc3QgYWxsPVsuLi5kLC4uLmhdOw==" +
        "ZG9jdW1lbnQuZ2V0RWxlbWVudEJ5SWQoJ2NoYXRCb3gnKS5pbm5lckhUTUw9YWxsLm1hcCh4PT4nPGRpdj48YiBzdHlsZT0iY29sb3I6IzAwRTVGRjsiPlsnK3gudSsnXTwvYj4gJyt4Lm0rJzwvZGl2PicpLmpvaW4oJycpO31jYXRjaChlKXt9fQ==" +
        "YXN5bmMgZnVuY3Rpb24gc2VuZE1zZygpe2NvbnN0IGlucD1kb2N1bWVudC5nZXRFbGVtZW50QnlJZCgnbXNnSW5wdXQnKTtpZighaW5wLnZhbHVlLnRyaW0oKSlyZXR1cm47YXdhaXQgZmV0Y2goJy9hcGkvaHMvY2hhdCcse21ldGhvZDong1BPU1QnLGJvZHk6J3U9Q29tbWFuZGVyJm09JytlbmNvZGVVUklDb21wb25lbnQoaW5wLnZhbHVlKX0pO2lucC52YWx1ZT0nJztyZWZyZXNoKCk7fQ==" +
        "cmVmcmVzaCgpO3NldEludGVydmFsKHJlZnJlc2gsMzAwMCk7PC9zY3JpcHQ+PC9ib2R5PjwvaHRtbD4=";

    static final String DEF_HUD_B64 =
        "aW1wb3J0IHRraW50ZXIgYXMgdGsKcj10ay5UaygpO3IudGl0bGUoJ09QRVJBVE9SIENPREUnKTtyLmdlb21ldHJ5KCczODB4MjEwJyk7ci5jb25maWd1cmUoYmc9JyMwOTBhMGYnKTtyLmF0dHJpYnV0ZXMoJy10b3Btb3N0JyxUcnVlKQp0ay5MYWJlbChyLHRleHQ9J09QRVJBVE9SIENPREUgLy8gUVVBTlQgSFVEJyxmZz0nIzEwQjk4MScsYmc9JyMwOTBhMGYnLGZvbnQ9KCdTZWdvZSBVSScsMTEsJ2JvbGQnKSkucGFjayhwYWR5PTEyKQpsYmw9dGsuTGFiZWwocix0ZXh0PSdbUkVBRFldIDcyJSBTa2lwICYgU1VQIDIuMHgnLGZnPScjMDBFNUZGJyxmZz0nIzAwRTVGRicsYmc9JyMwOTBhMGYnLGZvbnQ9KCdTZWdvZSBVSScsMTApKTtsYmwucGFjayhwYWR5PTgpCnRrLkJ1dHRvbihyLHRleHQ9J1NLSVAgNzIlIENIRUNLJyxmZz0nIzAwMCcsYmc9JyMxMEI5ODEnLGZvbnQ9KCdTZWdvZSBVSScsOSwnYm9sZCcpLGNvbW1hbmQ9bGFtYmRhOmxibC5jb25maWcodGV4dD0nW1NLSVAgTk9XXSA3MiUgVEhSRVNIT0xEIicpKS5wYWNrKHBhZHk9NSkKci5tYWlubG9vcCgpCg==";
    public static void main(String... args) throws Exception {
        resetChats();
        ScheduledExecutorService sch = Executors.newSingleThreadScheduledExecutor();
        final List<LocalDate> lastDay = Arrays.asList(LocalDate.now(ZoneId.of("Asia/Seoul")));
        sch.scheduleAtFixedRate(() -> {
            LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
            if (!today.equals(lastDay.get(0))) { lastDay.set(0, today); resetChats(); }
        }, 0, 30, TimeUnit.SECONDS);

        HttpServer s = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
        s.createContext("/", e -> send(e, "text/html", Base64.getDecoder().decode(HTML_B64)));
        s.createContext("/api/chat", e -> chat(e, defChats));
        s.createContext("/api/hs/chat", e -> chat(e, surChats));
        s.createContext("/api/az/auth", e -> json(e, "{" + Q + "ok" + Q + ":" + AZ_PASS.equals(param(body(e), "pass")) + "}"));
        s.createContext("/api/az/action", Homepage::azAction);
        s.createContext("/api/status", e -> json(e, "{" + Q + "notice" + Q + ":" + Q + esc(notice) + Q + "," + Q + "game" + Q + ":" + Q + esc(featuredGame) + Q + "}"));
        s.createContext("/api/install/defend", e -> install(e, "operator_hud.py", DEF_HUD_B64));
        s.createContext("/api/install/survivalist", Homepage::serveIntro);
        s.createContext("/install", Homepage::serveInstaller);
        s.setExecutor(Executors.newCachedThreadPool());
        s.start();
        System.out.println("COMMANDER OPERATION ONLINE -> http://localhost:" + PORT);
    }

    static void resetChats() {
        defChats.clear(); surChats.clear();
        defChats.add(Arrays.asList("PODO_Advisor [HC]", "TDS/TDX 보스 웨이브는 [V] 퀀트 스킵 타이머(72% 미만)가 핵심입니다."));
        defChats.add(Arrays.asList("Tactician_K [AC]", "[M] 복소평면 레이더로 서포트(SUP) 2.0x 가중치 타워부터 올리세요."));
        surChats.add(Arrays.asList("Guest_Master [HC]", "[DOORS Hotel Hell] 시퀀스(N+1) 트래킹으로 듀프 차단 및 100층 우측 선반(68%) 우선 탐색."));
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

    static void azAction(HttpExchange e) throws IOException {
        String b = body(e);
        if (!AZ_PASS.equals(param(b, "pass"))) { json(e, "{" + Q + "ok" + Q + ":false}"); return; }
        if (!param(b, "notice").isEmpty()) notice = param(b, "notice");
        if (!param(b, "game").isEmpty()) featuredGame = param(b, "game");
        if ("true".equals(param(b, "reset"))) resetChats();
        json(e, "{" + Q + "ok" + Q + ":true}");
    }

    static void install(HttpExchange e, String fn, String b64) throws IOException {
        e.getResponseHeaders().set("Content-Disposition", "attachment; filename=" + Q + fn + Q);
        send(e, "application/octet-stream", Base64.getDecoder().decode(b64));
    }

    static void serveIntro(HttpExchange e) throws IOException {
        String script = "# Commander Operation — DOORS strategy notes\\n"
                + "print('Track the room sequence and check for alternate paths.')\\n"
                + "print('In Hotel Hell, prioritize the right-side shelf near room 100.')\\n";
        e.getResponseHeaders().set("Content-Disposition", "attachment; filename=survivalist_hud.py");
        send(e, "text/x-python", script.getBytes(StandardCharsets.UTF_8));
    }

    static void serveInstaller(HttpExchange e) throws IOException {
        String page = "<!doctype html><html><meta charset=\"UTF-8\"><title>Commander Operation Downloads</title>"
                + "<body><h1>Commander Operation</h1><p>Download a HUD below:</p>"
                + "<a href=\"/api/install/defend\">Operator Code HUD</a><br>"
                + "<a href=\"/api/install/survivalist\">Strategy-Horror Code HUD</a></body></html>";
        send(e, "text/html", page.getBytes(StandardCharsets.UTF_8));
    }

    static void json(HttpExchange e, String j) throws IOException { send(e, "application/json", j.getBytes(StandardCharsets.UTF_8)); }
    static void send(HttpExchange e, String ct, byte... d) throws IOException {
        e.getResponseHeaders().set("Content-Type", ct + "; charset=UTF-8");
        e.sendResponseHeaders(200, d.length);
        try (OutputStream os = e.getResponseBody()) { os.write(d); }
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
