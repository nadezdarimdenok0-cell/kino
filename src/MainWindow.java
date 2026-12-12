import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.awt.Image;
import javax.swing.ImageIcon;

public class MainWindow extends JFrame {
    private MovieRepository repo = new MovieRepository();

    // вкладка «Каталог»
    private DefaultTableModel catalogModel = newModel("Название", "Год", "Жанр", "Минуты");
    private JTable catalogTable = newTable(catalogModel);
    private JTextArea catalogDesc = newDesc();
    private JTextField searchField = new JTextField();
    private List<Movie> catalogShown = new ArrayList<>();
    private JLabel catalogPoster = new JLabel();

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

    // вкладка «Просмотренные»
    private DefaultTableModel watchedModel = newModel("Название", "Жанр", "Оценка", "Дата");
    private JTable watchedTable = newTable(watchedModel);

    // вкладка «Статистика»
    private JTextField monthField =
            new JTextField(LocalDate.now().toString().substring(0, 7), 8);
    private JPanel statsBody = new JPanel(new BorderLayout(0, 15));

    public MainWindow() {
        super("КиноВечер");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 720);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Каталог", buildCatalogTab());
        tabs.addTab("Что смотреть сегодня", buildPickTab());
        tabs.addTab("Посмотреть позже", buildWatchLaterTab());
        tabs.addTab("Просмотренные", buildWatchedTab());
        tabs.addTab("Статистика", buildStatsTab());

        // при переходе на вкладку обновляем её содержимое
        tabs.addChangeListener(e -> {
            int i = tabs.getSelectedIndex();
            if (i == 2) loadWatchLater();
            if (i == 3) loadWatched();
            if (i == 4) showStats();
        });

        JLabel title = new JLabel("КиноВечер  ·  твой личный кинодневник", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setBackground(UIManager.getColor("nimbusBase"));
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        add(title, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        loadGenres();
        searchCatalog();
    }

    //Каталог
    private JPanel buildCatalogTab() {
        JButton searchBtn = new JButton("Найти");
        JButton allBtn = new JButton("Показать все");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(searchBtn);
        buttons.add(allBtn);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        top.add(new JLabel("Поиск:"), BorderLayout.WEST);
        top.add(searchField, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.EAST);

        JButton watchedBtn = new JButton("Отметить просмотренным");

        JButton laterBtn = new JButton("Посмотреть позже");

        laterBtn.addActionListener(e -> {
            if (addToWatchLater(catalogTable, catalogShown)) {
                loadWatchLater();
            }
        });

        // что делают кнопки
        searchBtn.addActionListener(e -> searchCatalog());
        searchField.addActionListener(e -> searchCatalog());
        allBtn.addActionListener(e -> {
            searchField.setText("");
            searchCatalog();
        });
        watchedBtn.addActionListener(e -> {
            if (markWatched(catalogTable, catalogShown)) {
                searchCatalog();
            }
        });
        catalogTable.getSelectionModel().addListSelectionListener(e -> {
            showDescription(catalogTable, catalogDesc, catalogShown);
        });
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        bottomButtons.add(laterBtn);
        bottomButtons.add(watchedBtn);

        panel.add(listWithDescription(catalogTable, catalogDesc, bottomButtons), BorderLayout.CENTER);
        return panel;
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
            catalogDesc.setText("");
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
        go.addActionListener(e -> pick());

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        form.add(new JLabel("Время:"));
        form.add(timeBox);
        form.add(new JLabel("Жанр:"));
        form.add(genreBox);
        form.add(new JLabel("Кино:"));
        form.add(moodBox);
        form.add(go);

        pickNote.setBorder(BorderFactory.createEmptyBorder(0, 12, 4, 12));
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
                note = "Точного совпадения нет. Показываю без учёта «лёгкое или серьёзное».";
            }
            if (found.isEmpty() && maxMinutes > 0) {
                found = repo.findForEvening(0, genre, null);
                note = "Точного совпадения нет. Показываю без учёта времени.";
            }
            if (found.isEmpty() && genre != null) {
                found = repo.findForEvening(0, null, null);
                note = "В этом жанре ничего не осталось. Показываю всё непросмотренное.";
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
        top.add(new JLabel("Месяц (ГГГГ-ММ):"));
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
                cards.add(card("Просмотрено", String.valueOf(s.getCount()), "фильмов"));
                cards.add(card("Средняя оценка", String.format("%.1f", s.getAvgRating()),
                        stars(s.getAvgRating())));
                cards.add(card("Время у экрана",
                        (minutes / 60) + " ч " + (minutes % 60) + " мин", "за месяц"));

                // гистограмма жанров
                JPanel chartBox = new JPanel(new BorderLayout());
                chartBox.setBorder(BorderFactory.createTitledBorder("Любимые жанры"));
                chartBox.add(new BarChart(genres), BorderLayout.CENTER);

                // лучший фильм
                JLabel best = new JLabel("Лучший фильм месяца: " + s.getBestTitle()
                        + " (" + s.getBestRating() + "/10)", SwingConstants.CENTER);
                best.setFont(best.getFont().deriveFont(16f));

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
        JPanel p = new JPanel(new GridLayout(3, 1));
        p.setBackground(UIManager.getColor("nimbusBase"));
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel c = new JLabel(caption);
        c.setForeground(new Color(225, 240, 235));
        JLabel v = new JLabel(value);
        v.setForeground(Color.WHITE);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 30f));
        JLabel s = new JLabel(sub);
        s.setForeground(Color.WHITE);

        p.add(c);
        p.add(v);
        p.add(s);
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
            setPreferredSize(new Dimension(400, 38 * Math.max(1, data.size()) + 12));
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

            int y = 8;
            for (Map.Entry<String, Integer> e : data.entrySet()) {
                g.setColor(getForeground());
                g.drawString(e.getKey(), 10, y + 19);

                int w = Math.max(10, e.getValue() * maxBar / max);
                g.setColor(UIManager.getColor("nimbusBase"));
                g.fillRoundRect(labelWidth, y, w, 26, 12, 12);

                g.setColor(getForeground());
                g.drawString(String.valueOf(e.getValue()), labelWidth + w + 10, y + 19); // число
                y += 38;
            }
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
        int r = table.getSelectedRow();

        if (r >= 0 && r < list.size()) {
            Movie movie = list.get(r);

            area.setText(movie.getDescription());
            area.setCaretPosition(0);

            String fileName = getPosterFileName(movie.getTitle());

            if (fileName != null) {
                String path = "src/main/resources/posters/" + fileName;

                ImageIcon icon = new ImageIcon(path);

                Image image = icon.getImage().getScaledInstance(
                        180, 260, Image.SCALE_SMOOTH);

                catalogPoster.setIcon(new ImageIcon(image));
            } else {
                catalogPoster.setIcon(null);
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
        table.getColumnModel().getColumn(0).setPreferredWidth(360);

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

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage(),
                "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    // модель таблицы с заголовками столбцов
    private DefaultTableModel newModel(String... columns) {
        return new DefaultTableModel(columns, 0);
    }

    // таблица, в которой нельзя править ячейки руками
    private JTable newTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        table.setRowHeight(30);
        return table;
    }

    // поле описания фильма
    private JTextArea newDesc() {
        JTextArea area = new JTextArea(4, 40);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private static void applyTheme() {
        try {
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 15));
            UIManager.put("nimbusBase", new Color(38, 120, 110));
            UIManager.put("nimbusBlueGrey", new Color(100, 160, 150));
            UIManager.put("control", new Color(240, 249, 246));
            UIManager.put("nimbusSelectionBackground", new Color(70, 160, 140));
            UIManager.put("Table.alternateRowColor", new Color(226, 244, 238));

            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            System.out.println("Не удалось включить тему оформления");
        }
    }

    public static void main(String[] args) {
        applyTheme();
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}