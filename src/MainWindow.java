import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.RenderingHints;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.awt.Image;
import javax.swing.ImageIcon;

public class MainWindow extends JFrame {
    private MovieRepository repo = new MovieRepository();
    private JTabbedPane tabs;

    // вкладка Каталог
    private DefaultTableModel catalogModel = newModel("Название", "Год", "Жанр", "Минуты");
    private JTable catalogTable = newTable(catalogModel);
    private JTextArea catalogDesc = newDesc();
    private JTextField searchField = new JTextField();
    private List<Movie> catalogShown = new ArrayList<>();
    private JLabel catalogPoster = new JLabel();
    private JLabel catalogTitle = new JLabel("Выберите фильм");
    private JLabel catalogInfo = new JLabel();

    // вкладка «Что смотреть сегодня»
    private JComboBox<String> timeBox =
            new JComboBox<>(new String[]{"до 1,5 часов", "до 2 часов", "неважно"});
    private JComboBox<String> genreBox = new JComboBox<>();
    private JComboBox<String> moodBox =
            new JComboBox<>(new String[]{"лёгкое", "серьёзное", "всё равно"});
    private JLabel pickNote = new JLabel(" ");
    private DefaultTableModel pickModel = newModel("Название", "Год", "Жанр", "Минуты");
    private JTable pickTable = newTable(pickModel);
    private JTextArea pickDesc = newDesc();
    private List<Movie> pickShown = new ArrayList<>();

    // вкладка Просмотренные
    private DefaultTableModel watchedModel = newModel("Название", "Жанр", "Оценка", "Дата");
    private JTable watchedTable = newTable(watchedModel);

    // вкладка Статистика
    private JTextField monthField =
            new JTextField(LocalDate.now().toString().substring(0, 7), 8);
    private JPanel statsBody = new JPanel(new BorderLayout(0, 15));

    public MainWindow() {
        super("КиноВечер");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 820);
        setLocationRelativeTo(null);

        tabs = new JTabbedPane();
        styleTabs();
        tabs.addTab("Каталог", new TabIcon(0), buildCatalogTab());
        tabs.addTab("Что смотреть сегодня", new TabIcon(1), buildPickTab());
        tabs.addTab("Посмотреть позже", new TabIcon(2), buildWatchLaterTab());
        tabs.addTab("Просмотренные", new TabIcon(3), buildWatchedTab());
        tabs.addTab("Статистика", new TabIcon(4), buildStatsTab());

        styleAllButtons(tabs);

        tabs.addChangeListener(e -> {
            int i = tabs.getSelectedIndex();
            if (i == 2) loadWatchLater();
            if (i == 3) loadWatched();
            if (i == 4) showStats();
        });

        add(buildHeader(), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        loadGenres();
        searchCatalog();
    }

    // Верхняя шапка приложения
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(181, 216, 207));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0,
                        new Color(120, 177, 165)),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        header.setPreferredSize(new Dimension(0, 70));

        // Название и подзаголовок в одной строке, без иконки
        JLabel title = new JLabel(
                "<html>" +
                        "<span style='font-family:Segoe UI; font-size:22px; font-weight:bold; color:#19564F;'>КиноВечер</span>" +
                        "<span style='font-family:Segoe UI; font-size:15px; font-weight:normal; color:#285B54;'>  ·  твой личный кинодневник</span>" +
                        "</html>"
        );
        title.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setVerticalAlignment(SwingConstants.CENTER);
        header.add(title, BorderLayout.CENTER);

        return header;
    }

    //Каталог
    private JPanel buildCatalogTab() {
        catalogTable.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        catalogTable.setRowHeight(36);
        catalogTable.setSelectionBackground(new Color(25, 155, 145));
        catalogTable.setSelectionForeground(Color.WHITE);
        catalogTable.setShowVerticalLines(false);
        catalogTable.setGridColor(new Color(220, 238, 233));
        catalogTable.getTableHeader().setFont(new Font("Segoe UI", Font.PLAIN, 15));
        catalogTable.getTableHeader().setPreferredSize(new Dimension(0, 38));
        catalogTable.getTableHeader().setReorderingAllowed(false);
        setTableWidths(catalogTable);

        JButton searchBtn = new JButton("Найти");
        JButton allBtn = new JButton("Показать все");

        styleCatalogButton(searchBtn, new Color(34, 157, 139), Color.WHITE);
        styleCatalogButton(allBtn, new Color(220, 241, 235), new Color(28, 91, 83));
        searchBtn.setPreferredSize(new Dimension(105, 40));
        allBtn.setPreferredSize(new Dimension(135, 40));

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(searchBtn);
        searchButtons.add(allBtn);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel searchLabel = new JLabel("Поиск:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        searchLabel.setForeground(new Color(35, 75, 68));
        top.add(searchLabel, BorderLayout.WEST);
        top.add(searchField, BorderLayout.CENTER);
        top.add(searchButtons, BorderLayout.EAST);
        searchField.setPreferredSize(new Dimension(200, 40));

        searchBtn.addActionListener(e -> searchCatalog());
        searchField.addActionListener(e -> searchCatalog());
        allBtn.addActionListener(e -> {
            searchField.setText("");
            searchCatalog();
        });

        JButton laterBtn = new JButton("Посмотреть позже");
        JButton watchedBtn = new JButton("Отметить просмотренным");
        JButton statsBtn = new JButton("Открыть статистику");

        Dimension actionSize = new Dimension(205, 54);
        laterBtn.setPreferredSize(actionSize);
        watchedBtn.setPreferredSize(actionSize);
        statsBtn.setPreferredSize(actionSize);
        styleCatalogButton(laterBtn, new Color(35, 166, 119), Color.WHITE);
        styleCatalogButton(watchedBtn, new Color(222, 241, 237), new Color(28, 91, 83));
        styleCatalogButton(statsBtn, new Color(222, 241, 237), new Color(28, 91, 83));

        laterBtn.setIcon(new CatalogActionIcon(0, Color.WHITE));
        watchedBtn.setIcon(new CatalogActionIcon(1, new Color(28, 105, 94)));
        statsBtn.setIcon(new CatalogActionIcon(2, new Color(28, 105, 94)));
        laterBtn.setHorizontalAlignment(SwingConstants.LEFT);
        watchedBtn.setHorizontalAlignment(SwingConstants.LEFT);
        statsBtn.setHorizontalAlignment(SwingConstants.LEFT);
        laterBtn.setIconTextGap(12);
        watchedBtn.setIconTextGap(12);
        statsBtn.setIconTextGap(12);

        laterBtn.addActionListener(e -> {
            if (addToWatchLater(catalogTable, catalogShown)) {
                loadWatchLater();
            }
        });
        watchedBtn.addActionListener(e -> {
            if (markWatched(catalogTable, catalogShown)) {
                searchCatalog();
            }
        });
        statsBtn.addActionListener(e -> tabs.setSelectedIndex(4));

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.setBackground(new Color(229, 245, 240));
        actions.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        laterBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        watchedBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        actions.add(laterBtn);
        actions.add(Box.createVerticalStrut(12));
        actions.add(watchedBtn);
        actions.add(Box.createVerticalStrut(12));
        actions.add(statsBtn);

        catalogPoster.setHorizontalAlignment(SwingConstants.CENTER);
        catalogPoster.setVerticalAlignment(SwingConstants.CENTER);
        catalogPoster.setPreferredSize(new Dimension(205, 255));

        catalogTitle.setFont(new Font("Segoe UI", Font.BOLD, 27));
        catalogTitle.setForeground(new Color(28, 105, 94));
        catalogInfo.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        catalogInfo.setForeground(new Color(67, 111, 103));

        catalogDesc.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        catalogDesc.setForeground(new Color(35, 55, 52));
        catalogDesc.setBackground(new Color(240, 249, 246));
        catalogDesc.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        catalogDesc.setRows(4);

        JPanel details = new JPanel(new BorderLayout(0, 12));
        details.setBackground(new Color(240, 249, 246));
        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(new Color(240, 249, 246));
        catalogTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        catalogInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(catalogTitle);
        heading.add(Box.createVerticalStrut(10));
        heading.add(catalogInfo);
        details.add(heading, BorderLayout.NORTH);
        details.add(catalogDesc, BorderLayout.CENTER);

        JPanel movieCard = new JPanel(new BorderLayout(22, 0));
        movieCard.setBackground(new Color(240, 249, 246));
        movieCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(130, 195, 180), 2),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        movieCard.add(catalogPoster, BorderLayout.WEST);
        movieCard.add(details, BorderLayout.CENTER);
        movieCard.add(actions, BorderLayout.EAST);
        movieCard.setPreferredSize(new Dimension(900, 285));
        movieCard.setMinimumSize(new Dimension(700, 260));

        JScrollPane tableScroll = new JScrollPane(catalogTable);
        tableScroll.setPreferredSize(new Dimension(900, 245));
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(150, 200, 190)));

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(0, 14, 14, 14));
        content.add(tableScroll, BorderLayout.CENTER);
        content.add(movieCard, BorderLayout.SOUTH);

        catalogTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDescription(catalogTable, catalogDesc, catalogShown);
            }
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }


    private static class CatalogActionIcon implements Icon {
        private final int type;
        private final Color color;

        private CatalogActionIcon(int type, Color color) {
            this.type = type;
            this.color = color;
        }

        public int getIconWidth() { return 24; }
        public int getIconHeight() { return 24; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            if (type == 0) {
                int[] px = {x + 5, x + 19, x + 19, x + 12, x + 5};
                int[] py = {y + 3, y + 3, y + 21, y + 16, y + 21};
                g2.fillPolygon(px, py, 5);
            } else if (type == 1) {
                g2.drawLine(x + 4, y + 12, x + 10, y + 18);
                g2.drawLine(x + 10, y + 18, x + 21, y + 5);
            } else if (type == 2) {
                g2.fillRoundRect(x + 3, y + 12, 4, 9, 2, 2);
                g2.fillRoundRect(x + 10, y + 7, 4, 14, 2, 2);
                g2.fillRoundRect(x + 17, y + 3, 4, 18, 2, 2);
            } else {
                g2.drawRoundRect(x + 5, y + 7, 14, 14, 2, 2);
                g2.drawLine(x + 3, y + 5, x + 21, y + 5);
                g2.drawLine(x + 9, y + 3, x + 15, y + 3);
                g2.drawLine(x + 10, y + 10, x + 10, y + 18);
                g2.drawLine(x + 14, y + 10, x + 14, y + 18);
            }
            g2.dispose();
        }
    }

    private static class TabIcon implements Icon {
        private final int type;

        private TabIcon(int type) {
            this.type = type;
        }

        public int getIconWidth() { return 20; }
        public int getIconHeight() { return 20; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(28, 105, 94));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            if (type == 0) {
                g2.drawRoundRect(x + 2, y + 3, 16, 14, 3, 3);
                g2.drawLine(x + 6, y + 3, x + 6, y + 17);
                g2.drawLine(x + 14, y + 3, x + 14, y + 17);
                g2.drawLine(x + 2, y + 7, x + 18, y + 7);
                g2.drawLine(x + 2, y + 13, x + 18, y + 13);
            } else if (type == 1) {
                int[] px = {x + 10, x + 12, x + 18, x + 13, x + 15,
                        x + 10, x + 5, x + 7, x + 2, x + 8};
                int[] py = {y + 1, y + 7, y + 7, y + 11, y + 18,
                        y + 14, y + 18, y + 11, y + 7, y + 7};
                g2.drawPolygon(px, py, px.length);
            } else if (type == 2) {
                int[] px = {x + 4, x + 16, x + 16, x + 10, x + 4};
                int[] py = {y + 2, y + 2, y + 18, y + 14, y + 18};
                g2.drawPolygon(px, py, px.length);
            } else if (type == 3) {
                g2.drawOval(x + 2, y + 2, 16, 16);
                g2.drawLine(x + 6, y + 10, x + 9, y + 13);
                g2.drawLine(x + 9, y + 13, x + 15, y + 6);
            } else {
                g2.drawLine(x + 2, y + 18, x + 18, y + 18);
                g2.fillRoundRect(x + 3, y + 11, 3, 7, 1, 1);
                g2.fillRoundRect(x + 8, y + 7, 3, 11, 1, 1);
                g2.fillRoundRect(x + 13, y + 3, 3, 15, 1, 1);
            }
            g2.dispose();
        }
    }

    private void styleTabs() {
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tabs.setFocusable(false);
        tabs.setTabLayoutPolicy(JTabbedPane.WRAP_TAB_LAYOUT);
        tabs.setUI(new BasicTabbedPaneUI() {
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(10, 17, 10, 17);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                contentBorderInsets = new Insets(1, 0, 0, 0);
            }

            protected void paintTabBackground(Graphics g, int tabPlacement,
                                              int tabIndex, int x, int y,
                                              int w, int h, boolean selected) {
                g.setColor(selected
                        ? new Color(211, 239, 231)
                        : new Color(232, 246, 241));
                g.fillRect(x, y, w, h);
            }

            protected void paintTabBorder(Graphics g, int tabPlacement,
                                          int tabIndex, int x, int y,
                                          int w, int h, boolean selected) {
                g.setColor(new Color(110, 175, 163));
                g.drawRect(x, y, w, h);
            }

            protected void paintContentBorder(Graphics g, int tabPlacement,
                                              int selectedIndex) {
                int y = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight);
                g.setColor(new Color(110, 175, 163));
                if (tabPlacement == TOP) {
                    g.drawLine(0, y, tabPane.getWidth(), y);
                } else {
                    super.paintContentBorder(g, tabPlacement, selectedIndex);
                }
            }
        });
    }

    private void styleAllButtons(Component component) {
        if (component instanceof JButton) {
            JButton button = (JButton) component;
            boolean alreadyStyled = button.getBorder() instanceof javax.swing.border.CompoundBorder;

            if (!alreadyStyled) {
                button.setBackground(new Color(220, 241, 235));
                button.setForeground(new Color(28, 91, 83));
            }

            button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            if (button.getIcon() == null) {
                String text = button.getText();
                if (text != null && text.contains("Посмотреть позже")) {
                    button.setIcon(new CatalogActionIcon(0, new Color(28, 105, 94)));
                } else if (text != null && text.contains("просмотренным")) {
                    button.setIcon(new CatalogActionIcon(1, new Color(28, 105, 94)));
                } else if (text != null && text.contains("Удалить")) {
                    button.setIcon(new CatalogActionIcon(3, new Color(28, 105, 94)));
                } else if (text != null && text.contains("статистику")) {
                    button.setIcon(new CatalogActionIcon(2, new Color(28, 105, 94)));
                }
            }
            if (button.getIcon() != null) {
                button.setIconTextGap(10);
            }
            button.setFocusPainted(false);
            button.setRolloverEnabled(false);
            button.setOpaque(true);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(110, 175, 163), 1),
                    BorderFactory.createEmptyBorder(7, 12, 7, 12)
            ));
            button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        }

        if (component instanceof java.awt.Container) {
            for (Component child : ((java.awt.Container) component).getComponents()) {
                styleAllButtons(child);
            }
        }
    }

    private void styleCatalogButton(JButton button, Color background, Color foreground) {
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(110, 175, 163), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void searchCatalog() {
        try {
            String q = searchField.getText().trim();
            List<Movie> all = repo.findUnwatched();
            if (q.isEmpty()) {
                catalogShown = all;
            } else {
                catalogShown = SmartSearch.search(all, q);
            }

            fillRows(catalogModel, catalogShown);

            if (!catalogShown.isEmpty()) {
                catalogTable.setRowSelectionInterval(0, 0);
            } else {
                catalogDesc.setText("По вашему запросу фильмы не найдены. Попробуйте изменить запрос.");
                catalogTitle.setText("Ничего не найдено");
                catalogInfo.setText("");
                catalogPoster.setIcon(null);
            }
        } catch (Exception ex) {
            error(ex);
        }
    }

    // заполняет список жанров тем, что есть в базе
    private void loadGenres() {
        try {
            genreBox.removeAllItems();
            genreBox.addItem("любой");
            for (String g : repo.findGenres()) {
                genreBox.addItem(g);
            }
        } catch (Exception ex) {
            error(ex);
        }
    }

    //Что смотреть сегодня
    private JPanel buildPickTab() {
        JButton go = new JButton("Подобрать");
        styleCatalogButton(go, new Color(220, 241, 235), new Color(28, 91, 83));
        go.setPreferredSize(new Dimension(125, 42));
        go.addActionListener(e -> pick());

        JLabel timeLabel = new JLabel("Время:");
        JLabel genreLabel = new JLabel("Жанр:");
        JLabel moodLabel = new JLabel("Кино:");
        Font filterFont = new Font("Segoe UI", Font.PLAIN, 16);
        Color filterText = new Color(35, 75, 68);
        for (JLabel label : new JLabel[]{timeLabel, genreLabel, moodLabel}) {
            label.setFont(filterFont);
            label.setForeground(filterText);
        }

        stylePickCombo(timeBox, 155);
        stylePickCombo(genreBox, 165);
        stylePickCombo(moodBox, 145);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        form.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        form.add(timeLabel);
        form.add(timeBox);
        form.add(genreLabel);
        form.add(genreBox);
        form.add(moodLabel);
        form.add(moodBox);
        form.add(go);

        pickNote.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pickNote.setForeground(new Color(42, 105, 95));
        pickNote.setHorizontalAlignment(SwingConstants.LEFT);
        pickNote.setOpaque(true);
        pickNote.setBackground(new Color(232, 246, 241));
        pickNote.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(180, 218, 207)),
                BorderFactory.createEmptyBorder(7, 18, 7, 12)
        ));
        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(pickNote, BorderLayout.SOUTH);

        JButton watchedBtn = new JButton("Отметить просмотренным");
        JButton laterBtn = new JButton("Посмотреть позже");

        laterBtn.addActionListener(e -> {
            if (addToWatchLater(pickTable, pickShown)) {
                loadWatchLater();
            }
        });
        watchedBtn.addActionListener(e -> {
            if (markWatched(pickTable, pickShown)) {
                pick();
            }
        });
        setTableWidths(pickTable);
        pickTable.getSelectionModel().addListSelectionListener(e -> {
            showDescription(pickTable, pickDesc, pickShown);
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        bottomButtons.add(laterBtn);
        bottomButtons.add(watchedBtn);

        panel.add(listWithDescription(pickTable, pickDesc, bottomButtons), BorderLayout.CENTER);        return panel;
    }

    // оформление выпадающих списков на вкладке подбора
    private void stylePickCombo(JComboBox<String> combo, int width) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        combo.setForeground(new Color(35, 75, 68));
        combo.setBackground(new Color(240, 249, 246));
        combo.setPreferredSize(new Dimension(width, 42));
        combo.setMaximumRowCount(8);
        combo.setFocusable(false);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(110, 175, 163), 1),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel item = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                item.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                item.setBorder(BorderFactory.createEmptyBorder(6, 9, 6, 9));
                item.setForeground(isSelected ? Color.WHITE : new Color(35, 75, 68));
                item.setBackground(isSelected ? new Color(25, 155, 145)
                        : new Color(240, 249, 246));
                return item;
            }
        });
    }

    private void pick() {
        try {
            int t = timeBox.getSelectedIndex();
            int maxMinutes = 0;
            if (t == 0) {
                maxMinutes = 90;
            } else if (t == 1) {
                maxMinutes = 120;
            }

            String genre = (String) genreBox.getSelectedItem();
            if (genre.equals("любой")) {
                genre = null;
            }

            int l = moodBox.getSelectedIndex();
            Boolean light = null;
            if (l == 0) {
                light = true;
            } else if (l == 1) {
                light = false;
            }

            List<Movie> found = repo.findForEvening(maxMinutes, genre, light);
            String note = " ";

            // если ничего не нашли, по очереди смягчаем условия
            if (found.isEmpty() && light != null) {
                found = repo.findForEvening(maxMinutes, genre, null);
                note = "Не нашлось фильмов по всем условиям — показываю ближайшие варианты.";
            }
            if (found.isEmpty() && maxMinutes > 0) {
                found = repo.findForEvening(0, genre, null);
                note = "Не нашлось фильмов по всем условиям — показываю ближайшие варианты.";
            }
            if (found.isEmpty() && genre != null) {
                found = repo.findForEvening(0, null, null);
                note = "Не нашлось фильмов по всем условиям — показываю ближайшие варианты.";
            }

            pickShown = found;
            pickNote.setText(note);
            fillRows(pickModel, pickShown);
            pickDesc.setText("");
        } catch (Exception ex) {
            error(ex);
        }
    }

    // вкладка Посмотреть позже
    private JPanel buildWatchLaterTab() {
        setTableWidths(watchLaterTable);
        JButton removeBtn = new JButton("Удалить из списка");
        JButton watchedBtn = new JButton("Отметить просмотренным");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttons.add(removeBtn);
        buttons.add(watchedBtn);

        // удалить фильм из списка
        removeBtn.addActionListener(e -> {
            int row = watchLaterTable.getSelectedRow();

            if (row < 0 || row >= watchLaterShown.size()) {
                JOptionPane.showMessageDialog(this, "Сначала выберите фильм.");
                return;
            }

            try {
                Movie m = watchLaterShown.get(row);
                repo.removeFromWatchLater(m.getId());
                loadWatchLater();
            } catch (Exception ex) {
                error(ex);
            }
        });

        // отметить фильм просмотренным
        watchedBtn.addActionListener(e -> {
            if (markWatched(watchLaterTable, watchLaterShown)) {
                loadWatchLater();
                loadWatched();
                searchCatalog();
            }
        });

        watchLaterTable.getSelectionModel().addListSelectionListener(e ->
                showDescription(watchLaterTable, watchLaterDesc, watchLaterShown)
        );

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        bottom.add(new JScrollPane(watchLaterDesc), BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(watchLaterTable), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // добавить фильм в список Посмотреть позже
    private boolean addToWatchLater(JTable table, List<Movie> list) {
        int row = table.getSelectedRow();

        if (row < 0 || row >= list.size()) {
            JOptionPane.showMessageDialog(this, "Сначала выберите фильм");
            return false;
        }

        try {
            Movie m = list.get(row);
            repo.addToWatchLater(m.getId());

            JOptionPane.showMessageDialog(this,
                    "Фильм добавлен в список «Посмотреть позже»");
            return true;
        } catch (Exception ex) {
            error(ex);
            return false;
        }
    }

    // загрузить фильмы из списка Посмотреть позже
    private void loadWatchLater() {
        try {
            watchLaterShown = repo.findWatchLater();
            fillRows(watchLaterModel, watchLaterShown);
            watchLaterDesc.setText("");
        } catch (Exception ex) {
            error(ex);
        }
    }

    //Просмотренные
    private JPanel buildWatchedTab() {
        setTableWidths(watchedTable);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(watchedTable), BorderLayout.CENTER);
        return panel;
    }

    private void loadWatched() {
        try {
            watchedModel.setRowCount(0);
            for (Movie m : repo.findWatched()) {
                watchedModel.addRow(new Object[]{
                        m.getTitle(), m.getGenre(), m.getRating() + "/10", m.getWatchedDate()});
            }
        } catch (Exception ex) {
            error(ex);
        }
    }


    // вкладка Посмотреть позже
    private DefaultTableModel watchLaterModel =
            newModel("Название", "Год", "Жанр", "Минуты");
    private JTable watchLaterTable = newTable(watchLaterModel);
    private JTextArea watchLaterDesc = newDesc();
    private List<Movie> watchLaterShown = new ArrayList<>();


    //Статистика
    private JPanel buildStatsTab() {
        JButton show = new JButton("Показать");
        show.addActionListener(e -> showStats());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBackground(new Color(238, 249, 245));

        JLabel monthLabel = new JLabel("Месяц (ГГГГ-ММ):");
        monthLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        monthLabel.setForeground(new Color(35, 75, 68));

        monthField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        monthField.setPreferredSize(new Dimension(125, 36));
        monthField.setBackground(Color.WHITE);
        monthField.setForeground(new Color(35, 75, 68));
        monthField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(110, 175, 163), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        top.add(monthLabel);
        top.add(monthField);
        top.add(show);

        statsBody.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(statsBody, BorderLayout.CENTER);
        return panel;
    }

    private void showStats() {
        try {
            String month = monthField.getText().trim();
            MonthStats s = repo.monthStats(month);
            statsBody.removeAll();

            if (s.getCount() == 0) {
                JLabel empty = new JLabel(
                        "За " + month + " ничего не просмотрено. Отметь первый фильм!",
                        SwingConstants.CENTER);
                empty.setFont(empty.getFont().deriveFont(18f));
                statsBody.add(empty, BorderLayout.CENTER);
            } else {
                int minutes = repo.totalMinutes(month);
                Map<String, Integer> genres = repo.genreCounts(month);

                // три карточки
                JPanel cards = new JPanel(new GridLayout(1, 3, 15, 0));
                cards.add(card("Просмотрено", String.valueOf(s.getCount()), ""));
                cards.add(card("Средняя оценка", String.format("%.1f", s.getAvgRating()),
                        stars(s.getAvgRating())));
                cards.add(card("Время у экрана",
                        (minutes / 60) + " ч " + (minutes % 60) + " мин", ""));

                // гистограмма жанров
                JPanel chartBox = new JPanel(new BorderLayout());
                chartBox.setBorder(BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(150, 200, 190)),
                        "Любимые жанры", javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        new Font("Segoe UI", Font.PLAIN, 16), new Color(28, 105, 94)));
                BarChart chart = new BarChart(genres);
                chart.setForeground(new Color(35, 75, 68));
                chartBox.add(chart, BorderLayout.CENTER);

                // лучший фильм
                JLabel best = new JLabel("Лучший фильм месяца: " + s.getBestTitle()
                        + " (" + s.getBestRating() + "/10)", SwingConstants.CENTER);
                best.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                best.setForeground(new Color(28, 105, 94));

                statsBody.add(cards, BorderLayout.NORTH);
                statsBody.add(chartBox, BorderLayout.CENTER);
                statsBody.add(best, BorderLayout.SOUTH);
            }
            statsBody.revalidate();
            statsBody.repaint();
        } catch (Exception ex) {
            error(ex);
        }
    }

    // цветная карточка с цифрой
    private JPanel card(String caption, String value, String sub) {
        int rows = sub.isEmpty() ? 2 : 3;
        JPanel p = new JPanel(new GridLayout(rows, 1));
        p.setBackground(UIManager.getColor("nimbusBase"));
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel c = new JLabel(caption);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        c.setForeground(new Color(225, 240, 235));
        JLabel v = new JLabel(value);
        v.setForeground(Color.WHITE);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 30f));
        JLabel s = new JLabel(sub);
        s.setFont(sub.matches("[★☆]+")
                ? new Font("Segoe UI Symbol", Font.PLAIN, 17)
                : new Font("Segoe UI", Font.PLAIN, 15));
        s.setForeground(Color.WHITE);

        p.add(c);
        p.add(v);
        if (!sub.isEmpty()) {
            p.add(s);
        }
        return p;
    }

    // оценка звёздочками
    private String stars(double avg) {
        int full = (int) Math.round(avg);
        String result = "";
        for (int i = 1; i <= 10; i++) {
            if (i <= full) {
                result = result + "★";
            } else {
                result = result + "☆";
            }
        }
        return result;
    }

    private class BarChart extends JPanel {
        private Map<String, Integer> data;

        BarChart(Map<String, Integer> data) {
            this.data = data;
            setPreferredSize(new Dimension(500, 44 * Math.max(1, data.size()) + 20));
            setFont(new Font("Segoe UI", Font.PLAIN, 15));
            setForeground(new Color(35, 75, 68));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int max = 1;
            for (int value : data.values()) {
                if (value > max) {
                    max = value;
                }
            }

            int labelWidth = 140;
            int maxBar = Math.max(50, getWidth() - labelWidth - 70);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            int y = 10;
            for (Map.Entry<String, Integer> e : data.entrySet()) {
                g2.setColor(getForeground());
                g2.drawString(e.getKey(), 10, y + 21);

                int w = Math.max(10, e.getValue() * maxBar / max);
                g2.setColor(UIManager.getColor("nimbusBase"));
                g2.fillRoundRect(labelWidth, y, w, 28, 12, 12);

                g2.setColor(getForeground());
                g2.drawString(String.valueOf(e.getValue()), labelWidth + w + 10, y + 21);
                y += 44;
            }
            g2.dispose();
        }
    }


    // спрашивает оценку и отмечает выбранный фильм просмотренным
    private boolean markWatched(JTable table, List<Movie> list) {
        int row = table.getSelectedRow();
        if (row < 0 || row >= list.size()) {
            JOptionPane.showMessageDialog(this, "Сначала выберите фильм в таблице.");
            return false;
        }
        Movie m = list.get(row);

        String[] options = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"};
        Object choice = JOptionPane.showInputDialog(this,
                "Оценка для «" + m.getTitle() + "»:", "Отметить просмотренным",
                JOptionPane.QUESTION_MESSAGE, null, options, "1");
        if (choice == null) {
            return false;
        }
        try {
            int rating = Integer.parseInt((String) choice);
            repo.markWatched(m.getId(), rating, LocalDate.now());
            return true;
        } catch (Exception ex) {
            error(ex);
            return false;
        }
    }

    // показывает описание выбранного фильма
    private void showDescription(JTable table, JTextArea area, List<Movie> list) {
        int row = table.getSelectedRow();

        if (row >= 0 && row < list.size()) {
            Movie movie = list.get(row);
            area.setText(movie.getDescription());
            area.setCaretPosition(0);

            if (table == catalogTable) {
                catalogTitle.setText(movie.getTitle());
                catalogInfo.setText(movie.getYear() + "  ·  "
                        + movie.getGenre() + "  ·  "
                        + movie.getDuration() + " мин.");

                String fileName = getPosterFileName(movie.getTitle());
                if (fileName != null) {
                    String path = "src/main/resources/posters/" + fileName;
                    ImageIcon icon = new ImageIcon(path);
                    Image image = icon.getImage().getScaledInstance(
                            205, 255, Image.SCALE_SMOOTH);
                    catalogPoster.setIcon(new ImageIcon(image));
                } else {
                    catalogPoster.setIcon(null);
                }
            }
        }
    }

    // возвращает имя файла постера для фильма
    private String getPosterFileName(String title) {
        String name = title.toLowerCase();

        if (name.contains("амели")) return "amelie.jpg";
        if (name.contains("зелёная миля")) return "green_mile.jpg";
        if (name.contains("хатико")) return "hachi.jpg";
        if (name.contains("интерстеллар")) return "interstellar.jpg";
        if (name.contains("1+1")) return "one_plus_one.jpg";
        if (name.contains("шрек")) return "shrek.jpg";
        if (name.contains("остров проклятых")) return "shutter_island.jpg";
        if (name.contains("левша")) return "southpaw.jpg";
        if (name.contains("титаник")) return "titanic.jpg";
        if (name.contains("волк с уолл-стрит")) return "wolf_of_wall_street.jpg";

        return null;
    }

    // заполняет таблицу фильмами
    private void fillRows(DefaultTableModel model, List<Movie> movies) {
        model.setRowCount(0);
        for (Movie m : movies) {
            model.addRow(new Object[]{m.getTitle(), m.getYear(), m.getGenre(), m.getDuration()});
        }
    }

    // таблица со списком + поле описания + кнопка снизу
    private JPanel listWithDescription(JTable table, JTextArea area, JPanel buttons) {
        setTableWidths(table);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        JPanel infoPanel = new JPanel(new BorderLayout(10, 0));
        infoPanel.add(new JScrollPane(area), BorderLayout.CENTER);

        // постер только в каталоге
        if (table == catalogTable) {
            catalogPoster.setHorizontalAlignment(SwingConstants.CENTER);
            infoPanel.add(catalogPoster, BorderLayout.EAST);
        }

        bottom.add(infoPanel, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void setTableWidths(JTable table) {
        if (table.getColumnCount() == 4) {
            table.getColumnModel().getColumn(0).setPreferredWidth(390);
            table.getColumnModel().getColumn(1).setPreferredWidth(115);
            table.getColumnModel().getColumn(2).setPreferredWidth(240);
            table.getColumnModel().getColumn(3).setPreferredWidth(150);
        } else if (table.getColumnCount() == 3) {
            table.getColumnModel().getColumn(0).setPreferredWidth(390);
            table.getColumnModel().getColumn(1).setPreferredWidth(260);
            table.getColumnModel().getColumn(2).setPreferredWidth(180);
        } else if (table.getColumnCount() == 2) {
            table.getColumnModel().getColumn(0).setPreferredWidth(430);
            table.getColumnModel().getColumn(1).setPreferredWidth(180);
        }
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage(),
                "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    private DefaultTableModel newModel(String... columns) {
        return new DefaultTableModel(columns, 0);
    }

    private JTable newTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.setRowHeight(36);
        table.setSelectionBackground(new Color(25, 155, 145));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(220, 238, 233));
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        return table;
    }

    // поле описания фильма
    private JTextArea newDesc() {
        JTextArea area = new JTextArea(4, 40);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        area.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        area.setBackground(new Color(248, 252, 250));
        area.setForeground(new Color(45, 65, 60));
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        return area;
    }

    private static void applyTheme() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }

            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 15));
            UIManager.put("nimbusBase", new Color(38, 120, 110));
            UIManager.put("nimbusBlueGrey", new Color(100, 160, 150));
            UIManager.put("control", new Color(240, 249, 246));
            UIManager.put("nimbusSelectionBackground", new Color(70, 160, 140));
            UIManager.put("Table.alternateRowColor", new Color(226, 244, 238));

            UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 15));
            UIManager.put("Button.font", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.put("Button.margin", new java.awt.Insets(5, 10, 5, 10));
            UIManager.put("TabbedPane.font", new Font("Segoe UI", Font.PLAIN, 15));
            UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.put("TableHeader.font", new Font("Segoe UI", Font.PLAIN, 15));
            UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 15));
            UIManager.put("TextArea.font", new Font("Segoe UI", Font.PLAIN, 15));
            UIManager.put("ComboBox.font", new Font("Segoe UI", Font.PLAIN, 14));


        } catch (Exception ex) {
            System.out.println("Не удалось включить тему оформления");
        }
    }


    public static void main(String[] args) {
        applyTheme();
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}
