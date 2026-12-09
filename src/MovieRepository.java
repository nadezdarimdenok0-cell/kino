import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MovieRepository {
    private static final String URL = "jdbc:sqlite:kino.db";

    // добавить фильм
    public void addMovie(Movie m) throws SQLException {
        String sql = "INSERT INTO movies (title, genre, year, duration, description, light) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getTitle());
            ps.setString(2, m.getGenre());
            ps.setInt(3, m.getYear());
            ps.setInt(4, m.getDuration());
            ps.setString(5, m.getDescription());
            ps.setInt(6, m.isLight() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    // все непросмотренные
    public List<Movie> findUnwatched() throws SQLException {
        List<Movie> result = new ArrayList<>();
        String sql = "SELECT * FROM movies WHERE watched = 0 ORDER BY title";
        try (Connection c = DriverManager.getConnection(URL);
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(fromRow(rs));
            }
        }
        return result;
    }

    // подбор для опроса: время, жанр, лёгкое или серьёзное
    public List<Movie> findForEvening(int maxMinutes, String genre, Boolean light) throws SQLException {
        String sql = "SELECT * FROM movies WHERE watched = 0";
        if (maxMinutes > 0) {
            sql = sql + " AND duration <= ?";
        }
        if (genre != null) {
            sql = sql + " AND genre = ?";
        }
        if (light != null) {
            sql = sql + " AND light = ?";
        }
        sql = sql + " ORDER BY year DESC";

        List<Movie> result = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement(sql)) {

            // подставляем значения вместо знаков ? в том же порядке
            int n = 1;
            if (maxMinutes > 0) {
                ps.setInt(n, maxMinutes);
                n++;
            }
            if (genre != null) {
                ps.setString(n, genre);
                n++;
            }
            if (light != null) {
                if (light) {
                    ps.setInt(n, 1);
                } else {
                    ps.setInt(n, 0);
                }
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(fromRow(rs));
                }
            }
        }
        return result;
    }

    // все жанры из базы по алфавиту
    public List<String> findGenres() throws SQLException {
        List<String> result = new ArrayList<>();
        String sql = "SELECT DISTINCT genre FROM movies ORDER BY genre";
        try (Connection c = DriverManager.getConnection(URL);
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(rs.getString(1));
            }
        }
        return result;
    }

    // отметить просмотренным
    public void markWatched(int id, int rating, LocalDate date) throws SQLException {
        String sql = "UPDATE movies SET watched = 1, rating = ?, watched_date = ? WHERE id = ?";
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, rating);
            ps.setString(2, date.toString());
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    // все просмотренные, свежие сверху
    public List<Movie> findWatched() throws SQLException {
        List<Movie> result = new ArrayList<>();
        String sql = "SELECT * FROM movies WHERE watched = 1 ORDER BY watched_date DESC, title";
        try (Connection c = DriverManager.getConnection(URL);
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(fromRow(rs));
            }
        }
        return result;
    }

    // сколько просмотренных фильмов в каждом жанре за месяц
    public Map<String, Integer> genreCounts(String yearMonth) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT genre, COUNT(*) AS n FROM movies "
                + "WHERE watched = 1 AND watched_date LIKE ? "
                + "GROUP BY genre ORDER BY n DESC, genre";
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, yearMonth + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString(1), rs.getInt(2));
                }
            }
        }
        return map;
    }

    // сколько минут просмотрено за месяц
    public int totalMinutes(String yearMonth) throws SQLException {
        String sql = "SELECT COALESCE(SUM(duration), 0) FROM movies "
                + "WHERE watched = 1 AND watched_date LIKE ?";
        int minutes = 0;
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, yearMonth + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    minutes = rs.getInt(1);
                }
            }
        }
        return minutes;
    }

    // итоги месяца: сколько фильмов, средняя оценка, лучший фильм
    public MonthStats monthStats(String yearMonth) throws SQLException {
        String like = yearMonth + "%";
        int count = 0;
        double avg = 0;
        String best = null;
        int bestRating = 0;

        try (Connection c = DriverManager.getConnection(URL)) {
            // запрос 1: количество и средняя оценка
            String sql1 = "SELECT COUNT(*), AVG(rating) FROM movies "
                    + "WHERE watched = 1 AND watched_date LIKE ?";
            try (PreparedStatement ps = c.prepareStatement(sql1)) {
                ps.setString(1, like);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        count = rs.getInt(1);
                        avg = rs.getDouble(2);
                    }
                }
            }

            // запрос 2: фильм с самой высокой оценкой
            String sql2 = "SELECT title, rating FROM movies "
                    + "WHERE watched = 1 AND watched_date LIKE ? "
                    + "ORDER BY rating DESC, title LIMIT 1";
            try (PreparedStatement ps = c.prepareStatement(sql2)) {
                ps.setString(1, like);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        best = rs.getString(1);
                        bestRating = rs.getInt(2);
                    }
                }
            }
        }
        return new MonthStats(count, avg, best, bestRating);
    }

    // превращает строку таблицы в объект Movie
    private Movie fromRow(ResultSet rs) throws SQLException {
        Movie m = new Movie(rs.getString("title"), rs.getString("genre"),
                rs.getInt("year"), rs.getInt("duration"),
                rs.getString("description"), rs.getInt("light") == 1);
        m.setId(rs.getInt("id"));
        if (rs.getInt("watched") == 1) {
            m.markWatched(rs.getInt("rating"), LocalDate.parse(rs.getString("watched_date")));
        }
        return m;
    }
}