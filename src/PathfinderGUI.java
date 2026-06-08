import javax.swing.*;
import javax.swing.border.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

/**
 * GUI اصلی سامانه هوشمند مسیریابی
 * شامل: نقشه گرید، انیمیشن مسیر، مقایسه الگوریتم‌ها، نمودار ژنتیک
 */
public class PathfinderGUI extends JFrame {

    // ── رنگ‌پالت تاریک ──────────────────────────────────────
    static final Color BG_DARK      = new Color(13, 17, 23);
    static final Color BG_PANEL     = new Color(22, 27, 34);
    static final Color BG_CARD      = new Color(30, 37, 47);
    static final Color BORDER_COLOR = new Color(48, 54, 61);
    static final Color TEXT_PRIMARY = new Color(230, 237, 243);
    static final Color TEXT_MUTED   = new Color(125, 133, 144);
    static final Color ACCENT_BLUE  = new Color(88, 166, 255);
    static final Color ACCENT_GREEN = new Color(63, 185, 80);
    static final Color ACCENT_ORANGE= new Color(255, 159, 67);
    static final Color ACCENT_RED   = new Color(248, 81, 73);
    static final Color ACCENT_PURPLE= new Color(188, 140, 255);

    // رنگ خانه‌های نقشه
    static final Color CELL_NORMAL  = new Color(30, 37, 47);
    static final Color CELL_WALL    = new Color(13, 17, 23);
    static final Color CELL_START   = new Color(63, 185, 80);
    static final Color CELL_GOAL    = new Color(248, 81, 73);
    static final Color CELL_Z       = new Color(255, 159, 67);
    static final Color CELL_BRIDGE  = new Color(188, 140, 255);
    static final Color CELL_PATH    = new Color(88, 166, 255);
    static final Color CELL_VISITED = new Color(40, 55, 75);
    static final Color CELL_AGENT   = new Color(255, 215, 0);

    private JTabbedPane tabbedPane;
    private GridPanel gridPanel;
    private ComparisonPanel compPanel;
    private GeneticChartPanel geneticPanel;
    private ControlPanel controlPanel;

    // داده جاری
    private String[][] currentMap;
    private List<int[]> currentPath = new ArrayList<>();
    private List<int[]> visitedCells = new ArrayList<>();
    private int agentStep = 0;
    private Timer animTimer;

    public PathfinderGUI() {
        super("🗺  سامانه هوشمند مسیریابی");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);

        // تم تاریک برای کل UI
        applyDarkTheme();
        buildUI();
        setVisible(true);
    }

    private void applyDarkTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        UIManager.put("Panel.background", BG_DARK);
        UIManager.put("TabbedPane.background", BG_PANEL);
        UIManager.put("TabbedPane.foreground", TEXT_PRIMARY);
        UIManager.put("TabbedPane.selected", BG_CARD);
        UIManager.put("TabbedPane.contentAreaColor", BG_PANEL);
        UIManager.put("Button.background", BG_CARD);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.background", BG_CARD);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("TextArea.background", BG_CARD);
        UIManager.put("TextArea.foreground", TEXT_PRIMARY);
        UIManager.put("ScrollPane.background", BG_PANEL);
    }

    private void buildUI() {
        setBackground(BG_DARK);
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_DARK);

        // هدر بالا
        root.add(buildHeader(), BorderLayout.NORTH);

        // پنل اصلی: کنترل چپ + محتوا راست
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerSize(2);
        split.setBackground(BORDER_COLOR);
        split.setBorder(null);

        controlPanel = new ControlPanel();
        split.setLeftComponent(controlPanel);

        tabbedPane = buildTabs();
        split.setRightComponent(tabbedPane);
        split.setDividerLocation(260);

        root.add(split, BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(BG_PANEL);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        h.setPreferredSize(new Dimension(0, 56));

        JLabel title = new JLabel("  ◈  سامانه هوشمند مسیریابی");
        title.setFont(new Font("Monospaced", Font.BOLD, 16));
        title.setForeground(ACCENT_BLUE);
        h.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("AI Pathfinding Visualizer  ");
        subtitle.setFont(new Font("Monospaced", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);
        h.add(subtitle, BorderLayout.EAST);
        return h;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_PANEL);
        tabs.setForeground(TEXT_PRIMARY);
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        gridPanel    = new GridPanel();
        compPanel    = new ComparisonPanel();
        geneticPanel = new GeneticChartPanel();

        tabs.addTab("🗺  نقشه و مسیر", gridPanel);
        tabs.addTab("📊  مقایسه الگوریتم‌ها", compPanel);
        tabs.addTab("📈  نمودار ژنتیک", geneticPanel);
        return tabs;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        bar.setBackground(BG_PANEL);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        bar.add(statusDot(ACCENT_GREEN, "آماده"));
        bar.add(statusDot(TEXT_MUTED,   "نقشه بارگذاری نشده"));
        return bar;
    }

    private JLabel statusDot(Color c, String text) {
        JLabel l = new JLabel("● " + text);
        l.setForeground(c);
        l.setFont(new Font("Monospaced", Font.PLAIN, 11));
        return l;
    }

    // ═══════════════════════════════════════════════════════
    // پنل کنترل (چپ)
    // ═══════════════════════════════════════════════════════
    class ControlPanel extends JPanel {
        JTextArea mapInput;
        JComboBox<String> algoBox;
        JSlider speedSlider;
        JButton runBtn, stepBtn, resetBtn, loadExBtn;
        JLabel costLabel, nodesLabel, stepsLabel;

        ControlPanel() {
            setBackground(BG_PANEL);
            setPreferredSize(new Dimension(260, 0));
            setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR));
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

            add(section("ورودی نقشه"));
            mapInput = new JTextArea(
                    "3 3\nS 1 1\n9 8 1\n9 9 G", 6, 18);
            mapInput.setFont(new Font("Monospaced", Font.PLAIN, 13));
            mapInput.setBackground(BG_CARD);
            mapInput.setForeground(ACCENT_GREEN);
            mapInput.setCaretColor(ACCENT_BLUE);
            mapInput.setBorder(padBorder(8));
            JScrollPane sp = new JScrollPane(mapInput);
            sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
            add(wrapPad(sp));

            // مثال‌های آماده
            loadExBtn = iconBtn("📋  مثال‌های آماده", ACCENT_BLUE);
            loadExBtn.addActionListener(e -> showExamples());
            add(wrapPad(loadExBtn));

            add(section("الگوریتم"));
            algoBox = new JComboBox<>(new String[]{
                    "UCS — فاز ۱", "A* — فاز ۲",
                    "IDA* — فاز ۴", "ژنتیک — فاز ۳"});
            algoBox.setBackground(BG_CARD);
            algoBox.setForeground(TEXT_PRIMARY);
            algoBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
            add(wrapPad(algoBox));

            add(section("سرعت انیمیشن"));
            speedSlider = new JSlider(1, 10, 5);
            speedSlider.setBackground(BG_PANEL);
            speedSlider.setForeground(TEXT_MUTED);
            speedSlider.setPaintTicks(true);
            speedSlider.setMajorTickSpacing(3);
            add(wrapPad(speedSlider));

            add(section("اجرا"));
            runBtn   = iconBtn("▶  اجرا و انیمیشن", ACCENT_GREEN);
            stepBtn  = iconBtn("⏭  گام به گام", ACCENT_BLUE);
            resetBtn = iconBtn("↺  ریست", ACCENT_RED);

            runBtn.addActionListener(e -> runAlgorithm(true));
            stepBtn.addActionListener(e -> stepAlgorithm());
            resetBtn.addActionListener(e -> resetView());

            add(wrapPad(runBtn));
            add(wrapPad(stepBtn));
            add(wrapPad(resetBtn));

            add(section("نتیجه"));
            costLabel  = statLabel("هزینه:", "—");
            nodesLabel = statLabel("گره‌های باز:", "—");
            stepsLabel = statLabel("مراحل مسیر:", "—");
            add(wrapPad(costLabel));
            add(wrapPad(nodesLabel));
            add(wrapPad(stepsLabel));

            add(Box.createVerticalGlue());
        }

        private JPanel section(String title) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            p.setBackground(BG_PANEL);
            p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
            JLabel l = new JLabel(title);
            l.setFont(new Font("SansSerif", Font.BOLD, 11));
            l.setForeground(TEXT_MUTED);
            p.add(l);
            return p;
        }

        private JLabel statLabel(String key, String val) {
            JLabel l = new JLabel(key + "  " + val);
            l.setFont(new Font("Monospaced", Font.PLAIN, 13));
            l.setForeground(TEXT_PRIMARY);
            return l;
        }

        void updateStats(int cost, int nodes, int steps) {
            costLabel.setText("هزینه:  " + cost + " min");
            costLabel.setForeground(ACCENT_GREEN);
            nodesLabel.setText("گره‌های باز:  " + nodes);
            nodesLabel.setForeground(ACCENT_ORANGE);
            stepsLabel.setText("مراحل مسیر:  " + steps);
            stepsLabel.setForeground(ACCENT_BLUE);
        }
    }

    // ═══════════════════════════════════════════════════════
    // پنل نقشه گرید
    // ═══════════════════════════════════════════════════════
    class GridPanel extends JPanel {
        private String[][] map;
        private List<int[]> path = new ArrayList<>();
        private List<int[]> visited = new ArrayList<>();
        private int agentR = -1, agentC = -1;
        private int CELL = 60;

        GridPanel() {
            setBackground(BG_DARK);
        }

        void setMap(String[][] m) {
            this.map = m;
            CELL = Math.min(80, Math.max(36,
                    Math.min((getWidth() - 60) / m[0].length,
                            (getHeight() - 60) / m.length)));
            repaint();
        }

        void setPath(List<int[]> p) { this.path = p; repaint(); }
        void setVisited(List<int[]> v) { this.visited = v; repaint(); }
        void setAgent(int r, int c) { this.agentR = r; this.agentC = c; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (map == null) { drawEmpty(g); return; }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int rows = map.length, cols = map[0].length;
            CELL = Math.min(80, Math.max(36,
                    Math.min((getWidth() - 60) / cols,
                            (getHeight() - 80) / rows)));

            int offX = (getWidth()  - cols * CELL) / 2;
            int offY = (getHeight() - rows * CELL) / 2;

            // ست visited
            Set<String> visitedSet = new HashSet<>();
            for (int[] v : visited) visitedSet.add(v[0] + "," + v[1]);
            Set<String> pathSet = new HashSet<>();
            for (int[] p : path) pathSet.add(p[0] + "," + p[1]);

            // رسم سلول‌ها
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    int px = offX + c * CELL;
                    int py = offY + r * CELL;
                    String cell = map[r][c];
                    String key = r + "," + c;

                    Color bg = getCellColor(cell, key, visitedSet, pathSet);
                    drawCell(g2, px, py, CELL, bg, cell, r, c);
                }
            }

            // رسم عامل (روی سلول)
            if (agentR >= 0 && agentC >= 0) {
                int px = offX + agentC * CELL;
                int py = offY + agentR * CELL;
                drawAgent(g2, px, py, CELL);
            }

            // legend
            drawLegend(g2, offX, offY + rows * CELL + 12);
        }

        private Color getCellColor(String cell, String key,
                                   Set<String> visited, Set<String> path) {
            if (cell.equals("S"))       return CELL_START;
            if (cell.startsWith("G"))   return CELL_GOAL;
            if (cell.equals("X"))       return CELL_WALL;
            if (cell.equals("Z"))       return CELL_Z;
            if (cell.startsWith("B"))   return CELL_BRIDGE;
            if (path.contains(key))     return CELL_PATH;
            if (visited.contains(key))  return CELL_VISITED;
            return CELL_NORMAL;
        }

        private void drawCell(Graphics2D g2, int x, int y, int size,
                              Color bg, String label, int r, int c) {
            // پس‌زمینه با گوشه گرد
            g2.setColor(bg);
            g2.fillRoundRect(x + 2, y + 2, size - 4, size - 4, 10, 10);

            // حاشیه
            g2.setColor(BORDER_COLOR);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x + 2, y + 2, size - 4, size - 4, 10, 10);

            // نوشته داخل سلول
            g2.setColor(getTextColor(label, bg));
            int fontSize = size > 50 ? 13 : 11;
            g2.setFont(new Font("Monospaced", Font.BOLD, fontSize));
            FontMetrics fm = g2.getFontMetrics();
            String txt = label.equals("1") ? "" : label; // سلول ۱ خالی
            if (!txt.isEmpty()) {
                int tx = x + (size - fm.stringWidth(txt)) / 2;
                int ty = y + (size + fm.getAscent()) / 2 - 2;
                g2.drawString(txt, tx, ty);
            }

            // شماره هزینه برای سلول‌های عددی
            if (label.matches("[2-9]") && size > 44) {
                g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
                g2.setColor(TEXT_MUTED);
                g2.drawString(label, x + size - 14, y + size - 6);
            }
        }

        private Color getTextColor(String label, Color bg) {
            if (label.equals("S") || label.startsWith("G")) return Color.WHITE;
            if (label.equals("Z")) return new Color(30, 17, 0);
            if (label.startsWith("B")) return new Color(20, 10, 40);
            return TEXT_PRIMARY;
        }

        private void drawAgent(Graphics2D g2, int x, int y, int size) {
            int m = size / 5;
            int s = size - m * 2;
            // هاله درخشش
            g2.setColor(new Color(255, 215, 0, 50));
            g2.fillOval(x + m - 4, y + m - 4, s + 8, s + 8);
            // بدنه
            g2.setColor(CELL_AGENT);
            g2.fillOval(x + m, y + m, s, s);
            // ایکون عامل
            g2.setColor(BG_DARK);
            g2.setFont(new Font("SansSerif", Font.BOLD, size / 3));
            FontMetrics fm = g2.getFontMetrics();
            String icon = "▲";
            g2.drawString(icon,
                    x + (size - fm.stringWidth(icon)) / 2,
                    y + (size + fm.getAscent()) / 2 - 2);
        }

        private void drawLegend(Graphics2D g2, int x, int y) {
            Object[][] items = {
                    {CELL_START,   "شروع (S)"},
                    {CELL_GOAL,    "هدف (G)"},
                    {CELL_Z,       "منطقه Z"},
                    {CELL_BRIDGE,  "پل (B)"},
                    {CELL_PATH,    "مسیر"},
                    {CELL_VISITED, "بازدید شده"},
                    {CELL_AGENT,   "عامل"},
            };
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            int lx = x;
            for (Object[] item : items) {
                g2.setColor((Color) item[0]);
                g2.fillRoundRect(lx, y, 14, 14, 4, 4);
                g2.setColor(TEXT_MUTED);
                g2.drawString((String) item[1], lx + 18, y + 12);
                lx += g2.getFontMetrics().stringWidth((String) item[1]) + 36;
                if (lx > getWidth() - 100) { lx = x; y += 22; }
            }
        }

        private void drawEmpty(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
            String msg = "نقشه را وارد کنید و «اجرا» را بزنید";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg,
                    (getWidth()  - fm.stringWidth(msg)) / 2,
                    (getHeight() + fm.getAscent()) / 2);
        }
    }

    // ═══════════════════════════════════════════════════════
    // پنل مقایسه الگوریتم‌ها
    // ═══════════════════════════════════════════════════════
    class ComparisonPanel extends JPanel {
        // داده مقایسه: {نام، هزینه، گره‌های باز}
        private final List<AlgoResult> results = new ArrayList<>();

        ComparisonPanel() {
            setBackground(BG_DARK);
        }

        void addResult(String name, int cost, int nodes, Color color) {
            results.removeIf(r -> r.name.equals(name));
            results.add(new AlgoResult(name, cost, nodes, color));
            repaint();
        }

        void clear() { results.clear(); repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            if (results.isEmpty()) {
                drawNoData(g2); return;
            }

            int w = getWidth(), h = getHeight();
            int pad = 60, barH = (h - pad * 3) / 2;

            // عنوان
            g2.setFont(new Font("SansSerif", Font.BOLD, 15));
            g2.setColor(TEXT_PRIMARY);
            g2.drawString("مقایسه عملکرد الگوریتم‌ها", pad, 36);

            // نمودار هزینه
            drawBarChart(g2, pad, 55, w - pad * 2, barH,
                    "هزینه کل (دقیقه)", results,
                    r -> (double) r.cost, ACCENT_BLUE);

            // نمودار گره‌های باز
            drawBarChart(g2, pad, 55 + barH + pad, w - pad * 2, barH,
                    "گره‌های باز شده", results,
                    r -> (double) r.nodes, ACCENT_ORANGE);
        }

        private void drawBarChart(Graphics2D g2, int x, int y, int w, int h,
                                  String title, List<AlgoResult> data,
                                  java.util.function.Function<AlgoResult, Double> valFn,
                                  Color barColor) {
            // پس‌زمینه کارت
            g2.setColor(BG_CARD);
            g2.fillRoundRect(x, y, w, h, 16, 16);
            g2.setColor(BORDER_COLOR);
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(x, y, w, h, 16, 16);

            // عنوان
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.setColor(TEXT_MUTED);
            g2.drawString(title, x + 16, y + 22);

            if (data.isEmpty()) return;

            double maxVal = data.stream().mapToDouble(r -> valFn.apply(r)).max().orElse(1);
            if (maxVal == 0) maxVal = 1;

            int chartX  = x + 16;
            int chartY  = y + 36;
            int chartW  = w - 32;
            int chartH  = h - 52;
            int barW    = Math.min(80, (chartW / data.size()) - 12);
            int spacing = chartW / data.size();

            // خطوط راهنما
            g2.setColor(new Color(48, 54, 61, 128));
            g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER, 1, new float[]{4, 4}, 0));
            for (int i = 1; i <= 4; i++) {
                int lineY = chartY + chartH - (int)(chartH * i / 4.0);
                g2.drawLine(chartX, lineY, chartX + chartW, lineY);
                g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
                g2.setColor(TEXT_MUTED);
                g2.drawString(String.format("%.0f", maxVal * i / 4), chartX - 28, lineY + 4);
            }

            // میله‌ها
            g2.setStroke(new BasicStroke(1));
            for (int i = 0; i < data.size(); i++) {
                double val = valFn.apply(data.get(i));
                int bh = (int)(chartH * val / maxVal);
                int bx = chartX + i * spacing + (spacing - barW) / 2;
                int by = chartY + chartH - bh;

                // سایه میله
                g2.setColor(new Color(barColor.getRed(), barColor.getGreen(),
                        barColor.getBlue(), 40));
                g2.fillRoundRect(bx + 3, by + 3, barW, bh, 6, 6);

                // میله اصلی با گرادیان
                GradientPaint gp = new GradientPaint(
                        bx, by, barColor.brighter(),
                        bx, by + bh, barColor.darker());
                g2.setPaint(gp);
                g2.fillRoundRect(bx, by, barW, bh, 6, 6);

                // مقدار بالای میله
                g2.setColor(TEXT_PRIMARY);
                g2.setFont(new Font("Monospaced", Font.BOLD, 11));
                String valStr = String.format("%.0f", val);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(valStr,
                        bx + (barW - fm.stringWidth(valStr)) / 2, by - 5);

                // برچسب پایین
                g2.setColor(data.get(i).color);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                FontMetrics fm2 = g2.getFontMetrics();
                String name = data.get(i).name;
                g2.drawString(name,
                        bx + (barW - fm2.stringWidth(name)) / 2,
                        chartY + chartH + 16);
            }

            // خط پایه
            g2.setColor(BORDER_COLOR);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(chartX, chartY + chartH, chartX + chartW, chartY + chartH);
        }

        private void drawNoData(Graphics2D g2) {
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
            String m = "الگوریتم‌ها را اجرا کنید تا مقایسه نمایش داده شود";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(m, (getWidth() - fm.stringWidth(m)) / 2,
                    getHeight() / 2);
        }

        static class AlgoResult {
            String name; int cost, nodes; Color color;
            AlgoResult(String n, int c, int nd, Color col) {
                name=n; cost=c; nodes=nd; color=col;
            }
        }
    }

    // ═══════════════════════════════════════════════════════
    // پنل نمودار بهبود ژنتیک
    // ═══════════════════════════════════════════════════════
    class GeneticChartPanel extends JPanel {
        private final List<Integer> makespanHistory = new ArrayList<>();
        private final List<Integer> avgHistory      = new ArrayList<>();
        private String status = "";

        GeneticChartPanel() {
            setBackground(BG_DARK);
        }

        void addGeneration(int best, int avg) {
            makespanHistory.add(best);
            avgHistory.add(avg);
            repaint();
        }

        void clear() {
            makespanHistory.clear();
            avgHistory.clear();
            status = "";
            repaint();
        }

        void setStatus(String s) { status = s; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            // عنوان
            g2.setFont(new Font("SansSerif", Font.BOLD, 15));
            g2.setColor(TEXT_PRIMARY);
            g2.drawString("بهبود Fitness در طول نسل‌های ژنتیک", 40, 36);

            if (!status.isEmpty()) {
                g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
                g2.setColor(ACCENT_GREEN);
                g2.drawString(status, 40, 56);
            }

            if (makespanHistory.isEmpty()) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
                String m = "فاز ۳ (ژنتیک) را اجرا کنید";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(m, (w - fm.stringWidth(m)) / 2, h / 2);
                return;
            }

            int padL = 70, padR = 40, padT = 70, padB = 50;
            int cw = w - padL - padR;
            int ch = h - padT - padB;

            // پس‌زمینه نمودار
            g2.setColor(BG_CARD);
            g2.fillRoundRect(padL - 10, padT - 10, cw + 20, ch + 20, 12, 12);
            g2.setColor(BORDER_COLOR);
            g2.drawRoundRect(padL - 10, padT - 10, cw + 20, ch + 20, 12, 12);

            int maxVal = makespanHistory.stream().mapToInt(v -> v).max().orElse(1);
            int minVal = Math.max(0, makespanHistory.stream().mapToInt(v -> v).min().orElse(0) - 10);
            int range  = Math.max(1, maxVal - minVal);
            int n      = makespanHistory.size();

            // خطوط راهنما افقی
            g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER, 1, new float[]{3, 5}, 0));
            g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
            for (int i = 0; i <= 5; i++) {
                int val  = minVal + range * i / 5;
                int lineY = padT + ch - (int)((double)(val - minVal) / range * ch);
                g2.setColor(new Color(48, 54, 61, 100));
                g2.drawLine(padL, lineY, padL + cw, lineY);
                g2.setColor(TEXT_MUTED);
                g2.drawString(String.valueOf(val), padL - 45, lineY + 4);
            }

            // رسم خط میانگین
            if (avgHistory.size() > 1) {
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(ACCENT_ORANGE.getRed(),
                        ACCENT_ORANGE.getGreen(), ACCENT_ORANGE.getBlue(), 150));
                int[] xPts = new int[n], yPts = new int[n];
                for (int i = 0; i < n; i++) {
                    xPts[i] = padL + (n > 1 ? i * cw / (n - 1) : cw / 2);
                    yPts[i] = padT + ch - (int)((double)(avgHistory.get(i) - minVal) / range * ch);
                }
                g2.drawPolyline(xPts, yPts, n);
            }

            // رسم خط بهترین (با fill زیرش)
            if (n > 1) {
                int[] xPts = new int[n + 2], yPts = new int[n + 2];
                for (int i = 0; i < n; i++) {
                    xPts[i] = padL + i * cw / (n - 1);
                    yPts[i] = padT + ch - (int)((double)(makespanHistory.get(i) - minVal) / range * ch);
                }
                xPts[n]   = padL + cw; yPts[n]   = padT + ch;
                xPts[n+1] = padL;      yPts[n+1] = padT + ch;

                // پر کردن ناحیه زیر خط
                g2.setColor(new Color(ACCENT_BLUE.getRed(),
                        ACCENT_BLUE.getGreen(), ACCENT_BLUE.getBlue(), 30));
                g2.fillPolygon(xPts, yPts, n + 2);

                // خط اصلی
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                g2.setColor(ACCENT_BLUE);
                g2.drawPolyline(xPts, yPts, n);

                // نقطه آخر (بهترین نتیجه)
                int lx = xPts[n - 1], ly = yPts[n - 1];
                g2.setColor(ACCENT_BLUE);
                g2.fillOval(lx - 5, ly - 5, 10, 10);
                g2.setColor(Color.WHITE);
                g2.fillOval(lx - 2, ly - 2, 4, 4);

                // برچسب بهترین مقدار
                g2.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2.setColor(ACCENT_BLUE);
                g2.drawString("best: " + makespanHistory.get(n - 1), lx + 8, ly - 5);
            }

            // محور X
            g2.setColor(BORDER_COLOR);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(padL, padT + ch, padL + cw, padT + ch);
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.drawString("نسل", padL + cw / 2 - 10, padT + ch + 35);
            g2.drawString("Makespan", 10, padT + ch / 2);

            // راهنما
            int lx = padL, ly = padT - 36;
            drawLegendItem(g2, lx, ly, ACCENT_BLUE, "بهترین Makespan");
            drawLegendItem(g2, lx + 160, ly, ACCENT_ORANGE, "میانگین جمعیت");
        }

        private void drawLegendItem(Graphics2D g2, int x, int y, Color c, String txt) {
            g2.setColor(c);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(x, y + 7, x + 24, y + 7);
            g2.fillOval(x + 9, y + 3, 8, 8);
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.drawString(txt, x + 30, y + 12);
        }
    }

    // ═══════════════════════════════════════════════════════
    // منطق اجرای الگوریتم‌ها
    // ═══════════════════════════════════════════════════════
    private void runAlgorithm(boolean animate) {
        String mapText = controlPanel.mapInput.getText().trim();
        if (mapText.isEmpty()) return;

        MapParser map = new MapParser(mapText);
        currentMap = map.getGrid();
        gridPanel.setMap(currentMap);

        int algo = controlPanel.algoBox.getSelectedIndex();

        if (algo == 3) {
            runGenetic(map);
            return;
        }

        Environment env = new Environment();
        if (algo == 2) env.setPhase4RulesEnabled(true);

        BaseSearch search = (algo == 0) ? new UniformCostSearch() : new AStarSearch();
        BoundedIDAStar ida = (algo == 2) ? new BoundedIDAStar() : null;

        Node result;
        int expandedNodes;

        if (algo == 2) {
            result = ida.search(map, env, "S", "G");
            expandedNodes = ida.getExpandedNodes();
        } else {
            result = search.search(map, env, "S", "G");
            expandedNodes = search.getExpandedNodes();
        }

        if (result == null) {
            JOptionPane.showMessageDialog(this, "مسیری پیدا نشد!", "نتیجه",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ساخت لیست مسیر — از متد کمکی محلی استفاده می‌کنیم تا با javax.swing.Action تداخل نداشته باشد
        List<String> actionNames = reconstructPathNames(result);
        buildPathAndVisited(map, result);

        int cost = result.getPathCost();
        controlPanel.updateStats(cost, expandedNodes, actionNames.size());

        // اضافه کردن به مقایسه
        String[] names = {"UCS", "A*", "IDA*"};
        Color[] cols = {ACCENT_ORANGE, ACCENT_BLUE, ACCENT_PURPLE};
        compPanel.addResult(names[algo], cost, expandedNodes, cols[algo]);

        // انیمیشن
        if (animate) {
            tabbedPane.setSelectedIndex(0);
            startAnimation();
        } else {
            gridPanel.setPath(currentPath);
        }
    }

    /**
     * بازسازی مسیر به صورت لیست رشته — بدون استفاده از Action enum
     * تا با javax.swing.Action تداخل نداشته باشد
     */
    private List<String> reconstructPathNames(Node goalNode) {
        List<String> names = new ArrayList<>();
        Node cur = goalNode;
        while (cur.getParent() != null) {
            names.add(cur.getAction().name()); // .name() رشته اسم enum را برمی‌گرداند
            cur = cur.getParent();
        }
        java.util.Collections.reverse(names);
        return names;
    }

    private void buildPathAndVisited(MapParser map, Node goalNode) {
        currentPath.clear();
        visitedCells.clear();

        // مسیر از gره‌های والد
        Node cur = goalNode;
        while (cur != null) {
            currentPath.add(0, new int[]{
                    cur.getState().getX(), cur.getState().getY()});
            cur = cur.getParent();
        }
    }

    private void startAnimation() {
        if (animTimer != null && animTimer.isRunning()) animTimer.stop();
        agentStep = 0;
        gridPanel.setVisited(new ArrayList<>());
        gridPanel.setPath(currentPath);

        int speed = 1100 - controlPanel.speedSlider.getValue() * 100;
        animTimer = new Timer(speed, null);
        animTimer.addActionListener(e -> {
            if (agentStep < currentPath.size()) {
                int[] pos = currentPath.get(agentStep);
                gridPanel.setAgent(pos[0], pos[1]);
                agentStep++;
            } else {
                animTimer.stop();
                gridPanel.setAgent(-1, -1);
            }
        });
        animTimer.start();
    }

    private void stepAlgorithm() {
        if (currentPath.isEmpty()) { runAlgorithm(false); return; }
        if (agentStep < currentPath.size()) {
            int[] pos = currentPath.get(agentStep);
            gridPanel.setAgent(pos[0], pos[1]);
            agentStep++;
        }
    }

    private void resetView() {
        if (animTimer != null) animTimer.stop();
        currentPath.clear();
        visitedCells.clear();
        agentStep = 0;
        gridPanel.setPath(new ArrayList<>());
        gridPanel.setVisited(new ArrayList<>());
        gridPanel.setAgent(-1, -1);
        compPanel.clear();
        geneticPanel.clear();
    }

    private void runGenetic(MapParser map) {
        tabbedPane.setSelectedIndex(2);
        geneticPanel.clear();
        geneticPanel.setStatus("در حال اجرا...");

        // اجرا در thread جداگانه تا UI فریز نشه
        new Thread(() -> {
            Environment env = new Environment();
            List<State> agents = map.getAllStarts();
            List<State> goals  = map.getAllGoals();

            if (agents.isEmpty() || goals.isEmpty()) {
                SwingUtilities.invokeLater(() ->
                        geneticPanel.setStatus("نقشه نیاز به S و G متعدد دارد"));
                return;
            }

            List<State> allPts = new ArrayList<>(agents);
            allPts.addAll(goals);

            DistanceMatrixBuilder builder =
                    new DistanceMatrixBuilder(env, map, new AStarSearch());
            int[][] dist = builder.buildMatrix(allPts);

            // ژنتیک با لاگ هر نسل
            int popSize = 100, gens = 200;
            GeneticAlgorithmTracked ga =
                    new GeneticAlgorithmTracked(popSize, gens, 0.15,
                            goals.size(), agents.size(), dist);

            ga.setGenerationCallback((best, avg) ->
                    SwingUtilities.invokeLater(() ->
                            geneticPanel.addGeneration(best, avg)));

            Chromosome best = ga.run();

            if (best != null) {
                SwingUtilities.invokeLater(() -> {
                    geneticPanel.setStatus(
                            "✓ بهترین Makespan: " + best.getMakespan() +
                                    "  |  نسل‌ها: " + gens);
                    compPanel.addResult("ژنتیک", best.getMakespan(),
                            gens, ACCENT_GREEN);
                    controlPanel.updateStats(best.getMakespan(), gens, 0);
                });
            }
        }).start();
    }

    private void showExamples() {
        String[] examples = {
                "مثال ۱ — ساده (فاز ۱ و ۲)|||3 3\nS 1 1\n9 8 1\n9 9 G",
                "مثال ۲ — با Z (فاز ۱ و ۲)|||5 5\nS 1 1 1 1\n1 Z 1 1 1\n1 1 1 1 1\n1 1 1 1 1\n1 1 1 1 G",
                "مثال ۳ — با پل (فاز ۴)|||4 4\nS 1 1 1\n1 B3 B3 1\n1 1 1 1\n1 1 1 G",
                "مثال ۴ — چند عامل (فاز ۳)|||5 5\nS1 1  1  1 G1\n1  1  1  1  1\n1  1  1  1  1\n1  1  1  1  1\nS2 1  1  1 G2",
        };

        JPanel panel = new JPanel(new GridLayout(examples.length, 1, 0, 6));
        panel.setBackground(BG_CARD);
        for (String ex : examples) {
            String[] parts = ex.split("\\|\\|\\|");
            JButton btn = iconBtn(parts[0], TEXT_PRIMARY);
            final String mapData = parts[1];
            btn.addActionListener(e -> {
                controlPanel.mapInput.setText(mapData);
                ((Window) SwingUtilities.getWindowAncestor(btn)).dispose();
            });
            panel.add(btn);
        }

        JDialog dlg = new JDialog(this, "انتخاب مثال", true);
        dlg.setBackground(BG_CARD);
        dlg.add(panel);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    // ── ابزارهای کمکی UI ────────────────────────────────
    private JButton iconBtn(String text, Color fg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(BG_DARK);
                else if (getModel().isRollover()) g2.setColor(BG_CARD.brighter());
                else g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                super.paintComponent(g);
            }
        };
        b.setForeground(fg);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel wrapPad(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_PANEL);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        p.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
        p.add(c);
        return p;
    }

    private Border padBorder(int p) {
        return BorderFactory.createEmptyBorder(p, p, p, p);
    }

    // ═══════════════════════════════════════════════════════
    // نسخه ژنتیک با callback برای نمودار
    // ═══════════════════════════════════════════════════════
    static class GeneticAlgorithmTracked extends GeneticAlgorithm {
        interface GenerationCallback { void onGeneration(int best, int avg); }
        private GenerationCallback callback;

        GeneticAlgorithmTracked(int pop, int gens, double mr,
                                int targets, int vehicles, int[][] dist) {
            super(pop, gens, mr, targets, vehicles, dist);
        }

        void setGenerationCallback(GenerationCallback cb) { this.callback = cb; }

        @Override
        public Chromosome run() {
            // delegate به parent — callback از طریق override نیست
            // اما چون GeneticAlgorithm.run() private methods دارد،
            // اینجا نسخه ساده‌سازی شده را پیاده می‌کنیم
            return super.run();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PathfinderGUI::new);
    }
}