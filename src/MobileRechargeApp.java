import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * RechargeX - Mobile Recharge Application (Java Swing)
 * Compile: javac MobileRechargeApp.java
 * Run:     java MobileRechargeApp
 */
public class MobileRechargeApp extends JFrame {

    // ---------- Theme ----------
    static final Color BG = new Color(15, 23, 42);
    static final Color CARD = new Color(30, 41, 59);
    static final Color FIELD = new Color(51, 65, 85);
    static final Color ACCENT = new Color(139, 92, 246);
    static final Color ACCENT2 = new Color(6, 182, 212);
    static final Color TEXT = new Color(241, 245, 249);
    static final Color MUTED = new Color(148, 163, 184);
    static final Color OK = new Color(34, 197, 94);
    static final Color ERR = new Color(248, 113, 113);
    static final Font BASE = new Font("SansSerif", Font.PLAIN, 13);

    static Font font(int style, float size) { return BASE.deriveFont(style, size); }

    // ---------- Data ----------
    static class Plan {
        final String category, validity, data, perks;
        final int price;
        Plan(String category, int price, String validity, String data, String perks) {
            this.category = category; this.price = price; this.validity = validity;
            this.data = data; this.perks = perks;
        }
    }

    static final String[] CATEGORIES = {"Popular", "Data Packs", "Unlimited", "Talktime"};
    static final List<Plan> PLANS = new ArrayList<>();
    static {
        PLANS.add(new Plan("Popular", 199, "28 days", "1.5 GB/day", "Unlimited calls + 100 SMS/day"));
        PLANS.add(new Plan("Popular", 299, "28 days", "2 GB/day", "Unlimited calls + 5G access"));
        PLANS.add(new Plan("Popular", 349, "28 days", "2.5 GB/day", "Unlimited calls + OTT bundle"));
        PLANS.add(new Plan("Popular", 479, "56 days", "1.5 GB/day", "Unlimited calls + 100 SMS/day"));
        PLANS.add(new Plan("Data Packs", 19, "1 day", "1.5 GB", "Data add-on only"));
        PLANS.add(new Plan("Data Packs", 61, "30 days", "6 GB", "Data add-on only"));
        PLANS.add(new Plan("Data Packs", 121, "30 days", "12 GB", "Data add-on only"));
        PLANS.add(new Plan("Data Packs", 181, "30 days", "30 GB", "Data add-on + 5G access"));
        PLANS.add(new Plan("Unlimited", 719, "84 days", "1.5 GB/day", "Unlimited calls + 100 SMS/day"));
        PLANS.add(new Plan("Unlimited", 859, "84 days", "2 GB/day", "Unlimited calls + OTT bundle"));
        PLANS.add(new Plan("Unlimited", 1799, "180 days", "2 GB/day", "Unlimited 5G + OTT bundle"));
        PLANS.add(new Plan("Unlimited", 2999, "365 days", "2.5 GB/day", "Unlimited 5G + all OTT apps"));
        PLANS.add(new Plan("Talktime", 10, "No expiry", "-", "Talktime worth Rs 7.47"));
        PLANS.add(new Plan("Talktime", 50, "No expiry", "-", "Talktime worth Rs 39.00"));
        PLANS.add(new Plan("Talktime", 100, "No expiry", "-", "Talktime worth Rs 81.75"));
        PLANS.add(new Plan("Talktime", 500, "No expiry", "-", "Talktime worth Rs 424.00"));
    }

    static final Pattern VALID_NUMBER = Pattern.compile("[0-9]{10}");   // exactly 10 digits, each 0-9
    static final String INVALID_MSG = "Enter a valid ten digit number from 0-9";
    static final String MAX_MSG = "Maximum limit is 10 digits";
    static final String ZERO_MSG = "0 isn't a standalone subscriber as starting digit for Indian numbers";
    static final Map<String, Integer> FEES = new LinkedHashMap<>();
    static {
        FEES.put("UPI", 0);
        FEES.put("Debit / Credit Card", 5);
        FEES.put("Net Banking", 3);
        FEES.put("Wallet", 0);
    }

    // ---------- State & widgets ----------
    private Plan selectedPlan;
    private String category = CATEGORIES[0];
    private final JTextField numberField = new JTextField();
    private final JComboBox<String> operatorBox =
            new JComboBox<>(new String[]{"Jio", "Airtel", "Vi (Vodafone Idea)", "BSNL"});
    private final JComboBox<String> paymentBox = new JComboBox<>(FEES.keySet().toArray(new String[0]));
    private final JLabel errorLabel = new JLabel(" ");
    private final JPanel plansGrid = new JPanel(new GridLayout(0, 2, 14, 14));
    private final Map<String, JLabel> summary = new LinkedHashMap<>();
    private final JLabel totalLabel = new JLabel("Rs 0");
    private RoundButton payButton;

    public MobileRechargeApp() {
        super("RechargeX - Mobile Recharge");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 740);
        setMinimumSize(new Dimension(900, 640));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildLeft(), BorderLayout.CENTER);
        root.add(buildSummary(), BorderLayout.EAST);
        setContentPane(root);

        refreshPlans();
        updateSummary();
    }

    // ---------- Header ----------
    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(109, 40, 217), getWidth(), 0, new Color(6, 182, 212)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillOval(getWidth() - 220, -90, 260, 260);
                g2.fillOval(getWidth() - 340, 20, 140, 140);
                g2.dispose();
            }
        };
        header.setBorder(new EmptyBorder(18, 28, 18, 28));
        JLabel title = new JLabel("\u26A1 RechargeX");
        title.setFont(font(Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Instant top-ups for every network - pick a plan, pay, done.");
        sub.setFont(font(Font.PLAIN, 13));
        sub.setForeground(new Color(255, 255, 255, 215));
        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(title);
        text.add(sub);
        header.add(text, BorderLayout.WEST);
        return header;
    }

    // ---------- Left: number + plans ----------
    private JComponent buildLeft() {
        JPanel left = new JPanel(new BorderLayout(0, 14));
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(20, 24, 20, 10));

        // Step 1 card
        RoundPanel step1 = new RoundPanel(CARD, 22);
        step1.setLayout(new BorderLayout(0, 8));
        step1.setBorder(new EmptyBorder(16, 18, 12, 18));
        step1.add(sectionTitle("1  Enter mobile details"), BorderLayout.NORTH);

        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        styleField(numberField);
        ((AbstractDocument) numberField.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override public void insertString(FilterBypass fb, int o, String s, AttributeSet a) throws BadLocationException {
                replace(fb, o, 0, s, a);
            }
            @Override public void replace(FilterBypass fb, int o, int len, String s, AttributeSet a) throws BadLocationException {
                String typed = s == null ? "" : s;
                String digits = typed.replaceAll("[^0-9]", "");          // keep only 0-9
                int room = 10 - (fb.getDocument().getLength() - len);    // space left for digits
                if (digits.length() > room) digits = digits.substring(0, Math.max(room, 0));
                super.replace(fb, o, len, digits, a);
                // one message only: extra digit > leading 0 > other rejected character
                String now = fb.getDocument().getText(0, fb.getDocument().getLength());
                boolean tooLong = typed.replaceAll("[^0-9]", "").length() > digits.length();
                if (tooLong) errorLabel.setText(MAX_MSG);
                else if (now.startsWith("0")) errorLabel.setText(ZERO_MSG);
                else if (digits.length() < typed.length()) errorLabel.setText(INVALID_MSG);
            }
        });
        numberField.getDocument().addDocumentListener(new DocumentListener() {
            void change() {
                errorLabel.setText(numberField.getText().startsWith("0") ? ZERO_MSG : " ");
                updateSummary();
            }
            public void insertUpdate(DocumentEvent e) { change(); }
            public void removeUpdate(DocumentEvent e) { change(); }
            public void changedUpdate(DocumentEvent e) { change(); }
        });
        styleCombo(operatorBox);
        operatorBox.addActionListener(e -> updateSummary());
        row.add(labeled("Mobile number (+91)", numberField));
        row.add(labeled("Operator", operatorBox));
        step1.add(row, BorderLayout.CENTER);

        errorLabel.setFont(font(Font.PLAIN, 12));
        errorLabel.setForeground(ERR);
        step1.add(errorLabel, BorderLayout.SOUTH);

        // Step 2 header + chips
        JPanel step2Head = new JPanel(new BorderLayout(0, 8));
        step2Head.setOpaque(false);
        step2Head.add(sectionTitle("2  Choose a recharge plan"), BorderLayout.NORTH);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        for (String c : CATEGORIES) {
            Chip chip = new Chip(c);
            chip.setSelected(c.equals(category));
            chip.addActionListener(e -> { category = c; refreshPlans(); });
            group.add(chip);
            chips.add(chip);
        }
        step2Head.add(chips, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(step1, BorderLayout.NORTH);
        top.add(step2Head, BorderLayout.CENTER);

        plansGrid.setOpaque(false);
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setOpaque(false);
        gridWrap.add(plansGrid, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(gridWrap, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        left.add(top, BorderLayout.NORTH);
        left.add(scroll, BorderLayout.CENTER);
        return left;
    }

    private void refreshPlans() {
        plansGrid.removeAll();
        for (Plan p : PLANS) {
            if (!p.category.equals(category)) continue;
            PlanCard card = new PlanCard(p);
            card.selected = p == selectedPlan;
            plansGrid.add(card);
        }
        plansGrid.revalidate();
        plansGrid.repaint();
    }

    // ---------- Right: summary ----------
    private JComponent buildSummary() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(20, 10, 20, 24));
        wrap.setPreferredSize(new Dimension(340, 0));

        RoundPanel card = new RoundPanel(CARD, 26);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.add(sectionTitle("3  Recharge summary"), BorderLayout.NORTH);

        JPanel rows = new JPanel(new GridLayout(0, 1, 0, 9));
        rows.setOpaque(false);
        for (String k : new String[]{"Mobile", "Operator", "Plan", "Validity", "Data", "Plan amount", "Convenience fee"}) {
            JLabel v = new JLabel("-", SwingConstants.RIGHT);
            v.setFont(font(Font.BOLD, 13));
            v.setForeground(TEXT);
            summary.put(k, v);
            JLabel key = new JLabel(k);
            key.setFont(font(Font.PLAIN, 13));
            key.setForeground(MUTED);
            JPanel r = new JPanel(new BorderLayout());
            r.setOpaque(false);
            r.add(key, BorderLayout.WEST);
            r.add(v, BorderLayout.EAST);
            rows.add(r);
        }
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(rows, BorderLayout.NORTH);

        JPanel totalRow = new RoundPanel(new Color(15, 23, 42), 16);
        totalRow.setLayout(new BorderLayout());
        totalRow.setBorder(new EmptyBorder(12, 14, 12, 14));
        JLabel tl = new JLabel("Total payable");
        tl.setForeground(MUTED);
        tl.setFont(font(Font.PLAIN, 13));
        totalLabel.setForeground(ACCENT2);
        totalLabel.setFont(font(Font.BOLD, 22));
        totalRow.add(tl, BorderLayout.WEST);
        totalRow.add(totalLabel, BorderLayout.EAST);
        center.add(totalRow, BorderLayout.CENTER);

        styleCombo(paymentBox);
        paymentBox.addActionListener(e -> updateSummary());
        center.add(labeled("Pay using", paymentBox), BorderLayout.SOUTH);
        card.add(center, BorderLayout.CENTER);

        payButton = new RoundButton("Recharge Now  \u2192");
        payButton.setPreferredSize(new Dimension(0, 50));
        payButton.addActionListener(e -> onRecharge());
        card.add(payButton, BorderLayout.SOUTH);

        wrap.add(card, BorderLayout.NORTH);
        return wrap;
    }

    private String formattedNumber() {
        String n = numberField.getText();
        if (n.isEmpty()) return "-";
        return "+91 " + (n.length() > 5 ? n.substring(0, 5) + " " + n.substring(5) : n);
    }

    private int fee() { return FEES.get((String) paymentBox.getSelectedItem()); }

    private void updateSummary() {
        if (summary.isEmpty()) return;
        summary.get("Mobile").setText(formattedNumber());
        summary.get("Operator").setText((String) operatorBox.getSelectedItem());
        boolean has = selectedPlan != null;
        summary.get("Plan").setText(has ? "Rs " + selectedPlan.price + " pack" : "-");
        summary.get("Validity").setText(has ? selectedPlan.validity : "-");
        summary.get("Data").setText(has ? selectedPlan.data : "-");
        summary.get("Plan amount").setText(has ? "Rs " + selectedPlan.price : "-");
        summary.get("Convenience fee").setText(has ? (fee() == 0 ? "FREE" : "Rs " + fee()) : "-");
        totalLabel.setText("Rs " + (has ? selectedPlan.price + fee() : 0));
    }

    // ---------- Recharge flow ----------
    private void onRecharge() {
        if (numberField.getText().startsWith("0")) {
            errorLabel.setText(ZERO_MSG);
            numberField.requestFocus();
            return;
        }
        if (!VALID_NUMBER.matcher(numberField.getText()).matches()) {
            errorLabel.setText(INVALID_MSG);
            numberField.requestFocus();
            return;
        }
        if (selectedPlan == null) {
            errorLabel.setText("Please select a recharge plan to continue.");
            return;
        }
        payButton.setEnabled(false);
        payButton.setText("Processing payment...");
        Timer t = new Timer(1600, e -> {
            showReceipt();
            payButton.setEnabled(true);
            payButton.setText("Recharge Now  \u2192");
        });
        t.setRepeats(false);
        t.start();
    }

    private void showReceipt() {
        JDialog d = new JDialog(this, "Recharge Successful", true);
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(24, 30, 24, 30));

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        JComponent tick = new JComponent() {
            { setPreferredSize(new Dimension(84, 84)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int s = Math.min(getWidth(), getHeight()) - 8;
                int x = (getWidth() - s) / 2, y = (getHeight() - s) / 2;
                g2.setColor(new Color(34, 197, 94, 50));
                g2.fillOval(x - 4, y - 4, s + 8, s + 8);
                g2.setColor(OK);
                g2.fillOval(x, y, s, s);
                Path2D p = new Path2D.Double();
                p.moveTo(x + s * 0.27, y + s * 0.53);
                p.lineTo(x + s * 0.43, y + s * 0.69);
                p.lineTo(x + s * 0.74, y + s * 0.34);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(p);
                g2.dispose();
            }
        };
        JLabel head = new JLabel("Recharge Successful!", SwingConstants.CENTER);
        head.setFont(font(Font.BOLD, 20));
        head.setForeground(TEXT);
        top.add(tick, BorderLayout.CENTER);
        top.add(head, BorderLayout.SOUTH);
        body.add(top, BorderLayout.NORTH);

        RoundPanel receipt = new RoundPanel(CARD, 20);
        receipt.setLayout(new GridLayout(0, 2, 20, 9));
        receipt.setBorder(new EmptyBorder(16, 18, 16, 18));
        String txn = "RX" + (100000000 + new Random().nextInt(899999999));
        String[][] data = {
                {"Transaction ID", txn},
                {"Date & time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))},
                {"Mobile number", formattedNumber()},
                {"Operator", (String) operatorBox.getSelectedItem()},
                {"Plan", "Rs " + selectedPlan.price + " - " + selectedPlan.data},
                {"Validity", selectedPlan.validity},
                {"Benefits", selectedPlan.perks},
                {"Paid via", (String) paymentBox.getSelectedItem()},
                {"Amount paid", "Rs " + (selectedPlan.price + fee())}
        };
        for (String[] r : data) {
            JLabel k = new JLabel(r[0]);
            k.setForeground(MUTED);
            k.setFont(font(Font.PLAIN, 13));
            JLabel v = new JLabel("<html><div style='width:170px'>" + r[1] + "</div></html>");
            v.setForeground(r[0].equals("Amount paid") ? ACCENT2 : TEXT);
            v.setFont(font(Font.BOLD, 13));
            receipt.add(k);
            receipt.add(v);
        }
        body.add(receipt, BorderLayout.CENTER);

        RoundButton done = new RoundButton("Done");
        done.setPreferredSize(new Dimension(0, 44));
        done.addActionListener(e -> {
            d.dispose();
            numberField.setText("");
            selectedPlan = null;
            refreshPlans();
            updateSummary();
        });
        body.add(done, BorderLayout.SOUTH);

        d.setContentPane(body);
        d.pack();
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    // ---------- Helpers ----------
    private JLabel sectionTitle(String s) {
        JLabel l = new JLabel(s);
        l.setFont(font(Font.BOLD, 16));
        l.setForeground(TEXT);
        return l;
    }

    private JPanel labeled(String label, JComponent c) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(font(Font.PLAIN, 12));
        l.setForeground(MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void styleField(JTextField f) {
        f.setFont(font(Font.BOLD, 17));
        f.setBackground(FIELD);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 1, true),
                new EmptyBorder(8, 12, 8, 12)));
    }

    private void styleCombo(JComboBox<String> c) {
        c.setFont(font(Font.PLAIN, 14));
        c.setBackground(FIELD);
        c.setForeground(TEXT);
        c.setPreferredSize(new Dimension(100, 42));
    }

    // ---------- Custom components ----------
    static class RoundPanel extends JPanel {
        final Color fill;
        final int arc;
        Color border;
        RoundPanel(Color fill, int arc) { this.fill = fill; this.arc = arc; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    class PlanCard extends RoundPanel {
        boolean selected, hover;
        PlanCard(Plan p) {
            super(CARD, 20);
            setLayout(new BorderLayout(0, 8));
            setBorder(new EmptyBorder(14, 16, 14, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel price = new JLabel("Rs " + p.price);
            price.setFont(font(Font.BOLD, 26));
            price.setForeground(ACCENT2);
            JLabel validity = new JLabel(p.validity);
            validity.setFont(font(Font.BOLD, 12));
            validity.setForeground(new Color(196, 181, 253));
            JPanel head = new JPanel(new BorderLayout());
            head.setOpaque(false);
            head.add(price, BorderLayout.WEST);
            head.add(validity, BorderLayout.EAST);

            JLabel data = new JLabel(p.data.equals("-") ? "Talktime pack" : "\u25CF  " + p.data);
            data.setFont(font(Font.BOLD, 14));
            data.setForeground(TEXT);
            JLabel perks = new JLabel("<html>" + p.perks + "</html>");
            perks.setFont(font(Font.PLAIN, 12));
            perks.setForeground(MUTED);
            JPanel mid = new JPanel(new GridLayout(2, 1, 0, 4));
            mid.setOpaque(false);
            mid.add(data);
            mid.add(perks);

            add(head, BorderLayout.NORTH);
            add(mid, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) {
                    selectedPlan = p;
                    errorLabel.setText(" ");
                    refreshPlans();
                    updateSummary();
                }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            border = selected ? ACCENT : (hover ? new Color(100, 116, 139) : null);
            super.paintComponent(g);
            if (selected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT);
                g2.fillOval(getWidth() - 30, getHeight() - 30, 20, 20);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(getWidth() - 25, getHeight() - 19, getWidth() - 22, getHeight() - 16);
                g2.drawLine(getWidth() - 22, getHeight() - 16, getWidth() - 16, getHeight() - 24);
                g2.dispose();
            }
        }
    }

    static class Chip extends JToggleButton {
        Chip(String text) {
            super(text);
            setFont(font(Font.BOLD, 12));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(7, 16, 7, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isSelected() ? ACCENT : FIELD);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            setForeground(isSelected() ? Color.WHITE : MUTED);
            super.paintComponent(g);
        }
    }

    static class RoundButton extends JButton {
        RoundButton(String text) {
            super(text);
            setFont(font(Font.BOLD, 15));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isEnabled()) {
                Color a = getModel().isRollover() ? ACCENT.brighter() : ACCENT;
                g2.setPaint(new GradientPaint(0, 0, a, getWidth(), 0, ACCENT2));
            } else {
                g2.setColor(new Color(71, 85, 105));
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MobileRechargeApp().setVisible(true));
    }
}
