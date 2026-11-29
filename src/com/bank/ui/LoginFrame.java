package com.bank.ui;

import com.bank.model.Customer;
import com.bank.service.BankService;
import com.bank.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginFrame extends JFrame {
    private UITheme.ModernTextField emailField;
    private UITheme.ModernPasswordField passwordField;
    private UITheme.ModernButton loginBtn;
    private UITheme.GhostButton registerBtn;
    private UITheme.LoadingOverlay loadingOverlay;
    private BankService bankService;

    public LoginFrame() {
        bankService = new BankService();
        initUI();
    }

    private void initUI() {
        setTitle("Apex Global Bank — Sign In");
        setSize(480, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setMinimumSize(new Dimension(480, 580));

        // Root panel with layered pane for loading overlay
        JLayeredPane root = getLayeredPane();
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(UITheme.BG_MAIN);
        mainPanel.setBounds(0, 0, getWidth(), getHeight());

        // Loading overlay
        loadingOverlay = new UITheme.LoadingOverlay();
        loadingOverlay.setBounds(0, 0, getWidth(), getHeight());
        root.add(loadingOverlay, JLayeredPane.POPUP_LAYER);

        // Center Card
        UITheme.CardPanel card = new UITheme.CardPanel(true);
        card.setLayout(new BorderLayout());
        card.setBorder(UITheme.padding(32, 40, 32, 40));
        card.setPreferredSize(new Dimension(400, 500));

        // Header Section
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(UITheme.padding(0, 0, 24, 0));

        // Logo with animation hint
        JLabel logoLabel = new JLabel("🏦", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("Apex Global Bank");
        titleLabel.setFont(UITheme.FONT_DISPLAY);
        titleLabel.setForeground(UITheme.COLOR_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Welcome back. Sign in to your account.");
        subtitleLabel.setFont(UITheme.FONT_REGULAR);
        subtitleLabel.setForeground(UITheme.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(logoLabel);
        headerPanel.add(Box.createVerticalStrut(12));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(subtitleLabel);

        card.add(headerPanel, BorderLayout.NORTH);

        // Form Section
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);

        emailField = new UITheme.ModernTextField(20, "Email Address", "Enter your registered email");
        passwordField = new UITheme.ModernPasswordField(20);
        JPanel passWrapper = passwordField.createLabeledField("Password", "Your account password");

        formPanel.add(emailField.createLabeledField());
        formPanel.add(Box.createVerticalStrut(16));
        formPanel.add(passWrapper);

        // Remember me / Forgot password row
        JPanel optionsRow = new JPanel(new BorderLayout());
        optionsRow.setOpaque(false);
        optionsRow.setBorder(UITheme.padding(8, 0, 0, 0));

        JCheckBox rememberMe = new JCheckBox("Remember me");
        rememberMe.setFont(UITheme.FONT_SMALL);
        rememberMe.setForeground(UITheme.TEXT_SECONDARY);
        rememberMe.setOpaque(false);
        rememberMe.setFocusPainted(false);

        UITheme.GhostButton forgotBtn = new UITheme.GhostButton("Forgot password?", UITheme.COLOR_PRIMARY);
        forgotBtn.setFont(UITheme.FONT_SMALL);

        optionsRow.add(rememberMe, BorderLayout.WEST);
        optionsRow.add(forgotBtn, BorderLayout.EAST);

        formPanel.add(Box.createVerticalStrut(16));
        formPanel.add(optionsRow);

        card.add(formPanel, BorderLayout.CENTER);

        // Button Section
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.Y_AXIS));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(UITheme.padding(24, 0, 0, 0));

        loginBtn = new UITheme.ModernButton("Sign In", UITheme.COLOR_PRIMARY, UITheme.COLOR_PRIMARY_HOVER);
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        loginBtn.setPreferredSize(new Dimension(320, 48));

        registerBtn = new UITheme.GhostButton("Don't have an account? Create one", UITheme.COLOR_PRIMARY);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setBorder(UITheme.padding(12, 0, 0, 0));

        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);

        card.add(btnPanel, BorderLayout.SOUTH);

        // Center the card
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(card, gbc);

        add(mainPanel);

        // Initialize toast manager
        UITheme.ToastManager.init(this);

        // Action Listeners
        loginBtn.addActionListener(e -> handleLogin());
        registerBtn.addActionListener(e -> openRegister());
        forgotBtn.addActionListener(e -> UITheme.ToastManager.info("Password reset link sent to your email (demo)"));

        passwordField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin(); }
        });
        emailField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) passwordField.requestFocus(); }
        });

        // Focus email on startup
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent e) { emailField.requestFocus(); }
        });
    }

    private void handleLogin() {
        String email = ValidationUtil.sanitize(emailField.getText());
        String password = new String(passwordField.getPassword());

        // Clear previous errors
        emailField.setError(false, "");
        passwordField.setError(false, "");

        boolean hasError = false;
        if (email.isEmpty()) { emailField.setError(true, "Email is required"); hasError = true; }
        else if (!email.contains("@")) { emailField.setError(true, "Enter a valid email"); hasError = true; }
        if (password.isEmpty()) { passwordField.setError(true, "Password is required"); hasError = true; }
        if (hasError) return;

        setLoading(true);
        SwingWorker<Customer, Void> worker = new SwingWorker<>() {
            @Override
            protected Customer doInBackground() throws Exception {
                return bankService.login(email, password);
            }

            @Override
            protected void done() {
                setLoading(false);
                try {
                    Customer customer = get();
                    if (customer != null) {
                        UITheme.ToastManager.success("Welcome back, " + customer.getName() + "!");
                        dispose();
                        new DashboardFrame(customer, bankService).setVisible(true);
                    } else {
                        emailField.setError(true, "");
                        passwordField.setError(true, "Invalid email or password");
                        UITheme.ToastManager.error("Invalid email or password");
                    }
                } catch (Exception ex) {
                    UITheme.ToastManager.error("Login failed: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void openRegister() {
        dispose();
        new RegisterFrame(bankService).setVisible(true);
    }

    private void setLoading(boolean loading) {
        loginBtn.setLoading(loading);
        emailField.setEnabled(!loading);
        passwordField.setEnabled(!loading);
        registerBtn.setEnabled(!loading);
    }
}