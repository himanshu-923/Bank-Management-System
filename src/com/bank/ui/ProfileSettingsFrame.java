package com.bank.ui;

import com.bank.model.Customer;
import com.bank.service.BankService;
import com.bank.ui.UITheme.*;
import com.bank.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

public class ProfileSettingsFrame extends JFrame {
    private final Customer customer;
    private final BankService bankService;
    private final DashboardFrame dashboard;

    private ModernTextField nameField, phoneField, emailField;
    private ModernPasswordField currentPassField, newPassField, confirmPassField;
    private ModernButton saveProfileBtn, changePassBtn;
    private LoadingOverlay loadingOverlay;

    public ProfileSettingsFrame(Customer customer, BankService bankService, DashboardFrame dashboard) {
        this.customer = customer;
        this.bankService = bankService;
        this.dashboard = dashboard;
        initUI();
    }

    private void initUI() {
        setTitle("Profile & Security — Apex Global Bank");
        setSize(640, 680);
        setLocationRelativeTo(dashboard);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLayeredPane root = getLayeredPane();
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UITheme.BG_MAIN);
        mainPanel.setBounds(0, 0, getWidth(), getHeight());

        loadingOverlay = new LoadingOverlay();
        loadingOverlay.setBounds(0, 0, getWidth(), getHeight());
        root.add(loadingOverlay, JLayeredPane.POPUP_LAYER);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(UITheme.padding(24, 24, 32, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(UITheme.padding(0, 0, 24, 0));

        JLabel title = new JLabel("Profile & Security");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Manage your personal information and account security");
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        contentPanel.add(header);

        CardPanel profileCard = new CardPanel(true);
        profileCard.setLayout(new BorderLayout());
        profileCard.setBorder(UITheme.padding(24, 24, 24, 24));

        JPanel profileHeader = new JPanel(new BorderLayout(16, 0));
        profileHeader.setOpaque(false);
        profileHeader.setBorder(UITheme.padding(0, 0, 20, 0));

        Avatar avatar = new Avatar(72, customer.getName());
        JPanel nameSection = new JPanel();
        nameSection.setLayout(new BoxLayout(nameSection, BoxLayout.Y_AXIS));
        nameSection.setOpaque(false);
        JLabel nameLabel = new JLabel(customer.getName());
        nameLabel.setFont(UITheme.FONT_TITLE);
        nameLabel.setForeground(UITheme.TEXT_PRIMARY);
        JLabel emailLabel = new JLabel(customer.getEmail());
        emailLabel.setFont(UITheme.FONT_REGULAR);
        emailLabel.setForeground(UITheme.TEXT_SECONDARY);
        nameSection.add(nameLabel);
        nameSection.add(Box.createVerticalStrut(4));
        nameSection.add(emailLabel);

        GhostButton editAvatarBtn = new GhostButton("Change Photo", UITheme.COLOR_PRIMARY);
        editAvatarBtn.setFont(UITheme.FONT_SMALL);
        editAvatarBtn.addActionListener(e -> ToastManager.info("Photo upload coming soon"));

        profileHeader.add(avatar, BorderLayout.WEST);
        profileHeader.add(nameSection, BorderLayout.CENTER);
        profileHeader.add(editAvatarBtn, BorderLayout.EAST);

        profileCard.add(profileHeader, BorderLayout.NORTH);

        JPanel profileForm = new JPanel();
        profileForm.setLayout(new BoxLayout(profileForm, BoxLayout.Y_AXIS));
        profileForm.setOpaque(false);

        nameField = new ModernTextField(20, "Full Name", "As per official documents");
        nameField.setText(customer.getName());

        phoneField = new ModernTextField(20, "Phone Number", "For OTP & notifications");
        phoneField.setText(customer.getPhone());

        emailField = new ModernTextField(20, "Email Address", "Cannot be changed");
        emailField.setText(customer.getEmail());
        emailField.setEnabled(false);
        emailField.setBackground(new Color(0xF1F5F9));

        profileForm.add(nameField.createLabeledField());
        profileForm.add(Box.createVerticalStrut(16));
        profileForm.add(phoneField.createLabeledField());
        profileForm.add(Box.createVerticalStrut(16));
        profileForm.add(emailField.createLabeledField());

        profileCard.add(profileForm, BorderLayout.CENTER);

        JPanel profileActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        profileActions.setOpaque(false);
        profileActions.setBorder(UITheme.padding(16, 0, 0, 0));

        saveProfileBtn = new ModernButton("Save Changes", UITheme.COLOR_PRIMARY, UITheme.COLOR_PRIMARY_HOVER);
        saveProfileBtn.setPreferredSize(new Dimension(160, 44));
        saveProfileBtn.addActionListener(e -> handleUpdateProfile());
        profileActions.add(saveProfileBtn);

        profileCard.add(profileActions, BorderLayout.SOUTH);

        contentPanel.add(profileCard);
        contentPanel.add(Box.createVerticalStrut(20));

        CardPanel securityCard = new CardPanel(true);
        securityCard.setLayout(new BorderLayout());
        securityCard.setBorder(UITheme.padding(24, 24, 24, 24));

        JLabel secTitle = new JLabel("Change Password");
        secTitle.setFont(UITheme.FONT_HEADER);
        secTitle.setForeground(UITheme.COLOR_DANGER);
        secTitle.setBorder(UITheme.padding(0, 0, 16, 0));
        securityCard.add(secTitle, BorderLayout.NORTH);

        JPanel secForm = new JPanel();
        secForm.setLayout(new BoxLayout(secForm, BoxLayout.Y_AXIS));
        secForm.setOpaque(false);

        currentPassField = new ModernPasswordField(20);
        JPanel currWrapper = currentPassField.createLabeledField("Current Password", "Enter your current password");

        newPassField = new ModernPasswordField(20);
        JPanel newWrapper = newPassField.createLabeledField("New Password", "At least 8 characters");

        confirmPassField = new ModernPasswordField(20);
        JPanel confirmWrapper = confirmPassField.createLabeledField("Confirm New Password", "Must match new password");

        secForm.add(currWrapper);
        secForm.add(Box.createVerticalStrut(16));
        secForm.add(newWrapper);
        secForm.add(Box.createVerticalStrut(16));
        secForm.add(confirmWrapper);

        securityCard.add(secForm, BorderLayout.CENTER);

        JPanel strengthPanel = new JPanel(new BorderLayout());
        strengthPanel.setOpaque(false);
        strengthPanel.setBorder(UITheme.padding(8, 0, 0, 0));
        JProgressBar strengthBar = new JProgressBar(0, 4);
        strengthBar.setPreferredSize(new Dimension(0, 6));
        strengthBar.setStringPainted(false);
        strengthBar.setBorder(null);
        strengthPanel.add(strengthBar, BorderLayout.CENTER);
        JLabel strengthLabel = new JLabel("Password strength");
        strengthLabel.setFont(UITheme.FONT_SMALL);
        strengthLabel.setForeground(UITheme.TEXT_MUTED);
        strengthPanel.add(strengthLabel, BorderLayout.SOUTH);
        secForm.add(Box.createVerticalStrut(8));
        secForm.add(strengthPanel);

        newPassField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateStrength(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateStrength(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateStrength(); }
            private void updateStrength() {
                String pass = new String(newPassField.getPassword());
                int score = calculateStrength(pass);
                strengthBar.setValue(score);
                Color[] colors = {UITheme.COLOR_DANGER, UITheme.COLOR_WARNING, UITheme.COLOR_INFO, UITheme.COLOR_SUCCESS, UITheme.COLOR_SUCCESS};
                strengthBar.setForeground(colors[Math.min(score, 4)]);
                String[] labels = {"Very Weak", "Weak", "Fair", "Strong", "Very Strong"};
                strengthLabel.setText(labels[Math.min(score, 4)]);
            }
        });

        JPanel secActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        secActions.setOpaque(false);
        secActions.setBorder(UITheme.padding(16, 0, 0, 0));

        changePassBtn = new ModernButton("Update Password", UITheme.COLOR_DANGER, UITheme.COLOR_DANGER_HOVER);
        changePassBtn.setPreferredSize(new Dimension(160, 44));
        changePassBtn.addActionListener(e -> handleChangePassword());
        secActions.add(changePassBtn);

        securityCard.add(secActions, BorderLayout.SOUTH);

        contentPanel.add(securityCard);

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(scroll, BorderLayout.CENTER);
        add(mainPanel);

        ToastManager.init(this);
    }

    private int calculateStrength(String pass) {
        if (pass == null || pass.isEmpty()) return 0;
        int score = 0;
        if (pass.length() >= 8) score++;
        if (pass.matches(".*[A-Z].*")) score++;
        if (pass.matches(".*[a-z].*")) score++;
        if (pass.matches(".*\\d.*")) score++;
        if (pass.matches(".*[^A-Za-z0-9].*")) score++;
        return Math.min(score, 4);
    }

    private void handleUpdateProfile() {
        nameField.setError(false, "");
        phoneField.setError(false, "");

        String newName = ValidationUtil.sanitize(nameField.getText());
        String newPhone = ValidationUtil.sanitize(phoneField.getText());

        try { ValidationUtil.validateProfileUpdate(newName, newPhone); }
        catch (IllegalArgumentException ex) { nameField.setError(true, ex.getMessage()); return; }

        saveProfileBtn.setLoading(true);
        loadingOverlay.show("Saving profile...");
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            Exception error;
            @Override protected Void doInBackground() {
                try { bankService.updateProfile(customer.getId(), newName, newPhone); }
                catch (Exception ex) { error = ex; }
                return null;
            }
            @Override protected void done() {
                saveProfileBtn.setLoading(false);
                loadingOverlay.hide();
                if (error != null) { ToastManager.error(error.getMessage()); }
                else {
                    customer.setName(newName);
                    customer.setPhone(newPhone);
                    ToastManager.success("Profile updated!");
                    if (dashboard != null) dashboard.setTitle("Apex Global Bank — " + newName);
                }
            }
        };
        worker.execute();
    }

    private void handleChangePassword() {
        currentPassField.setError(false, "");
        newPassField.setError(false, "");
        confirmPassField.setError(false, "");

        String currPass = new String(currentPassField.getPassword());
        String newPass = new String(newPassField.getPassword());
        String confirmPass = new String(confirmPassField.getPassword());

        if (currPass.isEmpty()) { currentPassField.setError(true, "Required"); return; }
        if (newPass.isEmpty()) { newPassField.setError(true, "Required"); return; }
        if (confirmPass.isEmpty()) { confirmPassField.setError(true, "Required"); return; }
        if (!newPass.equals(confirmPass)) { confirmPassField.setError(true, "Passwords don't match"); return; }
        if (newPass.length() < 8) { newPassField.setError(true, "Minimum 8 characters"); return; }

        changePassBtn.setLoading(true);
        loadingOverlay.show("Updating password...");
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            Exception error;
            @Override protected Void doInBackground() {
                try { bankService.changePassword(customer.getId(), currPass, newPass); }
                catch (Exception ex) { error = ex; }
                return null;
            }
            @Override protected void done() {
                changePassBtn.setLoading(false);
                loadingOverlay.hide();
                if (error != null) { ToastManager.error(error.getMessage()); }
                else {
                    ToastManager.success("Password changed successfully!");
                    currentPassField.setText(""); newPassField.setText(""); confirmPassField.setText("");
                }
            }
        };
        worker.execute();
    }
}