import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.geom.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * ============================================================
 *  STUDENT GRADE TRACKER  (v2 - Enhanced Edition)
 *  CodeAlpha Internship - Java Development Track (Task 1)
 * ============================================================
 *  Core requirements:
 *   - Add / manage student grades using ArrayList<Student>
 *   - Calculates Average, Highest, Lowest per student
 *   - Class-wide summary report
 *   - GUI-based (Swing)
 *
 *  Extra features added:
 *   - Letter grade (A-F) per student, color coded
 *   - Live search / filter by student name
 *   - Sort by Name or Average (ascending / descending)
 *   - Edit existing student (double-click a row)
 *   - Export full report to a .txt file (File I/O)
 *   - Grade Distribution pie chart (tabbed with bar chart)
 *   - "Top Performer" highlight card
 * ============================================================
 */
public class StudentGradeTracker extends JFrame {

    // ---------- Data Model ----------
    static class Student {
        String name;
        List<Integer> grades = new ArrayList<>();

        Student(String name) { this.name = name; }

        double average() {
            if (grades.isEmpty()) return 0;
            int sum = 0;
            for (int g : grades) sum += g;
            return sum / (double) grades.size();
        }

        int highest() {
            int max = Integer.MIN_VALUE;
            for (int g : grades) max = Math.max(max, g);
            return grades.isEmpty() ? 0 : max;
        }

        int lowest() {
            int min = Integer.MAX_VALUE;
            for (int g : grades) min = Math.min(min, g);
            return grades.isEmpty() ? 0 : min;
        }

        String letterGrade() {
            double avg = average();
            if (avg >= 90) return "A";
            if (avg >= 80) return "B";
            if (avg >= 70) return "C";
            if (avg >= 60) return "D";
            return "F";
        }
    }

    // ---------- Color Palette ----------
    private static final Color BG_DARK      = new Color(23, 27, 43);
    private static final Color CARD_BG      = new Color(33, 38, 58);
    private static final Color ACCENT       = new Color(88, 166, 255);
    private static final Color ACCENT_2     = new Color(64, 224, 176);
    private static final Color ACCENT_WARN  = new Color(255, 138, 101);
    private static final Color ACCENT_GOLD  = new Color(255, 209, 102);
    private static final Color TEXT_LIGHT   = new Color(230, 233, 240);
    private static final Color TEXT_MUTED   = new Color(150, 158, 179);

    private static final Color GRADE_A = new Color(102, 220, 152);
    private static final Color GRADE_B = new Color(126, 200, 255);
    private static final Color GRADE_C = new Color(255, 209, 102);
    private static final Color GRADE_D = new Color(255, 158, 102);
    private static final Color GRADE_F = new Color(255, 108, 108);

    private final List<Student> students = new ArrayList<>();

    private DefaultTableModel tableModel;
    private JTable table;
    private BarChartPanel barChartPanel;
    private PieChartPanel pieChartPanel;
    private JLabel classAvgLabel, classHighLabel, classLowLabel, totalStudentsLabel, topPerformerLabel;
    private JTextField nameField, gradesField, searchField;
    private JComboBox<String> sortBox;

    public StudentGradeTracker() {
        setTitle("Student Grade Tracker  |  CodeAlpha Internship Project");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(16, 16));
        center.setBackground(BG_DARK);
        center.setBorder(new EmptyBorder(16, 20, 20, 20));

        center.add(buildInputCard(), BorderLayout.WEST);

        JPanel rightSide = new JPanel(new BorderLayout(16, 16));
        rightSide.setOpaque(false);
        rightSide.add(buildSummaryStrip(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                buildTableCard(), buildChartCard());
        split.setResizeWeight(0.55);
        split.setBorder(null);
        split.setBackground(BG_DARK);
        split.setDividerSize(10);
        rightSide.add(split, BorderLayout.CENTER);

        center.add(rightSide, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        add(buildFooter(), BorderLayout.SOUTH);
    }

    // ---------- Header ----------
    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(35, 42, 74), getWidth(), 0, new Color(20, 24, 40));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setPreferredSize(new Dimension(100, 78));
        header.setBorder(new EmptyBorder(10, 24, 10, 24));

        JLabel title = new JLabel("\uD83C\uDF93  Student Grade Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("CodeAlpha Java Internship  \u2022  Task 1 Submission");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(ACCENT_2);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(title);
        titleBox.add(subtitle);

        header.add(titleBox, BorderLayout.WEST);

        JButton exportBtn = pillButton("\u2B07  Export Report", ACCENT_2);
        exportBtn.addActionListener(e -> exportReport());
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.add(exportBtn);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    // ---------- Footer ----------
    private JComponent buildFooter() {
        JPanel footer = new JPanel();
        footer.setBackground(new Color(18, 21, 34));
        footer.setBorder(new EmptyBorder(8, 20, 8, 20));
        JLabel lbl = new JLabel("Built in Java (Swing)  \u2022  ArrayList-based data management  \u2022  CodeAlpha Internship \u00A9 2026");
        lbl.setForeground(TEXT_MUTED);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.add(lbl);
        return footer;
    }

    // ---------- Input Card ----------
    private JComponent buildInputCard() {
        RoundedPanel card = new RoundedPanel(18, CARD_BG);
        card.setPreferredSize(new Dimension(300, 100));
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 0);
        gc.gridy = 0;

        JLabel h = new JLabel("Add Student Record");
        h.setFont(new Font("Segoe UI", Font.BOLD, 17));
        h.setForeground(TEXT_LIGHT);
        card.add(h, gc);

        gc.gridy++;
        card.add(sectionLabel("Student Name"), gc);
        gc.gridy++;
        nameField = styledTextField();
        card.add(nameField, gc);

        gc.gridy++;
        card.add(sectionLabel("Grades (comma-separated, 0-100)"), gc);
        gc.gridy++;
        gradesField = styledTextField();
        gradesField.setToolTipText("e.g. 85, 90, 78, 92");
        card.add(gradesField, gc);

        gc.gridy++;
        gc.insets = new Insets(16, 0, 6, 0);
        JButton addBtn = pillButton("+  Add Student", ACCENT);
        addBtn.addActionListener(e -> addStudent());
        card.add(addBtn, gc);

        gc.gridy++;
        gc.insets = new Insets(6, 0, 6, 0);
        JButton removeBtn = pillButton("\u2212  Remove Selected", ACCENT_WARN);
        removeBtn.addActionListener(e -> removeSelected());
        card.add(removeBtn, gc);

        gc.gridy++;
        JButton clearBtn = pillButton("\u21BB  Clear All", new Color(120, 128, 150));
        clearBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Clear all student records?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                students.clear();
                refreshAll();
            }
        });
        card.add(clearBtn, gc);

        gc.gridy++;
        gc.insets = new Insets(18, 0, 6, 0);
        JSeparator sep = new JSeparator();
        card.add(sep, gc);

        gc.gridy++;
        gc.insets = new Insets(10, 0, 6, 0);
        card.add(sectionLabel("\uD83D\uDD0D Search by Name"), gc);
        gc.gridy++;
        gc.insets = new Insets(6, 0, 6, 0);
        searchField = styledTextField();
        searchField.setToolTipText("Type to filter the table live");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshAll(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshAll(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshAll(); }
        });
        card.add(searchField, gc);

        gc.gridy++;
        gc.insets = new Insets(12, 0, 6, 0);
        card.add(sectionLabel("\u2195 Sort By"), gc);
        gc.gridy++;
        gc.insets = new Insets(6, 0, 6, 0);
        sortBox = new JComboBox<>(new String[]{
                "Order Added", "Name (A-Z)", "Average (High to Low)", "Average (Low to High)"
        });
        sortBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sortBox.addActionListener(e -> refreshAll());
        card.add(sortBox, gc);

        gc.gridy++;
        gc.weighty = 1;
        card.add(Box.createVerticalGlue(), gc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.CENTER);
        wrapper.setPreferredSize(new Dimension(300, 100));
        return wrapper;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JTextField styledTextField() {
        JTextField f = new JTextField();
        f.setBackground(new Color(44, 50, 74));
        f.setForeground(TEXT_LIGHT);
        f.setCaretColor(TEXT_LIGHT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 78, 105), 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        return f;
    }

    private JButton pillButton(String text, Color color) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isRollover() ? color.brighter() : color;
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setPreferredSize(new Dimension(100, 38));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ---------- Summary Strip ----------
    private JComponent buildSummaryStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 5, 12, 0));
        strip.setOpaque(false);

        totalStudentsLabel = new JLabel("0");
        classAvgLabel = new JLabel("0.0");
        classHighLabel = new JLabel("0");
        classLowLabel = new JLabel("0");
        topPerformerLabel = new JLabel("\u2014");

        strip.add(statCard("Total Students", totalStudentsLabel, ACCENT));
        strip.add(statCard("Class Average", classAvgLabel, ACCENT_2));
        strip.add(statCard("Highest Score", classHighLabel, ACCENT_GOLD));
        strip.add(statCard("Lowest Score", classLowLabel, ACCENT_WARN));
        strip.add(statCard("\uD83C\uDFC6 Top Performer", topPerformerLabel, new Color(199, 146, 234)));
        return strip;
    }

    private JComponent statCard(String title, JLabel valueLabel, Color accent) {
        RoundedPanel p = new RoundedPanel(14, CARD_BG);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setForeground(TEXT_MUTED);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(accent);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(valueLabel);
        return p;
    }

    // ---------- Table Card ----------
    private JComponent buildTableCard() {
        RoundedPanel card = new RoundedPanel(18, CARD_BG);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel h = new JLabel("\uD83D\uDCCB Student Records   (double-click a row to edit)");
        h.setFont(new Font("Segoe UI", Font.BOLD, 16));
        h.setForeground(TEXT_LIGHT);
        card.add(h, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Name", "Grades", "Average", "Highest", "Lowest", "Grade"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT_LIGHT);
        table.setBackground(new Color(28, 32, 50));
        table.setGridColor(new Color(48, 54, 78));
        table.setSelectionBackground(ACCENT.darker());
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(40, 46, 70));
        table.getTableHeader().setForeground(TEXT_LIGHT);
        table.setFillsViewportHeight(true);

        // Color-coded Grade column renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                             boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setHorizontalAlignment(CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                if (!isSelected) {
                    lbl.setBackground(new Color(28, 32, 50));
                    String g = String.valueOf(value);
                    switch (g) {
                        case "A": lbl.setForeground(GRADE_A); break;
                        case "B": lbl.setForeground(GRADE_B); break;
                        case "C": lbl.setForeground(GRADE_C); break;
                        case "D": lbl.setForeground(GRADE_D); break;
                        default:  lbl.setForeground(GRADE_F);
                    }
                    lbl.setOpaque(true);
                }
                return lbl;
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) editStudentDialog(row);
                }
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(new Color(28, 32, 50));
        sp.setBorder(BorderFactory.createLineBorder(new Color(48, 54, 78)));
        card.add(sp, BorderLayout.CENTER);

        return card;
    }

    // ---------- Chart Card (Tabbed: Bar + Pie) ----------
    private JComponent buildChartCard() {
        RoundedPanel card = new RoundedPanel(18, CARD_BG);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabs.setBackground(CARD_BG);
        tabs.setForeground(TEXT_LIGHT);

        barChartPanel = new BarChartPanel();
        pieChartPanel = new PieChartPanel();

        tabs.addTab("\uD83D\uDCCA Average Comparison", barChartPanel);
        tabs.addTab("\uD83E\uDD67 Grade Distribution", pieChartPanel);

        card.add(tabs, BorderLayout.CENTER);
        return card;
    }

    // ---------- Actions ----------
    private void addStudent() {
        String name = nameField.getText().trim();
        String gradesText = gradesField.getText().trim();

        if (name.isEmpty()) { showWarn("Please enter a student name."); return; }
        if (gradesText.isEmpty()) { showWarn("Please enter at least one grade."); return; }

        List<Integer> parsed = parseGrades(gradesText);
        if (parsed == null) return;

        Student s = new Student(name);
        s.grades.addAll(parsed);
        students.add(s);
        nameField.setText("");
        gradesField.setText("");
        nameField.requestFocus();
        refreshAll();
    }

    private List<Integer> parseGrades(String gradesText) {
        List<Integer> result = new ArrayList<>();
        try {
            for (String part : gradesText.split(",")) {
                String trimmed = part.trim();
                if (trimmed.isEmpty()) continue;
                int val = Integer.parseInt(trimmed);
                if (val < 0 || val > 100) {
                    showWarn("Grades must be between 0 and 100.");
                    return null;
                }
                result.add(val);
            }
        } catch (NumberFormatException ex) {
            showWarn("Grades must be valid whole numbers separated by commas.\ne.g. 85, 90, 78");
            return null;
        }
        if (result.isEmpty()) {
            showWarn("Please enter at least one valid grade.");
            return null;
        }
        return result;
    }

    private void removeSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { showWarn("Select a row in the table to remove."); return; }
        String name = (String) tableModel.getValueAt(viewRow, 0);
        students.removeIf(s -> s.name.equals(name));
        refreshAll();
    }

    private void editStudentDialog(int viewRow) {
        String currentName = (String) tableModel.getValueAt(viewRow, 0);
        Student target = null;
        for (Student s : students) if (s.name.equals(currentName)) { target = s; break; }
        if (target == null) return;
        final Student s = target;

        JTextField editName = styledTextField();
        editName.setText(s.name);
        JTextField editGrades = styledTextField();
        StringBuilder gradesStr = new StringBuilder();
        for (int i = 0; i < s.grades.size(); i++) {
            gradesStr.append(s.grades.get(i));
            if (i < s.grades.size() - 1) gradesStr.append(", ");
        }
        editGrades.setText(gradesStr.toString());

        JPanel panel = new JPanel(new GridLayout(4, 1, 4, 4));
        panel.setBackground(CARD_BG);
        panel.add(sectionLabel("Student Name"));
        panel.add(editName);
        panel.add(sectionLabel("Grades (comma-separated)"));
        panel.add(editGrades);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newName = editName.getText().trim();
            if (newName.isEmpty()) { showWarn("Name cannot be empty."); return; }
            List<Integer> parsed = parseGrades(editGrades.getText().trim());
            if (parsed == null) return;
            s.name = newName;
            s.grades = parsed;
            refreshAll();
        }
    }

    private void showWarn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Required", JOptionPane.WARNING_MESSAGE);
    }

    /** Returns the students list filtered by search text and sorted per the sort dropdown. */
    private List<Student> getDisplayList() {
        String query = searchField.getText().trim().toLowerCase();
        List<Student> filtered = new ArrayList<>();
        for (Student s : students) {
            if (query.isEmpty() || s.name.toLowerCase().contains(query)) filtered.add(s);
        }
        String sortMode = (String) sortBox.getSelectedItem();
        if ("Name (A-Z)".equals(sortMode)) {
            filtered.sort(Comparator.comparing(s -> s.name.toLowerCase()));
        } else if ("Average (High to Low)".equals(sortMode)) {
            filtered.sort((a, b) -> Double.compare(b.average(), a.average()));
        } else if ("Average (Low to High)".equals(sortMode)) {
            filtered.sort(Comparator.comparingDouble(Student::average));
        }
        return filtered;
    }

    private void refreshAll() {
        tableModel.setRowCount(0);
        int classSum = 0, classCount = 0;
        int classHigh = Integer.MIN_VALUE, classLow = Integer.MAX_VALUE;
        Student top = null;

        for (Student s : students) {
            for (int g : s.grades) {
                classSum += g;
                classCount++;
                classHigh = Math.max(classHigh, g);
                classLow = Math.min(classLow, g);
            }
            if (top == null || s.average() > top.average()) top = s;
        }

        for (Student s : getDisplayList()) {
            tableModel.addRow(new Object[]{
                    s.name,
                    s.grades.toString().replaceAll("[\\[\\]]", ""),
                    String.format("%.1f", s.average()),
                    s.highest(),
                    s.lowest(),
                    s.letterGrade()
            });
        }

        totalStudentsLabel.setText(String.valueOf(students.size()));
        classAvgLabel.setText(classCount == 0 ? "0.0" : String.format("%.1f", classSum / (double) classCount));
        classHighLabel.setText(classCount == 0 ? "0" : String.valueOf(classHigh));
        classLowLabel.setText(classCount == 0 ? "0" : String.valueOf(classLow));
        topPerformerLabel.setText(top == null ? "\u2014" : top.name + " (" + String.format("%.1f", top.average()) + ")");

        barChartPanel.repaint();
        pieChartPanel.repaint();
    }

    // ---------- Export Report (File I/O) ----------
    private void exportReport() {
        if (students.isEmpty()) {
            showWarn("Add at least one student before exporting a report.");
            return;
        }
        String fileName = "GradeReport.txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
            pw.println("=========================================");
            pw.println("        STUDENT GRADE TRACKER REPORT");
            pw.println("=========================================");
            pw.println("Generated: " + timestamp);
            pw.println("Total Students: " + students.size());
            pw.println();

            int classSum = 0, classCount = 0, classHigh = Integer.MIN_VALUE, classLow = Integer.MAX_VALUE;

            pw.println(String.format("%-20s %-25s %-10s %-10s %-10s %-6s",
                    "Name", "Grades", "Average", "Highest", "Lowest", "Grade"));
            pw.println("-----------------------------------------------------------------------------------");
            for (Student s : students) {
                pw.println(String.format("%-20s %-25s %-10.1f %-10d %-10d %-6s",
                        s.name, s.grades.toString(), s.average(), s.highest(), s.lowest(), s.letterGrade()));
                for (int g : s.grades) {
                    classSum += g;
                    classCount++;
                    classHigh = Math.max(classHigh, g);
                    classLow = Math.min(classLow, g);
                }
            }

            pw.println();
            pw.println("=========================================");
            pw.println("             CLASS SUMMARY");
            pw.println("=========================================");
            pw.println("Class Average : " + (classCount == 0 ? "0.0" : String.format("%.1f", classSum / (double) classCount)));
            pw.println("Highest Score : " + (classCount == 0 ? 0 : classHigh));
            pw.println("Lowest Score  : " + (classCount == 0 ? 0 : classLow));

            Student top = Collections.max(students, Comparator.comparingDouble(Student::average));
            pw.println("Top Performer : " + top.name + " (" + String.format("%.1f", top.average()) + ")");

            pw.close();
            File f = new File(fileName);
            JOptionPane.showMessageDialog(this,
                    "Report exported successfully to:\n" + f.getAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to export report:\n" + ex.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- Bar Chart Panel (Average Comparison) ----------
    private class BarChartPanel extends JPanel {
        BarChartPanel() { setOpaque(false); }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int padLeft = 44, padBottom = 46, padTop = 14, padRight = 20;
            int chartW = w - padLeft - padRight;
            int chartH = h - padTop - padBottom;

            g2.setColor(new Color(70, 78, 105));
            g2.drawLine(padLeft, padTop, padLeft, padTop + chartH);
            g2.drawLine(padLeft, padTop + chartH, padLeft + chartW, padTop + chartH);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int val = 0; val <= 100; val += 25) {
                int y = padTop + chartH - (int) (val / 100.0 * chartH);
                g2.setColor(new Color(45, 51, 74));
                g2.drawLine(padLeft, y, padLeft + chartW, y);
                g2.setColor(TEXT_MUTED);
                g2.drawString(String.valueOf(val), 8, y + 4);
            }

            List<Student> data = getDisplayList();
            if (data.isEmpty()) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                String msg = "No students to display";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, padLeft + (chartW - fm.stringWidth(msg)) / 2, padTop + chartH / 2);
                g2.dispose();
                return;
            }

            int n = data.size();
            int gap = 18;
            int barW = Math.max(18, Math.min(70, (chartW - gap * (n + 1)) / n));
            int usedW = barW * n + gap * (n + 1);
            int startX = padLeft + Math.max(0, (chartW - usedW) / 2) + gap;

            Color[] palette = {ACCENT, ACCENT_2, ACCENT_WARN, ACCENT_GOLD,
                    new Color(199, 146, 234), new Color(255, 121, 198)};

            for (int i = 0; i < n; i++) {
                Student s = data.get(i);
                double avg = s.average();
                int barH = (int) (avg / 100.0 * chartH);
                int x = startX + i * (barW + gap);
                int y = padTop + chartH - barH;

                Color c = palette[i % palette.length];
                GradientPaint gp = new GradientPaint(x, y, c.brighter(), x, y + barH, c.darker());
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(x, y, barW, barH, 10, 10));

                g2.setColor(TEXT_LIGHT);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String label = String.format("%.1f", avg);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, x + (barW - fm.stringWidth(label)) / 2, y - 6);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.setColor(TEXT_MUTED);
                String name = s.name.length() > 10 ? s.name.substring(0, 9) + "\u2026" : s.name;
                FontMetrics fmName = g2.getFontMetrics();
                g2.drawString(name, x + (barW - fmName.stringWidth(name)) / 2, padTop + chartH + 18);
            }
            g2.dispose();
        }
    }

    // ---------- Pie Chart Panel (Grade Distribution) ----------
    private class PieChartPanel extends JPanel {
        PieChartPanel() { setOpaque(false); }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            List<Student> data = getDisplayList();
            if (data.isEmpty()) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                String msg = "No students to display";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
                g2.dispose();
                return;
            }

            int[] counts = new int[5]; // A B C D F
            for (Student s : data) {
                switch (s.letterGrade()) {
                    case "A": counts[0]++; break;
                    case "B": counts[1]++; break;
                    case "C": counts[2]++; break;
                    case "D": counts[3]++; break;
                    default:  counts[4]++;
                }
            }
            String[] labels = {"A", "B", "C", "D", "F"};
            Color[] colors = {GRADE_A, GRADE_B, GRADE_C, GRADE_D, GRADE_F};

            int total = data.size();
            int diameter = Math.min(getWidth() - 220, getHeight() - 40);
            diameter = Math.max(diameter, 120);
            int cx = 30, cy = (getHeight() - diameter) / 2;

            double startAngle = 90;
            for (int i = 0; i < 5; i++) {
                if (counts[i] == 0) continue;
                double angle = 360.0 * counts[i] / total;
                g2.setColor(colors[i]);
                g2.fill(new Arc2D.Double(cx, cy, diameter, diameter, startAngle, -angle, Arc2D.PIE));
                startAngle -= angle;
            }

            // Donut hole for style
            int holeSize = (int) (diameter * 0.45);
            int holeX = cx + (diameter - holeSize) / 2;
            int holeY = cy + (diameter - holeSize) / 2;
            g2.setColor(CARD_BG);
            g2.fill(new Ellipse2D.Double(holeX, holeY, holeSize, holeSize));

            g2.setColor(TEXT_LIGHT);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            String centerText = total + " Students";
            FontMetrics fmc = g2.getFontMetrics();
            g2.drawString(centerText, cx + diameter / 2 - fmc.stringWidth(centerText) / 2, cy + diameter / 2 + 5);

            // Legend
            int legendX = cx + diameter + 30;
            int legendY = cy + 10;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            for (int i = 0; i < 5; i++) {
                g2.setColor(colors[i]);
                g2.fillRoundRect(legendX, legendY + i * 28, 16, 16, 4, 4);
                g2.setColor(TEXT_LIGHT);
                double pct = total == 0 ? 0 : (counts[i] * 100.0 / total);
                g2.drawString("Grade " + labels[i] + "  \u2014  " + counts[i] + " (" + String.format("%.0f", pct) + "%)",
                        legendX + 24, legendY + i * 28 + 13);
            }
            g2.dispose();
        }
    }

    // ---------- Rounded Panel Helper ----------
    static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bg;

        RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            this.bg = bg;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            StudentGradeTracker frame = new StudentGradeTracker();
            frame.setVisible(true);
            frame.seedSampleData();
        });
    }

    private void seedSampleData() {
        addSample("Aditi Sharma", new int[]{88, 92, 79, 95});
        addSample("Ravi Kumar", new int[]{72, 68, 81, 75});
        addSample("Meena Reddy", new int[]{90, 94, 91, 89});
        addSample("Karan Verma", new int[]{55, 62, 58, 60});
        addSample("Priya Nair", new int[]{45, 52, 48, 40});
        refreshAll();
    }

    private void addSample(String name, int[] grades) {
        Student s = new Student(name);
        for (int g : grades) s.grades.add(g);
        students.add(s);
    }
}
