import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.List;
import java.util.stream.*;

/**
 * NayePankh Foundation — Volunteer Management System
 * Java Swing Desktop Application
 * ──────────────────────────────────────────────────
 * Features:
 *   • Add / View / Search / Delete volunteers
 *   • Persistent file storage (volunteers.dat)
 *   • Statistics dashboard
 *   • Export to CSV
 *   • Dark / Light theme toggle
 */
public class VolunteerManagementSystem extends JFrame {

    // ── Colours ────────────────────────────────────────────
    private static final Color TEAL_DARK   = new Color(20,  92,  97);
    private static final Color TEAL_MED    = new Color(30, 138, 145);
    private static final Color TEAL_LIGHT  = new Color(208, 240, 242);
    private static final Color AMBER       = new Color(245, 158,  11);
    private static final Color CREAM       = new Color(250, 248, 245);
    private static final Color DARK_BG     = new Color(10,  26,  27);
    private static final Color DARK_CARD   = new Color(17,  34,  36);
    private static final Color TEXT_DARK   = new Color(30,  30,  30);
    private static final Color TEXT_LIGHT  = new Color(232, 244, 245);
    private static final Color DANGER      = new Color(239,  68,  68);
    private static final Color SUCCESS     = new Color( 16, 185, 129);

    // ── State ──────────────────────────────────────────────
    private final List<Volunteer> volunteers = new ArrayList<>();
    private final String DATA_FILE = "volunteers.dat";
    private boolean darkMode = false;

    // ── UI Components ──────────────────────────────────────
    private JTabbedPane tabs;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JLabel statusLabel;
    private JLabel[] statLabels = new JLabel[4];
    private JPanel mainPanel;

    // ── Form fields ────────────────────────────────────────
    private JTextField fName, fEmail, fPhone, fAge, fAddress;
    private JComboBox<String> fAvail;
    private JTextArea fSkills, fMotivation;

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception e) { /* use default */ }
        SwingUtilities.invokeLater(() -> new VolunteerManagementSystem().setVisible(true));
    }

    public VolunteerManagementSystem() {
        setTitle("NayePankh Foundation — Volunteer Management System");
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadFromFile();
        buildUI();
        refreshTable(volunteers);
        updateStats();
    }

    // ═══════════════════════════════════════════════════════
    // UI BUILD
    // ═══════════════════════════════════════════════════════
    private void buildUI() {
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CREAM);

        mainPanel.add(buildHeader(),  BorderLayout.NORTH);
        mainPanel.add(buildTabs(),    BorderLayout.CENTER);
        mainPanel.add(buildStatus(),  BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    // ── Header ─────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(TEAL_DARK);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        // Left — logo + title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        JLabel logoIcon = new JLabel("🕊️");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        JLabel title = new JLabel("NayePankh Foundation");
        title.setFont(new Font("Serif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Volunteer Management System");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(255, 255, 255, 160));
        titlePanel.add(title); titlePanel.add(sub);
        left.add(logoIcon); left.add(titlePanel);

        // Right — theme + date
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        JLabel dateLabel = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        dateLabel.setForeground(new Color(255, 255, 255, 160));
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JButton themeBtn = styledButton("🌙 Dark Mode", AMBER, Color.WHITE);
        themeBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        themeBtn.addActionListener(e -> {
            darkMode = !darkMode;
            themeBtn.setText(darkMode ? "☀️ Light Mode" : "🌙 Dark Mode");
            applyTheme();
        });
        right.add(dateLabel); right.add(themeBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ── Tabs ───────────────────────────────────────────────
    private JTabbedPane buildTabs() {
        tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("📊 Dashboard",      buildDashboardTab());
        tabs.addTab("➕ Add Volunteer",   buildAddTab());
        tabs.addTab("👥 All Volunteers",  buildViewTab());
        tabs.addTab("🔍 Search",          buildSearchTab());
        return tabs;
    }

    // ── Dashboard Tab ──────────────────────────────────────
    private JPanel buildDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));
        panel.setBackground(CREAM);

        // Stat cards row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        String[] statTitles   = {"Total Volunteers", "This Month", "Weekenders", "Weekday Avail."};
        Color[]  statColors   = {TEAL_MED, AMBER, SUCCESS, new Color(139, 92, 246)};
        String[] statIcons    = {"👥", "🆕", "📅", "🗓️"};
        for (int i = 0; i < 4; i++) {
            statsRow.add(buildStatCard(statTitles[i], "0", statColors[i], statIcons[i], i));
        }

        // Quick actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        JLabel actTitle = new JLabel("Quick Actions");
        actTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        actions.add(actTitle);

        JButton addBtn    = styledButton("➕ Add Volunteer",  TEAL_MED, Color.WHITE);
        JButton exportBtn = styledButton("📤 Export CSV",     AMBER,    Color.WHITE);
        JButton refreshBtn= styledButton("🔄 Refresh",        new Color(100,116,139), Color.WHITE);
        addBtn.addActionListener(e -> tabs.setSelectedIndex(1));
        exportBtn.addActionListener(e -> exportCSV());
        refreshBtn.addActionListener(e -> { updateStats(); refreshTable(volunteers); showStatus("Refreshed."); });
        actions.add(addBtn); actions.add(exportBtn); actions.add(refreshBtn);

        // Welcome card
        JPanel welcome = card("Welcome, Admin! 👋",
            "NayePankh Foundation Volunteer Portal\n" +
            "• Use 'Add Volunteer' to register new volunteers\n" +
            "• Search and manage existing volunteers\n" +
            "• Export data to CSV for reporting\n" +
            "• Data is auto-saved to volunteers.dat");

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(statsRow, BorderLayout.NORTH);
        top.add(actions,  BorderLayout.CENTER);

        panel.add(top,     BorderLayout.NORTH);
        panel.add(welcome, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildStatCard(String title, String value, Color color, String icon, int idx) {
        JPanel card = new JPanel(new BorderLayout(8, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(229, 231, 235), 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));
        JLabel iconLbl = new JLabel(icon + "  " + title);
        iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        iconLbl.setForeground(Color.GRAY);
        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Serif", Font.BOLD, 30));
        valLbl.setForeground(color);
        statLabels[idx] = valLbl;
        card.add(iconLbl, BorderLayout.NORTH);
        card.add(valLbl,  BorderLayout.CENTER);
        return card;
    }

    // ── Add Volunteer Tab ──────────────────────────────────
    private JScrollPane buildAddTab() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CREAM);
        form.setBorder(new EmptyBorder(24, 32, 24, 32));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8); g.fill = GridBagConstraints.HORIZONTAL;

        // Header
        g.gridx=0; g.gridy=0; g.gridwidth=4;
        JLabel hdr = new JLabel("Register New Volunteer");
        hdr.setFont(new Font("Serif", Font.BOLD, 20)); hdr.setForeground(TEAL_DARK);
        form.add(hdr, g); g.gridwidth=1;

        // Fields
        fName  = field(""); fEmail = field(""); fPhone = field(""); fAge = field("");
        fAddress = field("");
        fAvail = new JComboBox<>(new String[]{"Weekdays","Weekends","Flexible","Evenings"});
        fAvail.setFont(new Font("SansSerif", Font.PLAIN, 13));
        fSkills      = new JTextArea(3, 20); fSkills.setFont(new Font("SansSerif", Font.PLAIN, 13)); fSkills.setLineWrap(true);
        fMotivation  = new JTextArea(3, 20); fMotivation.setFont(new Font("SansSerif", Font.PLAIN, 13)); fMotivation.setLineWrap(true);

        addFormRow(form, g, 1, "Full Name *",    fName,    "Email Address *", fEmail);
        addFormRow(form, g, 2, "Phone Number *", fPhone,   "Age",             fAge);
        addFormRow(form, g, 3, "Address / City", fAddress, "Availability *",  fAvail);

        g.gridy=4; g.gridx=0; g.gridwidth=1; form.add(label("Skills (comma-separated) *"), g);
        g.gridx=1; g.gridwidth=3; form.add(new JScrollPane(fSkills), g);
        g.gridy=5; g.gridx=0; g.gridwidth=1; form.add(label("Motivation"), g);
        g.gridx=1; g.gridwidth=3; form.add(new JScrollPane(fMotivation), g);

        // Buttons
        g.gridy=6; g.gridx=0; g.gridwidth=2; g.insets=new Insets(16,8,8,8);
        JButton saveBtn  = styledButton("✅  Save Volunteer", TEAL_MED, Color.WHITE);
        JButton clearBtn = styledButton("🗑  Clear Form",     new Color(156,163,175), Color.WHITE);
        saveBtn.addActionListener(e -> saveVolunteer());
        clearBtn.addActionListener(e -> clearForm());
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        btnRow.setOpaque(false); btnRow.add(saveBtn); btnRow.add(clearBtn);
        form.add(btnRow, g);

        return new JScrollPane(form);
    }

    // ── View Tab ───────────────────────────────────────────
    private JPanel buildViewTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setBackground(CREAM);

        String[] cols = {"#","Name","Email","Phone","Skills","Availability","Status","Registered"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(TEAL_DARK);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(TEAL_LIGHT);
        table.setGridColor(new Color(229, 231, 235));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        // Column widths
        int[] widths = {40, 140, 180, 110, 200, 100, 70, 100};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(209, 213, 219), 1, true));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        JButton delBtn    = styledButton("🗑 Delete Selected", DANGER,   Color.WHITE);
        JButton expBtn    = styledButton("📤 Export CSV",      AMBER,    Color.WHITE);
        JButton refBtn    = styledButton("🔄 Refresh",         new Color(100,116,139), Color.WHITE);
        delBtn.addActionListener(e -> deleteSelected());
        expBtn.addActionListener(e -> exportCSV());
        refBtn.addActionListener(e -> { refreshTable(volunteers); showStatus("Refreshed."); });
        toolbar.add(delBtn); toolbar.add(expBtn); toolbar.add(refBtn);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll,  BorderLayout.CENTER);
        return panel;
    }

    // ── Search Tab ─────────────────────────────────────────
    private JPanel buildSearchTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(CREAM);

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        searchField = field("Search by name, email, phone, or skill…");
        searchField.setForeground(Color.GRAY);
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { if (searchField.getForeground()==Color.GRAY){ searchField.setText(""); searchField.setForeground(TEXT_DARK); } }
        });
        JButton searchBtn = styledButton("🔍 Search", TEAL_MED, Color.WHITE);
        JButton clearBtn  = styledButton("✕ Clear",   new Color(156,163,175), Color.WHITE);
        searchBtn.addActionListener(e -> performSearch());
        clearBtn.addActionListener(e -> { searchField.setText(""); searchField.setForeground(Color.GRAY); refreshTable(volunteers); });
        searchField.addKeyListener(new KeyAdapter() { public void keyPressed(KeyEvent e) { if(e.getKeyCode()==KeyEvent.VK_ENTER) performSearch(); }});

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setOpaque(false); btns.add(searchBtn); btns.add(clearBtn);
        top.add(searchField, BorderLayout.CENTER); top.add(btns, BorderLayout.EAST);

        // Result table — shares same model
        String[] cols = {"#","Name","Email","Phone","Skills","Availability","Registered"};
        DefaultTableModel searchModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable searchTable = new JTable(searchModel);
        searchTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        searchTable.setRowHeight(28);
        searchTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        searchTable.getTableHeader().setBackground(TEAL_DARK);
        searchTable.getTableHeader().setForeground(Color.WHITE);
        searchTable.setSelectionBackground(TEAL_LIGHT);
        searchTable.setGridColor(new Color(229, 231, 235));
        JScrollPane scroll = new JScrollPane(searchTable);
        scroll.setBorder(new LineBorder(new Color(209, 213, 219), 1, true));

        // Store reference for performSearch
        panel.putClientProperty("searchModel", searchModel);
        panel.putClientProperty("searchTable", searchTable);

        panel.add(top,    BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Status bar ─────────────────────────────────────────
    private JPanel buildStatus() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(TEAL_DARK);
        bar.setBorder(new EmptyBorder(6, 16, 6, 16));
        statusLabel = new JLabel("Ready.");
        statusLabel.setForeground(new Color(255, 255, 255, 180));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JLabel copy = new JLabel("© 2024 NayePankh Foundation");
        copy.setForeground(new Color(255, 255, 255, 100));
        copy.setFont(new Font("SansSerif", Font.PLAIN, 10));
        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(copy, BorderLayout.EAST);
        return bar;
    }

    // ═══════════════════════════════════════════════════════
    // LOGIC
    // ═══════════════════════════════════════════════════════
    private void saveVolunteer() {
        String name   = fName.getText().trim();
        String email  = fEmail.getText().trim();
        String phone  = fPhone.getText().trim();
        String skills = fSkills.getText().trim();
        String avail  = (String) fAvail.getSelectedItem();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || skills.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields (*)", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean duplicate = volunteers.stream().anyMatch(v -> v.email.equalsIgnoreCase(email));
        if (duplicate) {
            JOptionPane.showMessageDialog(this, "A volunteer with this email already exists.", "Duplicate Email", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Volunteer v = new Volunteer(
            volunteers.size() + 1, name, email, phone, skills, avail,
            fAddress.getText().trim(), fAge.getText().trim(),
            fMotivation.getText().trim(),
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        );
        volunteers.add(v);
        saveToFile();
        refreshTable(volunteers);
        updateStats();
        clearForm();
        showStatus("✅ Volunteer '" + name + "' registered successfully.");
        tabs.setSelectedIndex(2);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showStatus("Select a volunteer to delete."); return; }
        String name = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete volunteer '" + name + "'?\nThis cannot be undone.", "Confirm Delete",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        int id = (int) tableModel.getValueAt(row, 0);
        volunteers.removeIf(v -> v.id == id);
        // Reassign IDs
        for (int i = 0; i < volunteers.size(); i++) volunteers.get(i).id = i + 1;
        saveToFile();
        refreshTable(volunteers);
        updateStats();
        showStatus("🗑 Volunteer '" + name + "' deleted.");
    }

    private void performSearch() {
        Component tab = tabs.getComponentAt(3);
        if (!(tab instanceof JPanel)) return;
        JPanel panel = (JPanel) tab;
        DefaultTableModel model = (DefaultTableModel) panel.getClientProperty("searchModel");
        if (model == null) return;

        String q = searchField.getText().trim().toLowerCase();
        if (q.isEmpty() || q.equals("search by name, email, phone, or skill…")) {
            refreshSearchTable(model, volunteers); return;
        }
        List<Volunteer> results = volunteers.stream()
            .filter(v -> v.fullname.toLowerCase().contains(q)
                      || v.email.toLowerCase().contains(q)
                      || v.phone.contains(q)
                      || v.skills.toLowerCase().contains(q)
                      || v.address.toLowerCase().contains(q))
            .collect(Collectors.toList());

        refreshSearchTable(model, results);
        showStatus("🔍 Found " + results.size() + " result(s) for \"" + q + "\"");
    }

    private void refreshSearchTable(DefaultTableModel model, List<Volunteer> list) {
        model.setRowCount(0);
        for (Volunteer v : list)
            model.addRow(new Object[]{v.id, v.fullname, v.email, v.phone, v.skills, v.availability, v.registrationDate});
    }

    private void refreshTable(List<Volunteer> list) {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        for (Volunteer v : list)
            tableModel.addRow(new Object[]{v.id, v.fullname, v.email, v.phone, v.skills, v.availability, "Active", v.registrationDate});
    }

    private void updateStats() {
        long total    = volunteers.size();
        long thisMonth= volunteers.stream().filter(v -> v.registrationDate.startsWith(YearMonth.now().toString())).count();
        long weekends = volunteers.stream().filter(v -> "Weekends".equalsIgnoreCase(v.availability)).count();
        long weekdays = volunteers.stream().filter(v -> "Weekdays".equalsIgnoreCase(v.availability)).count();
        if (statLabels[0] != null) {
            statLabels[0].setText(String.valueOf(total));
            statLabels[1].setText(String.valueOf(thisMonth));
            statLabels[2].setText(String.valueOf(weekends));
            statLabels[3].setText(String.valueOf(weekdays));
        }
    }

    private void exportCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("volunteers_export.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(new FileWriter(chooser.getSelectedFile()))) {
            pw.println("ID,Full Name,Email,Phone,Skills,Availability,Address,Age,Motivation,Registered");
            for (Volunteer v : volunteers)
                pw.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                    v.id, v.fullname, v.email, v.phone, v.skills, v.availability,
                    v.address, v.age, v.motivation, v.registrationDate);
            showStatus("📤 Exported " + volunteers.size() + " records to " + chooser.getSelectedFile().getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ═══════════════════════════════════════════════════════
    // FILE PERSISTENCE
    // ═══════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) { addSampleData(); return; }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            List<Volunteer> loaded = (List<Volunteer>) ois.readObject();
            volunteers.addAll(loaded);
        } catch (Exception e) { addSampleData(); }
    }

    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(volunteers);
        } catch (IOException e) { showStatus("⚠️ Save failed: " + e.getMessage()); }
    }

    private void addSampleData() {
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        volunteers.add(new Volunteer(1,"Priya Sharma","priya@example.com","9876543210","Teaching, Mentoring","Weekends","Delhi","22","Passionate about education",today));
        volunteers.add(new Volunteer(2,"Arjun Mehta","arjun@example.com","9123456780","Web Development, Design","Weekdays","Mumbai","25","Want to use tech for good",today));
        volunteers.add(new Volunteer(3,"Sneha Patel","sneha@example.com","9988776655","Healthcare, First Aid","Flexible","Pune","28","Help underprivileged children",today));
        saveToFile();
    }

    // ═══════════════════════════════════════════════════════
    // THEME
    // ═══════════════════════════════════════════════════════
    private void applyTheme() {
        Color bg   = darkMode ? DARK_BG   : CREAM;
        Color card = darkMode ? DARK_CARD : Color.WHITE;
        Color text = darkMode ? TEXT_LIGHT : TEXT_DARK;
        applyColors(mainPanel, bg, card, text);
        SwingUtilities.updateComponentTreeUI(this);
    }

    private void applyColors(Container c, Color bg, Color card, Color text) {
        for (Component comp : c.getComponents()) {
            if (comp instanceof JPanel)   comp.setBackground(bg);
            if (comp instanceof JLabel)   ((JLabel)comp).setForeground(text);
            if (comp instanceof JTextField) { comp.setBackground(card); ((JTextField)comp).setForeground(text); }
            if (comp instanceof JTextArea)  { comp.setBackground(card); ((JTextArea)comp).setForeground(text); }
            if (comp instanceof Container)  applyColors((Container)comp, bg, card, text);
        }
    }

    // ═══════════════════════════════════════════════════════
    // HELPERS
    // ═══════════════════════════════════════════════════════
    private void clearForm() {
        fName.setText(""); fEmail.setText(""); fPhone.setText("");
        fAge.setText(""); fAddress.setText(""); fSkills.setText(""); fMotivation.setText("");
        fAvail.setSelectedIndex(0);
    }

    private void showStatus(String msg) {
        statusLabel.setText(msg);
        Timer t = new Timer(4000, e -> statusLabel.setText("Ready."));
        t.setRepeats(false); t.start();
    }

    private void addFormRow(JPanel form, GridBagConstraints g, int row,
                            String lbl1, Component c1, String lbl2, Component c2) {
        g.gridy=row; g.weightx=0;
        g.gridx=0; form.add(label(lbl1), g);
        g.gridx=1; g.weightx=1; form.add(c1, g);
        g.gridx=2; g.weightx=0; form.add(label(lbl2), g);
        g.gridx=3; g.weightx=1; form.add(c2, g);
    }

    private JTextField field(String placeholder) {
        JTextField tf = new JTextField(placeholder);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setBorder(new CompoundBorder(new LineBorder(new Color(209,213,219),1,true), new EmptyBorder(6,10,6,10)));
        tf.setPreferredSize(new Dimension(180, 36));
        return tf;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setBorder(new EmptyBorder(0, 0, 0, 8));
        return l;
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));
        btn.setFocusPainted(false); btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true); btn.setBorderPainted(false);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private JPanel card(String title, String body) {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(new Color(229,231,235),1,true),
            new EmptyBorder(20,20,20,20)));
        JLabel t = new JLabel(title);
        t.setFont(new Font("Serif", Font.BOLD, 16));
        t.setForeground(TEAL_DARK);
        JTextArea b = new JTextArea(body);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setEditable(false); b.setOpaque(false);
        b.setLineWrap(true); b.setWrapStyleWord(true);
        b.setForeground(new Color(75,85,99));
        p.add(t, BorderLayout.NORTH); p.add(b, BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════════════
    // DATA MODEL
    // ═══════════════════════════════════════════════════════
    static class Volunteer implements Serializable {
        private static final long serialVersionUID = 1L;
        int id; String fullname, email, phone, skills, availability;
        String address, age, motivation, registrationDate;

        Volunteer(int id, String fullname, String email, String phone,
                  String skills, String availability, String address,
                  String age, String motivation, String registrationDate) {
            this.id=id; this.fullname=fullname; this.email=email; this.phone=phone;
            this.skills=skills; this.availability=availability; this.address=address;
            this.age=age; this.motivation=motivation; this.registrationDate=registrationDate;
        }
    }
}
