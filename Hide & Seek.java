import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class HideAndSeek {
    // 생존(Forsaken & Die of Death) 전용 실시간 커뮤니티 채팅 저장소
    private static final List<String[]> survivalChats = Collections.synchronizedList(new ArrayList<>());

    static {
        survivalChats.add(new String[]{"Guest_Master [HC]", "Jason 평타(1.800s) 0.250s 이하 진입할 때 가드 누르면 100% 패링됩니다."});
        survivalChats.add(new String[]{"DoD_Runner [AC]", "Die of Death에서 Revolver + Caretaker 뜨면 Loveshot 시너지라 원거리 견제가 핵심입니다!"});
    }

    // 매일 KST 00:00 자정 초기화 시 Homepage.java에서 호출
    public static void resetDailyChats() {
        survivalChats.clear();
        survivalChats.add(new String[]{"SYSTEM", "KST 00:00 자정이 되어 서바이브리스트 일반 커뮤니티 기록이 초기화되었습니다."});
    }

    // /hide-and-seek 웹 페이지 HTML 렌더링 (블룸버그 터미널 테마 + 하단 COMMANDER OPERATION 마크)
    public static void handlePage(HttpExchange ex) throws IOException {
        String html = """
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>COMMANDER OPERATION // HIDE & SEEK (SURVIVALIST TERMINAL)</title>
<style>
  body { background:#000000; color:#d0d7de; font-family:'Consolas',monospace; margin:0; padding:0; }
  .topbar { background:#0b0d10; border-bottom:2px solid #ff8c00; padding:12px 24px; display:flex; justify-content:space-between; align-items:center; }
  .nav-btn { background:#000; color:#ff8c00; border:1px solid #ff8c00; padding:6px 14px; text-decoration:none; font-weight:bold; cursor:pointer; margin-left:8px; }
  .nav-btn.active { background:#ff8c00; color:#000; }
  .grid { display:grid; grid-template-columns: 1fr 1fr; gap:16px; padding:20px 24px; max-width:1300px; margin:auto; }
  .panel { background:#0b0d10; border:1px solid #22272e; padding:16px; }
  .panel h3 { color:#00e5ff; margin-top:0; border-bottom:1px solid #22272e; padding-bottom:8px; font-size:15px; }
  .install-btn { display:inline-block; background:#00ff66; color:#000; font-weight:bold; padding:10px 18px; text-decoration:none; border:none; cursor:pointer; margin-top:10px; }
  .chat-box { height:260px; overflow-y:auto; background:#000; border:1px solid #22272e; padding:10px; font-size:13px; }
  .chat-line { margin-bottom:8px; }
  .user { color:#ff8c00; font-weight:bold; }
  .input-row { display:flex; gap:8px; margin-top:10px; }
  input { background:#000; border:1px solid #ff8c00; color:#fff; padding:8px; font-family:'Consolas',monospace; flex:1; }
  .footer { position:fixed; bottom:0; width:100%; background:#080a0c; border-top:1px solid #ff8c00; padding:8px 24px; color:#ff8c00; font-weight:bold; font-size:12px; box-sizing:border-box; display:flex; justify-content:space-between; }
</style>
</head>
<body>
  <div class="topbar">
    <div style="color:#ff8c00; font-weight:bold; font-size:16px;">CMD > SURVIVALIST PORTAL // FORSAKEN & DIE OF DEATH</div>
    <div>
      <a href="/" class="nav-btn">[HOME]</a>
      <a href="/defend" class="nav-btn">[GO TO DEFEND]</a>
      <a href="/hide-and-seek" class="nav-btn active">[HIDE & SEEK]</a>
    </div>
  </div>

  <div class="grid">
    <!-- 좌측: 서바이브리스트 코드 통합 설치 및 자동 스캔 안내 -->
    <div class="panel">
      <h3>1. SURVIVALIST CODE (통합 클라이언트 설치 & 자동 로비 전환)</h3>
      <p style="font-size:13px; line-height:1.6;">
        • <b>로비 자동 스캔(Auto-Switch):</b> 설치 후 실행만 하면 로블록스 접속 로비를 분석해 <b>Forsaken</b>과 <b>Die of Death</b> 모드로 자동 전환됩니다.<br>
        • <b>0.001s M1 패링 레이더:</b> 내 시야 내 술래 네온 원 투사 및 평타(M1) 쿨타임 1ms 초정밀 카운트다운.<br>
        • <b>105가지 직업 자동 판별:</b> Die of Death 15종 능력 및 4대 특수 시너지(Loveshot, CarePad 등) 자동 컨설팅.<br>
        • <span style="color:#00ff66;"><b>100% ToS SAFE:</b> 술래 위치 투시(ESP) 및 메모리 변조 기능 완전 배제.</span>
      </p>
      <a href="/api/hs/download" class="install-btn">▼ INSTALL SURVIVALIST CODE (.ZIP / SETUP)</a>
      <div style="margin-top:14px; font-size:12px; color:#8b949e;">
        포함 모듈: HideAndSeek.jar | Forsaken.py + ForsakenCore.dll | Die of Death.py + DieOfDeathCore.dll | Data 2.py
      </div>
    </div>

    <!-- 우측: 서바이브리스트 전용 실시간 커뮤니티 -->
    <div class="panel">
      <h3>2. SURVIVALIST LIVE COMMUNITY (패링 타이밍 · 105종 조합 토론방)</h3>
      <div id="chatBox" class="chat-box"></div>
      <div class="input-row">
        <input id="nick" placeholder="닉네임" style="max-width:130px;" value="Cmd_User">
        <input id="msg" placeholder="살인마 M1 쿨타임 팁이나 Die of Death 시너지 공략을 입력하세요..." onkeydown="if(event.key==='Enter') sendChat()">
        <button onclick="sendChat()" class="nav-btn active" style="margin:0;">SEND</button>
      </div>
    </div>
  </div>

  <div class="footer">
    <span>■ COMMANDER OPERATION // SURVIVALIST TERMINAL [ZERO ESP - 100% ToS SAFE]</span>
    <span>KST 00:00 AUTO-RESET ENABLED</span>
  </div>

<script>
async function loadChats() {
  const res = await fetch('/api/hs/chat');
  const data = await res.json();
  const box = document.getElementById('chatBox');
  box.innerHTML = data.map(c => `<div class="chat-line"><span class="user">[${c.u}]</span> ${c.m}</div>`).join('');
  box.scrollTop = box.scrollHeight;
}
async function sendChat() {
  const u = document.getElementById('nick').value.trim() || 'Guest';
  const m = document.getElementById('msg').value.trim();
  if (!m) return;
  await fetch('/api/hs/chat', {
    method: 'POST',
    body: 'u=' + encodeURIComponent(u) + '&m=' + encodeURIComponent(m)
  });
  document.getElementById('msg').value = '';
  loadChats();
}
loadChats();
setInterval(loadChats, 3000);
</script>
</body>
</html>
""";
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    // /api/hs/chat (서바이브리스트 전용 채팅 API)
    public static void handleChat(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String u = parseParam(body, "u");
            String m = parseParam(body, "m");
            if (!m.isEmpty()) {
                survivalChats.add(new String[]{u.isEmpty() ? "Player" : u, m});
            }
        }
        StringBuilder sb = new StringBuilder("[");
        synchronized (survivalChats) {
            for (int i = 0; i < survivalChats.size(); i++) {
                String[] c = survivalChats.get(i);
                String safeU = c[0].replace("\\", "\\\\").replace("\"", "'");
                String safeM = c[1].replace("\\", "\\\\").replace("\"", "'").replace("<", "&lt;").replace(">", "&gt;");
                sb.append("{\"u\":\"").append(safeU).append("\",\"m\":\"").append(safeM).append("\"}");
                if (i < survivalChats.size() - 1) sb.append(",");
            }
        }
        sb.append("]");
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    // /api/hs/download (원클릭 설치 런처 스크립트/패키지 다운로드 응답)
    public static void handleDownload(HttpExchange ex) throws IOException {
        String setupManifest =
            "@echo off\r\n" +
            "title COMMANDER OPERATION - SURVIVALIST CODE INSTALLER\r\n" +
            "echo ============================================================\r\n" +
            "echo  COMMANDER OPERATION // SURVIVALIST CODE AUTO-INSTALLER\r\n" +
            "echo  Target Games: Forsaken & Die of Death (100% ToS Safe)\r\n" +
            "echo ============================================================\r\n" +
            "pip install pynput pyttsx3\r\n" +
            "python \"Data 2.py\"\r\n" +
            "echo [OK] 설치 완료! 로비 자동 스캐너를 실행합니다...\r\n" +
            "start python Forsaken.py\r\n" +
            "pause\r\n";

        byte[] bytes = setupManifest.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/octet-stream");
        ex.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"Install_Survivalist_Code.bat\"");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static String parseParam(String body, String key) {
        if (body == null) return "";
        for (String p : body.split("&")) {
            String[] kv = p.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key)) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8).trim();
            }
        }
        return "";
    }
}
