import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ELibrary extends JFrame {

    private final Color NAVY = new Color(22, 38, 65);
    private final Color BLUE = new Color(42, 105, 175);
    private final Color BG = new Color(243, 246, 251);
    private final ArrayList<Book> books = new ArrayList<>();
    private final Set<String> favorites = new HashSet<>();


    private JPanel bookGrid;
    private JTextField searchField;
    private String selectedCategory = "All Books";
    private boolean favoritesOnly = false;

    static class Book {
        String title, author, category, description, source;
        Color coverColor;
        String[] pages;

        Book(String title, String author, String category, String description,
             String source, Color coverColor, String[] pages) {
            this.title = title;
            this.author = author;
            this.category = category;
            this.description = description;
            this.source = source;
            this.coverColor = coverColor;
            this.pages = pages;
        }
    }

    private String user; // null = not logged in
    private final JPanel account = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 5));

    public ELibrary() {
        setTitle("E-Library | Digital Reading Space");
        setSize(1180, 780);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);

        addSampleBooks();
        addMoreBooks();
        loadFavorites();

        setLayout(new BorderLayout());
        add(createHeader(), BorderLayout.NORTH);
        add(createMainArea(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
        showBooks();
    }

    private void addSampleBooks() {
        books.add(new Book("Anatomy and Physiology 2e", "J. Gordon Betts et al.",
                "University Books", "A college textbook about the human body.",
                "https://openstax.org/details/books/anatomy-and-physiology-2e",
                new Color(43, 91, 137), new String[] {
                "ANATOMY AND PHYSIOLOGY 2e\n\nReading preview\n\nIntroduction\n\nAnatomy is the study of the structure of the body. Physiology is the study of how the body's parts work together. These two fields are closely connected because structure and function are related.",
                "CHAPTER 1 — AN INTRODUCTION TO THE HUMAN BODY\n\nThe human body is organized into several levels, from the smallest chemical level to cells, tissues, organs, organ systems, and the whole organism.\n\nHomeostasis is the ability of the body to maintain a relatively stable internal environment."
        }));

        books.add(new Book("Biology 2e", "Mary Ann Clark et al.", "University Books",
                "An introductory university textbook covering biology.",
                "https://openstax.org/details/books/biology-2e",
                new Color(53, 112, 96), new String[] {
                "BIOLOGY 2e\n\nReading preview\n\nBiology is the study of life. It explores living organisms, their structure, function, growth, evolution, and interactions with the environment.",
                "THE SCIENCE OF BIOLOGY\n\nScientific inquiry uses observations, questions, hypotheses, experiments, and evidence. A hypothesis is a proposed explanation that can be tested."
        }));

        books.add(new Book("College Physics 2e", "Paul Peter Urone and Roger Hinrichs",
                "University Books", "A college-level introduction to physics.",
                "https://openstax.org/details/books/college-physics-2e",
                new Color(93, 82, 145), new String[] {
                "COLLEGE PHYSICS 2e\n\nReading preview\n\nPhysics describes the natural world through concepts, measurements, and mathematical models. It studies matter, energy, motion, and forces.",
                "MOTION IN ONE DIMENSION\n\nPosition describes where an object is located. Displacement is the change in position. Velocity describes the rate of change of position with time."
        }));

        books.add(new Book("Introduction to Sociology 3e", "OpenStax", "University Books",
                "An introduction to sociological concepts and society.",
                "https://openstax.org/details/books/introduction-sociology-3e",
                new Color(143, 91, 59), new String[] {
                "INTRODUCTION TO SOCIOLOGY\n\nReading preview\n\nSociology is the systematic study of society and social interaction. It examines how people shape society and how society shapes people.",
                "CULTURE\n\nCulture includes the values, beliefs, norms, language, and material objects shared by a group. Culture is learned and passed between generations."
        }));

        books.add(new Book("Psychology 2e", "Rose M. Spielman et al.", "University Books",
                "A broad introduction to psychology and human behavior.",
                "https://openstax.org/details/books/psychology-2e",
                new Color(54, 104, 150), new String[] {
                "PSYCHOLOGY 2e\n\nReading preview\n\nPsychology is the scientific study of mind and behavior. It uses research methods to understand how people think, feel, and act.",
                "RESEARCH IN PSYCHOLOGY\n\nPsychologists use observation, surveys, experiments, and other methods. Careful research helps distinguish evidence from personal opinion."
        }));

        books.add(new Book("Pride and Prejudice", "Jane Austen", "General Books",
                "A classic novel about manners, family, and relationships.",
                "https://www.gutenberg.org/ebooks/1342",
                new Color(118, 77, 100), new String[] {
                "PRIDE AND PREJUDICE\n\nBy Jane Austen\n\nReading preview\n\nIt is a truth universally acknowledged, that a single man in possession of a good fortune, must be in want of a wife.\n\nThis opening introduces the novel's interest in marriage, money, and social expectations.",
                "THE STORY\n\nThe Bennet family has five daughters. Their future is shaped by social position, family expectations, and the possibility of marriage.",
                "ABOUT THE NOVEL\n\nJane Austen's novel explores first impressions, pride, prejudice, and the gradual development of understanding between people.\n\nEnd of sample preview."
        }));

        books.add(new Book("Frankenstein", "Mary Shelley", "General Books",
                "A classic novel exploring ambition and responsibility.",
                "https://www.gutenberg.org/ebooks/84",
                new Color(63, 76, 105), new String[] {
                "FRANKENSTEIN\n\nBy Mary Shelley\n\nReading preview\n\nThe novel is presented through letters and personal accounts. It introduces a journey shaped by curiosity, ambition, and the search for knowledge.",
                "THE CENTRAL IDEA\n\nVictor Frankenstein becomes deeply interested in the secrets of life. His experiment raises questions about responsibility and the consequences of scientific ambition.",
                "ABOUT THE NOVEL\n\nFrankenstein is often discussed as an early work of science fiction and a reflection on creation, isolation, and responsibility.\n\nEnd of sample preview."
        }));

        books.add(new Book("The Time Machine", "H. G. Wells", "General Books",
                "A science-fiction story about a journey into the future.",
                "https://www.gutenberg.org/ebooks/35",
                new Color(117, 82, 48), new String[] {
                "THE TIME MACHINE\n\nBy H. G. Wells\n\nReading preview\n\nThe story introduces an inventor who describes a machine capable of travelling through time.",
                "THE JOURNEY\n\nThe Time Traveller journeys far into the future and encounters a world very different from his own.",
                "ABOUT THE NOVEL\n\nThe story uses time travel to explore society, progress, change, and the possible future of humanity.\n\nEnd of sample preview."
        }));

        books.add(new Book("The Adventures of Sherlock Holmes", "Arthur Conan Doyle",
                "General Books", "A collection of detective stories.",
                "https://www.gutenberg.org/ebooks/1661",
                new Color(49, 91, 111), new String[] {
                "THE ADVENTURES OF SHERLOCK HOLMES\n\nBy Arthur Conan Doyle\n\nReading preview\n\nSherlock Holmes is known for careful observation, logical reasoning, and attention to small details.",
                "THE DETECTIVE METHOD\n\nHolmes studies clues that other people may overlook. He compares evidence and forms explanations based on observation.",
                "ABOUT THE STORIES\n\nThe collection follows Holmes and Dr. Watson through a series of mysteries and investigations.\n\nEnd of sample preview."
        }));

        books.add(new Book("Little Women", "Louisa May Alcott",
                "General Books", "A novel about four sisters growing up.",
                "https://www.gutenberg.org/ebooks/514",
                new Color(83, 105, 155), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
    }

    private void addMoreBooks() {
        books.add(new Book("Emma", "Jane Austen",
                "General Books", "A comedy about matchmaking.",
                "https://www.gutenberg.org/ebooks/158",
                new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("The War of the Worlds", "H. G. Wells",
                "General Books", "Martians invade the Earth.",
                "https://www.gutenberg.org/ebooks/36",
                new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("Around the World in Eighty Days", "Jules Verne",
                "General Books", "A race around the globe.",
                "https://www.gutenberg.org/ebooks/103",
                new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("The Secret Garden", "Frances Hodgson Burnett",
                "General Books", "A hidden garden changes two children.",
                "https://www.gutenberg.org/ebooks/113",
                new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("The Wonderful Wizard of Oz", "L. Frank Baum",
                "General Books", "Dorothy's journey through the land of Oz.",
                "https://www.gutenberg.org/ebooks/55",
                new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("The Call of the Wild", "Jack London",
                "General Books", "A dog's story of survival in the Yukon.",
                "https://www.gutenberg.org/ebooks/215",
                new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("Chemistry 2e", "Paul Flowers et al.", "University Books", "A university introduction to chemistry.",
                "https://openstax.org/subjects", new Color(40, 110, 120), new String[] {
                "MATTER\n\nChemistry studies matter and its changes. An element contains one kind of atom; a compound joins different elements in fixed ratios.",
                "ATOMS AND BONDS\n\nAtoms contain protons, neutrons, and electrons. Ionic bonds come from electron transfer; covalent bonds share electrons."
        }));
        books.add(new Book("Introductory Statistics", "Barbara Illowsky and Susan Dean", "University Books", "An introduction to statistics and probability.",
                "https://openstax.org/subjects", new Color(130, 70, 70), new String[] {
                "DATA\n\nStatistics collects, organizes, and interprets data. A sample is a part of a population.",
                "DESCRIBING DATA\n\nThe mean, median, and mode describe the center. Range and standard deviation describe spread."
        }));
        books.add(new Book("Dracula", "Bram Stoker", "General Books", "A gothic horror novel.",
                "https://www.gutenberg.org/ebooks/345", new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("Moby Dick", "Herman Melville", "General Books", "The hunt for a great white whale.",
                "https://www.gutenberg.org/ebooks/2701", new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("Great Expectations", "Charles Dickens", "General Books", "The story of Pip growing up.",
                "https://www.gutenberg.org/ebooks/1400", new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("Treasure Island", "Robert Louis Stevenson", "General Books", "A sea adventure about hidden treasure.",
                "https://www.gutenberg.org/ebooks/120", new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("Jane Eyre", "Charlotte Bronte", "General Books", "A young woman's search for independence.",
                "https://www.gutenberg.org/ebooks/1260", new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("The Picture of Dorian Gray", "Oscar Wilde", "General Books", "A novel about beauty and conscience.",
                "https://www.gutenberg.org/ebooks/174", new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
        books.add(new Book("The Adventures of Tom Sawyer", "Mark Twain", "General Books", "A boy's adventures by the Mississippi.",
                "https://www.gutenberg.org/ebooks/74", new Color(70, 80, 110), new String[] {
                "Connect to the internet the first time to download the full book."
        }));
    }
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(20, 28, 20, 28));
        JLabel title = new JLabel("E-LIBRARY");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 29));
        JLabel subtitle = new JLabel("Discover knowledge. Read anywhere.");
        subtitle.setForeground(new Color(215, 225, 240));
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        labels.add(title);
        labels.add(Box.createVerticalStrut(5));
        labels.add(subtitle);
        header.add(labels, BorderLayout.WEST);
        account.setOpaque(false);
        refreshAccount();
        header.add(account, BorderLayout.EAST);
        return header;
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout(12, 15));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(20, 24, 15, 24));
        main.add(createToolbar(), BorderLayout.NORTH);
        bookGrid = new JPanel(new GridLayout(0, 3, 18, 18));
        bookGrid.setBackground(BG);
        JScrollPane scroll = new JScrollPane(bookGrid);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().setBackground(BG);
        main.add(scroll, BorderLayout.CENTER);
        return main;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setBackground(BG);
        JPanel categories = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        categories.setBackground(BG);

        JButton all = navButton("All Books");
        JButton university = navButton("University Books");
        JButton general = navButton("General Books");
        JButton fav = navButton("My Favorites");

        all.addActionListener(e -> { selectedCategory = "All Books"; favoritesOnly = false; showBooks(); });
        university.addActionListener(e -> { selectedCategory = "University Books"; favoritesOnly = false; showBooks(); });
        general.addActionListener(e -> { selectedCategory = "General Books"; favoritesOnly = false; showBooks(); });
        fav.addActionListener(e -> { favoritesOnly = true; showBooks(); });

        categories.add(all);
        categories.add(university);
        categories.add(general);
        categories.add(fav);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        search.setBackground(BG);
        searchField = new JTextField(17);
        searchField.setPreferredSize(new Dimension(180, 35));
        JButton searchButton = navButton("Search");
        JButton reset = navButton("Reset");
        searchButton.addActionListener(e -> showBooks());
        searchField.addActionListener(e -> showBooks());
        reset.addActionListener(e -> { searchField.setText(""); selectedCategory = "All Books"; favoritesOnly = false; showBooks(); });
        search.add(searchField);
        search.add(searchButton);
        search.add(reset);

        toolbar.add(categories, BorderLayout.WEST);
        toolbar.add(search, BorderLayout.EAST);
        return toolbar;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(NAVY);
        footer.setBorder(new EmptyBorder(10, 20, 10, 20));
        JLabel note = new JLabel("Student E-Library | Built-in text reader | No external libraries");
        note.setForeground(Color.WHITE);
        footer.add(note, BorderLayout.WEST);
        JLabel contact = new JLabel("Contact us: 07XX XXX XXXX");
        contact.setForeground(Color.WHITE);
        footer.add(contact, BorderLayout.EAST);
        return footer;
    }

    private JButton navButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBorder(new EmptyBorder(9, 13, 9, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void showBooks() {
        bookGrid.removeAll();
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        int count = 0;
        for (Book book : books) {
            boolean categoryMatch = selectedCategory.equals("All Books") || book.category.equals(selectedCategory);
            boolean favoriteMatch = !favoritesOnly || favorites.contains(book.title);
            boolean searchMatch = book.title.toLowerCase().contains(query) || book.author.toLowerCase().contains(query);
            if (categoryMatch && favoriteMatch && searchMatch) {
                bookGrid.add(createBookCard(book));
                count++;
            }
        }
        if (count == 0) {
            JLabel empty = new JLabel("No books found.", SwingConstants.CENTER);
            empty.setFont(new Font("Arial", Font.BOLD, 18));
            bookGrid.add(empty);
        }
        bookGrid.revalidate();
        bookGrid.repaint();
    }

    private JPanel createBookCard(Book book) {
        JPanel card = new JPanel(new BorderLayout(8, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235)),
                new EmptyBorder(12, 12, 12, 12)));

        JPanel cover = new JPanel(new GridBagLayout());
        cover.setPreferredSize(new Dimension(160, 230));
        cover.setBackground(book.coverColor);
        JLabel coverText = new JLabel("<html><div style='text-align:center'>" + book.title + "</div></html>");
        coverText.setForeground(Color.WHITE);
        coverText.setFont(new Font("Serif", Font.BOLD, 18));
        cover.add(coverText);
        loadCover(book, coverText);

        JLabel title = new JLabel(book.title);
        title.setForeground(NAVY);
        title.setFont(new Font("Arial", Font.BOLD, 15));
        JLabel author = new JLabel("By " + book.author);
        author.setForeground(new Color(42, 53, 70));
        author.setFont(new Font("Arial", Font.PLAIN, 12));
        JLabel category = new JLabel(book.category);
        category.setForeground(BLUE);
        category.setFont(new Font("Arial", Font.BOLD, 11));

        JPanel info = new JPanel(new GridLayout(3, 1, 2, 2));
        info.setOpaque(false);
        info.add(title);
        info.add(author);
        info.add(category);

        JButton details = navButton("Book Details");
        JButton read = navButton("Read Book");
        JButton favorite = navButton(favorites.contains(book.title) ? "★ Saved" : "☆ Favorite");
        details.addActionListener(e -> showBookDetails(book));
        read.addActionListener(e -> openBook(book));
        favorite.addActionListener(e -> {
            if (favorites.contains(book.title)) favorites.remove(book.title);
            else favorites.add(book.title);
            saveFavorites();
            showBooks();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        actions.setOpaque(false);
        actions.add(details);
        actions.add(read);
        actions.add(favorite);

        JPanel lower = new JPanel(new BorderLayout(5, 8));
        lower.setOpaque(false);
        lower.add(info, BorderLayout.NORTH);
        lower.add(actions, BorderLayout.SOUTH);
        card.add(cover, BorderLayout.NORTH);
        card.add(lower, BorderLayout.CENTER);
        return card;
    }

    private final java.util.Map<String, ImageIcon> coverCache = new java.util.HashMap<>();
    private final java.util.concurrent.ExecutorService loader = java.util.concurrent.Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r);
        t.setDaemon(true);
        return t;
    });

    private static String gutenbergId(Book book) {
        String key = "gutenberg.org/ebooks/";
        int i = book.source.indexOf(key);
        return i < 0 ? null : book.source.substring(i + key.length());
    }

    private static String[] coverUrls(Book book) {
        String id = gutenbergId(book);
        if (id != null) return new String[] {"https://www.gutenberg.org/cache/epub/" + id + "/pg" + id + ".cover.medium.jpg"};
        String[] isbns;
        switch (book.title) {
            case "Anatomy and Physiology 2e": isbns = new String[] {"9781711494067", "9781951693428"}; break;
            case "Biology 2e": isbns = new String[] {"9781947172517", "9781947172524"}; break;
            case "College Physics 2e": isbns = new String[] {"9781951693602", "9781711470832"}; break;
            case "Introduction to Sociology 3e": isbns = new String[] {"9781951693367", "9781711493978"}; break;
            case "Psychology 2e": isbns = new String[] {"9781975076450", "9781951693237"}; break;
            case "Chemistry 2e": isbns = new String[] {"9781947172623", "9781947172616"}; break;
            case "Introductory Statistics": isbns = new String[] {"9781938168208"}; break;
            default: isbns = new String[0];
        }
        String[] urls = new String[isbns.length];
        for (int i = 0; i < isbns.length; i++)
            urls[i] = "https://covers.openlibrary.org/b/isbn/" + isbns[i] + "-L.jpg?default=false";
        return urls;
    }

    private static void download(String url, File target) throws IOException {
        java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Student E-Library)");
        c.setConnectTimeout(10000);
        c.setReadTimeout(20000);
        File temp = new File(target.getPath() + ".part");
        try (InputStream in = c.getInputStream()) {
            java.nio.file.Files.copy(in, temp.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        java.nio.file.Files.move(temp.toPath(), target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    // Order: memory, then the "covers" folder, then the internet. The colored cover stays if all fail.
    private void loadCover(Book book, JLabel label) {
        if (coverCache.containsKey(book.title)) {
            label.setText(null);
            label.setIcon(coverCache.get(book.title));
            return;
        }
        loader.submit(() -> {
            new File("covers").mkdirs();
            File file = new File("covers", book.title.replaceAll("[^A-Za-z0-9]", "_") + ".jpg");
            for (String url : coverUrls(book)) {
                if (file.exists()) break;
                try { download(url, file); } catch (Exception ignored) { }
            }
            try {
                java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(file);
                if (image == null) return;
                ImageIcon icon = new ImageIcon(image.getScaledInstance(-1, 220, Image.SCALE_SMOOTH));
                SwingUtilities.invokeLater(() -> {
                    coverCache.put(book.title, icon);
                    label.setText(null);
                    label.setIcon(icon);
                });
            } catch (Exception ignored) { }
        });
    }

    // Downloads the full public-domain text once, then splits it into pages.
    private static String[] fullText(Book book) throws IOException {
        String id = gutenbergId(book);
        new File("books").mkdirs();
        File file = new File("books", id + ".txt");
        if (!file.exists()) download("https://www.gutenberg.org/cache/epub/" + id + "/pg" + id + ".txt", file);
        String text = new String(java.nio.file.Files.readAllBytes(file.toPath()), "UTF-8").replace("\r", "");
        int start = text.indexOf("*** START");
        if (start >= 0) text = text.substring(text.indexOf('\n', start) + 1);
        int end = text.indexOf("*** END");
        if (end >= 0) text = text.substring(0, end);
        ArrayList<String> pages = new ArrayList<>();
        StringBuilder page = new StringBuilder();
        for (String paragraph : text.split("\n\\s*\n")) {
            String clean = paragraph.replace('\n', ' ').trim();
            if (clean.isEmpty()) continue;
            if (page.length() > 0 && page.length() + clean.length() > 1800) {
                pages.add(page.toString());
                page.setLength(0);
            }
            page.append(clean).append("\n\n");
        }
        if (page.length() > 0) pages.add(page.toString());
        return pages.toArray(new String[0]);
    }

    private void openBook(Book book) {
        if (gutenbergId(book) == null) {
            new BookReader(book).setVisible(true);
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        loader.submit(() -> {
            try {
                String[] pages = fullText(book);
                if (pages.length > 0) book.pages = pages;
            } catch (Exception ignored) { }
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (!isDisplayable()) return;
                new BookReader(book).setVisible(true);
            });
        });
    }

    private void showBookDetails(Book book) {
        JTextArea description = new JTextArea(book.description);
        description.setWrapStyleWord(true);
        description.setLineWrap(true);
        description.setEditable(false);
        description.setFont(new Font("Arial", Font.PLAIN, 14));
        description.setBackground(BG);
        description.setBorder(new EmptyBorder(10, 10, 10, 10));
        JPanel panel = new JPanel(new BorderLayout(5, 8));
        panel.add(new JLabel("<html><b>" + book.title + "</b><br>By " +
                book.author + "<br>" + book.category + "</html>"), BorderLayout.NORTH);
        panel.add(description, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, panel, "Book Details", JOptionPane.INFORMATION_MESSAGE);
    }

    class BookReader extends JFrame {
        private final Book book;
        private int pageIndex = 0;
        private float fontSize = 20f;
        private final JTextArea pageText = new JTextArea();
        private final JLabel pageStatus = new JLabel("", SwingConstants.CENTER);
        private final JButton previous = navButton("Previous Page");
        private final JButton next = navButton("Next Page");

        BookReader(Book book) {
            this.book = book;
            setTitle("Reading: " + book.title);
            setSize(850, 680);
            setMinimumSize(new Dimension(650, 500));
            setLocationRelativeTo(ELibrary.this);
            setLayout(new BorderLayout(10, 10));
            getContentPane().setBackground(BG);

            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.CENTER, 9, 10));
            toolbar.setBackground(NAVY);
            JButton smaller = navButton("A-");
            JButton larger = navButton("A+");
            JButton back = navButton("Back to Library");

            previous.addActionListener(e -> changePage(-1));
            next.addActionListener(e -> changePage(1));
            smaller.addActionListener(e -> changeFont(-2));
            larger.addActionListener(e -> changeFont(2));
            back.addActionListener(e -> dispose());

            toolbar.add(previous);
            toolbar.add(next);
            toolbar.add(smaller);
            toolbar.add(larger);
            toolbar.add(back);

            pageText.setEditable(false);
            pageText.setLineWrap(true);
            pageText.setWrapStyleWord(true);
            pageText.setMargin(new Insets(45, 55, 45, 55));
            pageText.setBackground(new Color(255, 253, 247));
            pageText.setForeground(new Color(40, 42, 48));
            pageText.setFont(new Font("Serif", Font.PLAIN, (int) fontSize));

            JScrollPane scroll = new JScrollPane(pageText);
            scroll.setBorder(BorderFactory.createEmptyBorder(18, 35, 18, 35));
            scroll.getViewport().setBackground(new Color(220, 225, 232));

            pageStatus.setBorder(new EmptyBorder(8, 8, 12, 8));
            pageStatus.setFont(new Font("Arial", Font.BOLD, 13));

            add(toolbar, BorderLayout.NORTH);
            add(scroll, BorderLayout.CENTER);
            add(pageStatus, BorderLayout.SOUTH);
            renderPage();
        }

        private void changePage(int direction) {
            int newPage = pageIndex + direction;
            if (newPage >= 0 && newPage < book.pages.length) {
                pageIndex = newPage;
                renderPage();
            }
        }

        private void changeFont(int amount) {
            fontSize = Math.max(14, Math.min(30, fontSize + amount));
            pageText.setFont(new Font("Serif", Font.PLAIN, (int) fontSize));
        }

        private void renderPage() {
            pageText.setText(book.pages[pageIndex]);
            pageText.setCaretPosition(0);
            pageStatus.setText("Page " + (pageIndex + 1) + " of " + book.pages.length);
            previous.setEnabled(pageIndex > 0);
            next.setEnabled(pageIndex < book.pages.length - 1);
        }
    }

    private void loadFavorites() {
        File file = new File("favorites_" + (user == null ? "guest" : user) + ".txt");
        if (!file.exists()) return;
        try (java.util.Scanner scanner = new java.util.Scanner(file)) {
            while (scanner.hasNextLine()) favorites.add(scanner.nextLine().trim());
        } catch (Exception ignored) { }
    }

    private void saveFavorites() {
        try (PrintWriter writer = new PrintWriter("favorites_" + (user == null ? "guest" : user) + ".txt")) {
            for (String title : favorites) writer.println(title);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not save favorites.");
        }
    }

    // Login / logout controls inside the top bar.
    private void refreshAccount() {
        account.removeAll();
        if (user == null) {
            JTextField email = new JTextField(14);
            JButton login = navButton("Login");
            login.addActionListener(e -> authenticate(email.getText()));
            email.addActionListener(e -> login.doClick());
            account.add(whiteLabel("Email:"));
            account.add(email);
            account.add(login);
        } else {
            JButton logout = navButton("Logout");
            logout.addActionListener(e -> setUser(null));
            account.add(whiteLabel("Welcome, " + user));
            account.add(logout);
        }
        account.revalidate();
        account.repaint();
    }

    private JLabel whiteLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    private void setUser(String newUser) {
        user = newUser;
        favorites.clear();
        loadFavorites();
        favoritesOnly = false;
        refreshAccount();
        if (bookGrid != null) showBooks();
    }

    // Email-only login: checks the email format, then loads that user's favorites.
    private void authenticate(String email) {
        String id = email.trim().toLowerCase();
        if (!id.matches("[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email.");
            return;
        }
        setUser(id);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ELibrary().setVisible(true));
    }
}
