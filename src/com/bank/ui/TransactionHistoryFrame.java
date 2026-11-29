package com.bank.ui;

import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.service.BankService;
import com.bank.ui.UITheme.*;
import com.bank.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.util.List;

public class TransactionHistoryFrame extends JFrame {
    private final Customer customer;
    private final BankService bankService;

    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JLabel countBadge, totalInLabel, totalOutLabel, netFlowLabel;
    private ModernButton exportBtn, refreshBtn;
    private JComboBox<String> filterBox;
    private LoadingOverlay loadingOverlay;

    public TransactionHistoryFrame(Customer customer, BankService bankService) {
        this.customer = customer;
        this.bankService = bankService;
        initUI();
        loadTransactions();
    }

    private void initUI() {
        setTitle("Transaction History — " + customer.getName());
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(800, 500));

        JLayeredPane root = getLayeredPane();
        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(UITheme.BG_MAIN);
        mainPanel.setBorder(UITheme.padding(24, 24, 24, 24));
        mainPanel.setBounds(0, 0, getWidth(), getHeight());

        loadingOverlay = new LoadingOverlay();
        loadingOverlay.setBounds(0, 0, getWidth(), getHeight());
        root.add(loadingOverlay, JLayeredPane.POPUP_LAYER);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("📜 Transaction History");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        headerRight.setOpaque(false);

        filterBox = new JComboBox<>(new String[]{"All", "Deposits", "Withdrawals", "Transfers", "Bill Payments"});
        filterBox.setFont(UITheme.FONT_REGULAR);
        filterBox.setBackground(UITheme.BG_CARD);
        filterBox.setBorder(new RoundedBorder(UITheme.BORDER_MEDIUM, UITheme.RADIUS_MD));
        filterBox.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(UITheme.FONT_REGULAR);
                l.setBorder(UITheme.padding(6, 12, 6, 12));
                if (isSelected) { l.setBackground(UITheme.COLOR_PRIMARY_LIGHT); l.setForeground(UITheme.COLOR_PRIMARY); }
                else { l.setBackground(UITheme.BG_CARD); l.setForeground(UITheme.TEXT_PRIMARY); }
                return l;
            }
        });
        filterBox.addActionListener(e -> applyFilter());

        countBadge = new JLabel("Loading...");
        countBadge.setFont(UITheme.FONT_BOLD);
        countBadge.setForeground(UITheme.TEXT_MUTED);

        headerRight.add(filterBox);
        headerRight.add(new Separator(UITheme.BORDER_LIGHT) {{ setPreferredSize(new Dimension(1, 24)); }});
        headerRight.add(countBadge);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(headerRight, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel summaryRow = new JPanel(new GridLayout(1, 4, 16, 0));
        summaryRow.setOpaque(false);
        summaryRow.setPreferredSize(new Dimension(0, 80));
        summaryRow.setBorder(UITheme.padding(0, 0, 16, 0));

        totalInLabel = createSummaryCard("Total In", "₹0.00", UITheme.COLOR_SUCCESS, "📥");
        totalOutLabel = createSummaryCard("Total Out", "₹0.00", UITheme.COLOR_DANGER, "📤");
        netFlowLabel = createSummaryCard("Net Flow", "₹0.00", UITheme.COLOR_PRIMARY, "📊");
        JLabel txnCountLabel = createSummaryCard("Transactions", "0", UITheme.COLOR_INFO, "📋");

        summaryRow.add(totalInLabel);
        summaryRow.add(totalOutLabel);
        summaryRow.add(netFlowLabel);
        summaryRow.add(txnCountLabel);

        mainPanel.add(summaryRow, BorderLayout.CENTER);

        String[] columns = {"ID", "Type", "Amount (₹)", "Description", "Date & Time"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
            @Override public Class<?> getColumnClass(int col) {
                return col == 2 ? Double.class : String.class;
            }
        };

        sorter = new TableRowSorter<>(model);
        table = new JTable(model);
        table.setRowSorter(sorter);
        table.setRowHeight(40);
        table.setFont(UITheme.FONT_REGULAR);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(0xDBEAFE));
        table.setSelectionForeground(UITheme.TEXT_PRIMARY);
        table.setGridColor(UITheme.BORDER_LIGHT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        table.getTableHeader().setFont(UITheme.FONT_BOLD);
        table.getTableHeader().setBackground(UITheme.COLOR_PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_LIGHT));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(0).setMaxWidth(90);

        table.getColumnModel().getColumn(1).setCellRenderer(new TransactionTypeRenderer());
        table.getColumnModel().getColumn(1).setPreferredWidth(140);

        table.getColumnModel().getColumn(2).setCellRenderer(new AmountRenderer());
        table.getColumnModel().getColumn(2).setPreferredWidth(140);

        table.getColumnModel().getColumn(3).setPreferredWidth(350);
        table.getColumnModel().getColumn(4).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1));
        scrollPane.getViewport().setBackground(UITheme.BG_CARD);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);
        footer.setBorder(UITheme.padding(16, 0, 0, 0));

        exportBtn = new ModernButton("📄 Export Statement", UITheme.COLOR_SECONDARY, UITheme.COLOR_SECONDARY_HOVER);
        exportBtn.setPreferredSize(new Dimension(170, 40));
        exportBtn.addActionListener(e -> exportStatement());

        refreshBtn = new ModernButton("🔃 Refresh", UITheme.COLOR_PRIMARY, UITheme.COLOR_PRIMARY_HOVER);
        refreshBtn.setPreferredSize(new Dimension(130, 40));
        refreshBtn.addActionListener(e -> loadTransactions());

        ModernButton closeBtn = new ModernButton("Close", UITheme.COLOR_DANGER, UITheme.COLOR_DANGER_HOVER);
        closeBtn.setPreferredSize(new Dimension(100, 40));
        closeBtn.addActionListener(e -> dispose());

        footer.add(exportBtn);
        footer.add(refreshBtn);
        footer.add(closeBtn);

        JPanel bottomWrapper = new JPanel(new BorderLayout());
        bottomWrapper.setOpaque(false);
        bottomWrapper.add(footer, BorderLayout.EAST);
        mainPanel.add(bottomWrapper, BorderLayout.PAGE_END);

        add(mainPanel);

        ToastManager.init(this);
    }

    private JLabel createSummaryCard(String label, String value, Color accent, String icon) {
        CardPanel card = new CardPanel(true);
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(UITheme.padding(16, 16, 16, 16));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLabel.setForeground(accent);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(UITheme.FONT_MONO_BOLD);
        valueLabel.setForeground(UITheme.TEXT_PRIMARY);
        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(UITheme.FONT_SMALL);
        labelLabel.setForeground(UITheme.TEXT_MUTED);
        textPanel.add(valueLabel);
        textPanel.add(labelLabel);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        return valueLabel;
    }

    private void loadTransactions() {
        refreshBtn.setLoading(true);
        loadingOverlay.show("Loading transactions...");

        SwingWorker<List<Transaction>, Void> worker = new SwingWorker<>() {
            @Override protected List<Transaction> doInBackground() {
                return bankService.getTransactionHistory(customer.getId());
            }
            @Override protected void done() {
                refreshBtn.setLoading(false);
                loadingOverlay.hide();
                try {
                    List<Transaction> transactions = get();
                    model.setRowCount(0);
                    double totalIn = 0, totalOut = 0;
                    for (Transaction t : transactions) {
                        double amt = t.getAmount();
                        String type = t.getType();
                        boolean isIn = type.contains("DEPOSIT") || type.contains("TRANSFER_IN");
                        if (isIn) totalIn += amt; else totalOut += amt;

                        model.addRow(new Object[]{
                            String.format("#%04d", t.getId()),
                            t.getType(),
                            amt,
                            t.getDescription(),
                            t.getTimestamp()
                        });
                    }
                    double net = totalIn - totalOut;
                    updateSummaryLabels(totalIn, totalOut, net, transactions.size());
                    applyFilter();
                } catch (Exception ex) {
                    ToastManager.error("Failed to load: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void updateSummaryLabels(double in, double out, double net, int count) {
        totalInLabel.setText("₹" + String.format("%,.2f", in));
        totalOutLabel.setText("₹" + String.format("%,.2f", out));
        netFlowLabel.setText((net >= 0 ? "+" : "") + "₹" + String.format("%,.2f", net));
        netFlowLabel.setForeground(net >= 0 ? UITheme.COLOR_SUCCESS : UITheme.COLOR_DANGER);
        countBadge.setText("Total: " + count + " transactions");
    }

    private void applyFilter() {
        String filter = (String) filterBox.getSelectedItem();
        RowFilter<DefaultTableModel, Object> rf = null;
        if (filter != null && !filter.equals("All")) {
            rf = RowFilter.regexFilter("(?i)" + filter.substring(0, filter.length() - 1), 1);
        }
        sorter.setRowFilter(rf);
    }

    private void exportStatement() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("statement_" + customer.getName().replace(" ", "_") + ".txt"));
        int result = fc.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            loadingOverlay.show("Exporting statement...");
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                Exception error;
                @Override protected Void doInBackground() {
                    try {
                        List<Transaction> transactions = bankService.getTransactionHistory(customer.getId());
                        bankService.exportStatement(customer.getId(), customer.getName(), transactions,
                            fc.getSelectedFile().getAbsolutePath());
                    } catch (Exception ex) { error = ex; }
                    return null;
                }
                @Override protected void done() {
                    loadingOverlay.hide();
                    if (error != null) ToastManager.error("Export failed: " + error.getMessage());
                    else ToastManager.success("Exported to " + fc.getSelectedFile().getName());
                }
            };
            worker.execute();
        }
    }

    private static class TransactionTypeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
            Component comp = super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
            setFont(UITheme.FONT_BOLD);

            String type = val != null ? val.toString() : "";
            if (!isSel) {
                if (type.contains("DEPOSIT") || type.contains("TRANSFER_IN")) {
                    setForeground(UITheme.COLOR_SUCCESS);
                    setText("📥 " + formatType(type));
                } else {
                    setForeground(UITheme.COLOR_DANGER);
                    setText("📤 " + formatType(type));
                }
            } else {
                setText(formatType(type));
            }
            return comp;
        }

        private String formatType(String type) {
            return switch (type) {
                case "DEPOSIT" -> "Deposit";
                case "WITHDRAW" -> "Withdrawal";
                case "TRANSFER_IN" -> "Transfer Received";
                case "TRANSFER_OUT" -> "Transfer Sent";
                default -> type;
            };
        }
    }

    private static class AmountRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
            Component comp = super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
            setFont(UITheme.FONT_MONO_BOLD);

            if (val instanceof Number) {
                double amount = ((Number) val).doubleValue();
                String type = "";
                Object typeObj = tbl.getModel().getValueAt(r, 1);
                if (typeObj != null) type = typeObj.toString();

                if (type.contains("DEPOSIT") || type.contains("TRANSFER_IN")) {
                    setText("+ ₹" + String.format("%,.2f", amount));
                    if (!isSel) setForeground(UITheme.COLOR_SUCCESS);
                } else {
                    setText("- ₹" + String.format("%,.2f", amount));
                    if (!isSel) setForeground(UITheme.COLOR_DANGER);
                }
            } else if (val != null) {
                setText(val.toString());
            }
            return comp;
        }
    }
}