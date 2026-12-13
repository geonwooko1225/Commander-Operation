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
        try (OutputStream os = ex.getResponseBody()) {
            os.write(b);
        }
    }

    private static void handleAzAuth(HttpExchange ex) throws IOException {
        String pw = param(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8), "pw");
        if (AZ_PASS.equals(pw)) {
            sendJson(ex, "{\"ok\":true,\"notice\":\"" + esc(notice) + "\",\"game\":\"" + featuredGame + "\"}");
        } else {
            sendJson(ex, "{\"ok\":false}");
        }
    }

    private static void handleAzAction(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        if (!AZ_PASS.equals(param(body, "pw"))) {
            sendJson(ex, "{\"ok\":false}");
            return;
        }
        String act = param(body, "act");
        if ("notice".equals(act) && !param(body, "n").isEmpty()) {
            notice = param(body, "n");
        } else if ("roll".equals(act)) {
            List<String> g = Arrays.asList("TDS", "TDX", "TTD", "RTD", "LTD", "FORSAKEN", "DIE OF DEATH");
            featuredGame = g.get(new Random().nextInt(g.size()));
        } else if ("reset_chat".equals(act)) {
            resetChats();
        }
        sendJson(ex, "{\"ok\":true,\"notice\":\"" + esc(notice) + "\",\"game\":\"" + featuredGame + "\"}");
    }

    private static void serveInstaller(HttpExchange ex, boolean isDef) throws IOException {
        String fname = isDef ? "CommanderOperatorInstaller.py" : "CommanderSurvivalistInstaller.py";
        String dir = isDef ? "CommanderOperator" : "CommanderSurvivalist";
        String bat = isDef ? "Commander Operator (Defense).bat" : "Commander Survivalist (Hide & Seek).bat";
        String py = isDef ? "operator_app.py" : "survivalist_app.py";

        String appCode = isDef ? getDefenseAppCode() : getSurvivalistAppCode();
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
        try (OutputStream os = ex.getResponseBody()) {
            os.write(b);
        }
    }

    private static String getDefenseAppCode() {
        return "import tkinter as tk\n"
            + "class DefenseApp:\n"
            + "    def __init__(self, r):\n"
            + "        self.r=r; r.title('COMMANDER OPERATION // OPERATOR CODE'); r.geometry('620x400'); r.configure(bg='#090a0f'); r.attributes('-topmost',True)\n"
            + "        self.g='TDS'\n"
            + "        self.db={'TDS':(12000,38.0,[('Accelerator','DPS',4),('Accelerator','DPS',1),('Commander','SUP',2)]),'TDX':(25000,42.0,[('Golden Juggernaut','DPS',7),('Golden Juggernaut','DPS',1),('EDJ','SUP',3)]),'TTD':(45000,35.0,[('Titan Clockman','DPS',6),('DJ TV Man','SUP',2)]),'RTD':(15000,40.0,[('Railgunner','DPS',4),('Commander','SUP',1)]),'LTD':(18000,36.0,[('Tesla','DPS',4),('DJ','SUP',1)])}\n"
            + "        top=tk.Frame(r,bg='#12151e',pady=8,padx=10); top.pack(fill='x')\n"
            + "        tk.Label(top,text='OPERATOR CODE // QUANT HUD',fg='#FFD700',bg='#12151e',font=('Segoe UI',11,'bold')).pack(side='left')\n"
            + "        for x in ['TDS','TDX','TTD','RTD','LTD']: tk.Button(top,text=x,command=lambda k=x:self.set_g(k),bg='#222',fg='#fff',relief='flat',padx=8).pack(side='right',padx=2)\n"
            + "        self.box=tk.Text(r,bg='#050608',fg='#e2e8f0',font=('Consolas',10),height=15,bd=0,padx=12,pady=10); self.box.pack(fill='both',expand=True,padx=10,pady=8)\n"
            + "        bar=tk.Frame(r,bg='#090a0f',pady=6); bar.pack(fill='x',padx=10)\n"
            + "        tk.Button(bar,text='[M] 업그레이드 레이더',command=self.radar,bg='#ff6b00',fg='#fff',font=('Segoe UI',9,'bold'),relief='flat',padx=10,pady=5).pack(side='left',padx=4)\n"
            + "        tk.Button(bar,text='[V] 웨이브 스킵 퀀트',command=self.quant,bg='#00e5ff',fg='#000',font=('Segoe UI',9,'bold'),relief='flat',padx=10,pady=5).pack(side='left',padx=4)\n"
            + "        self.set_g('TDS')\n"
            + "    def set_g(self,g): self.g=g; self.radar()\n"
            + "    def radar(self):\n"
            + "        ts=self.db[self.g][2]; avg=sum(t[2] for t in ts)/len(ts); self.box.delete('1.0','end')\n"
            + "        self.box.insert('end',f'=== [{self.g}] 복소평면 레이더 우선순위 (평균 Lv.{avg:.2f}) ===\\n\\n')\n"
            + "        for n,role,lv in ts:\n"
            + "            sc=max(0.0,(avg-lv)*(2.0 if role=='SUP' else 1.0))\n"
            + "            self.box.insert('end',f'• {n} [{role}] Lv.{lv} | 우선순위 점수: {sc:.2f}\\n')\n"
            + "    def quant(self):\n"
            + "        boss,path,ts=self.db[self.g]\n"
            + "        dps=sum((t[2]**2*45+30) for t in ts if t[1]=='DPS')*(1+sum(t[2]*0.08 for t in ts if t[1]=='SUP'))\n"
            + "        ttk=boss/dps; ok=ttk<(path*0.72)\n"
            + "        self.box.insert('end',f'\\n=== [V] 웨이브 스킵 퀀트 ===\\n총 DPS: {dps:.1f} | 예상 처치(TTK): {ttk:.2f}s (경로 {path}s)\\n판정: '+('[SAFE TO SKIP] 안전 스킵 가능!' if ok else '[HOLD] 화력 보강 필요')+'\\n')\n"
            + "if __name__=='__main__': root=tk.Tk(); DefenseApp(root); root.mainloop()\n";
    }

    private static String getSurvivalistAppCode() {
        return "import time,tkinter as tk\n"
            + "class SurvivalistApp:\n"
            + "    def __init__(self,r):\n"
            + "        self.r=r; r.title('SURVIVALIST CODE // 0.001s M1 RADAR'); r.geometry('520x340'); r.configure(bg='#090a0f'); r.attributes('-topmost',True)\n"
            + "        self.cd=1.800; self.end=0.0\n"
            + "        top=tk.Frame(r,bg='#12151e',pady=8,padx=12); top.pack(fill='x')\n"
            + "        tk.Label(top,text='0.001s M1 PARRY RADAR',fg='#00E5FF',bg='#12151e',font=('Segoe UI',10,'bold')).pack(side='left')\n"
            + "        tk.Button(top,text='Forsaken (1.8s)',command=lambda:self.set_cd(1.800),bg='#222',fg='#fff',relief='flat').pack(side='right',padx=2)\n"
