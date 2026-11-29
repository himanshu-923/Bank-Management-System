package com.bank.ui;

import com.bank.model.Account;
import com.bank.service.BankService;
import com.bank.ui.UITheme.*;
import com.bank.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class CalculatorFrame extends JFrame {
    private final BankService bankService;
    private final Account userAccount;
    private final DashboardFrame dashboard;

    public CalculatorFrame(BankService bankService, Account userAccount, DashboardFrame dashboard) {
        this.bankService = bankService;
        this.userAccount = userAccount;
        this.dashboard = dashboard;
        initUI();
    }

    private void initUI() {
        setTitle("Financial Calculators — Apex Global Bank");
        setSize(700, 580);
        setLocationRelativeTo(dashboard);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(UITheme.BG_MAIN);
        mainPanel.setBorder(UITheme.padding(24, 24, 24, 24));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("📊 Financial Calculators");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.COLOR_PRIMARY);

        JLabel subtitle = new JLabel("Compound Interest & Loan Amortization (Math.pow)");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_BOLD);
        tabbedPane.setBackground(UITheme.BG_MAIN);
        tabbedPane.setForeground(UITheme.TEXT_PRIMARY);
        tabbedPane.addTab("📈 Fixed Deposit", createFDPanel());
        tabbedPane.addTab("💳 Loan EMI", createLoanPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createFDPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Color.WHITE);
        panel.setBorder(UITheme.padding(20, 24, 20, 24));

        JPanel form = new JPanel(new GridLayout(3, 2, 16, 16));
        form.setOpaque(false);

        ModernTextField amountField = new ModernTextField(14, "Investment Amount (₹)", "Min ₹1,000");
        amountField.setText("100000");
        amountField.setFont(UITheme.FONT_MONO_BOLD);

        JComboBox<String> tenureBox = new JComboBox<>(new String[]{"1 Year", "2 Years", "3 Years", "5 Years", "10 Years"});
        tenureBox.setFont(UITheme.FONT_REGULAR);
        tenureBox.setBackground(UITheme.BG_CARD);
        tenureBox.setBorder(new RoundedBorder(UITheme.BORDER_MEDIUM, UITheme.RADIUS_MD));

        ModernTextField rateField = new ModernTextField(14, "Interest Rate (% p.a.)", "Auto-set by tenure");
        rateField.setText("7.0");
        rateField.setEditable(false);
        rateField.setBackground(new Color(0xF1F5F9));

        tenureBox.addActionListener(e -> {
            int idx = tenureBox.getSelectedIndex();
            double[] rates = {6.5, 7.0, 7.25, 7.5, 7.75};
            rateField.setText(String.valueOf(rates[idx]));
            calculateFDPreview(amountField, tenureBox, rateField);
        });

        addFormField(form, "Investment Amount", amountField);
        addFormField(form, "Tenure", tenureBox);
        addFormField(form, "Interest Rate", rateField);
        panel.add(form, BorderLayout.NORTH);

        FDResultCard resultCard = new FDResultCard();
        panel.add(resultCard, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        actionPanel.setOpaque(false);

        ModernButton calcBtn = new ModernButton("Calculate", UITheme.COLOR_PRIMARY, UITheme.COLOR_PRIMARY_HOVER);
        calcBtn.addActionListener(e -> calculateFDPreview(amountField, tenureBox, rateField, resultCard));

        ModernButton bookBtn = new ModernButton("Book FD", UITheme.COLOR_SUCCESS, UITheme.COLOR_SUCCESS_HOVER);
        bookBtn.addActionListener(e -> handleFDBooking(amountField, tenureBox, rateField));

        actionPanel.add(calcBtn);
        actionPanel.add(bookBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        calculateFDPreview(amountField, tenureBox, rateField, resultCard);

        return panel;
    }

    private void calculateFDPreview(ModernTextField amountField, JComboBox<String> tenureBox,
                                     ModernTextField rateField) {
        calculateFDPreview(amountField, tenureBox, rateField, null);
    }

    private void calculateFDPreview(ModernTextField amountField, JComboBox<String> tenureBox,
                                     ModernTextField rateField, FDResultCard card) {
        try {
            String amountText = ValidationUtil.sanitize(amountField.getText());
            if (amountText.isEmpty()) return;

            double p = Double.parseDouble(amountText);
            ValidationUtil.validatePositiveAmount(p, "Investment amount");

            int tenure = Integer.parseInt(((String) tenureBox.getSelectedItem()).split(" ")[0]);
            ValidationUtil.validatePositiveInt(tenure, "Tenure");

            double r = Double.parseDouble(rateField.getText().trim());
            ValidationUtil.validatePositiveAmount(r, "Interest rate");

            double maturity = bankService.calculateFDMaturity(p, r, tenure);
            double interest = maturity - p;

            if (card != null) {
                card.animateValues(p, interest, maturity, r, tenure);
            }
        } catch (Exception ex) {
            // Silent fail for preview
        }
    }

    private void handleFDBooking(ModernTextField amountField, JComboBox<String> tenureBox, ModernTextField rateField) {
        if (userAccount == null) { UITheme.ToastManager.error("Please log in"); return; }
        try {
            String amountText = ValidationUtil.sanitize(amountField.getText());
            if (amountText.isEmpty()) { UITheme.ToastManager.error("Enter amount"); return; }

            double p = Double.parseDouble(amountText);
            ValidationUtil.validatePositiveAmount(p, "Investment amount");

            int tenure = Integer.parseInt(((String) tenureBox.getSelectedItem()).split(" ")[0]);
            ValidationUtil.validatePositiveInt(tenure, "Tenure");

            double r = Double.parseDouble(rateField.getText().trim());
            ValidationUtil.validatePositiveAmount(r, "Interest rate");

            int confirm = JOptionPane.showConfirmDialog(this,
                "Book " + tenure + "-year FD @ " + r + "%?\nInvest: ₹" + String.format("%,.2f", p) +
                "\nMaturity: ₹" + String.format("%,.2f", bankService.calculateFDMaturity(p, r, tenure)),
                "Confirm FD Booking", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                bankService.bookFixedDeposit(userAccount.getAccountNumber(), p, tenure, r);
                UITheme.ToastManager.success("FD booked successfully!");
                if (dashboard != null) dashboard.refreshBalance();
                dispose();
            }
        } catch (Exception ex) {
            UITheme.ToastManager.error("Booking failed: " + ex.getMessage());
        }
    }

    private JPanel createLoanPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Color.WHITE);
        panel.setBorder(UITheme.padding(20, 24, 20, 24));

        JPanel form = new JPanel(new GridLayout(3, 2, 16, 16));
        form.setOpaque(false);

        ModernTextField loanField = new ModernTextField(14, "Loan Amount (₹)", "₹50,000 - ₹5 Cr");
        loanField.setText("500000");
        loanField.setFont(UITheme.FONT_MONO_BOLD);

        ModernTextField rateField = new ModernTextField(14, "Interest Rate (% p.a.)", "8.5% - 14%");
        rateField.setText("9.5");
        rateField.setFont(UITheme.FONT_MONO_BOLD);

        JComboBox<String> tenureBox = new JComboBox<>(new String[]{"1 Year", "2 Years", "3 Years", "5 Years", "7 Years", "10 Years", "15 Years", "20 Years"});
        tenureBox.setFont(UITheme.FONT_REGULAR);
        tenureBox.setBackground(UITheme.BG_CARD);
        tenureBox.setBorder(new RoundedBorder(UITheme.BORDER_MEDIUM, UITheme.RADIUS_MD));
        tenureBox.setSelectedIndex(3);

        addFormField(form, "Loan Amount", loanField);
        addFormField(form, "Interest Rate", rateField);
        addFormField(form, "Tenure", tenureBox);
        panel.add(form, BorderLayout.NORTH);

        LoanResultCard resultCard = new LoanResultCard();
        panel.add(resultCard, BorderLayout.CENTER);

        ModernButton calcBtn = new ModernButton("Calculate EMI", UITheme.COLOR_PURPLE, UITheme.COLOR_PURPLE_HOVER);
        calcBtn.setPreferredSize(new Dimension(200, 44));
        calcBtn.addActionListener(e -> calculateLoanPreview(loanField, rateField, tenureBox, resultCard));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actionPanel.setOpaque(false);
        actionPanel.add(calcBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        calculateLoanPreview(loanField, rateField, tenureBox, resultCard);

        return panel;
    }

    private void calculateLoanPreview(ModernTextField loanField, ModernTextField rateField, JComboBox<String> tenureBox, LoanResultCard card) {
        try {
            String loanText = ValidationUtil.sanitize(loanField.getText());
            if (loanText.isEmpty()) return;

            double principal = Double.parseDouble(loanText);
            ValidationUtil.validatePositiveAmount(principal, "Loan amount");

            String rateText = ValidationUtil.sanitize(rateField.getText());
            if (rateText.isEmpty()) return;

            double rate = Double.parseDouble(rateText);
            ValidationUtil.validatePositiveAmount(rate, "Interest rate");

            int years = Integer.parseInt(((String) tenureBox.getSelectedItem()).split(" ")[0]);
            ValidationUtil.validatePositiveInt(years, "Tenure");

            double emi = bankService.calculateLoanEMI(principal, rate, years);
            double totalPayment = emi * years * 12;
            double totalInterest = totalPayment - principal;

            card.animateValues(emi, totalInterest, totalPayment, principal, rate, years);
        } catch (Exception ex) {
            // Silent fail
        }
    }

    private void addFormField(JPanel parent, String labelText, JComponent comp) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        wrapper.add(lbl, BorderLayout.NORTH);
        wrapper.add(comp, BorderLayout.CENTER);
        parent.add(wrapper);
        parent.add(new JPanel() {{ setOpaque(false); }});
    }

    private static class FDResultCard extends CardPanel {
        private JLabel investedLabel, interestLabel, maturityLabel;
        private double currentInvested = 0, currentInterest = 0, currentMaturity = 0;

        public FDResultCard() {
            setLayout(new BorderLayout());
            setBorder(UITheme.padding(20, 20, 20, 20));

            JLabel title = new JLabel("Projected Returns");
            title.setFont(UITheme.FONT_HEADER);
            title.setForeground(UITheme.TEXT_PRIMARY);
            title.setBorder(UITheme.padding(0, 0, 16, 0));
            add(title, BorderLayout.NORTH);

            ChartPanel chart = new ChartPanel();
            add(chart, BorderLayout.CENTER);

            JPanel values = new JPanel(new GridLayout(3, 2, 8, 8));
            values.setOpaque(false);
            values.setBorder(UITheme.padding(16, 0, 0, 0));

            investedLabel = createValueLabel("Total Invested", "₹0");
            interestLabel = createValueLabel("Est. Interest", "₹0");
            maturityLabel = createValueLabel("Maturity Value", "₹0");
            maturityLabel.setForeground(UITheme.COLOR_SUCCESS);

            values.add(investedLabel);
            values.add(interestLabel);
            values.add(new JLabel());
            values.add(maturityLabel);

            add(values, BorderLayout.SOUTH);
        }

        private JLabel createValueLabel(String label, String value) {
            JPanel p = new JPanel(new BorderLayout());
            p.setOpaque(false);
            JLabel l = new JLabel(label);
            l.setFont(UITheme.FONT_SMALL);
            l.setForeground(UITheme.TEXT_MUTED);
            JLabel v = new JLabel(value, SwingConstants.RIGHT);
            v.setFont(UITheme.FONT_MONO_BOLD);
            v.setForeground(UITheme.TEXT_PRIMARY);
            p.add(l, BorderLayout.WEST);
            p.add(v, BorderLayout.CENTER);
            return v;
        }

        public void animateValues(double invested, double interest, double maturity, double rate, int tenure) {
            currentInvested = invested;
            currentInterest = interest;
            currentMaturity = maturity;

            investedLabel.setText("₹" + String.format("%,.2f", invested));
            interestLabel.setText("₹" + String.format("%,.2f", interest));
            maturityLabel.setText("₹" + String.format("%,.2f", maturity));

            repaint();
        }

        private class ChartPanel extends JPanel {
            public ChartPanel() { setOpaque(false); setPreferredSize(new Dimension(0, 140)); }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth(), h = getHeight();
                int cx = w / 2, cy = h / 2 + 10, r = Math.min(w, h) / 2 - 20;

                g2.setColor(UITheme.BORDER_LIGHT);
                g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));

                if (currentMaturity > 0) {
                    float progress = (float) (currentInterest / currentMaturity);
                    g2.setColor(UITheme.COLOR_SUCCESS);
                    g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawArc(cx - r, cy - r, r * 2, r * 2, -90, (int) (360 * progress));
                }

                g2.setFont(UITheme.FONT_MONO_LG);
                g2.setColor(UITheme.TEXT_PRIMARY);
                String text = "₹" + String.format("%,.0f", currentMaturity);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, cx - fm.stringWidth(text)/2, cy + fm.getAscent()/2);

                g2.setFont(UITheme.FONT_SMALL);
                g2.setColor(UITheme.TEXT_MUTED);
                String sub = "Maturity Value";
                fm = g2.getFontMetrics();
                g2.drawString(sub, cx - fm.stringWidth(sub)/2, cy + 30);

                g2.dispose();
            }
        }
    }

    private static class LoanResultCard extends CardPanel {
        private JLabel emiLabel, interestLabel, totalLabel;
        private double currentEmi = 0, currentInterest = 0, currentTotal = 0;

        public LoanResultCard() {
            setLayout(new BorderLayout());
            setBorder(UITheme.padding(20, 20, 20, 20));

            JLabel title = new JLabel("Loan Summary");
            title.setFont(UITheme.FONT_HEADER);
            title.setForeground(UITheme.TEXT_PRIMARY);
            title.setBorder(UITheme.padding(0, 0, 16, 0));
            add(title, BorderLayout.NORTH);

            BreakdownPanel breakdown = new BreakdownPanel();
            add(breakdown, BorderLayout.CENTER);

            JPanel values = new JPanel(new GridLayout(3, 2, 8, 8));
            values.setOpaque(false);
            values.setBorder(UITheme.padding(16, 0, 0, 0));

            emiLabel = createValueLabel("Monthly EMI", "₹0");
            emiLabel.setForeground(UITheme.COLOR_PURPLE);
            interestLabel = createValueLabel("Total Interest", "₹0");
            interestLabel.setForeground(UITheme.COLOR_DANGER);
            totalLabel = createValueLabel("Total Payment", "₹0");
            totalLabel.setForeground(UITheme.TEXT_PRIMARY);

            values.add(emiLabel);
            values.add(interestLabel);
            values.add(new JLabel());
            values.add(totalLabel);

            add(values, BorderLayout.SOUTH);
        }

        private JLabel createValueLabel(String label, String value) {
            JPanel p = new JPanel(new BorderLayout());
            p.setOpaque(false);
            JLabel l = new JLabel(label);
            l.setFont(UITheme.FONT_SMALL);
            l.setForeground(UITheme.TEXT_MUTED);
            JLabel v = new JLabel(value, SwingConstants.RIGHT);
            v.setFont(UITheme.FONT_MONO_BOLD);
            p.add(l, BorderLayout.WEST);
            p.add(v, BorderLayout.CENTER);
            return v;
        }

        public void animateValues(double emi, double interest, double total, double principal, double rate, int years) {
            currentEmi = emi; currentInterest = interest; currentTotal = total;
            emiLabel.setText("₹" + String.format("%,.2f", emi));
            interestLabel.setText("₹" + String.format("%,.2f", interest));
            totalLabel.setText("₹" + String.format("%,.2f", total));
            repaint();
        }

        private class BreakdownPanel extends JPanel {
            public BreakdownPanel() { setOpaque(false); setPreferredSize(new Dimension(0, 140)); }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth(), h = getHeight();
                int barH = 40, gap = 16;
                int y = (h - barH * 2 - gap) / 2;

                drawBar(g2, 40, y, w - 80, barH, currentTotal > 0 ? (currentTotal - currentInterest) / currentTotal : 0,
                    UITheme.COLOR_PRIMARY, "Principal: ₹" + String.format("%,.0f", currentTotal - currentInterest));

                drawBar(g2, 40, y + barH + gap, w - 80, barH, currentTotal > 0 ? currentInterest / currentTotal : 0,
                    UITheme.COLOR_DANGER, "Interest: ₹" + String.format("%,.0f", currentInterest));

                g2.dispose();
            }

            private void drawBar(Graphics2D g2, int x, int y, int w, int h, double progress, Color color, String label) {
                g2.setColor(UITheme.BORDER_LIGHT);
                g2.fill(new RoundRectangle2D.Double(x, y, w, h, h/2, h/2));

                if (progress > 0) {
                    int fillW = (int) (w * progress);
                    g2.setColor(color);
                    g2.fill(new RoundRectangle2D.Double(x, y, fillW, h, h/2, h/2));
                }

                g2.setFont(UITheme.FONT_REGULAR);
                g2.setColor(UITheme.TEXT_PRIMARY);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, x, y - 6);
            }
        }
    }
}