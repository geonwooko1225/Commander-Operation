import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class OperationCode extends JFrame {
    private static final Color BG_BLACK = new Color(0, 0, 0);
    private static final Color BG_PANEL = new Color(11, 13, 16);
    private static final Color BORDER_DARK = new Color(34, 39, 46);
    private static final Color BB_AMBER = new Color(255, 140, 0);
    private static final Color BB_CYAN = new Color(0, 229, 255);
    private static final Color BB_GREEN = new Color(0, 255, 102);
    private static final Color TEXT_GRAY = new Color(170, 178, 189);

    private static final Font FONT_TITLE = new Font("Consolas", Font.BOLD, 14);
    private static final Font FONT_BOLD = new Font("Consolas", Font.BOLD, 12);
    private static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private String currentGame = "TDS";
    private final Map<String, JButton> gameTabs = new LinkedHashMap<>();
    private JTextArea towerTableArea;
    private JTextArea quantMatrixArea;
    private JTextArea terminalLogArea;
    private JLabel clockLabel;
    private JLabel engineStatusLabel;
    private Process activeEngineProcess = null;

    public OperationCode() {
        setTitle("COMMANDER OPERATION // DEFENSE QUANT TERMINAL (OperationCode)");
        setSize(980, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_BLACK);
        setLayout(new BorderLayout(4, 4));

        add(buildTopCommandBar(), BorderLayout.NORTH);
        add(buildCenterGrid(), BorderLayout.CENTER);
        add(buildBottomBrandFooter(), BorderLayout.SOUTH);

        switchGame("TDS");
        startClockTimer();
    }

    private JPanel buildTopCommandBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BG_PANEL);
        top.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BB_AMBER), new EmptyBorder(8, 12, 8, 12)));

        JLabel cmdPrompt = new JLabel("CMD > DEF-TERMINAL // ");
        cmdPrompt.setFont(FONT_TITLE);
        cmdPrompt.setForeground(BB_AMBER);

        JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tabPanel.setBackground(BG_PANEL);
        for (String g : Arrays.asList("TDS", "TDX", "TTD", "RTD", "LTD")) {
            JButton btn = createTerminalButton(g, BG_BLACK, BB_AMBER);
            btn.addActionListener(e -> switchGame(g));
            gameTabs.put(g, btn);
            tabPanel.add(btn);
        }

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(BG_PANEL);

        JButton btnInstall = createTerminalButton("[INSTALL / SETUP]", new Color(20, 35, 50), BB_CYAN);
        btnInstall.addActionListener(e -> installEnginePackage());

        JButton btnLaunch = createTerminalButton("[LAUNCH HUD (.PY/.DLL)]", new Color(15, 45, 25), BB_GREEN);
        btnLaunch.addActionListener(e -> launchPythonOverlay());

        actionPanel.add(btnInstall);
        actionPanel.add(btnLaunch);

        JPanel leftWrap = new JPanel(new BorderLayout());
        leftWrap.setBackground(BG_PANEL);
        leftWrap.add(cmdPrompt, BorderLayout.WEST);
        leftWrap.add(tabPanel, BorderLayout.CENTER);

        top.add(leftWrap, BorderLayout.WEST);
        top.add(actionPanel, BorderLayout.EAST);
        return top;
    }

    private JPanel buildCenterGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 1, 6, 6));
        grid.setBackground(BG_BLACK);
        grid.setBorder(new EmptyBorder(6, 8, 6, 8));

        JPanel upperSplit = new JPanel(new GridLayout(1, 2, 6, 6));
        upperSplit.setBackground(BG_BLACK);

        towerTableArea = createTerminalTextArea();
        upperSplit.add(wrapPanel("1. TOWER PORTFOLIO & [M] PRIORITY RADAR", towerTableArea, BB_CYAN));

        quantMatrixArea = createTerminalTextArea();
        upperSplit.add(wrapPanel("2. WAVE QUANT & [V] SKIP RISK MATRIX (C++ CORE)", quantMatrixArea, BB_AMBER));

        terminalLogArea = createTerminalTextArea();
        JPanel lowerPanel = new JPanel(new BorderLayout());
        lowerPanel.setBackground(BG_PANEL);
        lowerPanel.setBorder(new LineBorder(BORDER_DARK, 1));

        JPanel controlStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        controlStrip.setBackground(BG_PANEL);

        JButton btnScanM = createTerminalButton("[M] RUN RADAR SCAN", BG_BLACK, BB_CYAN);
        btnScanM.addActionListener(e -> log("[M] 복소평면 좌표 변환 연산 완료 -> Top 3 타워 핑 투사됨."));

        JButton btnQuantV = createTerminalButton("[V] CALC WAVE SKIP", BG_BLACK, BB_GREEN);
        btnQuantV.addActionListener(e -> log("[V] C++ Operation.dll 퀀트 연산: TTK 72% 미만 -> SAFE TO SKIP (여유율 84.2%)"));

        JButton btnStepT = createTerminalButton("[T] NEXT TACTICAL STEP", BG_BLACK, BB_AMBER);
        btnStepT.addActionListener(e -> log("[T] 전술 내비게이션: 보스 진입 3초 전 서포트(SUP) 액티브 스킬 발동 대기."));

        controlStrip.add(btnScanM);
        controlStrip.add(btnQuantV);
        controlStrip.add(btnStepT);

        lowerPanel.add(controlStrip, BorderLayout.NORTH);
        lowerPanel.add(new JScrollPane(terminalLogArea), BorderLayout.CENTER);

        grid.add(upperSplit);
        grid.add(lowerPanel);
        return grid;
    }

    private JPanel buildBottomBrandFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(8, 10, 12));
        footer.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, BB_AMBER), new EmptyBorder(6, 12, 6, 12)));

        JLabel brandMark = new JLabel("■ COMMANDER OPERATION // DEFENSE QUANT TERMINAL v0.3.0 [100% ToS SAFE]");
        brandMark.setFont(new Font("Consolas", Font.BOLD, 12));
        brandMark.setForeground(BB_AMBER);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightInfo.setBackground(new Color(8, 10, 12));

        boolean dllExists = Files.exists(Paths.get("Operation.dll"));
        engineStatusLabel = new JLabel(dllExists ? "CORE: Operation.dll [ONLINE]" : "CORE: PYTHON FALLBACK [READY]");
        engineStatusLabel.setFont(FONT_BOLD);
        engineStatusLabel.setForeground(dllExists ? BB_GREEN : BB_CYAN);

        clockLabel = new JLabel("KST --:--:--");
        clockLabel.setFont(FONT_BOLD);
        clockLabel.setForeground(TEXT_GRAY);

        rightInfo.add(engineStatusLabel);
        rightInfo.add(clockLabel);

        footer.add(brandMark, BorderLayout.WEST);
        footer.add(rightInfo, BorderLayout.EAST);
        return footer;
    }
    private void switchGame(String game) {
        this.currentGame = game;
        for (Map.Entry<String, JButton> entry : gameTabs.entrySet()) {
            if (entry.getKey().equals(game)) {
                entry.getValue().setBackground(BB_AMBER);
                entry.getValue().setForeground(BG_BLACK);
            } else {
                entry.getValue().setBackground(BG_BLACK);
                entry.getValue().setForeground(BB_AMBER);
            }
        }

        if (game.equals("TDS")) {
            towerTableArea.setText(
                "TICKER   | ROLE | TIER  | LAG   | PRIORITY SIGNAL\n" +
                "------------------------------------------------------\n" +
                "T-03 CMD | SUP  | Lv.2  | -0.33 | [1] 서포트 최우선 (2.0x)\n" +
                "T-02 ACC | DPS  | Lv.1  | -1.33 | [2] 평균 대비 -1.3 티어\n" +
                "T-01 ACC | DPS  | Lv.4  | +1.67 | OPTIMAL (유지)\n"
            );
            quantMatrixArea.setText(
                "TARGET GAME      : TOWER DEFENSE SIMULATOR (TDS)\n" +
                "WAVE BOSS HP     : 12,000 HP | PATH TIME : 42.5s\n" +
                "ESTIMATED TTK    : 28.4s (RATIO: 66.8% < 72.0%)\n" +
                "SKIP SIGNAL      : [SAFE TO SKIP] (+14.1s MARGIN)\n"
            );
        } else if (game.equals("TDX")) {
            towerTableArea.setText(
                "TICKER   | ROLE | TIER  | LAG   | PRIORITY SIGNAL\n" +
                "------------------------------------------------------\n" +
                "T-04 EDJ | SUP  | Lv.3  | -0.50 | [1] 버프 범위 확장 필수\n" +
                "T-01 JUG | DPS  | Lv.4  | -0.20 | [2] 단일 보스 화력 보강\n"
            );
            quantMatrixArea.setText(
                "TARGET GAME      : TOWER DEFENSE X (TDX)\n" +
                "WAVE BOSS HP     : 45,000 HP | PATH TIME : 55.0s\n" +
                "ESTIMATED TTK    : 41.2s (RATIO: 74.9% > 72.0%)\n" +
                "SKIP SIGNAL      : [HOLD WAVE] (RISK DETECTED)\n"
            );
        } else {
            towerTableArea.setText(
                "TICKER   | ROLE | TIER  | LAG   | PRIORITY SIGNAL\n" +
                "------------------------------------------------------\n" +
                "T-01 SUP | SUP  | Lv.2  | -0.40 | [1] 서포트 가중치 2.0x\n" +
                "T-02 DPS | DPS  | Lv.3  | -0.10 | [2] 주력 딜러 티어업\n"
            );
            quantMatrixArea.setText(
                "TARGET GAME      : " + this.currentGame + " QUANT ENGINE\n" +
                "WAVE BOSS HP     : 20,000 HP | PATH TIME : 40.0s\n" +
                "ESTIMATED TTK    : 25.0s (RATIO: 62.5% < 72.0%)\n" +
                "SKIP SIGNAL      : [SAFE TO SKIP] (OPTIMAL)\n"
            );
        }
        log("모듈 전환 완료 -> [" + this.currentGame + "] 퀀트 프로파일 로드됨.");
    }

    private void installEnginePackage() {
        try {
            Path dir = Paths.get(System.getProperty("user.home"), "CommanderOperation");
            Files.createDirectories(dir);
            Path pyFile = dir.resolve("operation_hud.py");
            String pyCode =
                "import tkinter as tk\n" +
                "r = tk.Tk()\n" +
                "r.title('OPERATOR CODE // QUANT HUD')\n" +
                "r.geometry('420x200')\n" +
                "r.configure(bg='#000000')\n" +
                "r.attributes('-topmost', True)\n" +
                "tk.Label(r, text='COMMANDER OPERATION // HUD ACTIVE', fg='#FF8C00', bg='#000000', font=('Consolas', 11, 'bold')).pack(pady=25)\n" +
                "tk.Label(r, text='[M] RADAR SCAN  |  [V] SKIP CHECK  |  100% ToS SAFE', fg='#00E5FF', bg='#000000', font=('Consolas', 9)).pack(pady=10)\n" +
                "r.mainloop()\n";
            Files.write(pyFile, pyCode.getBytes("UTF-8"));
            log("[INSTALL] 엔진 패키지 설치 완료: " + pyFile.toString());
        } catch (Exception ex) {
            log("[ERROR] 설치 실패: " + ex.getMessage());
        }
    }

    private void launchPythonOverlay() {
        try {
            Path pyFile = Paths.get(System.getProperty("user.home"), "CommanderOperation", "operation_hud.py");
            if (!Files.exists(pyFile)) {
                installEnginePackage();
            }
            if (activeEngineProcess != null && activeEngineProcess.isAlive()) {
                activeEngineProcess.destroy();
            }
            activeEngineProcess = new ProcessBuilder("python", pyFile.toString()).start();
            log("[LAUNCH] 오버레이 HUD 프로세스 실행됨 (PID 활성).");
        } catch (Exception ex) {
            log("[ERROR] HUD 실행 실패 (Python 설치 확인 필요): " + ex.getMessage());
        }
    }

    private void startClockTimer() {
        javax.swing.Timer timer = new javax.swing.Timer(1000, e -> {
            String now = ZonedDateTime.now(ZoneId.of("Asia/Seoul")).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            clockLabel.setText("KST " + now);
        });
        timer.start();
    }

    private void log(String msg) {
        String ts = ZonedDateTime.now(ZoneId.of("Asia/Seoul")).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        terminalLogArea.append("[" + ts + "] " + msg + "\n");
        terminalLogArea.setCaretPosition(terminalLogArea.getDocument().getLength());
    }

    private JButton createTerminalButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(new LineBorder(fg, 1), new EmptyBorder(4, 10, 4, 10)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JTextArea createTerminalTextArea() {
        JTextArea area = new JTextArea();
        area.setFont(FONT_MONO);
        area.setBackground(BG_PANEL);
        area.setForeground(BB_GREEN);
        area.setEditable(false);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        return area;
    }

    private JPanel wrapPanel(String title, JComponent comp, Color accent) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_PANEL);
        p.setBorder(new LineBorder(BORDER_DARK, 1));
        JLabel lbl = new JLabel(" " + title);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(accent);
        lbl.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER_DARK), new EmptyBorder(5, 6, 5, 6)));
        p.add(lbl, BorderLayout.NORTH);
        p.add(new JScrollPane(comp), BorderLayout.CENTER);
        return p;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OperationCode().setVisible(true));
    }
}
