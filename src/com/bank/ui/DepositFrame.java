package com.bank.ui;

import com.bank.exception.InvalidAmountException;
import com.bank.service.BankService;
import com.bank.ui.UITheme.*;
import com.bank.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

public class DepositFrame extends JFrame {
    private final String accountNumber;
    private final BankService bankService;
    private final DashboardFrame dashboard;
    private ModernTextField amountField;
    private ModernButton depositBtn;
    private LoadingOverlay loadingOverlay;

    public DepositFrame(String accountNumber, BankService bankService, DashboardFrame dashboard) {
        this.accountNumber = accountNumber;
        this.bankService = bankService;
        this.dashboard = dashboard;
        initUI();
    }

    private void initUI() {
        setTitle("Deposit Funds — Apex Global Bank");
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

        JLabel iconLabel = new JLabel("💰", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Deposit Funds");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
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

        amountField = new ModernTextField(16, "Amount (₹)", "Enter amount to deposit");
        amountField.setFont(new Font("JetBrains Mono", Font.BOLD, 18));
        body.add(amountField.createLabeledField());

        card.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(UITheme.padding(16, 0, 0, 0));

        depositBtn = new ModernButton("Deposit Now", UITheme.COLOR_SUCCESS, UITheme.COLOR_SUCCESS_HOVER);
        depositBtn.setFont(UITheme.FONT_BOLD);
        depositBtn.setPreferredSize(new Dimension(0, 48));
        footer.add(depositBtn, BorderLayout.CENTER);

        card.add(footer, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(card, gbc);

        add(mainPanel);

        ToastManager.init(this);

        depositBtn.addActionListener(e -> handleDeposit());
        amountField.addActionListener(e -> handleDeposit());
    }

    private void handleDeposit() {
        amountField.setError(false, "");
        String amountText = ValidationUtil.sanitize(amountField.getText());
        if (amountText.isEmpty()) { amountField.setError(true, "Enter an amount"); return; }

        double amount;
        try { amount = Double.parseDouble(amountText); ValidationUtil.validatePositiveAmount(amount, "Deposit amount"); }
        catch (NumberFormatException ex) { amountField.setError(true, "Invalid number"); return; }
        catch (IllegalArgumentException ex) { amountField.setError(true, ex.getMessage()); return; }

        depositBtn.setLoading(true);
        loadingOverlay.show("Processing deposit...");
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            Exception error;
            @Override protected Void doInBackground() {
                try { bankService.deposit(accountNumber, amount); }
                catch (Exception ex) { error = ex; }
                return null;
            }
            @Override protected void done() {
                depositBtn.setLoading(false);
                loadingOverlay.hide();
                if (error != null) {
                    if (error instanceof InvalidAmountException) amountField.setError(true, error.getMessage());
                    ToastManager.error(error.getMessage());
                } else {
                    ToastManager.success("₹" + String.format("%,.2f", amount) + " deposited successfully!");
                    dashboard.refreshBalance();
                    dispose();
                }
            }
        };
        worker.execute();
    }
}