package com.bank.ui;

import com.bank.model.Customer;
import com.bank.service.BankService;
import com.bank.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class RegisterFrame extends JFrame {
    private UITheme.ModernTextField nameField, emailField, phoneField;
    private UITheme.ModernPasswordField passwordField, confirmPasswordField;
    private JComboBox<String> accountTypeBox;
    private UITheme.ModernButton registerBtn;
    private UITheme.GhostButton backBtn;
    private UITheme.LoadingOverlay loadingOverlay;
    private BankService bankService;

    public RegisterFrame(BankService bankService) {
        this.bankService = bankService;
        initUI();
    }

    private void initUI() {
        setTitle("Apex Global Bank — Create Account");
        setSize(520, 680);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Root with layered pane for loading overlay
        JLayeredPane root = getLayeredPane();
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(UITheme.BG_MAIN);
        mainPanel.setBounds(0, 0, getWidth(), getHeight());

        loadingOverlay = new UITheme.LoadingOverlay();
        loadingOverlay.setBounds(0, 0, getWidth(), getHeight());
        root.add(loadingOverlay, JLayeredPane.POPUP_LAYER);

        // Center Card
        UITheme.CardPanel card = new UITheme.CardPanel(true);
        card.setLayout(new BorderLayout());
        card.setBorder(UITheme.padding(32, 40, 32, 40));
        card.setPreferredSize(new Dimension(440, 600));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(UITheme.padding(0, 0, 24, 0));

        JLabel title = new JLabel("Create Your Account");
        title.setFont(UITheme.FONT_DISPLAY);
        title.setForeground(UITheme.COLOR_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Join Apex Global Bank in minutes");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(subtitle);

        card.add(headerPanel, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        nameField = new UITheme.ModernTextField(20, "Full Name", "As per government ID");
        emailField = new UITheme.ModernTextField(20, "Email Address", "We'll send verification here");
        phoneField = new UITheme.ModernTextField(20, "Phone Number", "For OTP and alerts");
        passwordField = new UITheme.ModernPasswordField(20);
        confirmPasswordField = new UITheme.ModernPasswordField(20);

        // Account type with custom renderer
        JPanel typeWrapper = new JPanel(new BorderLayout(0, 4));
        typeWrapper.setOpaque(false);
        JLabel typeLabel = new JLabel("Account Type");
        typeLabel.setFont(UITheme.FONT_BOLD);
        typeLabel.setForeground(UITheme.TEXT_PRIMARY);
        accountTypeBox = new JComboBox<>(new String[]{"Savings Account", "Current Account"});
        accountTypeBox.setFont(UITheme.FONT_REGULAR);
        accountTypeBox.setBackground(UITheme.BG_CARD);
        accountTypeBox.setForeground(UITheme.TEXT_PRIMARY);
        accountTypeBox.setBorder(new UITheme.RoundedBorder(UITheme.BORDER_MEDIUM, UITheme.RADIUS_MD));
        accountTypeBox.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(UITheme.FONT_REGULAR);
                l.setBorder(UITheme.padding(10, 12, 10, 12));
                if (isSelected) { l.setBackground(UITheme.COLOR_PRIMARY_LIGHT); l.setForeground(UITheme.COLOR_PRIMARY); }
                else { l.setBackground(UITheme.BG_CARD); l.setForeground(UITheme.TEXT_PRIMARY); }
                return l;
            }
        });

        typeWrapper.add(typeLabel, BorderLayout.NORTH);
        typeWrapper.add(accountTypeBox, BorderLayout.CENTER);

        form.add(nameField.createLabeledField());
        form.add(Box.createVerticalStrut(14));
        form.add(emailField.createLabeledField());
        form.add(Box.createVerticalStrut(14));
        form.add(phoneField.createLabeledField());
        form.add(Box.createVerticalStrut(14));
        form.add(passwordField.createLabeledField("Password", "At least 8 characters"));
        form.add(Box.createVerticalStrut(14));
        form.add(confirmPasswordField.createLabeledField("Confirm Password", "Must match above"));
        form.add(Box.createVerticalStrut(14));
        form.add(typeWrapper);

        card.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.Y_AXIS));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(UITheme.padding(24, 0, 0, 0));

        registerBtn = new UITheme.ModernButton("Create Account", UITheme.COLOR_SUCCESS, UITheme.COLOR_SUCCESS_HOVER);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        registerBtn.setPreferredSize(new Dimension(360, 48));

        backBtn = new UITheme.GhostButton("Already have an account? Sign in", UITheme.COLOR_PRIMARY);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setBorder(UITheme.padding(12, 0, 0, 0));

        btnPanel.add(registerBtn);
        btnPanel.add(backBtn);

        card.add(btnPanel, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(card, gbc);

        add(mainPanel);

        UITheme.ToastManager.init(this);

        registerBtn.addActionListener(e -> handleRegister());
        backBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        // Enter key navigation
        KeyAdapter enterNav = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    Component next = getFocusOwner().getParent().getComponentAt(
                        getFocusOwner().getX(), getFocusOwner().getY() + getFocusOwner().getHeight() + 20);
                    if (next != null) next.requestFocus();
                }
            }
        };
        nameField.addKeyListener(enterNav);
        emailField.addKeyListener(enterNav);
        phoneField.addKeyListener(enterNav);
        passwordField.addKeyListener(enterNav);
        confirmPasswordField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) handleRegister(); }
        });
    }

    private void handleRegister() {
        // Clear errors
        nameField.setError(false, ""); emailField.setError(false, "");
        phoneField.setError(false, ""); passwordField.setError(false, "");
        confirmPasswordField.setError(false, "");

        String name = ValidationUtil.sanitize(nameField.getText());
        String email = ValidationUtil.sanitize(emailField.getText());
        String phone = ValidationUtil.sanitize(phoneField.getText());
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String accountType = ((String) accountTypeBox.getSelectedItem()).split(" ")[0].toUpperCase();

        boolean hasError = false;
        if (name.length() < 2) { nameField.setError(true, "Name must be at least 2 characters"); hasError = true; }
        if (!email.contains("@") || !email.contains(".")) { emailField.setError(true, "Enter a valid email"); hasError = true; }
        if (password.length() < 8) { passwordField.setError(true, "Password must be at least 8 characters"); hasError = true; }
        if (!password.equals(confirmPassword)) { confirmPasswordField.setError(true, "Passwords do not match"); hasError = true; }
        if (hasError) return;

        setLoading(true);
        SwingWorker<Customer, Void> worker = new SwingWorker<>() {
            @Override protected Customer doInBackground() throws Exception {
                return bankService.register(name, email, phone, password, accountType);
            }
            @Override protected void done() {
                setLoading(false);
                try {
                    Customer customer = get();
                    UITheme.ToastManager.success("Account created! Welcome, " + customer.getName());
                    dispose();
                    new LoginFrame().setVisible(true);
                } catch (Exception ex) {
                    UITheme.ToastManager.error(ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void setLoading(boolean loading) {
        registerBtn.setLoading(loading);
        nameField.setEnabled(!loading); emailField.setEnabled(!loading);
        phoneField.setEnabled(!loading); passwordField.setEnabled(!loading);
        confirmPasswordField.setEnabled(!loading); accountTypeBox.setEnabled(!loading);
        backBtn.setEnabled(!loading);
    }
}