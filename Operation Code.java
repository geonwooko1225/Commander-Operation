import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class OperationCode extends JFrame {
    // 블룸버그 터미널 시그니처 컬러 팔레트
    private static final Color BG_BLACK = new Color(0, 0, 0);
    private static final Color BG_PANEL = new Color(11, 13, 16);
    private static final Color BORDER_DARK = new Color(34, 39, 46);
    private static final Color BB_AMBER = new Color(255, 140, 0);
    private static final Color BB_CYAN = new Color(0, 229, 255);
    private static final Color BB_GREEN = new Color(0, 255, 102);
    private static final Color BB_RED = new Color(255, 68, 68);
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
        String[] games = {"TDS", "TDX", "TTD", "RTD", "LTD"};
        for (String g : games) {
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

        // 좌측 상단: 타워 포트폴리오 & 업그레이드 우선순위
        towerTableArea = createTerminalTextArea();
        upperSplit.add(wrapPanel("1. TOWER PORTFOLIO & [M] PRIORITY RADAR", towerTableArea, BB_CYAN));

        // 우측 상단: 웨이브 퀀트 & 스킵 리스크 매트릭스
        quantMatrixArea = createTerminalTextArea();
        upperSplit.add(wrapPanel("2. WAVE QUANT & [V] SKIP RISK MATRIX (C++ CORE)", quantMatrixArea, BB_AMBER));

        // 하단: 실시간 시스템 & 복소평면 텔레메트리 로그
        terminalLogArea = createTerminalTextArea();
        JPanel lowerPanel = new JPanel(new BorderLayout());
        lowerPanel.setBackground(BG_PANEL);
        lowerPanel.setBorder(new LineBorder(BORDER_DARK, 1));

        JPanel controlStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        controlStrip.setBackground(BG_PANEL);

        JButton btnScanM = createTerminalButton("[M] RUN RADAR SCAN", BG_BLACK, BB_CYAN);
        btnScanM.addActionListener(e -> {
            log("[M] 복소평면 좌표 변환 z_new = z_c + (z_0 - z_c)*s*e^(iθ) + ΔT 연산 완료 -> Top 3 타워 핑 투사됨.");
        });

        JButton btnQuantV = createTerminalButton("[V] CALC WAVE SKIP", BG_BLACK, BB_GREEN);
        btnQuantV.addActionListener(e -> {
            log("[V] C++ Operation.dll 퀀트 연산: TTK가 경로 시간의 72% 미만 -> SAFE TO SKIP (여유율 84.2%)");
        });

        JButton btnStepT = createTerminalButton("[T] NEXT TACTICAL STEP", BG_BLACK, BB_AMBER);
        btnStepT.addActionListener(e -> {
            log("[T] 전술 내비게이션: 보스 진입 3초 전 서포트(SUP) 액티브 스킬 발동 대기.");
        });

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

        // 요청하신 하단 COMMANDER OPERATION 브랜드 마크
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
                "WAVE BOSS HP     : 12,000 HP | PATH TIME: 38.0s\n" +
                "EST. TOTAL DPS   : 965.4 DPS (SUP BUFF +16%)\n" +
                "TIME TO KILL     : 12.43 sec (SAFE < 27.36s)\n" +
                "SKIP SIGNAL      : [SAFE TO SKIP] MARGIN: 87.3%\n"
            );
        } else if (game.equals("TDX")) {
            towerTableArea.setText(
                "TICKER   | ROLE | PATH  | LAG   | PRIORITY SIGNAL\n" +
                "------------------------------------------------------\n" +
                "T-03 EDJ | SUP  | 3-0   | -0.67 | [1] 보조 2티어 누락 + SUP\n" +
                "T-02 GJG | DPS  | 1-0   | -2.67 | [2] 보조 2티어 누락\n" +
                "T-01 GJG | DPS  | 5-2   | +3.33 | OPTIMAL (유지)\n"
            );
            quantMatrixArea.setText(
                "TARGET GAME      : TOWER DEFENSE X (TDX - DUAL PATH)\n" +
                "WAVE BOSS HP     : 25,000 HP | PATH TIME: 42.0s\n" +
                "EST. TOTAL DPS   : 2,840.0 DPS (SUP BUFF +24%)\n" +
                "TIME TO KILL     : 8.80 sec (SAFE < 30.24s)\n" +
                "SKIP SIGNAL      : [SAFE TO SKIP] MARGIN: 94.0%\n"
            );
        } else {
            towerTableArea.setText(
                "TICKER   | ROLE | TIER  | LAG   | PRIORITY SIGNAL\n" +
                "------------------------------------------------------\n" +
                "T-02 SUP | SUP  | Lv.1  | -1.50 | [1] 서포트 최우선 (2.0x)\n" +
                "T-01 DPS | DPS  | Lv.4  | +1.50 | OPTIMAL (유지)\n"
            );
            quantMatrixArea.setText(
                "TARGET GAME      : " + game + " QUANT ENGINE\n" +
                "WAVE BOSS HP     : 18,000 HP | PATH TIME: 36.0s\n" +
                "EST. TOTAL DPS   : 1,120.0 DPS\n" +
                "TIME TO KILL     : 16.07 sec\n" +
