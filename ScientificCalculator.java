import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class ScientificCalculator extends JFrame implements ActionListener {
    private JTextField display;
    private JTextArea historyArea;
    private double num1 = 0, num2 = 0, result = 0;
    private char operator;
    private boolean isScientificMode = false;
    private boolean isDarkMode = true; // Start with dark mode for premium look
    private List<String> history = new ArrayList<>();
    
    private JPanel scientificPanel;
    private JPanel basicPanel;
    
    // Premium Colors - Dark Theme (Default)
    private final Color DARK_BG = new Color(18, 18, 18);
    private final Color DARK_CARD = new Color(30, 30, 35);
    private final Color DARK_DISPLAY_BG = new Color(25, 25, 30);
    private final Color DARK_TEXT = new Color(240, 240, 240);
    private final Color DARK_SECONDARY_TEXT = new Color(180, 180, 180);
    
    // Premium Colors - Light Theme
    private final Color LIGHT_BG = new Color(245, 245, 250);
    private final Color LIGHT_CARD = new Color(255, 255, 255);
    private final Color LIGHT_DISPLAY_BG = new Color(250, 250, 255);
    private final Color LIGHT_TEXT = new Color(30, 30, 35);
    private final Color LIGHT_SECONDARY_TEXT = new Color(100, 100, 120);
    
    // Accent Colors
    private final Color PRIMARY_ACCENT = new Color(0, 150, 255);
    private final Color SECONDARY_ACCENT = new Color(255, 100, 100);
    private final Color SUCCESS_COLOR = new Color(100, 255, 150);
    
    // Button Colors
    private final Color NUMBER_BUTTON_DARK = new Color(45, 45, 50);
    private final Color OPERATOR_BUTTON_DARK = new Color(0, 120, 215);
    private final Color SCIENTIFIC_BUTTON_DARK = new Color(80, 60, 140);
    private final Color FUNCTION_BUTTON_DARK = new Color(200, 60, 80);
    
    private final Color NUMBER_BUTTON_LIGHT = new Color(230, 230, 235);
    private final Color OPERATOR_BUTTON_LIGHT = new Color(70, 150, 255);
    private final Color SCIENTIFIC_BUTTON_LIGHT = new Color(120, 100, 200);
    private final Color FUNCTION_BUTTON_LIGHT = new Color(220, 80, 100);

    public ScientificCalculator() {
        setTitle("🚀 Premium Scientific Calculator");
        setSize(800, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);
        
        createMenuBar();
        createDisplay();
        createCalculator();
        createHistoryPanel();
        
        applyDarkTheme(); // Start with premium dark theme
        setVisible(true);
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(DARK_CARD);
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        JMenu viewMenu = new JMenu("🎛️  View");
        viewMenu.setFont(new Font("Segoe UI", Font.BOLD, 12));
        viewMenu.setForeground(DARK_TEXT);
        
        JCheckBoxMenuItem scientificItem = new JCheckBoxMenuItem("🔬 Scientific Mode");
        JCheckBoxMenuItem darkModeItem = new JCheckBoxMenuItem("🌙 Dark Mode");
        darkModeItem.setSelected(true); // Dark mode default
        
        scientificItem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        darkModeItem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        scientificItem.addActionListener(e -> {
            toggleScientificMode(scientificItem.isSelected());
            animateToggle(scientificPanel, scientificItem.isSelected());
        });
        darkModeItem.addActionListener(e -> {
            toggleDarkMode(darkModeItem.isSelected());
            animateThemeTransition();
        });
        
        viewMenu.add(scientificItem);
        viewMenu.add(darkModeItem);
        menuBar.add(viewMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void createDisplay() {
        JPanel displayContainer = new JPanel(new BorderLayout());
        displayContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        displayContainer.setOpaque(false);
        
        // Add title label
        JLabel titleLabel = new JLabel("PREMIUM CALCULATOR");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setForeground(PRIMARY_ACCENT);
        displayContainer.add(titleLabel, BorderLayout.NORTH);
        
        display = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw rounded background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Draw border
                g2d.setColor(PRIMARY_ACCENT);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 20, 20);
                
                super.paintComponent(g);
                g2d.dispose();
            }
        };
        
        display.setFont(new Font("Segoe UI", Font.BOLD, 32));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        display.setForeground(DARK_TEXT);
        display.setCaretColor(PRIMARY_ACCENT);
        
        displayContainer.add(display, BorderLayout.CENTER);
        add(displayContainer, BorderLayout.NORTH);
    }
    
    private void createCalculator() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        mainPanel.setOpaque(false);
        
        // Basic calculator panel
        basicPanel = new JPanel(new GridLayout(5, 4, 10, 10));
        basicPanel.setOpaque(false);
        basicPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        String[] basicButtons = {
            "C", "⌫", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "0", ".", "=", "√"
        };
        
        for (String text : basicButtons) {
            JButton btn = createPremiumButton(text);
            btn.addActionListener(this);
            basicPanel.add(btn);
        }
        
        // Scientific panel (initially hidden)
        scientificPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        scientificPanel.setOpaque(false);
        scientificPanel.setVisible(false);
        
        String[] sciButtons = {
            "sin", "cos", "tan", "π",
            "log", "ln", "x²", "x³",
            "(", ")", "x^y", "1/x",
            "e", "!", "±", "Rand"
        };
        
        for (String text : sciButtons) {
            JButton btn = createPremiumButton(text);
            btn.addActionListener(this);
            scientificPanel.add(btn);
        }
        
        mainPanel.add(basicPanel, BorderLayout.NORTH);
        mainPanel.add(scientificPanel, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JButton createPremiumButton(String text) {
        JButton button = new JButton(text) {
            private boolean hover = false;
            private boolean pressed = false;
            
            {
                setFont(new Font("Segoe UI", Font.BOLD, 16));
                setFocusPainted(false);
                setBorderPainted(false);
                setContentAreaFilled(false);
                setForeground(Color.WHITE);
                
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hover = true;
                        repaint();
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hover = false;
                        repaint();
                    }
                    
                    @Override
                    public void mousePressed(MouseEvent e) {
                        pressed = true;
                        repaint();
                    }
                    
                    @Override
                    public void mouseReleased(MouseEvent e) {
                        pressed = false;
                        repaint();
                    }
                });
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color buttonColor = getButtonColor(text);
                
                if (pressed) {
                    buttonColor = buttonColor.darker();
                } else if (hover) {
                    buttonColor = buttonColor.brighter();
                }
                
                // Draw rounded background
                g2d.setColor(buttonColor);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Draw border
                g2d.setColor(buttonColor.brighter());
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 15, 15);
                
                // Draw text
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        
        return button;
    }
    
    private Color getButtonColor(String text) {
        if (isDarkMode) {
            if (text.matches("[0-9.]")) return NUMBER_BUTTON_DARK;
            if (text.matches("[+\\-×÷=√%]")) return OPERATOR_BUTTON_DARK;
            if (text.equals("C") || text.equals("⌫")) return FUNCTION_BUTTON_DARK;
            return SCIENTIFIC_BUTTON_DARK;
        } else {
            if (text.matches("[0-9.]")) return NUMBER_BUTTON_LIGHT;
            if (text.matches("[+\\-×÷=√%]")) return OPERATOR_BUTTON_LIGHT;
            if (text.equals("C") || text.equals("⌫")) return FUNCTION_BUTTON_LIGHT;
            return SCIENTIFIC_BUTTON_LIGHT;
        }
    }
    
    private void createHistoryPanel() {
        JPanel historyContainer = new JPanel(new BorderLayout());
        historyContainer.setPreferredSize(new Dimension(250, 0));
        historyContainer.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 20));
        historyContainer.setOpaque(false);
        
        // History header with icon
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel historyLabel = new JLabel("📊 Calculation History");
        historyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        historyLabel.setForeground(isDarkMode ? DARK_TEXT : LIGHT_TEXT);
        headerPanel.add(historyLabel, BorderLayout.WEST);
        
        JButton clearHistoryBtn = new JButton("🗑️");
        clearHistoryBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        clearHistoryBtn.setFocusPainted(false);
        clearHistoryBtn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        clearHistoryBtn.setBackground(SECONDARY_ACCENT);
        clearHistoryBtn.setForeground(Color.WHITE);
        clearHistoryBtn.addActionListener(e -> {
            history.clear();
            historyArea.setText("");
            animateClearHistory();
        });
        headerPanel.add(clearHistoryBtn, BorderLayout.EAST);
        
        // History area with styling
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        historyArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(isDarkMode ? DARK_CARD : LIGHT_CARD, 1));
        scrollPane.setBackground(isDarkMode ? DARK_CARD : LIGHT_CARD);
        
        historyContainer.add(headerPanel, BorderLayout.NORTH);
        historyContainer.add(scrollPane, BorderLayout.CENTER);
        add(historyContainer, BorderLayout.EAST);
    }
    
    private void toggleScientificMode(boolean enabled) {
        isScientificMode = enabled;
        scientificPanel.setVisible(enabled);
        revalidate();
        repaint();
    }
    
    private void toggleDarkMode(boolean enabled) {
        isDarkMode = enabled;
        if (enabled) {
            applyDarkTheme();
        } else {
            applyLightTheme();
        }
    }
    
    private void applyDarkTheme() {
        getContentPane().setBackground(DARK_BG);
        display.setBackground(DARK_DISPLAY_BG);
        display.setForeground(DARK_TEXT);
        historyArea.setBackground(DARK_CARD);
        historyArea.setForeground(DARK_TEXT);
        historyArea.setCaretColor(PRIMARY_ACCENT);
        
        // Update menu bar
        if (getJMenuBar() != null) {
            getJMenuBar().setBackground(DARK_CARD);
        }
        
        updateAllButtons();
        repaint();
    }
    
    private void applyLightTheme() {
        getContentPane().setBackground(LIGHT_BG);
        display.setBackground(LIGHT_DISPLAY_BG);
        display.setForeground(LIGHT_TEXT);
        historyArea.setBackground(LIGHT_CARD);
        historyArea.setForeground(LIGHT_TEXT);
        historyArea.setCaretColor(PRIMARY_ACCENT);
        
        // Update menu bar
        if (getJMenuBar() != null) {
            getJMenuBar().setBackground(LIGHT_CARD);
        }
        
        updateAllButtons();
        repaint();
    }
    
    private void updateAllButtons() {
        for (Component comp : basicPanel.getComponents()) {
            if (comp instanceof JButton) {
                comp.repaint();
            }
        }
        for (Component comp : scientificPanel.getComponents()) {
            if (comp instanceof JButton) {
                comp.repaint();
            }
        }
    }
    
    // Animation methods
    private void animateToggle(JPanel panel, boolean visible) {
        Timer timer = new Timer(10, null);
        timer.addActionListener(e -> {
            panel.repaint();
            timer.stop();
        });
        timer.start();
    }
    
    private void animateThemeTransition() {
        Timer timer = new Timer(50, null);
        int[] count = {0};
        
        timer.addActionListener(e -> {
            count[0]++;
            getContentPane().repaint();
            if (count[0] >= 3) {
                timer.stop();
            }
        });
        timer.start();
    }
    
    private void animateClearHistory() {
        Color original = historyArea.getBackground();
        Timer timer = new Timer(100, null);
        int[] flashCount = {0};
        
        timer.addActionListener(e -> {
            flashCount[0]++;
            if (flashCount[0] % 2 == 0) {
                historyArea.setBackground(SECONDARY_ACCENT);
            } else {
                historyArea.setBackground(isDarkMode ? DARK_CARD : LIGHT_CARD);
            }
            
            if (flashCount[0] >= 6) {
                timer.stop();
                historyArea.setBackground(isDarkMode ? DARK_CARD : LIGHT_CARD);
            }
        });
        timer.start();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        
        try {
            if ((command.charAt(0) >= '0' && command.charAt(0) <= '9') || command.equals(".")) {
                display.setText(display.getText() + command);
            } else if (command.equals("C")) {
                display.setText("");
                num1 = num2 = result = 0;
            } else if (command.equals("⌫")) {
                String currentText = display.getText();
                if (!currentText.isEmpty()) {
                    display.setText(currentText.substring(0, currentText.length() - 1));
                }
            } else if (command.equals("√")) {
                double val = Double.parseDouble(display.getText());
                if (val >= 0) {
                    result = Math.sqrt(val);
                    display.setText(String.valueOf(result));
                    addToHistory("√(" + val + ") = " + result);
                } else {
                    display.setText("Error");
                }
            } else if (command.equals("%")) {
                double val = Double.parseDouble(display.getText());
                result = val / 100;
                display.setText(String.valueOf(result));
                addToHistory(val + "% = " + result);
            } else if (command.equals("=")) {
                num2 = Double.parseDouble(display.getText());
                
                // Convert display operators to actual operators
                char actualOperator = operator;
                if (operator == '×') actualOperator = '*';
                if (operator == '÷') actualOperator = '/';
                if (operator == '−') actualOperator = '-';
                
                switch (actualOperator) {
                    case '+': result = num1 + num2; break;
                    case '-': result = num1 - num2; break;
                    case '*': result = num1 * num2; break;
                    case '/': result = num2 != 0 ? num1 / num2 : Double.NaN; break;
                    case '^': result = Math.pow(num1, num2); break;
                }
                
                if (Double.isNaN(result)) {
                    display.setText("Error");
                } else {
                    display.setText(String.valueOf(result));
                    addToHistory(num1 + " " + operator + " " + num2 + " = " + result);
                }
            } else if (command.equals("sin")) {
                double val = Double.parseDouble(display.getText());
                result = Math.sin(Math.toRadians(val));
                display.setText(String.valueOf(result));
                addToHistory("sin(" + val + "°) = " + result);
            } else if (command.equals("cos")) {
                double val = Double.parseDouble(display.getText());
                result = Math.cos(Math.toRadians(val));
                display.setText(String.valueOf(result));
                addToHistory("cos(" + val + "°) = " + result);
            } else if (command.equals("tan")) {
                double val = Double.parseDouble(display.getText());
                result = Math.tan(Math.toRadians(val));
                display.setText(String.valueOf(result));
                addToHistory("tan(" + val + "°) = " + result);
            } else if (command.equals("π")) {
                display.setText(String.valueOf(Math.PI));
            } else if (command.equals("log")) {
                double val = Double.parseDouble(display.getText());
                result = Math.log10(val);
                display.setText(String.valueOf(result));
                addToHistory("log(" + val + ") = " + result);
            } else if (command.equals("ln")) {
                double val = Double.parseDouble(display.getText());
                result = Math.log(val);
                display.setText(String.valueOf(result));
                addToHistory("ln(" + val + ") = " + result);
            } else if (command.equals("x²")) {
                double val = Double.parseDouble(display.getText());
                result = val * val;
                display.setText(String.valueOf(result));
                addToHistory(val + "² = " + result);
            } else if (command.equals("x³")) {
                double val = Double.parseDouble(display.getText());
                result = val * val * val;
                display.setText(String.valueOf(result));
                addToHistory(val + "³ = " + result);
            } else if (command.equals("x^y")) {
                num1 = Double.parseDouble(display.getText());
                operator = '^';
                display.setText("");
            } else if (command.equals("1/x")) {
                double val = Double.parseDouble(display.getText());
                if (val != 0) {
                    result = 1 / val;
                    display.setText(String.valueOf(result));
                    addToHistory("1/" + val + " = " + result);
                } else {
                    display.setText("Error");
                }
            } else if (command.equals("e")) {
                display.setText(String.valueOf(Math.E));
            } else if (command.equals("!")) {
                int val = Integer.parseInt(display.getText());
                if (val >= 0 && val <= 20) {
                    result = factorial(val);
                    display.setText(String.valueOf(result));
                    addToHistory(val + "! = " + result);
                } else {
                    display.setText("Error");
                }
            } else if (command.equals("±")) {
                double val = Double.parseDouble(display.getText());
                result = -val;
                display.setText(String.valueOf(result));
            } else if (command.equals("Rand")) {
                result = Math.random();
                display.setText(String.valueOf(result));
                addToHistory("rand() = " + result);
            } else if (command.equals("(")) {
                display.setText(display.getText() + "(");
            } else if (command.equals(")")) {
                display.setText(display.getText() + ")");
            } else {
                // Basic operators (+, -, ×, ÷)
                if (!display.getText().isEmpty()) {
                    num1 = Double.parseDouble(display.getText());
                    operator = command.charAt(0);
                    display.setText("");
                }
            }
        } catch (Exception ex) {
            display.setText("Error");
        }
    }
    
    private long factorial(int n) {
        if (n < 0) return -1;
        if (n == 0) return 1;
        long fact = 1;
        for (int i = 2; i <= n; i++) {
            fact *= i;
        }
        return fact;
    }
    
    private void addToHistory(String entry) {
        history.add(entry);
        historyArea.append("• " + entry + "\n");
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new ScientificCalculator());
    }
}