import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MovieRepository {
    private static final String URL = "jdbc:sqlite:kino.db";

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
    // maxMinutes = 0, genre = null, light = null означает "неважно"
    public List<Movie> findForEvening(int maxMinutes, String genre, Boolean light) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM movies WHERE watched = 0");
        List<Object> params = new ArrayList<>();

        if (maxMinutes > 0) { sql.append(" AND duration <= ?"); params.add(maxMinutes); }
        if (genre != null)  { sql.append(" AND genre = ?");     params.add(genre); }
        if (light != null)  { sql.append(" AND light = ?");     params.add(light ? 1 : 0); }
        sql.append(" ORDER BY year DESC");

        List<Movie> result = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(fromRow(rs));
                }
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

    }    // итоги месяца, yearMonth в формате "2026-11"
    public record MonthStats(int count, double avgRating, String bestTitle, int bestRating) {}

    public MonthStats monthStats(String yearMonth) throws SQLException {
        String like = yearMonth + "%";
        int count = 0;
        double avg = 0;
        String best = null;
        int bestRating = 0;

        try (Connection c = DriverManager.getConnection(URL)) {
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
}