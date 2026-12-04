import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;

/** Main Swing window. It calls LostFoundSystem; data structures and algorithms stay separate. */
public class LostFoundGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color NAVY = new Color(25, 42, 72);
    private static final Color NAVY_LIGHT = new Color(38, 59, 94);
    private static final Color NAVY_HOVER = new Color(48, 74, 114);
    private static final Color NAV_SELECTED = new Color(20, 137, 130);
    private static final Color ACCENT = new Color(20, 157, 145);
    private static final Color BACKGROUND = new Color(245, 247, 251);
    private static final Color TEXT = new Color(43, 54, 72);
    private static final Color MUTED = new Color(112, 124, 143);
    private static final Color INPUT_BORDER = new Color(202, 213, 226);
    private static final Color INPUT_FOCUS = new Color(20, 137, 130);
    private static final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);

    /*
     * Use predictable Swing defaults so Windows/Linux native themes cannot turn
     * light buttons with white text or pale dropdown selections.
     */
    static {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Keep the current look and feel if the cross-platform one is unavailable.
        }
        UIManager.put("ButtonUI", BasicButtonUI.class.getName());
        UIManager.put("Button.background", NAVY_LIGHT);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.select", NAV_SELECTED);
        UIManager.put("Button.focus", NAV_SELECTED);
        UIManager.put("Button.font", BOLD_FONT);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.foreground", TEXT);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.buttonBackground", NAVY_LIGHT);
        UIManager.put("OptionPane.buttonForeground", Color.WHITE);
        UIManager.put("OptionPane.buttonFont", BOLD_FONT);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", NAV_SELECTED);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", NAV_SELECTED);
    }

    private final transient LostFoundSystem system;
    private final transient DatabaseManager database;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);

    private final DefaultTableModel itemsModel = createModel(
            "Item ID", "Description", "Category", "Date Found", "Location", "Status");
    private final DefaultTableModel searchModel = createModel(
            "Item ID", "Description", "Category", "Date Found", "Location", "Status");
    private final DefaultTableModel reportsModel = createModel(
            "Report ID", "Reporter", "Description", "Approx. Date", "Location", "Details");
    private final DefaultTableModel claimsModel = createModel(
            "Claim ID", "Item ID", "Claimant", "Status");
    private final DefaultTableModel unresolvedModel = createModel(
            "Item ID", "Description", "Category", "Date Found", "Location", "Status");

    private JLabel itemCountValue;
    private JLabel claimCountValue;
    private JLabel reportCountValue;
    private JButton selectedNavButton;

    public LostFoundGUI(LostFoundSystem system, DatabaseManager database) {
        this.system = system;
        this.database = database;
        setTitle("Campus Lost & Found System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 680));
        setSize(1220, 790);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        add(createHeader(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);
        buildPages();
        add(pages, BorderLayout.CENTER);
        refreshAll();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent event) {
                try {
                    database.close();
                } catch (Exception e) {
                    showError("Could not close the database: " + e.getMessage());
                }
            }
        });
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 231, 239)),
                BorderFactory.createEmptyBorder(15, 24, 15, 25)));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Campus Lost & Found");
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(NAVY);
        JLabel subtitle = new JLabel("Campus item tracking and claim management");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);
        titleBox.add(title);
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        JLabel databaseStatus = new JLabel("  ●  SQLITE DATABASE CONNECTED  ");
        databaseStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        databaseStatus.setForeground(new Color(20, 120, 93));
        databaseStatus.setOpaque(true);
        databaseStatus.setBackground(new Color(226, 247, 239));
        databaseStatus.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        header.add(databaseStatus, BorderLayout.EAST);
        return header;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 13, 18, 13));

        JLabel section = new JLabel("MAIN MENU");
        section.setFont(new Font("Segoe UI", Font.BOLD, 11));
        section.setForeground(new Color(157, 174, 198));
        section.setBorder(BorderFactory.createEmptyBorder(4, 12, 15, 0));

        JPanel nav = new JPanel(new GridLayout(6, 1, 0, 8));
        nav.setOpaque(false);
        addNavButton(nav, "Overview", "home");
        addNavButton(nav, "Item Management", "items");
        addNavButton(nav, "Search", "search");
        addNavButton(nav, "Missing Reports", "missing");
        addNavButton(nav, "Claims", "claims");
        addNavButton(nav, "Reports", "reports");

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(section, BorderLayout.NORTH);
        top.add(nav, BorderLayout.CENTER);
        sidebar.add(top, BorderLayout.NORTH);

        JLabel footer = new JLabel("DATA STRUCTURES PROJECT", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.BOLD, 9));
        footer.setForeground(new Color(134, 153, 180));
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel nav, String title, String cardName) {
        JButton button = new JButton(title);
        button.setUI(new BasicButtonUI());
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(BOLD_FONT);
        button.setFont(BOLD_FONT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 8));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        styleNavButton(button, false);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                if (selectedNavButton != button) button.setBackground(NAVY_HOVER);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                styleNavButton(button, selectedNavButton == button);
            }
        });
        button.addActionListener(event -> showPage(cardName, button));
        nav.add(button);
        if ("home".equals(cardName)) {
            selectedNavButton = button;
            styleNavButton(button, true);
        }
    }

    private void styleNavButton(JButton button, boolean selected) {
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBackground(selected ? NAV_SELECTED : NAVY_LIGHT);
        button.setForeground(Color.WHITE);
    }

    private void showPage(String page, JButton button) {
        cardLayout.show(pages, page);
        if (selectedNavButton != null) styleNavButton(selectedNavButton, false);
        selectedNavButton = button;
        styleNavButton(selectedNavButton, true);
        refreshAll();
    }

    private void buildPages() {
        pages.setBackground(BACKGROUND);
        pages.add(createHomePage(), "home");
        pages.add(createItemsPage(), "items");
        pages.add(createSearchPage(), "search");
        pages.add(createMissingPage(), "missing");
        pages.add(createClaimsPage(), "claims");
        pages.add(createReportsPage(), "reports");
    }

    private JPanel createHomePage() {
        JPanel page = pagePanel();
        page.add(pageHeading("Overview", "A quick view of the lost and found records."), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 22));
        body.setOpaque(false);
        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        itemCountValue = addStatCard(stats, "REGISTERED ITEMS", "0", "All found items", new Color(20, 130, 155));
        claimCountValue = addStatCard(stats, "PENDING CLAIMS", "0", "Waiting for review", new Color(188, 129, 45));
        reportCountValue = addStatCard(stats, "MISSING REPORTS", "0", "Reports submitted", new Color(102, 111, 184));
        body.add(stats, BorderLayout.NORTH);

        JPanel welcome = new JPanel(new BorderLayout(0, 12));
        welcome.setBackground(Color.WHITE);
        welcome.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 234, 241)),
                BorderFactory.createEmptyBorder(24, 26, 24, 26)));
        JLabel welcomeTitle = new JLabel("Welcome to the Campus Lost & Found System");
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        welcomeTitle.setForeground(NAVY);
        JLabel welcomeText = new JLabel("Manage found items, missing reports, ownership claims, and unresolved records from one place.");
        welcomeText.setFont(NORMAL_FONT);
        welcomeText.setForeground(MUTED);
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 8));
        text.setOpaque(false);
        text.add(welcomeTitle);
        text.add(welcomeText);
        welcome.add(text, BorderLayout.NORTH);

        JPanel quickActions = new JPanel(new GridLayout(1, 3, 12, 0));
        quickActions.setOpaque(false);
        quickActions.add(quickButton("Add a found item", "items"));
        quickActions.add(quickButton("Search for an item", "search"));
        quickActions.add(quickButton("Review claims", "claims"));
        welcome.add(quickActions, BorderLayout.SOUTH);
        body.add(welcome, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JLabel addStatCard(JPanel parent, String heading, String value, String note, Color accent) {
        JPanel card = new JPanel(new GridLayout(3, 1, 0, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(230, 234, 241)),
                        BorderFactory.createEmptyBorder(15, 17, 15, 12))));
        JLabel title = new JLabel(heading);
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setForeground(MUTED);
        JLabel number = new JLabel(value);
        number.setFont(new Font("Segoe UI", Font.BOLD, 27));
        number.setForeground(NAVY);
        JLabel description = new JLabel(note);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        description.setForeground(MUTED);
        card.add(title);
        card.add(number);
        card.add(description);
        parent.add(card);
        return number;
    }

    private JButton quickButton(String text, String pageName) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(BOLD_FONT);
        button.setForeground(NAVY);
        button.setBackground(new Color(242, 247, 251));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 231, 239)),
                BorderFactory.createEmptyBorder(15, 12, 15, 12)));
        button.addActionListener(event -> {
            cardLayout.show(pages, pageName);
            refreshAll();
        });
        return button;
    }

    private JPanel createItemsPage() {
        JPanel page = pagePanel();
        page.add(pageHeading("Item Management", "Register found items and manage their current status."), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JPanel buttons = new JPanel(new GridLayout(1, 3, 9, 0));
        buttons.setOpaque(false);
        buttons.add(actionButton("+ Add Found Item", ACCENT, Color.WHITE, this::addItemDialog));
        buttons.add(actionButton("Mark as Disposed", new Color(230, 235, 242), NAVY, this::disposeSelectedItem));
        buttons.add(actionButton("View History", new Color(230, 235, 242), NAVY, this::viewSelectedHistory));
        actions.add(buttons, BorderLayout.WEST);
        actions.add(actionButton("Refresh", new Color(230, 235, 242), NAVY, this::refreshItems), BorderLayout.EAST);
        body.add(actions, BorderLayout.NORTH);
        JTable table = createTable(itemsModel);
        body.add(tablePanel(table), BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel createSearchPage() {
        JPanel page = pagePanel();
        page.add(pageHeading("Search", "Choose one search method, then enter the value you are looking for."), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(Color.WHITE);
        searchBar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(230, 234, 241)),
                BorderFactory.createEmptyBorder(15, 16, 15, 16)));
        Vector<String> searchTypes = new Vector<String>();
        searchTypes.add("Item ID");
        searchTypes.add("Category");
        searchTypes.add("Date Found");
        searchTypes.add("Location");
        JComboBox<String> type = new JComboBox<String>(searchTypes);
        styleInput(type);
        JTextField value = new JTextField();
        styleInput(value);
        JButton searchButton = actionButton("Search", ACCENT, Color.WHITE, () -> performSearch(type.getSelectedItem().toString(), value.getText()));
        value.addActionListener(event -> performSearch(type.getSelectedItem().toString(), value.getText()));
        JPanel entry = new JPanel(new BorderLayout(10, 0));
        entry.setOpaque(false);
        entry.add(type, BorderLayout.WEST);
        entry.add(value, BorderLayout.CENTER);
        entry.add(searchButton, BorderLayout.EAST);
        searchBar.add(entry, BorderLayout.CENTER);
        body.add(searchBar, BorderLayout.NORTH);
        body.add(tablePanel(createTable(searchModel)), BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel createMissingPage() {
        JPanel page = pagePanel();
        page.add(pageHeading("Missing Reports", "Record and review reports submitted by students."), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(actionButton("+ Add Missing Report", ACCENT, Color.WHITE, this::addMissingReportDialog), BorderLayout.WEST);
        actions.add(actionButton("Refresh", new Color(230, 235, 242), NAVY, this::refreshMissingReports), BorderLayout.EAST);
        body.add(actions, BorderLayout.NORTH);
        body.add(tablePanel(createTable(reportsModel)), BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel createClaimsPage() {
        JPanel page = pagePanel();
        page.add(pageHeading("Claims", "Pending claims are processed in FIFO order: oldest claim first."), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JPanel buttons = new JPanel(new GridLayout(1, 2, 9, 0));
        buttons.setOpaque(false);
        buttons.add(actionButton("+ Add Claim", ACCENT, Color.WHITE, this::addClaimDialog));
        buttons.add(actionButton("Process Oldest Claim", new Color(230, 235, 242), NAVY, this::processOldestClaim));
        actions.add(buttons, BorderLayout.WEST);
        actions.add(actionButton("Refresh", new Color(230, 235, 242), NAVY, this::refreshClaims), BorderLayout.EAST);
        body.add(actions, BorderLayout.NORTH);
        body.add(tablePanel(createTable(claimsModel)), BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel createReportsPage() {
        JPanel page = pagePanel();
        page.add(pageHeading("Unresolved Items", "Stored and Claimed items, sorted from the oldest found date."), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(actionButton("Refresh Report", ACCENT, Color.WHITE, this::refreshUnresolved), BorderLayout.WEST);
        body.add(tablePanel(createTable(unresolvedModel)), BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel pagePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));
        return panel;
    }

    private JPanel pageHeading(String title, String subtitle) {
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 6));
        heading.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(NAVY);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(NORMAL_FONT);
        subtitleLabel.setForeground(MUTED);
        heading.add(titleLabel);
        heading.add(subtitleLabel);
        return heading;
    }

    private JButton actionButton(String text, Color background, Color foreground, Runnable action) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(BOLD_FONT);
        button.setForeground(foreground);
        button.setBackground(background);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background.darker()),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                button.setBackground(background.darker());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                button.setBackground(background);
            }
        });
        button.addActionListener(event -> runSafely(action));
        return button;
    }

    private JPanel tablePanel(JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(225, 231, 239)));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(NORMAL_FONT);
        table.setForeground(TEXT);
        table.setRowHeight(31);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(235, 238, 243));
        table.setSelectionBackground(new Color(207, 239, 234));
        table.setSelectionForeground(NAVY);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(BOLD_FONT);
        table.getTableHeader().setForeground(NAVY);
        table.getTableHeader().setBackground(new Color(239, 243, 248));
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        return table;
    }

    private DefaultTableModel createModel(String c1, String c2, String c3, String c4, String c5, String c6) {
        Vector<String> columns = new Vector<String>();
        columns.add(c1); columns.add(c2); columns.add(c3); columns.add(c4); columns.add(c5); columns.add(c6);
        return new DefaultTableModel(new Vector<Vector<Object>>(), columns) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private DefaultTableModel createModel(String c1, String c2, String c3, String c4) {
        Vector<String> columns = new Vector<String>();
        columns.add(c1); columns.add(c2); columns.add(c3); columns.add(c4);
        return new DefaultTableModel(new Vector<Vector<Object>>(), columns) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void styleInput(JComboBox<String> input) {
        input.setUI(new BasicComboBoxUI());
        input.setFont(NORMAL_FONT);
        input.setForeground(TEXT);
        input.setBackground(Color.WHITE);
        input.setOpaque(true);
        input.setFocusable(true);
        input.setMaximumRowCount(8);
        input.setPreferredSize(new Dimension(170, 38));
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER),
                BorderFactory.createEmptyBorder(2, 7, 2, 7)));
        input.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel item = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                item.setFont(NORMAL_FONT);
                item.setOpaque(true);
                item.setForeground(isSelected ? Color.WHITE : TEXT);
                item.setBackground(isSelected ? NAV_SELECTED : Color.WHITE);
                item.setBorder(BorderFactory.createEmptyBorder(6, 9, 6, 9));
                return item;
            }
        });
    }

    private void styleInput(JTextField input) {
        input.setFont(NORMAL_FONT);
        input.setForeground(TEXT);
        input.setBackground(Color.WHITE);
        input.setCaretColor(NAV_SELECTED);
        input.setSelectionColor(new Color(204, 239, 232));
        input.setSelectedTextColor(NAVY);
        input.setOpaque(true);
        input.setMargin(new Insets(7, 10, 7, 10));
        input.setPreferredSize(new Dimension(220, 38));
        input.setBorder(BorderFactory.createLineBorder(INPUT_BORDER));
        input.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent event) {
                input.setBorder(BorderFactory.createLineBorder(INPUT_FOCUS, 2));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent event) {
                input.setBorder(BorderFactory.createLineBorder(INPUT_BORDER));
            }
        });
    }

    private void addItemDialog() {
        JTextField id = new JTextField();
        JTextField description = new JTextField();
        JTextField category = new JTextField();
        JTextField date = new JTextField(LocalDate.now().toString());
        JTextField location = new JTextField();
        JPanel form = formPanel();
        addFormRow(form, "Item ID", id);
        addFormRow(form, "Description", description);
        addFormRow(form, "Category", category);
        addFormRow(form, "Date Found (YYYY-MM-DD)", date);
        addFormRow(form, "Location Found", location);

        int answer = JOptionPane.showConfirmDialog(this, form, "Add Found Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;
        try {
            int itemId = Integer.parseInt(id.getText().trim());
            Item item = new Item(itemId, required(description), required(category),
                    LocalDate.parse(required(date)), required(location));
            if (!system.addItem(item)) showInfo("This item ID already exists.");
            else showInfo("Found item was saved successfully.");
            refreshAll();
        } catch (NumberFormatException e) {
            showError("Item ID must be a valid number.");
        } catch (DateTimeParseException e) {
            showError("Enter the date in YYYY-MM-DD format.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void addMissingReportDialog() {
        JTextField name = new JTextField();
        JTextField description = new JTextField();
        JTextField date = new JTextField(LocalDate.now().toString());
        JTextField location = new JTextField();
        JTextField details = new JTextField();
        JPanel form = formPanel();
        addFormRow(form, "Reporter Name", name);
        addFormRow(form, "Missing Item Description", description);
        addFormRow(form, "Approximate Date (YYYY-MM-DD)", date);
        addFormRow(form, "Last Known Location", location);
        addFormRow(form, "Identifying Details", details);

        int answer = JOptionPane.showConfirmDialog(this, form, "Add Missing Report",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;
        try {
            system.addMissingReport(required(name), required(description), LocalDate.parse(required(date)),
                    required(location), required(details));
            showInfo("Missing report was saved successfully.");
            refreshAll();
        } catch (DateTimeParseException e) {
            showError("Enter the date in YYYY-MM-DD format.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void addClaimDialog() {
        JTextField itemId = new JTextField();
        JTextField claimant = new JTextField();
        JPanel form = formPanel();
        addFormRow(form, "Item ID", itemId);
        addFormRow(form, "Claimant Name", claimant);
        int answer = JOptionPane.showConfirmDialog(this, form, "Add Claim",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;
        try {
            int id = Integer.parseInt(itemId.getText().trim());
            if (!system.addClaim(id, required(claimant))) {
                showError("Claim cannot be added. Check that the item exists and its status is STORED.");
            } else {
                showInfo("Claim added to the pending queue.");
            }
            refreshAll();
        } catch (NumberFormatException e) {
            showError("Item ID must be a valid number.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private JPanel formPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setOpaque(true);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 234, 241)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        return panel;
    }

    private void addFormRow(JPanel panel, String label, JTextField field) {
        JLabel title = new JLabel(label);
        title.setFont(BOLD_FONT);
        title.setForeground(TEXT);
        styleInput(field);
        panel.add(title);
        panel.add(field);
    }

    private String required(JTextField field) {
        String value = field.getText().trim();
        if (value.isEmpty()) throw new IllegalArgumentException("All fields are required.");
        return value;
    }

    private void performSearch(String type, String value) {
        String searchValue = value == null ? "" : value.trim();
        if (searchValue.isEmpty()) {
            showError("Enter a value to search for.");
            return;
        }
        searchModel.setRowCount(0);
        if ("Item ID".equals(type)) {
            try {
                Item item = system.searchItem(Integer.parseInt(searchValue));
                if (item != null) addItemRow(searchModel, item);
            } catch (NumberFormatException e) {
                showError("Item ID must be a number.");
                return;
            }
        } else if ("Category".equals(type)) {
            fillItems(searchModel, system.searchByCategory(searchValue));
        } else if ("Location".equals(type)) {
            fillItems(searchModel, system.searchByLocation(searchValue));
        } else {
            try {
                fillItems(searchModel, system.searchByDate(LocalDate.parse(searchValue)));
            } catch (DateTimeParseException e) {
                showError("Enter the date in YYYY-MM-DD format.");
                return;
            }
        }
        if (searchModel.getRowCount() == 0) showInfo("No matching items were found.");
    }

    private void disposeSelectedItem() {
        JTable table = findTable(itemsModel);
        if (table == null || table.getSelectedRow() < 0) {
            showError("Select an item from the table first.");
            return;
        }
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        int id = Integer.parseInt(itemsModel.getValueAt(row, 0).toString());
        if (system.markDisposed(id)) showInfo("Item status changed to DISPOSED.");
        else showError("Only an existing STORED item can be disposed.");
        refreshAll();
    }

    private void viewSelectedHistory() {
        JTable table = findTable(itemsModel);
        if (table == null || table.getSelectedRow() < 0) {
            showError("Select an item from the table first.");
            return;
        }
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        int id = Integer.parseInt(itemsModel.getValueAt(row, 0).toString());
        Item item = system.getItemForHistory(id);
        if (item == null) return;
        StringBuilder historyText = new StringBuilder();
        item.getHistory().forEach(entry -> historyText.append("• ").append(entry).append("\n"));
        JTextArea historyArea = new JTextArea(historyText.toString(), 12, 55);
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(historyArea),
                "History - Item " + id, JOptionPane.INFORMATION_MESSAGE);
    }

    private void processOldestClaim() {
        Claim oldest = system.getPendingClaims().peek();
        if (oldest == null) {
            showInfo("There are no pending claims.");
            return;
        }
        int result = JOptionPane.showConfirmDialog(this,
                "Oldest claim: #" + oldest.getClaimId() + " for Item #" + oldest.getItemId()
                        + "\nClaimant: " + oldest.getClaimantName()
                        + "\n\nChoose YES to verify ownership, NO to reject the claim.",
                "Process Oldest Claim", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result == JOptionPane.YES_OPTION || result == JOptionPane.NO_OPTION) {
            boolean verified = result == JOptionPane.YES_OPTION;
            system.processNextClaim(verified);
            showInfo(verified
                    ? "Claim verified. The item is now RETURNED."
                    : "Claim rejected. The item status is back to STORED.");
            refreshAll();
        }
    }

    private void fillItems(DefaultTableModel model, ItemLinkedList items) {
        items.forEach(item -> addItemRow(model, item));
    }

    private void addItemRow(DefaultTableModel model, Item item) {
        Vector<Object> row = new Vector<Object>();
        row.add(item.getId());
        row.add(item.getDescription());
        row.add(item.getCategory());
        row.add(item.getDateFound().toString());
        row.add(item.getLocationFound());
        row.add(item.getStatus().name());
        model.addRow(row);
    }

    private void refreshItems() {
        itemsModel.setRowCount(0);
        fillItems(itemsModel, system.getAllItems());
    }

    private void refreshMissingReports() {
        reportsModel.setRowCount(0);
        system.getMissingReports().forEach(report -> {
            Vector<Object> row = new Vector<Object>();
            row.add(report.getReportId());
            row.add(report.getReporterName());
            row.add(report.getDescription());
            row.add(report.getApproximateDate().toString());
            row.add(report.getLocation());
            row.add(report.getIdentifyingDetails());
            reportsModel.addRow(row);
        });
    }

    private void refreshClaims() {
        claimsModel.setRowCount(0);
        system.getPendingClaims().forEach(claim -> {
            Vector<Object> row = new Vector<Object>();
            row.add(claim.getClaimId());
            row.add(claim.getItemId());
            row.add(claim.getClaimantName());
            row.add(claim.getStatus().name());
            claimsModel.addRow(row);
        });
    }

    private void refreshUnresolved() {
        unresolvedModel.setRowCount(0);
        fillItems(unresolvedModel, system.getUnresolvedItems());
    }

    private void refreshDashboard() {
        if (itemCountValue != null) itemCountValue.setText(String.valueOf(system.getItemCount()));
        if (claimCountValue != null) claimCountValue.setText(String.valueOf(system.getPendingClaimCount()));
        if (reportCountValue != null) reportCountValue.setText(String.valueOf(system.getMissingReportCount()));
    }

    private void refreshAll() {
        refreshItems();
        refreshMissingReports();
        refreshClaims();
        refreshUnresolved();
        refreshDashboard();
    }

    private JTable findTable(DefaultTableModel model) {
        return findTableIn(pages, model);
    }

    private JTable findTableIn(java.awt.Container parent, DefaultTableModel model) {
        for (java.awt.Component component : parent.getComponents()) {
            if (component instanceof JTable && ((JTable) component).getModel() == model) return (JTable) component;
            if (component instanceof java.awt.Container) {
                JTable found = findTableIn((java.awt.Container) component, model);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (IllegalStateException e) {
            showError(e.getMessage());
            refreshAll();
        } catch (Exception e) {
            showError("Something went wrong: " + e.getMessage());
        }
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Campus Lost & Found", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Action could not be completed", JOptionPane.ERROR_MESSAGE);
    }
}
