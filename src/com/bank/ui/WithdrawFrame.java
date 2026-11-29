package com.bank.ui;

import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
import com.bank.service.BankService;
import com.bank.ui.UITheme.*;
import com.bank.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

public class WithdrawFrame extends JFrame {
    private final String accountNumber;
    private final BankService bankService;
    private final DashboardFrame dashboard;
    private ModernTextField amountField;
    private ModernButton withdrawBtn;
    private LoadingOverlay loadingOverlay;

    public WithdrawFrame(String accountNumber, BankService bankService, DashboardFrame dashboard) {
        this.accountNumber = accountNumber;
        this.bankService = bankService;
        this.dashboard = dashboard;
        initUI();
    }

    private void initUI() {
        setTitle("Withdraw Cash — Apex Global Bank");
        setSize(460, 400);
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
        card.setPreferredSize(new Dimension(396, 340));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(UITheme.padding(0, 0, 24, 0));

        JLabel iconLabel = new JLabel("💸", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Withdraw Cash");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.COLOR_DANGER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Account: " + accountNumber);
        subtitle.setFont(UITheme.FONT_MONO);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(iconLabel);
        header.add(Box.createVerticalStrut(8));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        card.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        amountField = new ModernTextField(16, "Amount (₹)", "Enter amount to withdraw");
        amountField.setFont(new Font("JetBrains Mono", Font.BOLD, 18));
        body.add(amountField.createLabeledField());

        JPanel quickAmounts = new JPanel(new GridLayout(1, 4, 8, 0));
        quickAmounts.setOpaque(false);
        quickAmounts.setBorder(UITheme.padding(12, 0, 0, 0));
        int[] amounts = {500, 1000, 2000, 5000};
        for (int amt : amounts) {
            GhostButton btn = new GhostButton("₹" + amt, UITheme.TEXT_SECONDARY);
            btn.setFont(UITheme.FONT_SMALL);
            btn.addActionListener(e -> amountField.setText(String.valueOf(amt)));
            quickAmounts.add(btn);
        }
        body.add(Box.createVerticalStrut(8));
        body.add(quickAmounts);

        card.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(UITheme.padding(16, 0, 0, 0));

        withdrawBtn = new ModernButton("Withdraw Now", UITheme.COLOR_DANGER, UITheme.COLOR_DANGER_HOVER);
        withdrawBtn.setFont(UITheme.FONT_BOLD);
        withdrawBtn.setPreferredSize(new Dimension(0, 48));
        footer.add(withdrawBtn, BorderLayout.CENTER);

        card.add(footer, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(card, gbc);

        add(mainPanel);

        ToastManager.init(this);

        withdrawBtn.addActionListener(e -> handleWithdraw());
        amountField.addActionListener(e -> handleWithdraw());
    }

    private void handleWithdraw() {
        amountField.setError(false, "");
        String amountText = ValidationUtil.sanitize(amountField.getText());
        if (amountText.isEmpty()) { amountField.setError(true, "Enter an amount"); return; }

        double amount;
        try { amount = Double.parseDouble(amountText); ValidationUtil.validatePositiveAmount(amount, "Withdrawal amount"); }
        catch (NumberFormatException ex) { amountField.setError(true, "Invalid number"); return; }
        catch (IllegalArgumentException ex) { amountField.setError(true, ex.getMessage()); return; }

        withdrawBtn.setLoading(true);
        loadingOverlay.show("Processing withdrawal...");
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            Exception error;
            @Override protected Void doInBackground() {
                try { bankService.withdraw(accountNumber, amount); }
                catch (Exception ex) { error = ex; }
                return null;
            }
            @Override protected void done() {
                withdrawBtn.setLoading(false);
                loadingOverlay.hide();
                if (error != null) {
                    if (error instanceof InsufficientFundsException) ToastManager.error("Insufficient funds!");
                    else if (error instanceof InvalidAmountException) amountField.setError(true, error.getMessage());
                    else ToastManager.error(error.getMessage());
                } else {
                    ToastManager.success("₹" + String.format("%,.2f", amount) + " withdrawn successfully!");
                    dashboard.refreshBalance();
                    dispose();
                }
            }
        };
        worker.execute();
    }
}