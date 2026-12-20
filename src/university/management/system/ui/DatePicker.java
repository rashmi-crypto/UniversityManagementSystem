package university.management.system.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Zero-dependency interactive Swing date picker replacing jcalendar JDateChooser.
 */
public class DatePicker extends JPanel {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final JTextField textField;
    private final JButton pickButton;
    private LocalDate selectedDate;

    public DatePicker() {
        this(null);
    }

    public DatePicker(LocalDate initialDate) {
        super(new BorderLayout(4, 0));
        setOpaque(false);
        this.selectedDate = initialDate;

        textField = UiTheme.textField();
        if (initialDate != null) {
            textField.setText(initialDate.format(FORMATTER));
        }

        pickButton = new JButton("...");
        pickButton.setToolTipText("Choose date");
        pickButton.setFont(UiTheme.FONT_LABEL);
        pickButton.setFocusPainted(false);
        pickButton.setPreferredSize(new Dimension(38, 28));
        pickButton.setBackground(new Color(226, 232, 240));
        pickButton.setForeground(UiTheme.TEXT_DARK);
        pickButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pickButton.addActionListener(e -> openCalendarDialog());

        add(textField, BorderLayout.CENTER);
        add(pickButton, BorderLayout.EAST);
    }

    public String getText() {
        return textField.getText().trim();
    }

    public void setText(String text) {
        textField.setText(text == null ? "" : text.trim());
    }

    public LocalDate getDate() {
        String txt = getText();
        if (txt.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(txt, FORMATTER);
        } catch (Exception e) {
            return selectedDate;
        }
    }

    public void setDate(LocalDate date) {
        this.selectedDate = date;
        textField.setText(date == null ? "" : date.format(FORMATTER));
    }

    public JTextField getTextField() {
        return textField;
    }

    private void openCalendarDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Select Date", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(320, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(8, 8));
        ((JComponent) dialog.getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        final YearMonth[] viewing = {selectedDate != null ? YearMonth.from(selectedDate) : YearMonth.now()};

        JPanel navPanel = new JPanel(new BorderLayout(6, 0));
        JButton prevYear = new JButton("<<");
        JButton prevMonth = new JButton("<");
        JButton nextMonth = new JButton(">");
        JButton nextYear = new JButton(">>");
        JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(UiTheme.FONT_SUBTITLE);

        JPanel leftNav = new JPanel(new GridLayout(1, 2, 2, 0));
        leftNav.add(prevYear);
        leftNav.add(prevMonth);

        JPanel rightNav = new JPanel(new GridLayout(1, 2, 2, 0));
        rightNav.add(nextMonth);
        rightNav.add(nextYear);

        navPanel.add(leftNav, BorderLayout.WEST);
        navPanel.add(monthLabel, BorderLayout.CENTER);
        navPanel.add(rightNav, BorderLayout.EAST);

        JPanel daysGrid = new JPanel(new GridLayout(0, 7, 3, 3));

        Runnable rebuild = () -> {
            daysGrid.removeAll();
            YearMonth ym = viewing[0];
            monthLabel.setText(ym.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + ym.getYear());

            String[] dayNames = {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};
            for (String dn : dayNames) {
                JLabel lbl = new JLabel(dn, SwingConstants.CENTER);
                lbl.setFont(UiTheme.FONT_LABEL);
                lbl.setForeground(UiTheme.TEXT_MUTED);
                daysGrid.add(lbl);
            }

            LocalDate first = ym.atDay(1);
            int offset = first.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
            for (int i = 0; i < offset; i++) {
                daysGrid.add(new JLabel(""));
            }

            LocalDate today = LocalDate.now();
            for (int d = 1; d <= ym.lengthOfMonth(); d++) {
                final LocalDate date = ym.atDay(d);
                JButton dayBtn = new JButton(String.valueOf(d));
                dayBtn.setMargin(new Insets(2, 2, 2, 2));
                dayBtn.setFocusPainted(false);
                if (date.equals(selectedDate)) {
                    dayBtn.setBackground(UiTheme.PRIMARY);
                    dayBtn.setForeground(Color.WHITE);
                    dayBtn.setOpaque(true);
                    dayBtn.setBorderPainted(false);
                } else if (date.equals(today)) {
                    dayBtn.setBackground(new Color(219, 234, 254));
                    dayBtn.setForeground(UiTheme.PRIMARY);
                    dayBtn.setOpaque(true);
                }
                dayBtn.addActionListener(e -> {
                    setDate(date);
                    dialog.dispose();
                });
                daysGrid.add(dayBtn);
            }
            daysGrid.revalidate();
            daysGrid.repaint();
        };

        prevYear.addActionListener(e -> { viewing[0] = viewing[0].minusYears(1); rebuild.run(); });
        prevMonth.addActionListener(e -> { viewing[0] = viewing[0].minusMonths(1); rebuild.run(); });
        nextMonth.addActionListener(e -> { viewing[0] = viewing[0].plusMonths(1); rebuild.run(); });
        nextYear.addActionListener(e -> { viewing[0] = viewing[0].plusYears(1); rebuild.run(); });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton todayBtn = new JButton("Today");
        JButton clearBtn = new JButton("Clear");
        todayBtn.addActionListener(e -> { setDate(LocalDate.now()); dialog.dispose(); });
        clearBtn.addActionListener(e -> { setDate(null); dialog.dispose(); });
        footer.add(todayBtn);
        footer.add(clearBtn);

        dialog.add(navPanel, BorderLayout.NORTH);
        dialog.add(daysGrid, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);

        rebuild.run();
        dialog.setVisible(true);
    }
}
