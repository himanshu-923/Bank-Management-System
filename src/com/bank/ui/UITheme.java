package com.bank.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UITheme — Modern Flat Design System for Swing.
 * Enhanced with: Toast notifications, Loading states, Animated components,
 * Skeleton loaders, Progress indicators, Avatar, Ripple effects.
 */
public class UITheme {

    // ─── Color Palette ──────────────────────────────────────────────────────────
    public static final Color COLOR_PRIMARY        = new Color(0x0F172A);
    public static final Color COLOR_PRIMARY_LIGHT  = new Color(0x1E293B);
    public static final Color COLOR_PRIMARY_HOVER  = new Color(0x1E3A8A);
    public static final Color COLOR_PRIMARY_PRESSED= new Color(0x1E40AF);
    public static final Color COLOR_PRIMARY_GLOW   = new Color(0x3B82F6);

    public static final Color COLOR_SUCCESS        = new Color(0x059669);
    public static final Color COLOR_SUCCESS_LIGHT  = new Color(0xD1FAE5);
    public static final Color COLOR_SUCCESS_HOVER  = new Color(0x047857);
    public static final Color COLOR_SUCCESS_PRESSED= new Color(0x065F46);

    public static final Color COLOR_DANGER         = new Color(0xDC2626);
    public static final Color COLOR_DANGER_LIGHT   = new Color(0xFEE2E2);
    public static final Color COLOR_DANGER_HOVER   = new Color(0xB91C1C);
    public static final Color COLOR_DANGER_PRESSED = new Color(0x991B1B);

    public static final Color COLOR_WARNING        = new Color(0xD97706);
    public static final Color COLOR_WARNING_LIGHT  = new Color(0xFEF3C7);

    public static final Color COLOR_INFO           = new Color(0x2563EB);
    public static final Color COLOR_INFO_LIGHT     = new Color(0xDBEAFE);
    public static final Color COLOR_INFO_HOVER     = new Color(0x1D4ED8);

    public static final Color COLOR_PURPLE         = new Color(0x7C3AED);
    public static final Color COLOR_PURPLE_LIGHT   = new Color(0xEDE9FE);
    public static final Color COLOR_PURPLE_HOVER   = new Color(0x6D28D9);

    public static final Color COLOR_TEAL           = new Color(0x0D9488);
    public static final Color COLOR_TEAL_LIGHT     = new Color(0xCCFBF1);
    public static final Color COLOR_TEAL_HOVER     = new Color(0x0F766E);

    public static final Color COLOR_SECONDARY      = new Color(0x475569);
    public static final Color COLOR_SECONDARY_HOVER= new Color(0x334155);

    public static final Color BG_MAIN              = new Color(0xF8FAFC);
    public static final Color BG_CARD              = Color.WHITE;
    public static final Color BG_SIDEBAR           = new Color(0x0F172A);
    public static final Color BG_HOVER             = new Color(0xF1F5F9);
    public static final Color BG_ACTIVE            = new Color(0xE2E8F0);

    public static final Color TEXT_PRIMARY         = new Color(0x0F172A);
    public static final Color TEXT_SECONDARY       = new Color(0x475569);
    public static final Color TEXT_MUTED           = new Color(0x94A3B8);
    public static final Color TEXT_ON_DARK         = new Color(0xF1F5F9);
    public static final Color TEXT_ON_DARK_MUTED   = new Color(0x94A3B8);

    public static final Color BORDER_LIGHT         = new Color(0xE2E8F0);
    public static final Color BORDER_MEDIUM        = new Color(0xCBD5E1);
    public static final Color BORDER_FOCUS         = new Color(0x3B82F6);
    public static final Color BORDER_DARK          = new Color(0x1E293B);

    // Shadows - using float alpha
    public static final Color SHADOW_1             = new Color(0f, 0f, 0f, 0.04f);
    public static final Color SHADOW_2             = new Color(0f, 0f, 0f, 0.08f);
    public static final Color SHADOW_3             = new Color(0f, 0f, 0f, 0.12f);

    // ─── Typography ─────────────────────────────────────────────────────────────
    public static final Font FONT_DISPLAY    = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_HEADER     = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUBHEADER  = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BOLD       = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_REGULAR    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_MEDIUM     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO       = new Font("JetBrains Mono", Font.PLAIN, 13);
    public static final Font FONT_MONO_BOLD  = new Font("JetBrains Mono", Font.BOLD, 14);
    public static final Font FONT_MONO_LG    = new Font("JetBrains Mono", Font.BOLD, 24);

    // ─── Spacing & Radius ───────────────────────────────────────────────────────
    public static final int RADIUS_SM = 6;
    public static final int RADIUS_MD = 10;
    public static final int RADIUS_LG = 14;
    public static final int RADIUS_XL = 20;
    public static final int RADIUS_FULL = 999;

    // ─── Animation Durations ────────────────────────────────────────────────────
    public static final int ANIM_FAST = 120;
    public static final int ANIM_NORMAL = 200;
    public static final int ANIM_SLOW = 300;

    // ══════════════════════════════════════════════════════════════════════════════
    //  UTILITY METHODS (STATIC)
    // ═══════════════════════════════════════════════════════════════════════════════

    public static EmptyBorder padding(int all) { return new EmptyBorder(all, all, all, all); }
    public static EmptyBorder padding(int v, int h) { return new EmptyBorder(v, h, v, h); }
    public static EmptyBorder padding(int t, int l, int b, int r) { return new EmptyBorder(t, l, b, r); }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text); l.setFont(font); l.setForeground(color); return l;
    }

    public static JLabel titleLabel(String text) { return label(text, FONT_TITLE, TEXT_PRIMARY); }
    public static JLabel headerLabel(String text) { return label(text, FONT_HEADER, TEXT_PRIMARY); }
    public static JLabel subLabel(String text) { return label(text, FONT_SMALL, TEXT_MUTED); }
    public static JLabel monoLabel(String text) { return label(text, FONT_MONO, TEXT_PRIMARY); }
    public static JLabel monoBoldLabel(String text) { return label(text, FONT_MONO_BOLD, TEXT_PRIMARY); }

    public static JSeparator separator() { return new Separator(); }
    public static JSeparator separator(Color c) { return new Separator(c); }

    // ═══════════════════════════════════════════════════════════════════════════════
    //  COMPONENTS
    // ═══════════════════════════════════════════════════════════════════════════════

    // ─── Modern Button with Ripple Effect ───────────────────────────────────────
    public static class ModernButton extends JButton {
        protected Color baseColor, hoverColor, pressedColor, textColor;
        protected boolean isHovered = false, isPressed = false, isLoading = false;
        protected int cornerRadius = RADIUS_MD;
        protected List<Ripple> ripples = new ArrayList<>();
        protected Timer rippleTimer;
        protected String originalText;
        protected Icon originalIcon;

        public ModernButton(String text, Color baseColor, Color hoverColor) {
            this(text, baseColor, hoverColor, Color.WHITE);
        }

        public ModernButton(String text, Color baseColor, Color hoverColor, Color textColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.pressedColor = hoverColor.darker();
            this.textColor = textColor;
            this.originalText = text;

            setFont(FONT_BOLD);
            setForeground(textColor);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 20, 10, 20));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { if (isEnabled() && !isLoading) { isHovered = true; repaint(); } }
                @Override public void mouseExited(MouseEvent e) { isHovered = false; isPressed = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { if (isEnabled() && !isLoading) { isPressed = true; addRipple(e.getX(), e.getY()); repaint(); } }
                @Override public void mouseReleased(MouseEvent e) { if (isEnabled() && !isLoading) { isPressed = false; repaint(); } }
            });

            rippleTimer = new Timer(16, e -> {
                ripples.removeIf(Ripple::isFinished);
                if (!ripples.isEmpty()) repaint();
                else rippleTimer.stop();
            });
        }

        private void addRipple(int x, int y) {
            ripples.add(new Ripple(x, y, Math.max(getWidth(), getHeight()) * 1.5f, textColor));
            if (!rippleTimer.isRunning()) rippleTimer.start();
        }

        public void setLoading(boolean loading) {
            this.isLoading = loading;
            if (loading) {
                originalText = getText();
                originalIcon = getIcon();
                setText(" ");
                setIcon(null);
            } else {
                setText(originalText);
                setIcon(originalIcon);
            }
            setEnabled(!loading);
            repaint();
        }

        public void setCornerRadius(int radius) { this.cornerRadius = radius; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (isEnabled() && !isLoading) {
                g2.setColor(SHADOW_1);
                g2.fill(new RoundRectangle2D.Double(0, 2, getWidth(), getHeight() - 2, cornerRadius, cornerRadius));
            }

            Color bg;
            if (!isEnabled() || isLoading) {
                bg = BORDER_MEDIUM;
            } else if (isPressed) {
                bg = pressedColor;
            } else if (isHovered) {
                bg = hoverColor;
            } else {
                bg = baseColor;
            }

            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));

            for (Ripple r : ripples) r.paint(g2);

            if (!isLoading) {
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.setColor(isEnabled() ? textColor : new Color(0x94A3B8));
                g2.drawString(getText(), textX, textY);

                if (getIcon() != null) {
                    int iconY = (getHeight() - getIcon().getIconHeight()) / 2;
                    getIcon().paintIcon(this, g2, 16, iconY);
                }
            } else {
                drawSpinner(g2, getWidth() / 2, getHeight() / 2, 12);
            }
            g2.dispose();
        }

        protected void drawSpinner(Graphics2D g2, int cx, int cy, int radius) {
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(textColor);
            long t = System.currentTimeMillis() % 1000;
            float progress = t / 1000f;
            int startAngle = (int) (progress * 360);
            int arcAngle = 120;
            g2.drawArc(cx - radius, cy - radius, radius * 2, radius * 2, startAngle, arcAngle);
        }

        protected static class Ripple {
            float x, y, radius, maxRadius, alpha = 1f;
            final Color color;

            Ripple(float x, float y, float maxRadius, Color color) {
                this.x = x; this.y = y; this.maxRadius = maxRadius; this.color = color;
            }

            void paint(Graphics2D g2) {
                radius += maxRadius * 0.08f;
                alpha = Math.max(0, 1f - radius / maxRadius);
                g2.setColor(new Color(color.getRed()/255f, color.getGreen()/255f, color.getBlue()/255f, alpha * 0.3f));
                g2.fill(new Ellipse2D.Float(x - radius, y - radius, radius * 2, radius * 2));
            }

            boolean isFinished() { return alpha <= 0; }
        }
    }

    // ─── Outlined Button ────────────────────────────────────────────────────────
    public static class OutlinedButton extends ModernButton {
        public OutlinedButton(String text, Color borderColor, Color textColor) {
            super(text, new Color(0,0,0,0f), borderColor, textColor);
            this.baseColor = new Color(0,0,0,0f);
            this.hoverColor = new Color(borderColor.getRed()/255f, borderColor.getGreen()/255f, borderColor.getBlue()/255f, 0.08f);
            this.pressedColor = new Color(borderColor.getRed()/255f, borderColor.getGreen()/255f, borderColor.getBlue()/255f, 0.15f);
            setBorder(new EmptyBorder(10, 20, 10, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg = isPressed ? pressedColor : (isHovered ? hoverColor : baseColor);
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));

            g2.setColor(isEnabled() ? (isHovered || isPressed ? hoverColor : baseColor) : BORDER_MEDIUM);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(1, 1, getWidth()-2, getHeight()-2, cornerRadius, cornerRadius));

            for (Ripple r : ripples) r.paint(g2);

            if (!isLoading) {
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.setColor(isEnabled() ? getForeground() : BORDER_MEDIUM);
                g2.drawString(getText(), textX, textY);
            } else {
                drawSpinner(g2, getWidth()/2, getHeight()/2, 10);
            }
            g2.dispose();
        }
    }

    // ─── Ghost Button ───────────────────────────────────────────────────────────
    public static class GhostButton extends JButton {
        private boolean isHovered = false, isPressed = false;
        public GhostButton(String text, Color textColor) {
            super(text);
            setFont(FONT_REGULAR);
            setForeground(textColor);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 12, 8, 12));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { if (isEnabled()) { isHovered = true; repaint(); } }
                @Override public void mouseExited(MouseEvent e) { isHovered = false; isPressed = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { if (isEnabled()) { isPressed = true; repaint(); } }
                @Override public void mouseReleased(MouseEvent e) { if (isEnabled()) { isPressed = false; repaint(); } }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isPressed) {
                g2.setColor(new Color(getForeground().getRed()/255f, getForeground().getGreen()/255f, getForeground().getBlue()/255f, 0.12f));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), RADIUS_SM, RADIUS_SM));
            } else if (isHovered) {
                g2.setColor(new Color(getForeground().getRed()/255f, getForeground().getGreen()/255f, getForeground().getBlue()/255f, 0.08f));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), RADIUS_SM, RADIUS_SM));
            }
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // ─── Modern Text Field ──────────────────────────────────────────────────────
    public static class ModernTextField extends JTextField {
        private String label, hint;
        private boolean isFocused = false, hasError = false;
        private JLabel labelComp, hintComp;
        private JPanel wrapper;

        public ModernTextField(int columns) { this(columns, null, null); }
        public ModernTextField(int columns, String label, String hint) {
            super(columns);
            this.label = label;
            this.hint = hint;
            setFont(FONT_REGULAR);
            setForeground(TEXT_PRIMARY);
            setBackground(BG_CARD);
            setCaretColor(COLOR_PRIMARY);
            setBorder(new EmptyBorder(0, 0, 0, 0));
            setPreferredSize(new Dimension(0, 44));

            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { isFocused = true; repaint(); if (hintComp != null) hintComp.setForeground(COLOR_PRIMARY); }
                @Override public void focusLost(FocusEvent e) { isFocused = false; repaint(); if (hintComp != null) hintComp.setForeground(hasError ? COLOR_DANGER : TEXT_MUTED); }
            });

            getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) { validateField(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { validateField(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { validateField(); }
            });
        }

        public JPanel createLabeledField() {
            wrapper = new JPanel(new BorderLayout(0, 4));
            wrapper.setOpaque(false);
            if (label != null) {
                labelComp = new JLabel(label);
                labelComp.setFont(FONT_BOLD);
                labelComp.setForeground(TEXT_PRIMARY);
                wrapper.add(labelComp, BorderLayout.NORTH);
            }
            JPanel fieldWrapper = new JPanel(new BorderLayout());
            fieldWrapper.setOpaque(false);
            fieldWrapper.add(this, BorderLayout.CENTER);
            wrapper.add(fieldWrapper, BorderLayout.CENTER);
            if (hint != null) {
                hintComp = new JLabel(hint);
                hintComp.setFont(FONT_SMALL);
                hintComp.setForeground(TEXT_MUTED);
                wrapper.add(hintComp, BorderLayout.SOUTH);
            }
            return wrapper;
        }

        private void validateField() {
            // Override in subclasses for real-time validation
        }

        public void setError(boolean error, String message) {
            hasError = error;
            if (hintComp != null) {
                hintComp.setText(message);
                hintComp.setForeground(error ? COLOR_DANGER : TEXT_MUTED);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color borderColor = hasError ? COLOR_DANGER : (isFocused ? BORDER_FOCUS : BORDER_MEDIUM);
            Color bgColor = isEnabled() ? BG_CARD : BG_HOVER;

            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), RADIUS_MD, RADIUS_MD));

            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(isFocused ? 2f : 1.5f));
            g2.draw(new RoundRectangle2D.Double(1, 1, getWidth()-2, getHeight()-2, RADIUS_MD, RADIUS_MD));

            g2.dispose();
            super.paintComponent(g);
        }

        @Override public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            setBackground(enabled ? BG_CARD : BG_HOVER);
            setForeground(enabled ? TEXT_PRIMARY : TEXT_MUTED);
        }
    }

    // ─── Modern Password Field ──────────────────────────────────────────────────
    public static class ModernPasswordField extends JPasswordField {
        private boolean showPassword = false;
        private boolean isFocused = false;
        private JButton toggleBtn;
        private JLabel hintComp;

        public ModernPasswordField(int columns) {
            super(columns);
            setFont(FONT_REGULAR);
            setForeground(TEXT_PRIMARY);
            setBackground(BG_CARD);
            setCaretColor(COLOR_PRIMARY);
            setBorder(new EmptyBorder(0, 0, 0, 0));
            setPreferredSize(new Dimension(0, 44));
            setEchoChar('•');

            toggleBtn = new JButton("👁") {
                { setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14)); setFocusPainted(false); setBorderPainted(false); setContentAreaFilled(false); setCursor(new Cursor(Cursor.HAND_CURSOR)); setPreferredSize(new Dimension(40, 40)); }
            };
            toggleBtn.addActionListener(e -> {
                showPassword = !showPassword;
                setEchoChar(showPassword ? '\0' : '•');
                toggleBtn.setText(showPassword ? "🙈" : "👁");
            });
            setLayout(new BorderLayout());
            add(toggleBtn, BorderLayout.EAST);

            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { isFocused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { isFocused = false; repaint(); }
            });
        }

        public JPanel createLabeledField(String label, String hint) {
            JPanel wrapper = new JPanel(new BorderLayout(0, 4));
            wrapper.setOpaque(false);
            if (label != null) {
                JLabel lbl = new JLabel(label);
                lbl.setFont(FONT_BOLD); lbl.setForeground(TEXT_PRIMARY);
                wrapper.add(lbl, BorderLayout.NORTH);
            }
            wrapper.add(this, BorderLayout.CENTER);
            if (hint != null) {
                hintComp = new JLabel(hint); hintComp.setFont(FONT_SMALL); hintComp.setForeground(TEXT_MUTED);
                wrapper.add(hintComp, BorderLayout.SOUTH);
            }
            return wrapper;
        }

        public void setError(boolean error, String message) {
            if (hintComp != null) {
                hintComp.setText(message);
                hintComp.setForeground(error ? COLOR_DANGER : TEXT_MUTED);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_CARD);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), RADIUS_MD, RADIUS_MD));
            g2.setColor(isFocused ? BORDER_FOCUS : BORDER_MEDIUM);
            g2.setStroke(new BasicStroke(isFocused ? 2f : 1.5f));
            g2.draw(new RoundRectangle2D.Double(1, 1, getWidth()-2, getHeight()-2, RADIUS_MD, RADIUS_MD));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ─── Card Panel ─────────────────────────────────────────────────────────────
    public static class CardPanel extends JPanel {
        private int cornerRadius = RADIUS_LG;
        private boolean hasShadow = true;
        private Color borderColor = BORDER_LIGHT;

        public CardPanel() { setOpaque(false); setLayout(new BorderLayout()); }
        public CardPanel(boolean shadow) { this(); this.hasShadow = shadow; }

        public void setCornerRadius(int r) { cornerRadius = r; repaint(); }
        public void setBorderColor(Color c) { borderColor = c; repaint(); }
        public void setShadow(boolean s) { hasShadow = s; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (hasShadow) {
                g2.setColor(SHADOW_2);
                g2.fill(new RoundRectangle2D.Double(0, 3, getWidth(), getHeight() - 3, cornerRadius, cornerRadius));
            }

            g2.setColor(BG_CARD);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));

            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Double(0, 0, getWidth()-1, getHeight()-1, cornerRadius, cornerRadius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ─── Sidebar Item ───────────────────────────────────────────────────────────
    public static class SidebarItem extends JPanel {
        private boolean selected = false, hovered = false;
        private final Runnable onClick;
        private final JLabel iconLabel, textLabel;
        private final Color activeBg = new Color(0x1E3A8A);
        private final Color hoverBg = new Color(0x1E293B);

        public SidebarItem(String icon, String text, Runnable onClick) {
            this.onClick = onClick;
            setLayout(new BorderLayout(12, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(12, 16, 12, 16));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            iconLabel = new JLabel(icon);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
            iconLabel.setForeground(TEXT_ON_DARK_MUTED);

            textLabel = new JLabel(text);
            textLabel.setFont(FONT_REGULAR);
            textLabel.setForeground(TEXT_ON_DARK_MUTED);

            add(iconLabel, BorderLayout.WEST);
            add(textLabel, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { if (!selected) { hovered = true; repaint(); } }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { if (onClick != null) onClick.run(); }
            });
        }

        public void setSelected(boolean sel) {
            selected = sel;
            iconLabel.setForeground(sel ? COLOR_PRIMARY_GLOW : TEXT_ON_DARK_MUTED);
            textLabel.setForeground(sel ? TEXT_ON_DARK : TEXT_ON_DARK_MUTED);
            textLabel.setFont(sel ? FONT_BOLD : FONT_REGULAR);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g2.setColor(activeBg);
                g2.fill(new RoundRectangle2D.Double(4, 2, getWidth()-8, getHeight()-4, RADIUS_MD, RADIUS_MD));
            } else if (hovered) {
                g2.setColor(hoverBg);
                g2.fill(new RoundRectangle2D.Double(4, 2, getWidth()-8, getHeight()-4, RADIUS_MD, RADIUS_MD));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ─── Avatar ─────────────────────────────────────────────────────────────────
    public static class Avatar extends JLabel {
        private final int size;
        private Color bgColor = COLOR_PRIMARY;
        private String initials = "?";

        public Avatar(int size, String name) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setHorizontalAlignment(CENTER);
            setVerticalAlignment(CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, size / 2));
            setForeground(Color.WHITE);
            setOpaque(false);
            setInitials(name);
        }

        public void setInitials(String name) {
            if (name == null || name.trim().isEmpty()) { initials = "?"; }
            else {
                String[] parts = name.trim().split("\\s+");
                initials = (parts[0].charAt(0) + "" + (parts.length > 1 ? parts[1].charAt(0) : "")).toUpperCase();
            }
            setText(initials);
            int hash = name != null ? name.hashCode() : 0;
            float hue = (Math.abs(hash) % 360) / 360f;
            bgColor = Color.getHSBColor(hue, 0.6f, 0.55f);
            repaint();
        }

        public void setBackgroundColor(Color c) { bgColor = c; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fill(new Ellipse2D.Double(0, 0, size, size));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ─── Badge / Chip ───────────────────────────────────────────────────────────
    public static class Badge extends JLabel {
        public Badge(String text, Color bg, Color fg) {
            super(text);
            setFont(FONT_SMALL);
            setForeground(fg);
            setOpaque(true);
            setBackground(bg);
            setBorder(new EmptyBorder(4, 10, 4, 10));
        }
        public static Badge success(String t) { return new Badge(t, COLOR_SUCCESS_LIGHT, COLOR_SUCCESS); }
        public static Badge danger(String t) { return new Badge(t, COLOR_DANGER_LIGHT, COLOR_DANGER); }
        public static Badge warning(String t) { return new Badge(t, COLOR_WARNING_LIGHT, COLOR_WARNING); }
        public static Badge info(String t) { return new Badge(t, COLOR_INFO_LIGHT, COLOR_INFO); }
        public static Badge purple(String t) { return new Badge(t, COLOR_PURPLE_LIGHT, COLOR_PURPLE); }
        public static Badge teal(String t) { return new Badge(t, COLOR_TEAL_LIGHT, COLOR_TEAL); }
        public static Badge dark(String t) { return new Badge(t, COLOR_PRIMARY, Color.WHITE); }
    }

    // ─── Stat Card ──────────────────────────────────────────────────────────────
    public static class StatCard extends CardPanel {
        private final JLabel valueLabel, labelLabel, trendLabel;
        private final Color accentColor;

        public StatCard(String label, String value, String trend, Color accent) {
            this.accentColor = accent;
            setLayout(new BorderLayout(0, 8));
            setBorder(new EmptyBorder(16, 16, 16, 16));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            labelLabel = new JLabel(label);
            labelLabel.setFont(FONT_SMALL);
            labelLabel.setForeground(TEXT_MUTED);
            top.add(labelLabel, BorderLayout.WEST);

            if (trend != null) {
                trendLabel = new JLabel(trend);
                trendLabel.setFont(FONT_SMALL);
                trendLabel.setForeground(COLOR_SUCCESS);
                top.add(trendLabel, BorderLayout.EAST);
            } else {
                trendLabel = null;
            }
            add(top, BorderLayout.NORTH);

            valueLabel = new JLabel(value);
            valueLabel.setFont(FONT_MONO_LG);
            valueLabel.setForeground(TEXT_PRIMARY);
            add(valueLabel, BorderLayout.CENTER);

            JPanel bar = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(accentColor);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), 3, 2, 2));
                    g2.dispose();
                }
            };
            bar.setOpaque(false);
            bar.setPreferredSize(new Dimension(0, 3));
            add(bar, BorderLayout.SOUTH);
        }

        public void animateValue(String newValue) { valueLabel.setText(newValue); }
    }

    // ─── Skeleton Loader ────────────────────────────────────────────────────────
    public static class Skeleton extends JPanel {
        private final Timer shimmerTimer;
        private float shimmerPos = -1f;

        public Skeleton(int width, int height) {
            setPreferredSize(new Dimension(width, height));
            setOpaque(false);
            shimmerTimer = new Timer(50, e -> {
                shimmerPos += 0.05f;
                if (shimmerPos > 1.5f) shimmerPos = -1f;
                repaint();
            });
            shimmerTimer.start();
        }

        public Skeleton() { this(200, 16); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(BORDER_LIGHT);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), RADIUS_SM, RADIUS_SM));

            float x = shimmerPos * (getWidth() + 100) - 100;
            GradientPaint gp = new GradientPaint(x, 0, new Color(255,255,255,0f), x + 100, 0, new Color(255,255,255,0.6f), true);
            g2.setPaint(gp);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), RADIUS_SM, RADIUS_SM));

            g2.dispose();
        }

        public void stop() { shimmerTimer.stop(); }
    }

    // ─── Progress Bar (Animated) ────────────────────────────────────────────────
    public static class ProgressBar extends JPanel {
        private float progress = 0f;
        private float targetProgress = 0f;
        private final Timer animTimer;
        private Color trackColor = BORDER_LIGHT;
        private Color fillColor = COLOR_PRIMARY;
        private boolean indeterminate = false;
        private float indeterminatePos = 0f;

        public ProgressBar() {
            setPreferredSize(new Dimension(200, 6));
            setOpaque(false);
            animTimer = new Timer(16, e -> {
                if (indeterminate) {
                    indeterminatePos += 0.02f;
                    if (indeterminatePos > 1.5f) indeterminatePos = -0.5f;
                } else {
                    float diff = targetProgress - progress;
                    if (Math.abs(diff) > 0.01f) progress += diff * 0.15f;
                    else progress = targetProgress;
                }
                repaint();
            });
            animTimer.start();
        }

        public void setProgress(float p) { targetProgress = Math.max(0, Math.min(1, p)); }
        public void setProgress(int percent) { setProgress(percent / 100f); }
        public float getProgress() { return progress; }
        public void setIndeterminate(boolean b) { indeterminate = b; if (b) animTimer.start(); }
        public void setColors(Color track, Color fill) { trackColor = track; fillColor = fill; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int h = getHeight();
            int w = getWidth();

            g2.setColor(trackColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, h/2, h/2));

            if (indeterminate) {
                int barWidth = w / 3;
                int x = (int) (indeterminatePos * (w + barWidth)) - barWidth;
                g2.setColor(fillColor);
                g2.fill(new RoundRectangle2D.Double(x, 0, barWidth, h, h/2, h/2));
            } else if (progress > 0) {
                int fillW = (int) (w * progress);
                g2.setColor(fillColor);
                g2.fill(new RoundRectangle2D.Double(0, 0, fillW, h, h/2, h/2));
            }
            g2.dispose();
        }
    }

    // ─── Rounded Border ─────────────────────────────────────────────────────────
    public static class RoundedBorder extends AbstractBorder {
        private Color color; private int radius; private float thickness;
        public RoundedBorder(Color color, int radius) { this(color, radius, 1.5f); }
        public RoundedBorder(Color color, int radius, float thickness) { this.color = color; this.radius = radius; this.thickness = thickness; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.draw(new RoundRectangle2D.Double(x + thickness/2, y + thickness/2, width - thickness, height - thickness, radius, radius));
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets((int)thickness+2, (int)thickness+2, (int)thickness+2, (int)thickness+2); }
    }

    // ─── Separator ──────────────────────────────────────────────────────────────
    public static class Separator extends JSeparator {
        public Separator() {
            setForeground(BORDER_LIGHT);
            setPreferredSize(new Dimension(0, 1));
            setBorder(null);
        }
        public Separator(Color c) { this(); setForeground(c); }
    }

    // ─── Toast Notification System ──────────────────────────────────────────────
    public static class ToastManager {
        private static final List<Toast> toasts = new ArrayList<>();
        private static final JPanel container = new JPanel();
        private static JFrame parentFrame;

        static {
            container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
            container.setOpaque(false);
        }

        public static void init(JFrame frame) {
            parentFrame = frame;
            JRootPane root = frame.getRootPane();
            JLayeredPane layered = root.getLayeredPane();
            layered.add(container, JLayeredPane.POPUP_LAYER);
            container.setBounds(0, 0, frame.getWidth(), frame.getHeight());
            frame.addComponentListener(new ComponentAdapter() {
                @Override public void componentResized(ComponentEvent e) {
                    container.setBounds(0, 0, frame.getWidth(), frame.getHeight());
                }
            });
        }

        public static void show(String message, Type type, int durationMs) {
            if (parentFrame == null) return;
            Toast toast = new Toast(message, type, durationMs);
            toasts.add(toast);
            container.add(toast, 0);
            container.revalidate();
            container.repaint();
            toast.animateIn();
        }

        public static void success(String msg) { show(msg, Type.SUCCESS, 3000); }
        public static void error(String msg) { show(msg, Type.ERROR, 5000); }
        public static void warning(String msg) { show(msg, Type.WARNING, 4000); }
        public static void info(String msg) { show(msg, Type.INFO, 3000); }

        private static class Toast extends JPanel {
            private final Timer timer;
            private float alpha = 0f;
            private final Type type;

            Toast(String message, Type type, int duration) {
                this.type = type;
                setLayout(new BorderLayout(12, 0));
                setOpaque(false);
                setBorder(new EmptyBorder(12, 16, 12, 16));
                setMaximumSize(new Dimension(400, 60));

                Color bg, iconColor;
                String icon;
                switch (type) {
                    case SUCCESS -> { bg = COLOR_SUCCESS; iconColor = Color.WHITE; icon = "✓"; }
                    case ERROR -> { bg = COLOR_DANGER; iconColor = Color.WHITE; icon = "✕"; }
                    case WARNING -> { bg = COLOR_WARNING; iconColor = Color.WHITE; icon = "⚠"; }
                    default -> { bg = COLOR_INFO; iconColor = Color.WHITE; icon = "ℹ"; }
                }

                JLabel iconLabel = new JLabel(icon);
                iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
                iconLabel.setForeground(iconColor);

                JLabel msgLabel = new JLabel(message);
                msgLabel.setFont(FONT_REGULAR);
                msgLabel.setForeground(Color.WHITE);

                JButton closeBtn = new JButton("✕");
                closeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                closeBtn.setForeground(new Color(1f, 1f, 1f, 0.8f));
                closeBtn.setFocusPainted(false); closeBtn.setBorderPainted(false); closeBtn.setContentAreaFilled(false);
                closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                closeBtn.addActionListener(e -> removeToast(this));

                add(iconLabel, BorderLayout.WEST);
                add(msgLabel, BorderLayout.CENTER);
                add(closeBtn, BorderLayout.EAST);

                timer = new Timer(16, e -> repaint());
                timer.start();

                new Timer(duration, e -> removeToast(this)).start();
            }

            void animateIn() {
                new Timer(16, new ActionListener() {
                    @Override public void actionPerformed(ActionEvent e) {
                        alpha = Math.min(1f, alpha + 0.1f);
                        if (alpha >= 1f) ((Timer)e.getSource()).stop();
                        repaint();
                    }
                }).start();
            }

            private void removeToast(Toast t) {
                timer.stop();
                new Timer(16, new ActionListener() {
                    @Override public void actionPerformed(ActionEvent e) {
                        alpha = Math.max(0f, alpha - 0.1f);
                        if (alpha <= 0f) {
                            ((Timer)e.getSource()).stop();
                            toasts.remove(t);
                            container.remove(t);
                            container.revalidate();
                            container.repaint();
                        }
                        repaint();
                    }
                }).start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                Color bg;
                switch (type) {
                    case SUCCESS -> bg = COLOR_SUCCESS;
                    case ERROR -> bg = COLOR_DANGER;
                    case WARNING -> bg = COLOR_WARNING;
                    default -> bg = COLOR_INFO;
                }
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), RADIUS_MD, RADIUS_MD));

                g2.setColor(new Color(0f, 0f, 0f, 0.15f * alpha));
                g2.fill(new RoundRectangle2D.Double(0, 4, getWidth(), getHeight()-4, RADIUS_MD, RADIUS_MD));

                g2.dispose();
                super.paintComponent(g);
            }
        }

        public enum Type { SUCCESS, ERROR, WARNING, INFO }
    }

    // ─── Loading Overlay ────────────────────────────────────────────────────────
    public static class LoadingOverlay extends JComponent {
        private final Timer timer;
        private float rotation = 0f;
        private String message = "Loading...";
        private boolean visible = false;

        public LoadingOverlay() {
            setOpaque(false);
            timer = new Timer(16, e -> {
                rotation += 6f;
                if (rotation >= 360) rotation = 0;
                repaint();
            });
        }

        public void show(String msg) {
            message = msg;
            visible = true;
            timer.start();
            setVisible(true);
        }

        public void hide() {
            visible = false;
            timer.stop();
            setVisible(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (!visible) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(0f, 0f, 0f, 0.4f));
            g2.fillRect(0, 0, getWidth(), getHeight());

            int cw = 200, ch = 140;
            int x = (getWidth() - cw) / 2;
            int y = (getHeight() - ch) / 2;

            g2.setColor(BG_CARD);
            g2.fill(new RoundRectangle2D.Double(x, y, cw, ch, RADIUS_LG, RADIUS_LG));

            int sx = x + cw/2, sy = y + 40, sr = 24;
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(BORDER_LIGHT);
            g2.draw(new Ellipse2D.Double(sx - sr, sy - sr, sr*2, sr*2));
            g2.setColor(COLOR_PRIMARY);
            g2.drawArc(sx - sr, sy - sr, sr*2, sr*2, (int)rotation, 120);

            g2.setFont(FONT_REGULAR);
            g2.setColor(TEXT_PRIMARY);
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (cw - fm.stringWidth(message)) / 2;
            int ty = y + ch - 30;
            g2.drawString(message, tx, ty);

            g2.dispose();
        }
    }
}