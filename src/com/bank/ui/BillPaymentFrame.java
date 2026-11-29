package com.bank.ui;

import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
import com.bank.model.Account;
import com.bank.service.BankService;
import com.bank.ui.UITheme.*;
import com.bank.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class BillPaymentFrame extends JFrame {
    private final Account userAccount;
    private final BankService bankService;
    private final DashboardFrame dashboard;

    private JComboBox<String> categoryBox, providerBox;
    private ModernTextField consumerIdField, amountField;
    private JLabel consumerLabel;
    private ModernButton payBtn;
    private LoadingOverlay loadingOverlay;

    private final Map<String, String[]> providersMap = new HashMap<>();

    public BillPaymentFrame(Account userAccount, BankService bankService, DashboardFrame dashboard) {
        this.userAccount = userAccount;
        this.bankService = bankService;
        this.dashboard = dashboard;
        initProviders();
        initUI();
    }

    private void initProviders() {
        providersMap.put("📱 Mobile Recharge", new String[]{"Jio Prepaid", "Airtel India", "Vodafone Idea (Vi)", "BSNL Mobile"});
        providersMap.put("💡 Electricity Bill", new String[]{"Tata Power", "Adani Electricity", "BSES Rajdhani", "State Electricity Board"});
        providersMap.put("🌐 Broadband & Wi-Fi", new String[]{"Airtel Xstream Fiber", "JioFiber", "ACT Fibernet", "BSNL Broadband"});
        providersMap.put("💧 Water Utility", new String[]{"Municipal Corporation Water", "Delhi Jal Board", "Bangalore BWSSB"});
        providersMap.put("📺 DTH / Cable TV", new String[]{"Tata Play", "Airtel Digital TV", "Dish TV", "Sun Direct"});
    }

    private void initUI() {
        setTitle("Bill Payment — Apex Global Bank");
        setSize(540, 580);
        setLocationRelativeTo(dashboard);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLayeredPane root = getLayeredPane();
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(UITheme.BG_MAIN);
        mainPanel.setBounds(0, 0, getWidth(), getHeight());

        loadingOverlay = new LoadingOverlay();
        loadingOverlay.setBounds(0, 0, getWidth(), getHeight());
        root.add(loadingOverlay, JLayeredPane.POPUP_LAYER);

        CardPanel card = new CardPanel(true);
        card.setLayout(new BorderLayout());
        card.setBorder(UITheme.padding(28, 32, 28, 32));
        card.setPreferredSize(new Dimension(476, 520));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(UITheme.padding(0, 0, 24, 0));

        JLabel iconLabel = new JLabel("⚡", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Pay Bills & Recharge");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.COLOR_TEAL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Instant payments for utilities & mobile");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(iconLabel);
        header.add(Box.createVerticalStrut(8));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        card.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        categoryBox = new JComboBox<>(providersMap.keySet().toArray(new String[0]));
        categoryBox.setFont(UITheme.FONT_REGULAR);
        categoryBox.setBackground(UITheme.BG_CARD);
        categoryBox.setForeground(UITheme.TEXT_PRIMARY);
        categoryBox.setBorder(new RoundedBorder(UITheme.BORDER_MEDIUM, UITheme.RADIUS_MD));
        categoryBox.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(UITheme.FONT_REGULAR);
                l.setBorder(UITheme.padding(10, 12, 10, 12));
                if (isSelected) { l.setBackground(UITheme.COLOR_TEAL_LIGHT); l.setForeground(UITheme.COLOR_TEAL); }
                else { l.setBackground(UITheme.BG_CARD); l.setForeground(UITheme.TEXT_PRIMARY); }
                return l;
            }
        });

        providerBox = new JComboBox<>(providersMap.get("📱 Mobile Recharge"));
        providerBox.setFont(UITheme.FONT_REGULAR);
        providerBox.setBackground(UITheme.BG_CARD);
        providerBox.setForeground(UITheme.TEXT_PRIMARY);
        providerBox.setBorder(new RoundedBorder(UITheme.BORDER_MEDIUM, UITheme.RADIUS_MD));
        providerBox.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(UITheme.FONT_REGULAR);
                l.setBorder(UITheme.padding(10, 12, 10, 12));
                if (isSelected) { l.setBackground(UITheme.COLOR_TEAL_LIGHT); l.setForeground(UITheme.COLOR_TEAL); }
                else { l.setBackground(UITheme.BG_CARD); l.setForeground(UITheme.TEXT_PRIMARY); }
                return l;
            }
        });

        consumerLabel = new JLabel("Mobile Number (10 digits):");
        consumerLabel.setFont(UITheme.FONT_BOLD);
        consumerLabel.setForeground(UITheme.TEXT_PRIMARY);

        consumerIdField = new ModernTextField(16, null, "Enter consumer/mobile number");
        amountField = new ModernTextField(16, "Amount (₹)", "Enter bill amount");
        amountField.setFont(new Font("JetBrains Mono", Font.BOLD, 18));

        categoryBox.addActionListener(e -> {
            String cat = (String) categoryBox.getSelectedItem();
            if (cat != null) {
                providerBox.setModel(new DefaultComboBoxModel<>(providersMap.get(cat)));
                if (cat.contains("Mobile")) consumerLabel.setText("Mobile Number:");
                else if (cat.contains("Electricity")) consumerLabel.setText("Consumer CA Number:");
                else consumerLabel.setText("Account / Customer ID:");
            }
        });

        form.add(createComboRow("Bill Category", categoryBox));
        form.add(Box.createVerticalStrut(14));
        form.add(createComboRow("Service Provider", providerBox));
        form.add(Box.createVerticalStrut(14));
        form.add(createFieldRow(consumerLabel, consumerIdField));
        form.add(Box.createVerticalStrut(14));
        form.add(amountField.createLabeledField());
        form.add(Box.createVerticalStrut(14));

        JPanel accRow = new JPanel(new BorderLayout());
        accRow.setOpaque(false);
        JLabel accLabel = new JLabel("Paying From");
        accLabel.setFont(UITheme.FONT_SMALL);
        accLabel.setForeground(UITheme.TEXT_MUTED);
        JLabel accValue = new JLabel(userAccount.getAccountNumber());
        accValue.setFont(UITheme.FONT_MONO_BOLD);
        accValue.setForeground(UITheme.COLOR_PRIMARY);
        accRow.add(accLabel, BorderLayout.WEST);
        accRow.add(accValue, BorderLayout.EAST);
        accRow.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(UITheme.BORDER_LIGHT, UITheme.RADIUS_MD),
            UITheme.padding(12, 16, 12, 16)
        ));
        form.add(accRow);

        card.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(UITheme.padding(16, 0, 0, 0));

        payBtn = new ModernButton("Pay Now", UITheme.COLOR_TEAL, UITheme.COLOR_TEAL_HOVER);
        payBtn.setFont(UITheme.FONT_BOLD);
        payBtn.setPreferredSize(new Dimension(0, 48));
        footer.add(payBtn, BorderLayout.CENTER);

        card.add(footer, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(card, gbc);

        add(mainPanel);

        ToastManager.init(this);

        payBtn.addActionListener(e -> handlePayment());
        amountField.addActionListener(e -> handlePayment());
        consumerIdField.addActionListener(e -> amountField.requestFocus());
    }

    private JPanel createComboRow(String label, JComboBox<String> combo) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        row.add(lbl, BorderLayout.NORTH);
        row.add(combo, BorderLayout.CENTER);
        return row;
    }

    private JPanel createFieldRow(JLabel label, ModernTextField field) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.add(label, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void handlePayment() {
        consumerIdField.setError(false, "");
        amountField.setError(false, "");

        String category = (String) categoryBox.getSelectedItem();
        String provider = (String) providerBox.getSelectedItem();
        String consumerId = ValidationUtil.sanitize(consumerIdField.getText());
        String amountText = ValidationUtil.sanitize(amountField.getText());

        boolean hasError = false;
        if (consumerId.isEmpty()) { consumerIdField.setError(true, "Required"); hasError = true; }
        if (amountText.isEmpty()) { amountField.setError(true, "Required"); hasError = true; }
        if (hasError) return;

        try { validateConsumerId(consumerId, category); }
        catch (IllegalArgumentException ex) { consumerIdField.setError(true, ex.getMessage()); return; }

        double amount;
        try { amount = Double.parseDouble(amountText); ValidationUtil.validatePositiveAmount(amount, "Bill amount"); }
        catch (NumberFormatException ex) { amountField.setError(true, "Invalid number"); return; }
        catch (IllegalArgumentException ex) { amountField.setError(true, ex.getMessage()); return; }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Pay ₹" + String.format("%,.2f", amount) + " to " + provider + " (" + consumerId + ")?",
            "Confirm Payment", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        payBtn.setLoading(true);
        loadingOverlay.show("Processing payment...");
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            Exception error;
            @Override protected Void doInBackground() {
                try { bankService.payBill(userAccount.getAccountNumber(), category, provider, consumerId, amount); }
                catch (Exception ex) { error = ex; }
                return null;
            }
            @Override protected void done() {
                payBtn.setLoading(false);
                loadingOverlay.hide();
                if (error != null) {
                    if (error instanceof InsufficientFundsException) ToastManager.error("Insufficient funds!");
                    else if (error instanceof InvalidAmountException) amountField.setError(true, error.getMessage());
                    else ToastManager.error(error.getMessage());
                } else {
                    showReceipt(category, provider, consumerId, amount);
                    dashboard.refreshBalance();
                    dispose();
                }
            }
        };
        worker.execute();
    }

    private void validateConsumerId(String consumerId, String category) {
        if (category.contains("Mobile")) {
            if (!consumerId.matches("^[6-9]\\d{9}$")) throw new IllegalArgumentException("Valid 10-digit mobile starting with 6-9");
        } else if (category.contains("Electricity")) {
            if (consumerId.length() < 6) throw new IllegalArgumentException("Consumer CA number ≥ 6 chars");
        } else {
            if (consumerId.length() < 4) throw new IllegalArgumentException("Account/Customer ID ≥ 4 chars");
        }
    }

    private void showReceipt(String category, String provider, String consumerId, double amount) {
        String txnId = "TXN" + (10000000 + new Random().nextInt(90000000));
        String receipt = String.format("""
            ========================================
                      PAYMENT RECEIPT
            ========================================
            Transaction ID : %s
            Status         : SUCCESSFUL
            Date & Time    : %s

            Category       : %s
            Biller         : %s
            Consumer ID    : %s
            Amount Paid    : ₹ %,.2f
            Debited From   : %s
            ========================================
            Thank you for banking with Apex Global Bank!
            """, txnId, new java.util.Date(), category, provider, consumerId, amount, userAccount.getAccountNumber());

        JTextArea receiptArea = new JTextArea(receipt);
        receiptArea.setFont(UITheme.FONT_MONO);
        receiptArea.setEditable(false);
        receiptArea.setBackground(new Color(0xF8FAFC));
        receiptArea.setBorder(UITheme.padding(16, 16, 16, 16));

        JOptionPane.showMessageDialog(this, new JScrollPane(receiptArea), "Payment Successful", JOptionPane.INFORMATION_MESSAGE);
    }
}