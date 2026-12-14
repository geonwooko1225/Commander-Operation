import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public class Homepage2 {
    static final int PORT = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
    static final String PASS = "oxfordstareliet001";
    static String notice = "LIVE: Commander Operation v0.4.0";
    static String game = "TDS";
    static final List<List<String>> defChats = Collections.synchronizedList(new ArrayList<>());
    static final List<List<String>> surChats = Collections.synchronizedList(new ArrayList<>());
    static final String Q = String.valueOf((char) 34);
    static final String DEF_B64 = "aW1wb3J0IG9zLCBzeXMsIHN1YnByb2Nlc3MKbG9jYWxfYXBwID0gb3MuZW52aXJvbi5nZXQoJ0xPQ0FMQVBQREFUQScsIG9zLnBhdGguZXhwYW5kdXNlcignficpKQppbnN0YWxsX2RpciA9IG9zLnBhdGguam9pbihsb2NhbF9hcHAsICdDb21tYW5kZXJPcGVyYXRpb24nLCAnQ29tbWFuZGVyT3BlcmF0b3InKQpvcy5tYWtlZGlycyhpbnN0YWxsX2RpciwgZXhpc3Rfb2s9VHJ1ZSkKYXBwX3BhdGggPSBvcy5wYXRoLmpvaW4oaW5zdGFsbF9kaXIsICdvcGVyYXRvcl9hcHAucHknKQpjb2RlID0gIiIiaW1wb3J0IHRraW50ZXIgYXMgdGsKciA9IHRrLlRrKCkKci50aXRsZSgnQ09NTUFOREVSIE9QRVJBVElPTiAvLyBPUEVSQVRPUiBDT0RFJykKci5nZW9tZXRyeSgnNTIweDI2MCcpCnIuY29uZmlndXJlKGJnPScjMGEwYjBkJykKci5hdHRyaWJ1dGVzKCctdG9wbW9zdCcsIFRydWUpCnRrLkxhYmVsKHIsIHRleHQ9J0NPTU1BTkRFUiBPUEVSQVRJT04gLy8gT1BFUkFUT1IgQ09ERSBBQ1RJVkUnLCBmZz0nI0ZGOEMwMCcsIGJnPScjMGEwYjBkJywgZm9udD0oJ1NlZ29lIFVJJywgMTIsICdib2xkJykpLnBhY2socGFkeT0zMCkKdGsuTGFiZWwocix0ZXh0PSdERVNFTlNFIFFVQU5UIFJBREFSIExPQURFRCcsIGZnPScjMDBFNUZGJywgYmc9JyMwYTBiMGQnLCBmb250PSgnU2Vnb2UgVUknLCAxMCkpLnBhY2socGFkeT0xMCkKci5tYWlubG9vcCgpCiIiIgp3aXRoIG9wZW4oYXBwX3BhdGgsICd3JywgZW5jb2Rpbmc9J3V0Zi04JykgYXMgZjoKICAgIGYud3JpdGUoY29kZSkKc3VicHJvY2Vzcy5Qb3Blbihbc3lzLmV4ZWN1dGFibGUsIGFwcF9wYXRoXSkK";
    static final String SUR_B64 = "aW1wb3J0IG9zLCBzeXMsIHN1YnByb2Nlc3MKbG9jYWxfYXBwID0gb3MuZW52aXJvbi5nZXQoJ0xPQ0FMQVBQREFUQScsIG9zLnBhdGguZXhwYW5kdXNlcignficpKQppbnN0YWxsX2RpciA9IG9zLnBhdGguam9pbihsb2NhbF9hcHAsICdDb21tYW5kZXJPcGVyYXRpb24nLCAnQ29tbWFuZGVyU3Vydml2YWxpc3QnKQpvcy5tYWtlZGlycyhpbnN0YWxsX2RpciwgZXhpc3Rfb2s9VHJ1ZSkKYXBwX3BhdGggPSBvcy5wYXRoLmpvaW4oaW5zdGFsbF9kaXIsICdzdXJ2aXZhbGlzdF9hcHAucHknKQpjb2RlID0gIiIiaW1wb3J0IHRraW50ZXIgYXMgdGsKciA9IHRrLlRrKCkKci50aXRsZSgnQ09NTUFOREVSIE9QRVJBVElPTiAvLyBTVVJWSVZBTElTVCBDT0RFJykKci5nZW9tZXRyeSgnNTIweDI2MCcpCnIuY29uZmlndXJlKGJnPScjMGEwYjBkJykKci5hdHRyaWJ1dGVzKCctdG9wbW9zdCcsIFRydWUpCnRrLkxhYmVsKHIsIHRleHQ9J0NPTU1BTkRFUiBPUEVSQVRJT04gLy8gU1VSVklWQUxJU1QgQ09ERSBBQ1RJVkUnLCBmZz0nI0ZGOEMwMCcsIGJnPScjMGEwYjBkJywgZm9udD0oJ1NlZ29lIFVJJywgMTIsICdib2xkJykpLnBhY2socGFkeT0zMCkKdGsuTGFiZWwocix0ZXh0PSdTVVJWSVZBTElTVCBSQURBUiBMT0FERUQnLCBmZz0nIzAwRTVGRicsIGJnPScjMGEwYjBkJywgZm9udD0oJ1NlZ29lIFVJJywgMTApKS5wYWNrKHBhZHk9MTApCnIubWFpbmxvb3AoKQoiIiIKd2l0aCBvcGVuKGFwcF9wYXRoLCAndycsIGVuY29kaW5nPSd1dGYtOCcpIGFzIGY6CiAgICBmLndyaXRlKGNvZGUpCnN1YnByb2Nlc3MuUG9wZW4oW3N5cy5leGVjdXRhYmxlLCBhcHBfcGF0aF0pCg==";

    public static void main(String... args) throws Exception {
        reset();
        HttpServer s = HttpServer.create(new InetSocketAddress(PORT), 0);
        s.createContext("/", e -> send(e, "text/html", Files.exists(Paths.get("index2.html")) ? Files.readAllBytes(Paths.get("index2.html")) : "<h1>Put index2.html here</h1>".getBytes(StandardCharsets.UTF_8)));
        s.createContext("/api/chat", e -> chat(e, defChats, true));
        s.createContext("/api/hs/chat", e -> chat(e, surChats, false));
        s.createContext("/api/status", e -> json(e, "{" + Q + "notice" + Q + ":" + Q + esc(notice) + Q + "," + Q + "game" + Q + ":" + Q + game + Q + "}"));
        s.createContext("/api/az/auth", e -> json(e, "{" + Q + "ok" + Q + ":" + PASS.equals(param(body(e), "pw")) + "}"));
        s.createContext("/api/az/action", Homepage2::azAction);
        s.createContext("/api/install/defend", e -> install(e, "CommanderOperatorInstaller.py", DEF_B64));
        s.createContext("/api/install/survivalist", e -> install(e, "CommanderSurvivalistInstaller.py", SUR_B64));
        s.setExecutor(Executors.newCachedThreadPool());
        s.start();
        System.out.println("ONLINE -> http://localhost:" + PORT);
    }

    static void reset() {
        defChats.clear(); surChats.clear();
        defChats.add(Arrays.asList("T.w.P", "PODO_Advisor [HC]", "TDS/TDX 보스 웨이브는 [V] 퀀트 스킵 타이머(72% 미만)가 핵심입니다."));
        surChats.add(Arrays.asList("Guest_Master [HC]", "Jason 평타(1.800s) 0.250s 이하 진입 시 가드(Block) 누르면 100% 패링됩니다."));
    }

    static void chat(HttpExchange e, List<List<String>> list, boolean hasCat) throws IOException {
        if ("POST".equalsIgnoreCase(e.getRequestMethod())) {
            String b = body(e), m = param(b, "m");
            if (!m.isEmpty()) list.add(hasCat ? Arrays.asList(param(b, "cat"), param(b, "u"), m) : Arrays.asList(param(b, "u"), m));
            json(e, "{" + Q + "ok" + Q + ":true}"); return;
        }
        StringBuilder sb = new StringBuilder("[");
        synchronized (list) {
            for (int i = 0; i < list.size(); i++) {
                List<String> c = list.get(i);
                if (i > 0) sb.append(",");
                if (hasCat) sb.append("{" + Q + "cat" + Q + ":" + Q + esc(c.get(0)) + Q + "," + Q + "u" + Q + ":" + Q + esc(c.get(1)) + Q + "," + Q + "m" + Q + ":" + Q + esc(c.get(2)) + Q + "}");
                else sb.append("{" + Q + "u" + Q + ":" + Q + esc(c.get(0)) + Q + "," + Q + "m" + Q + ":" + Q + esc(c.get(1)) + Q + "}");
            }
        }
        json(e, sb.append("]").toString());
    }

    static void azAction(HttpExchange e) throws IOException {
        String b = body(e);
        if (!PASS.equals(param(b, "pw"))) { json(e, "{" + Q + "ok" + Q + ":false}"); return; }
        String act = param(b, "act");
        if ("notice".equals(act)) notice = param(b, "n");
        else if ("roll".equals(act)) game = Arrays.asList("TDS", "TDX", "TTD", "RTD", "LTD", "FORSAKEN", "DIE OF DEATH").get(new Random().nextInt(7));
        else if ("reset_chat".equals(act)) reset();
        json(e, "{" + Q + "ok" + Q + ":true," + Q + "notice" + Q + ":" + Q + esc(notice) + Q + "," + Q + "game" + Q + ":" + Q + game + Q + "}");
    }

    static void install(HttpExchange e, String fn, String b64) throws IOException {
        e.getResponseHeaders().set("Content-Disposition", "attachment; filename=" + Q + fn + Q);
        send(e, "application/octet-stream", Base64.getDecoder().decode(b64));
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
