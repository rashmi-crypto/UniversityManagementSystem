package university.management.system;

import university.management.system.db.AcademicUtils;
import university.management.system.db.UniversityRepository;
import university.management.system.ui.TableUtils;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FeePaymentHistory extends JFrame {
    private static final String[] HEADERS = {
            "Receipt ID", "Roll No", "Course", "Branch", "Semester", "Amount Paid", "Payment Date"
    };

    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final JTextField searchField = UiTheme.textField();
    private final JTable table = new JTable();
    private final JLabel totalLabel = new JLabel();

    public FeePaymentHistory() {
        UiTheme.setupDialogFrame(this, "Fee Payment History", 1020, 560);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Fee Payment History", "Track all student fee receipts, totals, and payment dates"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(10, 16, 10, 16)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(UiTheme.formLabel("Search (Receipt / Roll No / Course):"));
        searchField.setPreferredSize(new Dimension(210, 30));
        left.add(searchField);
        JButton searchBtn = UiTheme.primaryButton("Filter");
        JButton resetBtn = UiTheme.neutralButton("Show All");
        left.add(searchBtn);
        left.add(resetBtn);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton newPayBtn = UiTheme.successButton("New Payment");
        JButton deleteBtn = UiTheme.dangerButton("Delete Receipt");
        JButton printBtn = UiTheme.neutralButton("Print");
        JButton closeBtn = UiTheme.neutralButton("Close");
        right.add(newPayBtn);
        right.add(deleteBtn);
        right.add(printBtn);
        right.add(closeBtn);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        TableUtils.styleTable(table);

        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        footer.setBackground(UiTheme.BG_LIGHT);
        totalLabel.setFont(UiTheme.FONT_LABEL);
        totalLabel.setForeground(UiTheme.PRIMARY);
        footer.add(totalLabel);
        add(footer, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> loadData(searchField.getText().trim()));
        searchField.addActionListener(e -> loadData(searchField.getText().trim()));
        resetBtn.addActionListener(e -> { searchField.setText(""); loadData(""); });
        newPayBtn.addActionListener(e -> new StudentFeeForm());
        deleteBtn.addActionListener(e -> deleteSelected());
        printBtn.addActionListener(e -> {
            try {
                table.print(JTable.PrintMode.FIT_WIDTH);
            } catch (Exception ex) {
                UiTheme.showError(this, "Print failed: " + ex.getMessage());
            }
        });
        closeBtn.addActionListener(e -> dispose());

        loadData("");
        setVisible(true);
    }

    private void loadData(String query) {
        String q = query == null ? "" : query.toLowerCase();
        List<Map<String, String>> filtered = new ArrayList<>();
        double total = 0.0;
        for (Map<String, String> r : repo.getFeePayments()) {
            if (q.isEmpty()
                    || r.getOrDefault("receipt_id", "").toLowerCase().contains(q)
                    || r.getOrDefault("rollno", "").toLowerCase().contains(q)
                    || r.getOrDefault("course", "").toLowerCase().contains(q)
                    || r.getOrDefault("semester", "").toLowerCase().contains(q)) {
                Map<String, String> row = new LinkedHashMap<>(r);
                String raw = r.getOrDefault("total", "0");
                try {
                    total += Double.parseDouble(raw.replaceAll("[^0-9.]", ""));
                } catch (NumberFormatException ignored) {
                }
                row.put("total", AcademicUtils.formatCurrency(raw));
                filtered.add(row);
            }
        }
        table.setModel(TableUtils.buildModel(UniversityRepository.FEE_PAYMENT_COLS, HEADERS, filtered));
        totalLabel.setText("Receipts: " + filtered.size() + "    |    Total Collected: " + AcademicUtils.formatCurrency(total));
    }

    private void deleteSelected() {
        String receiptId = TableUtils.getSelectedValue(table, 0);
        if (receiptId == null || receiptId.isEmpty()) {
            UiTheme.showWarning(this, "Please select a payment receipt to delete.");
            return;
        }
        if (UiTheme.confirm(this, "Delete receipt " + receiptId + "?", "Confirm Delete")) {
            try {
                repo.deleteFeePayment(receiptId);
                loadData(searchField.getText().trim());
            } catch (Exception ex) {
                UiTheme.showError(this, "Delete failed: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(FeePaymentHistory::new);
    }
}
