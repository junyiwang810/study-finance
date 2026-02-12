import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Properties;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class StudyToBuyApp extends JFrame {

    // --- PALETTE (Extracted from your Images) ---
    private final Color BG_DARK = new Color(43, 45, 58);       // Main Background
    private final Color BG_CARD = new Color(58, 60, 75);       // Card Background
    private final Color ACCENT_PURPLE = new Color(175, 145, 255); // That specific purple
    private final Color ACCENT_GREEN = new Color(110, 220, 110);  // Progress Green
    private final Color ACCENT_RED = new Color(255, 90, 90);      // Expense Red
    private final Color TEXT_WHITE = new Color(255, 255, 255);
    private final Color TEXT_GRAY = new Color(170, 175, 190);

    // --- State & Data ---
    private double balance = 867.87; // Example start
    private double needsExpense = 145.56;
    private double foodExpense = 0.0;
    private double goalPrice = 120.00;
    private double earnedValue = 0.0;
    private String goalName = "New Keyboard";

    // --- Components ---
    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private JLabel balanceLabel, chartCenterLabel;
    private DonutChartPanel donutChart;
    private TransactionListPanel transactionList;

    // --- Selenium ---
    private WebDriver driver;
    private boolean isStudying = false;
    private boolean isDistracted = false;

    public StudyToBuyApp() {
        setTitle("Finance & Focus");
        setSize(420, 850); // Mobile aspect ratio
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(false); // Set to true if you want to draw your own title bar

        // Main Layout
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(BG_DARK);
        setContentPane(container);

        // 1. CONTENT AREA (Card Layout for screens)
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setOpaque(false);
        mainContentPanel.setBorder(new EmptyBorder(20, 20, 0, 20));

        // --- ADD SCREENS ---
        mainContentPanel.add(createDashboardPanel(), "DASHBOARD");
        mainContentPanel.add(createAddEntryPanel(), "ADD_ENTRY");
        mainContentPanel.add(createStudyPanel(), "STUDY");

        container.add(mainContentPanel, BorderLayout.CENTER);

        // 2. BOTTOM NAVIGATION BAR
        container.add(createBottomNavBar(), BorderLayout.SOUTH);

        // Load Data & Start Threads
        // (Simplified load for UI demo, you can re-add the Properties load logic here)
        startSeleniumThread();
    }

    // =========================================================================
    // SCREEN 1: DASHBOARD
    // =========================================================================
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        // -- Top Card: Study Goal --
        RoundedPanel studyCard = new RoundedPanel(25, BG_CARD);
        studyCard.setLayout(new BorderLayout());
        studyCard.setPreferredSize(new Dimension(380, 150));
        studyCard.setMaximumSize(new Dimension(380, 160));

        // Progress Bar (Custom drawn)
        JProgressBar customBar = new JProgressBar(0, 100);
        customBar.setValue(90);
        customBar.setForeground(ACCENT_GREEN);
        customBar.setBackground(BG_DARK);
        customBar.setBorderPainted(false);
        customBar.setPreferredSize(new Dimension(200, 15));

        JLabel percentLabel = new JLabel("90%", SwingConstants.RIGHT);
        percentLabel.setFont(new Font("SansSerif", Font.PLAIN, 24));
        percentLabel.setForeground(TEXT_WHITE);

        JPanel progressPanel = new JPanel(new BorderLayout(10, 0));
        progressPanel.setOpaque(false);
        progressPanel.setBorder(new EmptyBorder(15, 20, 10, 20));
        progressPanel.add(customBar, BorderLayout.CENTER);
        progressPanel.add(percentLabel, BorderLayout.EAST);

        JButton startStudyBtn = createPurpleButton("Start Studying");
        startStudyBtn.addActionListener(e -> cardLayout.show(mainContentPanel, "STUDY"));

        JLabel changeGoalLink = new JLabel("Change Goal");
        changeGoalLink.setForeground(TEXT_GRAY);
        changeGoalLink.setHorizontalAlignment(SwingConstants.CENTER);
        changeGoalLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        changeGoalLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { cardLayout.show(mainContentPanel, "ADD_ENTRY"); }
        });

        JPanel btnPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(0, 20, 15, 20));
        btnPanel.add(startStudyBtn);
        btnPanel.add(changeGoalLink);

        studyCard.add(progressPanel, BorderLayout.NORTH);
        studyCard.add(btnPanel, BorderLayout.CENTER);

        // -- Middle Card: Total Balance --
        RoundedPanel balanceCard = new RoundedPanel(25, BG_CARD);
        balanceCard.setLayout(new BorderLayout());
        balanceCard.setMaximumSize(new Dimension(380, 100));
        balanceCard.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel totalLabel = new JLabel("Total");
        totalLabel.setForeground(TEXT_GRAY);
        totalLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        balanceLabel = new JLabel("$" + String.format("%.2f", balance));
        balanceLabel.setForeground(TEXT_WHITE);
        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 42));

        balanceCard.add(totalLabel, BorderLayout.NORTH);
        balanceCard.add(balanceLabel, BorderLayout.CENTER);

        // -- Bottom Card: Expenses Donut --
        RoundedPanel expenseCard = new RoundedPanel(25, BG_CARD);
        expenseCard.setLayout(new BorderLayout());
        expenseCard.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel expTitle = new JLabel("Expenses", SwingConstants.CENTER);
        expTitle.setFont(new Font("SansSerif", Font.PLAIN, 20));
        expTitle.setForeground(TEXT_WHITE);

        // Donut Chart
        donutChart = new DonutChartPanel();
        donutChart.setPreferredSize(new Dimension(180, 180));

        // Transaction List (Fake data for visual)
        transactionList = new TransactionListPanel();
        transactionList.addTransaction("Tim Hortons", "-$20", false);
        transactionList.addTransaction("E Transfer from Ethan", "+$14", true);

        expenseCard.add(expTitle, BorderLayout.NORTH);
        expenseCard.add(donutChart, BorderLayout.CENTER);
        expenseCard.add(transactionList, BorderLayout.SOUTH);

        // Add all to panel with spacers
        panel.add(studyCard);
        panel.add(Box.createVerticalStrut(15));
        panel.add(balanceCard);
        panel.add(Box.createVerticalStrut(15));
        panel.add(expenseCard);

        return panel;
    }

    // =========================================================================
    // SCREEN 2: ADD ENTRY (Goals / Transactions)
    // =========================================================================
    private JPanel createAddEntryPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 10, 20, 10));

        JLabel title = new JLabel("Add Entry", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.PLAIN, 32));
        title.setForeground(TEXT_WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Toggle Switch
        JPanel togglePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        togglePanel.setOpaque(false);
        togglePanel.setMaximumSize(new Dimension(300, 40));

        JToggleButton goalToggle = new JToggleButton("Goal", true);
        JToggleButton transToggle = new JToggleButton("Transaction", false);
        styleToggle(goalToggle);
        styleToggle(transToggle);

        ButtonGroup bg = new ButtonGroup();
        bg.add(goalToggle);
        bg.add(transToggle);

        togglePanel.add(goalToggle);
        togglePanel.add(transToggle);

        // Dynamic Form Panel
        JPanel formContainer = new JPanel(new CardLayout());
        formContainer.setOpaque(false);

        // -- Form A: Goal --
        JPanel goalForm = new JPanel();
        goalForm.setOpaque(false);
        goalForm.setLayout(new BoxLayout(goalForm, BoxLayout.Y_AXIS));

        JTextField linkField = createRoundField("Link");
        JTextField nameField = createRoundField("Name");
        JTextField costField = createRoundField("Cost");

        JButton startGoalBtn = createPurpleButton("Start Goal");
        startGoalBtn.addActionListener(e -> {
            try {
                goalName = nameField.getText();
                goalPrice = Double.parseDouble(costField.getText());
                cardLayout.show(mainContentPanel, "DASHBOARD");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid Cost"); }
        });

        goalForm.add(Box.createVerticalStrut(20));
        goalForm.add(linkField);
        goalForm.add(Box.createVerticalStrut(10));
        JLabel orLabel = new JLabel("Or"); orLabel.setForeground(TEXT_GRAY); orLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        goalForm.add(orLabel);
        goalForm.add(Box.createVerticalStrut(10));
        goalForm.add(nameField);
        goalForm.add(Box.createVerticalStrut(15));
        goalForm.add(costField);
        goalForm.add(Box.createVerticalGlue());
        goalForm.add(startGoalBtn);

        // -- Form B: Transaction --
        JPanel transForm = new JPanel();
        transForm.setOpaque(false);
        transForm.setLayout(new BoxLayout(transForm, BoxLayout.Y_AXIS));

        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Expense", "Income"});
        JComboBox<String> catBox = new JComboBox<>(new String[]{"Food", "Needs", "Wants"});
        JTextField amountField = createRoundField("Amount");
        JTextField descField = createRoundField("Description (optional)");

        JButton addTransBtn = createPurpleButton("Add");
        addTransBtn.addActionListener(e -> {
            try {
                double val = Double.parseDouble(amountField.getText());
                boolean isIncome = typeBox.getSelectedItem().equals("Income");

                if (isIncome) {
                    balance += val;
                    transactionList.addTransaction(descField.getText(), "+$" + val, true);
                } else {
                    balance -= val;
                    if (catBox.getSelectedItem().equals("Needs")) needsExpense += val;
                    transactionList.addTransaction(descField.getText(), "-$" + val, false);
                }
                balanceLabel.setText("$" + String.format("%.2f", balance));
                donutChart.repaint();
                cardLayout.show(mainContentPanel, "DASHBOARD");
            } catch (Exception ex) {}
        });

        transForm.add(Box.createVerticalStrut(20));
        transForm.add(typeBox);
        transForm.add(Box.createVerticalStrut(15));
        transForm.add(catBox);
        transForm.add(Box.createVerticalStrut(15));
        transForm.add(amountField);
        transForm.add(Box.createVerticalStrut(15));
        transForm.add(descField);
        transForm.add(Box.createVerticalGlue());
        transForm.add(addTransBtn);

        formContainer.add(goalForm, "GOAL");
        formContainer.add(transForm, "TRANS");

        // Wire toggles
        goalToggle.addActionListener(e -> ((CardLayout)formContainer.getLayout()).show(formContainer, "GOAL"));
        transToggle.addActionListener(e -> ((CardLayout)formContainer.getLayout()).show(formContainer, "TRANS"));

        panel.add(title);
        panel.add(Box.createVerticalStrut(20));
        panel.add(togglePanel);
        panel.add(formContainer);

        return panel;
    }

    // =========================================================================
    // SCREEN 3: STUDY (Minimal)
    // =========================================================================
    private JPanel createStudyPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout()); // Center everything
        panel.setOpaque(false);

        JPanel centerBox = new JPanel();
        centerBox.setLayout(new BoxLayout(centerBox, BoxLayout.Y_AXIS));
        centerBox.setOpaque(false);

        JTextField timeInput = createRoundField("Amount of time to study (min)");
        timeInput.setMaximumSize(new Dimension(300, 50));
        timeInput.setHorizontalAlignment(SwingConstants.CENTER);

        JButton startBtn = createPurpleButton("Start Studying");
        startBtn.addActionListener(e -> {
            isStudying = true;
            startBtn.setText("Studying... (Check Chrome)");
            startBtn.setBackground(ACCENT_GREEN);
        });

        centerBox.add(timeInput);
        centerBox.add(Box.createVerticalStrut(20));
        centerBox.add(startBtn);

        panel.add(centerBox);
        return panel;
    }

    // =========================================================================
    // CUSTOM COMPONENTS & STYLES
    // =========================================================================

    private JPanel createBottomNavBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 10));
        bar.setBackground(new Color(35, 37, 48));
        bar.setPreferredSize(new Dimension(400, 80));

        JButton settings = createCircleButton("⚙");
        JButton add = createCircleButton("+"); // Big one
        add.setPreferredSize(new Dimension(70, 70));
        add.setBackground(ACCENT_PURPLE);
        add.setForeground(Color.WHITE);
        add.setFont(new Font("SansSerif", Font.BOLD, 40));

        JButton goals = createCircleButton("⚑");

        add.addActionListener(e -> cardLayout.show(mainContentPanel, "ADD_ENTRY"));
        goals.addActionListener(e -> cardLayout.show(mainContentPanel, "DASHBOARD"));

        bar.add(settings);
        bar.add(add);
        bar.add(goals);
        return bar;
    }

    private JButton createCircleButton(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillOval(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        b.setPreferredSize(new Dimension(50, 50));
        b.setBackground(new Color(175, 145, 255)); // Light purple
        b.setForeground(BG_DARK);
        b.setFont(new Font("SansSerif", Font.BOLD, 20));
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        return b;
    }

    private JButton createPurpleButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBackground(ACCENT_PURPLE);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(15, 0, 15, 0));
        btn.setMaximumSize(new Dimension(300, 50));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Remove standard look
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);

        // Add rounded corners via UI manager or custom paint? Let's use custom paint for button
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);
                super.paint(g, c);
            }
        });
        return btn;
    }

    private JTextField createRoundField(String hint) {
        JTextField field = new JTextField(hint) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g);
            }
        };
        field.setOpaque(false);
        field.setBorder(new EmptyBorder(10, 15, 10, 15));
        field.setMaximumSize(new Dimension(300, 50));
        field.setForeground(Color.BLACK);

        // Quick hint logic
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { if(field.getText().equals(hint)) field.setText(""); }
            public void focusLost(FocusEvent e) { if(field.getText().isEmpty()) field.setText(hint); }
        });
        return field;
    }

    private void styleToggle(JToggleButton btn) {
        btn.setBackground(BG_CARD);
        btn.setForeground(TEXT_WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.addChangeListener(e -> {
            if(btn.isSelected()) {
                btn.setForeground(ACCENT_PURPLE);
                btn.setFont(btn.getFont().deriveFont(Font.BOLD));
            } else {
                btn.setForeground(TEXT_WHITE);
                btn.setFont(btn.getFont().deriveFont(Font.PLAIN));
            }
        });
    }

    // --- Custom Panels ---
    class RoundedPanel extends JPanel {
        private int radius;
        private Color bg;
        public RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            this.bg = bg;
            setOpaque(false);
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            super.paintComponent(g);
        }
    }

    class DonutChartPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(); int h = getHeight();
            int diameter = Math.min(w, h) - 20;
            int x = (w - diameter) / 2;
            int y = (h - diameter) / 2;

            // Expense Arc (Red)
            g2.setColor(ACCENT_RED);
            g2.fillArc(x, y, diameter, diameter, 90, 220); // 220 degrees needs

            // Food Arc (Green)
            g2.setColor(ACCENT_GREEN);
            g2.fillArc(x, y, diameter, diameter, 90 + 220, 140); // Rest

            // Center Hole (to make it a Donut)
            g2.setColor(BG_CARD);
            int innerD = diameter / 2;
            g2.fillOval(x + diameter/4, y + diameter/4, innerD, innerD);

            // Center Text
            g2.setColor(TEXT_WHITE);
            String txt = "$" + needsExpense;
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(txt, w/2 - fm.stringWidth(txt)/2, h/2 + 5);
        }
    }

    class TransactionListPanel extends JPanel {
        public TransactionListPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
        }
        public void addTransaction(String name, String price, boolean isIncome) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(5, 10, 5, 10));
            row.setMaximumSize(new Dimension(400, 30));

            JLabel n = new JLabel(name);
            n.setForeground(TEXT_GRAY);
            JLabel p = new JLabel(price);
            p.setForeground(TEXT_WHITE);

            row.add(n, BorderLayout.WEST);
            row.add(p, BorderLayout.EAST);
            add(row);
            revalidate();
        }
    }

    // --- SELENIUM THREAD (Kept simple for UI demo) ---
    private void startSeleniumThread() {
        new Thread(() -> {
            ChromeOptions options = new ChromeOptions();
            options.setExperimentalOption("debuggerAddress", "127.0.0.1:9222");
            while (true) {
                if (isStudying) {
                    try {
                        if (driver == null) driver = new ChromeDriver(options);
                        // (Simplified check for brevity - insert full CDP check here if needed)
                    } catch (Exception e) {}
                }
                try { Thread.sleep(5000); } catch (Exception e) {}
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudyToBuyApp().setVisible(true));
    }
}