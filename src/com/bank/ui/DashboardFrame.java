package com.bank.ui;

import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.service.BankService;
import com.bank.ui.UITheme.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class DashboardFrame extends JFrame {
    private final Customer customer;
    private final BankService bankService;
    private Account currentAccount;
    private JLabel balanceLabel, accountNumberLabel, accountTypeLabel;
    private JPanel sidebar, contentArea;
    private CardLayout contentLayout;
    private SidebarItem[] sidebarItems;
    private int selectedIndex = 0;
    private UITheme.LoadingOverlay loadingOverlay;

    public DashboardFrame(Customer customer, BankService bankService) {
        this.customer = customer;
        this.bankService = bankService;
        loadAccounts();
        initUI();
    }

    private void loadAccounts() {
        List<Account> accounts = bankService.getAccounts(customer.getId());
        if (!accounts.isEmpty()) currentAccount = accounts.get(0);
    }

    private void initUI() {
        setTitle("Apex Global Bank — " + customer.getName());
        setSize(1100, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));

        // Root with layered pane
        JLayeredPane root = getLayeredPane();
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UITheme.BG_MAIN);
        mainPanel.setBounds(0, 0, getWidth(), getHeight());

        loadingOverlay = new UITheme.LoadingOverlay();
        loadingOverlay.setBounds(0, 0, getWidth(), getHeight());
        root.add(loadingOverlay, JLayeredPane.POPUP_LAYER);

        // ── Sidebar ────────────────────────────────────────────────────────────
        sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(UITheme.padding(20, 0, 20, 0));

        // Logo section
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setOpaque(false);
        logoPanel.setBorder(UITheme.padding(0, 24, 32, 24));

        JLabel logo = new JLabel("🏦", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

        JLabel bankName = new JLabel("Apex Global Bank", SwingConstants.CENTER);
        bankName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        bankName.setForeground(UITheme.TEXT_ON_DARK);

        JLabel tagline = new JLabel("Secure • Fast • Reliable", SwingConstants.CENTER);
        tagline.setFont(UITheme.FONT_SMALL);
        tagline.setForeground(UITheme.TEXT_ON_DARK_MUTED);

        logoPanel.add(logo, BorderLayout.NORTH);
        logoPanel.add(Box.createVerticalStrut(8), BorderLayout.CENTER);
        JPanel namePanel = new JPanel();
        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
        namePanel.setOpaque(false);
        namePanel.add(bankName);
        namePanel.add(tagline);
        logoPanel.add(namePanel, BorderLayout.SOUTH);

        sidebar.add(logoPanel);
        sidebar.add(new UITheme.Separator(UITheme.BORDER_DARK));

        // Navigation items
        String[][] navItems = {
            {"🏠", "Dashboard", "dashboard"},
            {"💰", "Deposit", "deposit"},
            {"💸", "Withdraw", "withdraw"},
            {"🔄", "Transfer", "transfer"},
            {"⚡", "Bill Pay", "bills"},
            {"📊", "Calculators", "calc"},
            {"📜", "History", "history"},
            {"👤", "Profile", "profile"},
            {"📄", "Export", "export"}
        };

        sidebarItems = new SidebarItem[navItems.length];
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setOpaque(false);
        navPanel.setBorder(UITheme.padding(8, 12, 8, 12));

        for (int i = 0; i < navItems.length; i++) {
            final int idx = i;
            SidebarItem item = new SidebarItem(navItems[i][0], navItems[i][1], () -> switchTab(idx));
            sidebarItems[i] = item;
            navPanel.add(item);
            navPanel.add(Box.createVerticalStrut(4));
        }

        sidebar.add(navPanel);
        sidebar.add(Box.createVerticalGlue());

        // User profile at bottom
        JPanel userPanel = new JPanel(new BorderLayout(12, 0));
        userPanel.setOpaque(false);
        userPanel.setBorder(UITheme.padding(12, 16, 12, 16));

        UITheme.Avatar avatar = new UITheme.Avatar(44, customer.getName());
        JPanel userInfo = new JPanel();
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setOpaque(false);
        JLabel userName = new JLabel(customer.getName());
        userName.setFont(UITheme.FONT_BOLD);
        userName.setForeground(UITheme.TEXT_ON_DARK);
        JLabel userEmail = new JLabel(customer.getEmail());
        userEmail.setFont(UITheme.FONT_SMALL);
        userEmail.setForeground(UITheme.TEXT_ON_DARK_MUTED);
        userInfo.add(userName);
        userInfo.add(Box.createVerticalStrut(2));
        userInfo.add(userEmail);

        UITheme.GhostButton logoutBtn = new UITheme.GhostButton("Sign Out", UITheme.TEXT_ON_DARK_MUTED);
        logoutBtn.setFont(UITheme.FONT_SMALL);
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        userPanel.add(avatar, BorderLayout.WEST);
        userPanel.add(userInfo, BorderLayout.CENTER);
        userPanel.add(logoutBtn, BorderLayout.EAST);

        sidebar.add(userPanel);

        // ── Content Area ──────────────────────────────────────────────────────
        contentLayout = new CardLayout();
        contentArea = new JPanel(contentLayout);
        contentArea.setBackground(UITheme.BG_MAIN);
        contentArea.setBorder(UITheme.padding(24, 24, 24, 24));

        // Create all content panels
        contentArea.add(createDashboardPanel(), "dashboard");
        contentArea.add(createActionPanel("deposit"), "deposit");
        contentArea.add(createActionPanel("withdraw"), "withdraw");
        contentArea.add(createActionPanel("transfer"), "transfer");
        contentArea.add(createActionPanel("bills"), "bills");
        contentArea.add(createActionPanel("calc"), "calc");
        contentArea.add(createActionPanel("history"), "history");
        contentArea.add(createActionPanel("profile"), "profile");
        contentArea.add(createActionPanel("export"), "export");

        // ── Main Layout ───────────────────────────────────────────────────────
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(contentArea, BorderLayout.CENTER);

        add(mainPanel);

        UITheme.ToastManager.init(this);

        // Show dashboard by default
        switchTab(0);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 24));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(UITheme.padding(0, 0, 24, 0));

        // Welcome header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel welcome = new JLabel("Good " + getTimeGreeting() + ", " + customer.getName().split(" ")[0] + "! 👋");
        welcome.setFont(UITheme.FONT_TITLE);
        welcome.setForeground(UITheme.TEXT_PRIMARY);
        header.add(welcome, BorderLayout.WEST);

        UITheme.ModernButton refreshBtn = new UITheme.ModernButton("Refresh", UITheme.COLOR_PRIMARY, UITheme.COLOR_PRIMARY_HOVER);
        refreshBtn.setPreferredSize(new Dimension(100, 36));
        refreshBtn.addActionListener(e -> refreshBalance());
        header.add(refreshBtn, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        // Account summary card
        UITheme.CardPanel accountCard = new UITheme.CardPanel(true);
        accountCard.setLayout(new BorderLayout());
        accountCard.setBorder(UITheme.padding(24, 24, 24, 24));

        JLabel cardTitle = new JLabel("Primary Account");
        cardTitle.setFont(UITheme.FONT_SMALL);
        cardTitle.setForeground(UITheme.TEXT_MUTED);

        accountTypeLabel = new JLabel(currentAccount != null ? currentAccount.getAccountType() + " ACCOUNT" : "NO ACCOUNT");
        accountTypeLabel.setFont(UITheme.FONT_SUBHEADER);
        accountTypeLabel.setForeground(UITheme.COLOR_PRIMARY);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(cardTitle, BorderLayout.WEST);
        topRow.add(accountTypeLabel, BorderLayout.EAST);

        accountNumberLabel = new JLabel(currentAccount != null ? "Account: " + currentAccount.getAccountNumber() : "—");
        accountNumberLabel.setFont(UITheme.FONT_MONO);
        accountNumberLabel.setForeground(UITheme.TEXT_SECONDARY);

        balanceLabel = new JLabel(currentAccount != null ? "₹" + String.format("%,.2f", currentAccount.getBalance()) : "₹0.00");
        balanceLabel.setFont(new Font("JetBrains Mono", Font.BOLD, 42));
        balanceLabel.setForeground(UITheme.TEXT_PRIMARY);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.add(topRow);
        center.add(Box.createVerticalStrut(8));
        center.add(accountNumberLabel);
        center.add(Box.createVerticalStrut(16));
        center.add(balanceLabel);

        // Quick actions row
        JPanel quickActions = new JPanel(new GridLayout(1, 3, 12, 0));
        quickActions.setOpaque(false);
        quickActions.setBorder(UITheme.padding(16, 0, 0, 0));

        String[][] actions = {
            {"💰", "Deposit", UITheme.COLOR_PRIMARY.toString()},
            {"💸", "Withdraw", UITheme.COLOR_DANGER.toString()},
            {"🔄", "Transfer", UITheme.COLOR_PURPLE.toString()}
        };

        for (String[] a : actions) {
            UITheme.ModernButton btn = new UITheme.ModernButton(a[0] + " " + a[1], decodeColor(a[2]), decodeColor(a[2]).brighter());
            btn.setFont(UITheme.FONT_BOLD);
            btn.addActionListener(e -> switchTab(getTabIndex(a[1].toLowerCase())));
            quickActions.add(btn);
        }

        center.add(Box.createVerticalStrut(16));
        center.add(quickActions);
        accountCard.add(center, BorderLayout.CENTER);

        panel.add(accountCard, BorderLayout.NORTH);

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setPreferredSize(new Dimension(0, 100));

        List<Account> accounts = bankService.getAccounts(customer.getId());
        double totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
        List<Transaction> txns = bankService.getTransactionHistory(customer.getId());

        statsRow.add(new UITheme.StatCard("Total Balance", "₹" + String.format("%,.2f", totalBalance), "+2.3% this month", UITheme.COLOR_SUCCESS));
        statsRow.add(new UITheme.StatCard("Accounts", String.valueOf(accounts.size()), null, UITheme.COLOR_INFO));
        statsRow.add(new UITheme.StatCard("Transactions", String.valueOf(txns.size()), "This month", UITheme.COLOR_PURPLE));
        statsRow.add(new UITheme.StatCard("Net Flow", calculateNetFlow(txns), "Last 30 days", UITheme.COLOR_TEAL));

        panel.add(statsRow, BorderLayout.CENTER);

        // Recent transactions preview
        UITheme.CardPanel recentCard = new UITheme.CardPanel(true);
        recentCard.setLayout(new BorderLayout());
        recentCard.setBorder(UITheme.padding(20, 20, 20, 20));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        JLabel recentTitle = new JLabel("Recent Activity");
        recentTitle.setFont(UITheme.FONT_HEADER);
        recentTitle.setForeground(UITheme.TEXT_PRIMARY);
        UITheme.GhostButton viewAllBtn = new UITheme.GhostButton("View All", UITheme.COLOR_PRIMARY);
        viewAllBtn.addActionListener(e -> switchTab(7)); // history tab
        recentHeader.add(recentTitle, BorderLayout.WEST);
        recentHeader.add(viewAllBtn, BorderLayout.EAST);
        recentCard.add(recentHeader, BorderLayout.NORTH);

        // Mini transaction list
        JPanel txnList = new JPanel();
        txnList.setLayout(new BoxLayout(txnList, BoxLayout.Y_AXIS));
        txnList.setOpaque(false);

        int count = 0;
        for (Transaction t : txns) {
            if (count++ >= 5) break;
            txnList.add(createMiniTxnRow(t));
            txnList.add(Box.createVerticalStrut(8));
        }
        if (txns.isEmpty()) {
            JLabel empty = new JLabel("No transactions yet. Make your first deposit!");
            empty.setFont(UITheme.FONT_REGULAR);
            empty.setForeground(UITheme.TEXT_MUTED);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            txnList.add(Box.createVerticalGlue());
            txnList.add(empty);
            txnList.add(Box.createVerticalGlue());
        }

        JScrollPane scroll = new JScrollPane(txnList);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setPreferredSize(new Dimension(0, 200));
        recentCard.add(scroll, BorderLayout.CENTER);

        panel.add(recentCard, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createActionPanel(String action) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(UITheme.padding(0, 0, 24, 0));

        UITheme.CardPanel card = new UITheme.CardPanel(true);
        card.setLayout(new BorderLayout());
        card.setBorder(UITheme.padding(32, 32, 32, 32));
        card.setPreferredSize(new Dimension(500, 400));

        String title, icon, desc;
        Color color;
        Runnable onAction;

        switch (action) {
            case "deposit" -> { title = "Deposit Money"; icon = "💰"; desc = "Add funds to your account"; color = UITheme.COLOR_PRIMARY; onAction = () -> new DepositFrame(currentAccount.getAccountNumber(), bankService, this).setVisible(true); }
            case "withdraw" -> { title = "Withdraw Cash"; icon = "💸"; desc = "Take money out of your account"; color = UITheme.COLOR_DANGER; onAction = () -> new WithdrawFrame(currentAccount.getAccountNumber(), bankService, this).setVisible(true); }
            case "transfer" -> { title = "Transfer Funds"; icon = "🔄"; desc = "Send money to another account"; color = UITheme.COLOR_PURPLE; onAction = () -> new TransferFrame(currentAccount.getAccountNumber(), bankService, this).setVisible(true); }
            case "bills" -> { title = "Pay Bills"; icon = "⚡"; desc = "Pay utilities and recharges"; color = UITheme.COLOR_TEAL; onAction = () -> new BillPaymentFrame(currentAccount, bankService, this).setVisible(true); }
            case "calc" -> { title = "Calculators"; icon = "📊"; desc = "FD & Loan EMI calculators"; color = UITheme.COLOR_PURPLE; onAction = () -> new CalculatorFrame(bankService, currentAccount, this).setVisible(true); }
            case "history" -> { title = "Transaction History"; icon = "📜"; desc = "View complete passbook"; color = UITheme.COLOR_INFO; onAction = () -> new TransactionHistoryFrame(customer, bankService).setVisible(true); }
            case "profile" -> { title = "Profile & Security"; icon = "👤"; desc = "Manage your account settings"; color = UITheme.COLOR_PRIMARY; onAction = () -> new ProfileSettingsFrame(customer, bankService, this).setVisible(true); }
            case "export" -> { title = "Export Statement"; icon = "📄"; desc = "Download account statement"; color = UITheme.COLOR_TEAL; onAction = () -> exportStatement(); }
            default -> { title = "Coming Soon"; icon = "🚧"; desc = "This feature is under development"; color = UITheme.COLOR_WARNING; onAction = () -> UITheme.ToastManager.info("Coming soon!"); }
        }

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setBorder(UITheme.padding(0, 0, 16, 0));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel descLabel = new JLabel(desc, SwingConstants.CENTER);
        descLabel.setFont(UITheme.FONT_REGULAR);
        descLabel.setForeground(UITheme.TEXT_SECONDARY);

        UITheme.ModernButton actionBtn = new UITheme.ModernButton("Open " + title, color, color.brighter());
        actionBtn.setFont(UITheme.FONT_BOLD);
        actionBtn.setPreferredSize(new Dimension(200, 48));
        actionBtn.addActionListener(e -> onAction.run());

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.add(iconLabel);
        center.add(titleLabel);
        center.add(Box.createVerticalStrut(8));
        center.add(descLabel);
        center.add(Box.createVerticalStrut(32));
        center.add(Box.createVerticalGlue());
        center.add(actionBtn);

        card.add(center, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(card, gbc);

        return panel;
    }

    private JPanel createMiniTxnRow(Transaction t) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(UITheme.padding(8, 0, 8, 0));

        String type = t.getType();
        Color typeColor = (type.contains("DEPOSIT") || type.contains("TRANSFER_IN")) ? UITheme.COLOR_SUCCESS : UITheme.COLOR_DANGER;
        String prefix = (type.contains("DEPOSIT") || type.contains("TRANSFER_IN")) ? "+" : "-";

        JLabel typeIcon = new JLabel(getTxnIcon(type));
        typeIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        typeIcon.setBorder(UITheme.padding(0, 0, 0, 8));

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);
        JLabel typeLabel = new JLabel(formatTxnType(type));
        typeLabel.setFont(UITheme.FONT_BOLD);
        typeLabel.setForeground(UITheme.TEXT_PRIMARY);
        JLabel descLabel = new JLabel(t.getDescription());
        descLabel.setFont(UITheme.FONT_SMALL);
        descLabel.setForeground(UITheme.TEXT_MUTED);
        details.add(typeLabel);
        details.add(descLabel);

        JPanel amountPanel = new JPanel(new BorderLayout());
        amountPanel.setOpaque(false);
        JLabel amountLabel = new JLabel(prefix + " ₹" + String.format("%,.2f", t.getAmount()));
        amountLabel.setFont(UITheme.FONT_MONO_BOLD);
        amountLabel.setForeground(typeColor);
        JLabel timeLabel = new JLabel(t.getTimestamp().toString().substring(0, 16).replace("T", " "));
        timeLabel.setFont(UITheme.FONT_SMALL);
        timeLabel.setForeground(UITheme.TEXT_MUTED);
        amountPanel.add(amountLabel, BorderLayout.NORTH);
        amountPanel.add(timeLabel, BorderLayout.SOUTH);

        row.add(typeIcon, BorderLayout.WEST);
        row.add(details, BorderLayout.CENTER);
        row.add(amountPanel, BorderLayout.EAST);
        return row;
    }

    private String getTxnIcon(String type) {
        return switch (type) {
            case "DEPOSIT" -> "💰";
            case "WITHDRAW" -> "💸";
            case "TRANSFER_IN" -> "📥";
            case "TRANSFER_OUT" -> "📤";
            default -> "📋";
        };
    }

    private String formatTxnType(String type) {
        return switch (type) {
            case "DEPOSIT" -> "Deposit";
            case "WITHDRAW" -> "Withdrawal";
            case "TRANSFER_IN" -> "Transfer Received";
            case "TRANSFER_OUT" -> "Transfer Sent";
            default -> type;
        };
    }

    private String calculateNetFlow(List<Transaction> txns) {
        double net = txns.stream().mapToDouble(t -> {
            String type = t.getType();
            return (type.contains("DEPOSIT") || type.contains("TRANSFER_IN")) ? t.getAmount() : -t.getAmount();
        }).sum();
        return (net >= 0 ? "+" : "") + "₹" + String.format("%,.2f", net);
    }

    private String getTimeGreeting() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) return "Morning";
        if (hour < 17) return "Afternoon";
        return "Evening";
    }

    private Color decodeColor(String hex) {
        try { return Color.decode(hex); } catch (Exception e) { return UITheme.COLOR_PRIMARY; }
    }

    private int getTabIndex(String action) {
        return switch (action) {
            case "deposit" -> 1;
            case "withdraw" -> 2;
            case "transfer" -> 3;
            case "bills" -> 4;
            case "calc" -> 5;
            case "history" -> 6;
            case "profile" -> 7;
            case "export" -> 8;
            default -> 0;
        };
    }

    private void switchTab(int index) {
        if (index < 0 || index >= sidebarItems.length) return;
        selectedIndex = index;
        for (int i = 0; i < sidebarItems.length; i++) {
            sidebarItems[i].setSelected(i == index);
        }
        String[] tabs = {"dashboard", "deposit", "withdraw", "transfer", "bills", "calc", "history", "profile", "export"};
        contentLayout.show(contentArea, tabs[index]);
    }

    public void refreshBalance() {
        loadingOverlay.show("Refreshing balance...");
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() {
                loadAccounts();
                return null;
            }
            @Override protected void done() {
                loadingOverlay.hide();
                if (currentAccount != null) {
                    balanceLabel.setText("₹" + String.format("%,.2f", currentAccount.getBalance()));
                    accountNumberLabel.setText("Account: " + currentAccount.getAccountNumber());
                    accountTypeLabel.setText(currentAccount.getAccountType() + " ACCOUNT");
                }
                UITheme.ToastManager.success("Balance updated");
            }
        };
        worker.execute();
    }

    private void exportStatement() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("statement_" + customer.getName().replace(" ", "_") + ".txt"));
        int result = fc.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            loadingOverlay.show("Exporting statement...");
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                Exception error;
                @Override protected Void doInBackground() {
                    try {
                        var transactions = bankService.getTransactionHistory(customer.getId());
                        bankService.exportStatement(customer.getId(), customer.getName(), transactions,
                            fc.getSelectedFile().getAbsolutePath());
                    } catch (Exception ex) { error = ex; }
                    return null;
                }
                @Override protected void done() {
                    loadingOverlay.hide();
                    if (error != null) UITheme.ToastManager.error("Export failed: " + error.getMessage());
                    else UITheme.ToastManager.success("Statement exported to " + fc.getSelectedFile().getName());
                }
            };
            worker.execute();
        }
    }
}