import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;

/**
 * Al-Noor E-Library - HCI Individual Project (Java Swing).
 * Usability features: visible system status bar, confirmation before actions (error prevention),
 * back/Home navigation (user control), plain-language messages, live search + category chips (recognition).
 */
public class Main {

    // ---------- Style ----------
    static final Color TEAL = new Color(0x0F4C5C), LIGHT = new Color(0xF4F7F8),
            ACCENT = new Color(0xE36414), OK = new Color(0x2E7D32), BAD = new Color(0xC62828);
    static final Font BASE = new Font("SansSerif", Font.PLAIN, 14);
    static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    static final Font TITLE = new Font("SansSerif", Font.BOLD, 22);
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    static final int MAX_LOANS = 3, LOAN_DAYS = 14;
    static final String[] CATEGORIES = {"All", "Computer Science", "Engineering", "Science", "Literature", "History"};

    // ---------- Model ----------
    static class Book {
        final String title, author, category, desc; final int year, total; int available;
        Book(String t, String a, String c, int y, int tot, int av, String d) {
            title = t; author = a; category = c; year = y; total = tot; available = av; desc = d;
        }
        String status() { return available > 0 ? "Available (" + available + ")" : "Unavailable"; }
    }
    static class Loan { final Book book; final LocalDate from; LocalDate due; boolean renewed;
        Loan(Book b) { book = b; from = LocalDate.now(); due = from.plusDays(LOAN_DAYS); } }

    final List<Book> books = new ArrayList<>();
    final List<Loan> loans = new ArrayList<>();
    final Set<Book> reserved = new HashSet<>();
    String user = null;           // null = logged out, "Guest" = browsing only
    String category = "All";

    // ---------- UI ----------
    final JPanel root = new JPanel(new BorderLayout());
    final CardLayout cards = new CardLayout();
    final JPanel body = new JPanel(cards);
    final JLabel status = new JLabel(" ");
    final JLabel userLabel = new JLabel();
    JPanel topBar;
    JTextField searchField;
    JLabel countLabel;
    DefaultTableModel homeModel, loanModel;
    JTable homeTable, loanTable;
    final JPanel detailsHolder = new JPanel(new BorderLayout());
    JLabel loginError;
    JTextField userField; JPasswordField passField;
    JLabel loanInfo;
    final List<Book> shown = new ArrayList<>();

    Main() {
        seed();
        root.setPreferredSize(new Dimension(980, 640));
        topBar = buildTopBar();
        body.add(buildLogin(), "login");
        body.add(buildHome(), "home");
        body.add(detailsHolder, "details");
        body.add(buildMyBooks(), "mybooks");
        body.add(buildHelp(), "help");
        status.setFont(BASE); status.setBorder(new EmptyBorder(6, 12, 6, 12));
        status.setOpaque(true); status.setBackground(new Color(0xE3ECEF));
        root.add(topBar, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);
        show("login");
    }

    void seed() {
        books.add(new Book("Introduction to Algorithms", "T. Cormen et al.", "Computer Science", 2022, 4, 3, "The standard reference on algorithms, covering sorting, graphs and dynamic programming."));
        books.add(new Book("Clean Code", "Robert C. Martin", "Computer Science", 2008, 3, 0, "Practical advice for writing readable and maintainable software."));
        books.add(new Book("Interaction Design", "Sharp, Rogers, Preece", "Computer Science", 2019, 5, 2, "Beyond human-computer interaction: the textbook for this course."));
        books.add(new Book("The Design of Everyday Things", "Don Norman", "Computer Science", 2013, 2, 1, "Classic on affordances, feedback and good and poor design."));
        books.add(new Book("Engineering Mechanics: Statics", "R. C. Hibbeler", "Engineering", 2016, 4, 4, "Fundamentals of forces, equilibrium and structures."));
        books.add(new Book("Circuit Analysis", "Charles Alexander", "Engineering", 2017, 3, 0, "Basic laws, network theorems and AC/DC circuit analysis."));
        books.add(new Book("A Brief History of Time", "Stephen Hawking", "Science", 1988, 2, 2, "From the Big Bang to black holes for general readers."));
        books.add(new Book("Organic Chemistry", "Paula Bruice", "Science", 2015, 3, 1, "Reaction mechanisms and structure explained step by step."));
        books.add(new Book("One Hundred Years of Solitude", "G. G. Marquez", "Literature", 1967, 2, 1, "The multi-generational story of the Buendia family."));
        books.add(new Book("Les Miserables", "Victor Hugo", "Literature", 1862, 2, 2, "A sweeping novel of justice, mercy and redemption in France."));
        books.add(new Book("The History of Mesopotamia", "Georges Roux", "History", 1992, 3, 3, "Ancient Iraq from Sumer to the Persian conquest."));
        books.add(new Book("Guns, Germs and Steel", "Jared Diamond", "History", 1997, 2, 0, "Why human societies developed differently across the world."));
    }

    // ---------- Helpers ----------
    static JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BOLD); b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setOpaque(true); b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    static JLabel label(String t, Font f) { JLabel l = new JLabel(t); l.setFont(f); return l; }
    void say(String msg, boolean good) { status.setText(msg); status.setForeground(good ? OK : BAD); }
    void info(String msg) { status.setText(msg); status.setForeground(Color.DARK_GRAY); }

    void show(String card) {
        topBar.setVisible(!card.equals("login"));
        userLabel.setText(user == null ? "" : "Signed in: " + user);
        cards.show(body, card);
        if (card.equals("home")) { refreshHome(); info("Tip: type in the search box or pick a category to narrow the list."); }
        if (card.equals("mybooks")) { refreshLoans(); info("You can borrow up to " + MAX_LOANS + " books for " + LOAN_DAYS + " days."); }
        if (card.equals("help")) info("Need more help? Ask the librarian at the front desk.");
        if (card.equals("login")) info("Welcome! Log in, or continue as a guest to browse the catalogue.");
    }

    // ---------- Top bar ----------
    JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(TEAL); p.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel t = label("Al-Noor E-Library", TITLE); t.setForeground(Color.WHITE);
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); nav.setOpaque(false);
        userLabel.setFont(BASE); userLabel.setForeground(Color.WHITE);
        JButton home = btn("Home", new Color(0x1B6A7C)), mine = btn("My Books", new Color(0x1B6A7C)),
                help = btn("Help", new Color(0x1B6A7C)), out = btn("Log out", ACCENT);
        home.addActionListener(e -> show("home"));
        mine.addActionListener(e -> { if (guestBlock("view your borrowed books")) return; show("mybooks"); });
        help.addActionListener(e -> show("help"));
        out.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(root, "Do you want to log out?", "Log out", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                user = null; show("login");
            }
        });
        nav.add(userLabel); nav.add(home); nav.add(mine); nav.add(help); nav.add(out);
        p.add(t, BorderLayout.WEST); p.add(nav, BorderLayout.EAST);
        return p;
    }

    boolean guestBlock(String action) {
        if ("Guest".equals(user)) {
            int r = JOptionPane.showConfirmDialog(root, "Guests can only browse. Log in to " + action + ".\nGo to the login page now?",
                    "Login required", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) { user = null; show("login"); }
            return true;
        }
        return false;
    }

    // ---------- Login ----------
    JPanel buildLogin() {
        JPanel p = new JPanel(new GridBagLayout()); p.setBackground(LIGHT);
        JPanel card = new JPanel(new GridBagLayout()); card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(0xCFD8DC)), new EmptyBorder(28, 36, 28, 36)));
        GridBagConstraints c = new GridBagConstraints(); c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(5, 0, 5, 0);
        JLabel h = label("Al-Noor E-Library", TITLE); h.setForeground(TEAL); h.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(h, c);
        JLabel sub = label("Find, borrow and manage your books online", BASE); sub.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(sub, c);
        card.add(label("Username", BOLD), c);
        userField = new JTextField(22); userField.setFont(BASE); card.add(userField, c);
        card.add(label("Password", BOLD), c);
        passField = new JPasswordField(22); passField.setFont(BASE); card.add(passField, c);
        loginError = label(" ", BASE); loginError.setForeground(BAD); card.add(loginError, c);
        JButton login = btn("Log in", TEAL), guest = btn("Continue as guest", new Color(0x607D8B));
        c.insets = new Insets(8, 0, 4, 0); card.add(login, c); c.insets = new Insets(4, 0, 4, 0); card.add(guest, c);
        JLabel hint = label("Demo: any username and a password of 4+ characters", new Font("SansSerif", Font.ITALIC, 12));
        hint.setForeground(Color.GRAY); hint.setHorizontalAlignment(SwingConstants.CENTER); card.add(hint, c);
        ActionListener doLogin = e -> {
            String u = userField.getText().trim(), pw = new String(passField.getPassword());
            if (u.isEmpty()) { loginError.setText("Please enter your username."); userField.requestFocus(); return; }
            if (pw.length() < 4) { loginError.setText("Password must be at least 4 characters."); passField.requestFocus(); return; }
            loginAs(u);
        };
        login.addActionListener(doLogin); passField.addActionListener(doLogin);
        guest.addActionListener(e -> loginAs("Guest"));
        p.add(card);
        return p;
    }

    void loginAs(String name) {
        user = name; loginError.setText(" "); userField.setText(""); passField.setText("");
        show("home");
        say(name.equals("Guest") ? "Browsing as guest. Log in to borrow books." : "Welcome, " + name + "!", true);
    }

    // ---------- Home / search ----------
    JPanel buildHome() {
        JPanel p = new JPanel(new BorderLayout(0, 10)); p.setBackground(LIGHT); p.setBorder(new EmptyBorder(14, 18, 10, 18));
        JPanel north = new JPanel(); north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS)); north.setOpaque(false);
        JPanel s = new JPanel(new BorderLayout(8, 0)); s.setOpaque(false);
        searchField = new JTextField(); searchField.setFont(BASE);
        searchField.setToolTipText("Search by title or author");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshHome(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshHome(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshHome(); }
        });
        JButton clear = btn("Clear", new Color(0x607D8B));
        clear.addActionListener(e -> { searchField.setText(""); selectChip("All"); });
        s.add(label("Search books:", BOLD), BorderLayout.WEST); s.add(searchField, BorderLayout.CENTER); s.add(clear, BorderLayout.EAST);
        north.add(s); north.add(Box.createVerticalStrut(10));
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)); chips.setOpaque(false);
        ButtonGroup g = new ButtonGroup();
        for (String cat : CATEGORIES) {
            JToggleButton t = new JToggleButton(cat); t.setFont(BASE); t.setFocusPainted(false); t.setName(cat);
            t.setSelected(cat.equals("All")); g.add(t); chips.add(t);
            t.addActionListener(e -> { category = cat; refreshHome(); });
        }
        chipGroup = g;
        north.add(chips);
        p.add(north, BorderLayout.NORTH);

        homeModel = new DefaultTableModel(new String[]{"Title", "Author", "Category", "Availability"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; } };
        homeTable = new JTable(homeModel); styleTable(homeTable);
        homeTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) comp.setForeground(String.valueOf(v).startsWith("Available") ? OK : BAD);
                comp.setFont(BOLD); return comp; } });
        homeTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) openSelected(); } });
        p.add(new JScrollPane(homeTable), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout()); south.setOpaque(false);
        countLabel = label(" ", BASE);
        JButton view = btn("View details", TEAL); view.addActionListener(e -> openSelected());
        south.add(countLabel, BorderLayout.WEST); south.add(view, BorderLayout.EAST);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }
    ButtonGroup chipGroup;

    void selectChip(String cat) {
        category = cat;
        for (Enumeration<AbstractButton> en = chipGroup.getElements(); en.hasMoreElements();) {
            AbstractButton b = en.nextElement(); if (b.getName().equals(cat)) b.setSelected(true); }
        refreshHome();
    }

    static void styleTable(JTable t) {
        t.setFont(BASE); t.setRowHeight(30); t.setSelectionBackground(new Color(0xB2DFDB)); t.setSelectionForeground(Color.BLACK);
        t.getTableHeader().setFont(BOLD); t.getTableHeader().setBackground(new Color(0xCFD8DC));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); t.setFillsViewportHeight(true);
    }

    void refreshHome() {
        if (homeModel == null) return;
        String q = searchField.getText().trim().toLowerCase();
        homeModel.setRowCount(0); shown.clear();
        for (Book b : books) {
            boolean catOk = category.equals("All") || b.category.equals(category);
            boolean txtOk = q.isEmpty() || b.title.toLowerCase().contains(q) || b.author.toLowerCase().contains(q);
            if (catOk && txtOk) { shown.add(b); homeModel.addRow(new Object[]{b.title, b.author, b.category, b.status()}); }
        }
        countLabel.setText(shown.isEmpty() ? "No books match your search. Try a different word or choose 'All'."
                : shown.size() + (shown.size() == 1 ? " book found" : " books found"));
    }

    void openSelected() {
        int r = homeTable.getSelectedRow();
        if (r < 0) { say("Please select a book from the list first.", false); return; }
        showDetails(shown.get(homeTable.convertRowIndexToModel(r)));
    }

    // ---------- Details ----------
    Loan loanOf(Book b) { for (Loan l : loans) if (l.book == b) return l; return null; }

    void showDetails(Book b) {
        detailsHolder.removeAll();
        JPanel p = new JPanel(new BorderLayout(0, 14)); p.setBackground(LIGHT); p.setBorder(new EmptyBorder(16, 24, 12, 24));
        JButton back = btn("< Back to list", new Color(0x607D8B)); back.addActionListener(e -> show("home"));
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false); top.add(back, BorderLayout.WEST); p.add(top, BorderLayout.NORTH);

        JPanel card = new JPanel(); card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS)); card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(0xCFD8DC)), new EmptyBorder(20, 26, 20, 26)));
        JLabel t = label(b.title, TITLE); t.setForeground(TEAL);
        card.add(t); card.add(Box.createVerticalStrut(6));
        card.add(label("by " + b.author, BASE)); card.add(Box.createVerticalStrut(10));
        card.add(label("Category: " + b.category + "     Year: " + b.year, BASE)); card.add(Box.createVerticalStrut(10));
        JTextArea d = new JTextArea(b.desc); d.setFont(BASE); d.setLineWrap(true); d.setWrapStyleWord(true); d.setEditable(false);
        d.setOpaque(false); d.setAlignmentX(Component.LEFT_ALIGNMENT); card.add(d); card.add(Box.createVerticalStrut(12));
        JLabel av = label("Copies available: " + b.available + " of " + b.total, BOLD);
        av.setForeground(b.available > 0 ? OK : BAD); card.add(av);
        p.add(card, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); actions.setOpaque(false);
        Loan mine = loanOf(b);
        JButton act;
        if (mine != null) { act = btn("Already borrowed - due " + mine.due.format(FMT), new Color(0x9E9E9E)); act.setEnabled(false); }
        else if (b.available > 0) { act = btn("Borrow for " + LOAN_DAYS + " days", TEAL); act.addActionListener(e -> borrow(b)); }
        else if (reserved.contains(b)) { act = btn("Reserved - we will notify you", new Color(0x9E9E9E)); act.setEnabled(false); }
        else { act = btn("Reserve this book", ACCENT); act.addActionListener(e -> reserve(b)); }
        actions.add(act); p.add(actions, BorderLayout.SOUTH);
        detailsHolder.add(p); detailsHolder.revalidate(); detailsHolder.repaint();
        show("details"); info("Viewing: " + b.title);
    }

    void borrow(Book b) {
        if (guestBlock("borrow books")) return;
        if (loans.size() >= MAX_LOANS) { say("Loan limit reached (" + MAX_LOANS + "). Return a book in 'My Books' first.", false);
            JOptionPane.showMessageDialog(root, "You already have " + MAX_LOANS + " books.\nPlease return one before borrowing another.", "Loan limit", JOptionPane.WARNING_MESSAGE); return; }
        LocalDate due = LocalDate.now().plusDays(LOAN_DAYS);
        int r = JOptionPane.showConfirmDialog(root, "Borrow \"" + b.title + "\"?\nIt will be due on " + due.format(FMT) + ".", "Confirm borrowing", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) { info("Borrowing cancelled."); return; }
        b.available--; loans.add(new Loan(b));
        showDetails(b); say("Done! \"" + b.title + "\" is yours until " + due.format(FMT) + ". Find it in My Books.", true);
    }

    void reserve(Book b) {
        if (guestBlock("reserve books")) return;
        int r = JOptionPane.showConfirmDialog(root, "All copies are out.\nReserve \"" + b.title + "\" and be notified when it is back?", "Confirm reservation", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) { info("Reservation cancelled."); return; }
        reserved.add(b); showDetails(b); say("Reserved. We will notify you when a copy is available.", true);
    }

    // ---------- My Books ----------
    JPanel buildMyBooks() {
        JPanel p = new JPanel(new BorderLayout(0, 10)); p.setBackground(LIGHT); p.setBorder(new EmptyBorder(16, 24, 12, 24));
        p.add(label("My Books", TITLE), BorderLayout.NORTH);
        loanModel = new DefaultTableModel(new String[]{"Title", "Borrowed", "Due date", "Time left"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; } };
        loanTable = new JTable(loanModel); styleTable(loanTable);
        p.add(new JScrollPane(loanTable), BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout()); south.setOpaque(false);
        loanInfo = label(" ", BASE);
        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); acts.setOpaque(false);
        JButton renew = btn("Renew (+7 days)", ACCENT), ret = btn("Return book", TEAL);
        renew.addActionListener(e -> renewSelected()); ret.addActionListener(e -> returnSelected());
        acts.add(renew); acts.add(ret);
        south.add(loanInfo, BorderLayout.WEST); south.add(acts, BorderLayout.EAST);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    void refreshLoans() {
        loanModel.setRowCount(0);
        for (Loan l : loans) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), l.due);
            loanModel.addRow(new Object[]{l.book.title, l.from.format(FMT), l.due.format(FMT) + (l.renewed ? " (renewed)" : ""), days + " days"});
        }
        loanInfo.setText(loans.isEmpty() ? "You have no borrowed books. Go to Home to find one." : loans.size() + " of " + MAX_LOANS + " loans in use");
    }

    Loan selectedLoan() {
        int r = loanTable.getSelectedRow();
        if (r < 0) { say("Please select a book from the list first.", false); return null; }
        return loans.get(r);
    }

    void renewSelected() {
        Loan l = selectedLoan(); if (l == null) return;
        if (l.renewed) { say("This book was already renewed once.", false); return; }
        l.due = l.due.plusDays(7); l.renewed = true; refreshLoans();
        say("Renewed. New due date: " + l.due.format(FMT), true);
    }

    void returnSelected() {
        Loan l = selectedLoan(); if (l == null) return;
        if (JOptionPane.showConfirmDialog(root, "Return \"" + l.book.title + "\" now?", "Confirm return", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        l.book.available++; loans.remove(l); refreshLoans(); say("Returned. Thank you!", true);
    }

    // ---------- Help ----------
    JPanel buildHelp() {
        JPanel p = new JPanel(new BorderLayout(0, 12)); p.setBackground(LIGHT); p.setBorder(new EmptyBorder(16, 24, 12, 24));
        p.add(label("How to use the library", TITLE), BorderLayout.NORTH);
        JTextArea t = new JTextArea(
                "1. Log in, or continue as a guest to browse only.\n\n" +
                        "2. On Home, type a title or author, or pick a category.\n\n" +
                        "3. Select a book and press 'View details' (or double-click it).\n\n" +
                        "4. Press 'Borrow' and confirm. If no copy is free, choose 'Reserve'.\n\n" +
                        "5. Open 'My Books' to renew once (+7 days) or return a book.\n\n" +
                        "You can borrow up to " + MAX_LOANS + " books for " + LOAN_DAYS + " days each.");
        t.setFont(new Font("SansSerif", Font.PLAIN, 16)); t.setEditable(false); t.setOpaque(false);
        t.setBorder(new EmptyBorder(10, 10, 10, 10)); p.add(t, BorderLayout.CENTER);
        return p;
    }

    // ---------- Entry point ----------
    public static void main(String[] args) throws Exception {
        if (args.length >= 2 && args[0].equals("--screenshots")) { screenshots(new File(args[1])); return; }
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Al-Noor E-Library");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new Main().root); f.pack(); f.setLocationRelativeTo(null); f.setVisible(true);
        });
    }

    // ---------- Screenshot helper (used to produce the report figures) ----------
    static void layoutAll(Component c) { c.doLayout(); if (c instanceof Container) for (Component k : ((Container) c).getComponents()) layoutAll(k); }
    static void snap(Main a, File dir, String name) throws Exception {
        a.root.setSize(980, 640); layoutAll(a.root);
        BufferedImage img = new BufferedImage(980, 640, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics(); g.setColor(Color.WHITE); g.fillRect(0, 0, 980, 640); a.root.paint(g); g.dispose();
        javax.imageio.ImageIO.write(img, "png", new File(dir, name + ".png"));
    }
    static void screenshots(File dir) throws Exception {
        System.setProperty("java.awt.headless", "true"); dir.mkdirs();
        Main a = new Main(); snap(a, dir, "1_login");
        a.loginAs("Haider"); snap(a, dir, "2_home");
        a.searchField.setText("design"); a.selectChip("Computer Science"); snap(a, dir, "3_search");
        a.searchField.setText(""); a.selectChip("All");
        a.showDetails(a.books.get(2)); snap(a, dir, "4_details");
        a.showDetails(a.books.get(1)); snap(a, dir, "5_unavailable");
        a.loans.add(new Loan(a.books.get(2))); a.books.get(2).available--; a.loans.add(new Loan(a.books.get(4))); a.books.get(4).available--;
        a.show("mybooks"); a.loanTable.setRowSelectionInterval(0, 0); a.say("Renewed. New due date: " + LocalDate.now().plusDays(21).format(FMT), true); snap(a, dir, "6_mybooks");
        a.show("help"); snap(a, dir, "7_help");
        System.exit(0);
    }
}

