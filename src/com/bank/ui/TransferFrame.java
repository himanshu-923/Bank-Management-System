package com.bank.ui;

import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidAmountException;
import com.bank.service.BankService;
import com.bank.ui.UITheme.*;
import com.bank.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

public class TransferFrame extends JFrame {
    private final String fromAccountNumber;
    private final BankService bankService;
    private final DashboardFrame dashboard;
    private ModernTextField toAccountField, amountField;
    private ModernButton transferBtn;
    private LoadingOverlay loadingOverlay;

    public TransferFrame(String fromAccountNumber, BankService bankService, DashboardFrame dashboard) {
        this.fromAccountNumber = fromAccountNumber;
        this.bankService = bankService;
        this.dashboard = dashboard;
        initUI();
    }

    private void initUI() {
        setTitle("Transfer Funds — Apex Global Bank");
        setSize(500, 480);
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
        card.setPreferredSize(new Dimension(436, 420));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(UITheme.padding(0, 0, 24, 0));

        JLabel iconLabel = new JLabel("🔄", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Transfer Funds");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.COLOR_PURPLE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("From: " + fromAccountNumber);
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

        toAccountField = new ModernTextField(18, "Recipient Account Number", "Enter destination account number");
        amountField = new ModernTextField(18, "Amount (₹)", "Enter transfer amount");
        amountField.setFont(new Font("JetBrains Mono", Font.BOLD, 18));

        body.add(toAccountField.createLabeledField());
        body.add(Box.createVerticalStrut(16));
        body.add(amountField.createLabeledField());

        JPanel quickAmounts = new JPanel(new GridLayout(1, 4, 8, 0));
        quickAmounts.setOpaque(false);
        quickAmounts.setBorder(UITheme.padding(12, 0, 0, 0));
        int[] amounts = {100, 500, 1000, 2000};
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

        transferBtn = new ModernButton("Send Money", UITheme.COLOR_PURPLE, UITheme.COLOR_PURPLE_HOVER);
        transferBtn.setFont(UITheme.FONT_BOLD);
        transferBtn.setPreferredSize(new Dimension(0, 48));
        footer.add(transferBtn, BorderLayout.CENTER);

        card.add(footer, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(card, gbc);

        add(mainPanel);

        ToastManager.init(this);

        transferBtn.addActionListener(e -> handleTransfer());
        amountField.addActionListener(e -> handleTransfer());
        toAccountField.addActionListener(e -> amountField.requestFocus());
    }

    private void handleTransfer() {
        toAccountField.setError(false, "");
        amountField.setError(false, "");

        String toAccount = ValidationUtil.sanitize(toAccountField.getText());
        String amountText = ValidationUtil.sanitize(amountField.getText());

        boolean hasError = false;
        if (toAccount.isEmpty()) { toAccountField.setError(true, "Recipient account required"); hasError = true; }
        if (amountText.isEmpty()) { amountField.setError(true, "Amount required"); hasError = true; }
        if (hasError) return;

        try { ValidationUtil.validateNotEqual(toAccount, fromAccountNumber, "Cannot transfer to same account"); }
        catch (IllegalArgumentException ex) { toAccountField.setError(true, ex.getMessage()); return; }

        double amount;
        try { amount = Double.parseDouble(amountText); ValidationUtil.validatePositiveAmount(amount, "Transfer amount"); }
        catch (NumberFormatException ex) { amountField.setError(true, "Invalid number"); return; }
        catch (IllegalArgumentException ex) { amountField.setError(true, ex.getMessage()); return; }

        transferBtn.setLoading(true);
        loadingOverlay.show("Processing transfer...");
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            Exception error;
            @Override protected Void doInBackground() {
                try { bankService.transfer(fromAccountNumber, toAccount, amount); }
                catch (Exception ex) { error = ex; }
                return null;
            }
            @Override protected void done() {
                transferBtn.setLoading(false);
                loadingOverlay.hide();
                if (error != null) {
                    if (error instanceof AccountNotFoundException) toAccountField.setError(true, "Account not found: " + toAccount);
                    else if (error instanceof InsufficientFundsException) ToastManager.error("Insufficient funds!");
                    else if (error instanceof InvalidAmountException) amountField.setError(true, error.getMessage());
                    else ToastManager.error(error.getMessage());
                } else {
                    ToastManager.success("₹" + String.format("%,.2f", amount) + " sent to " + toAccount + "!");
                    dashboard.refreshBalance();
                    dispose();
                }
            }
        };
        worker.execute();
    }
}