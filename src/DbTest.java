
    import java.sql.*;

    public class DbTest {
        public static void main(String[] args) throws SQLException {
            try (Connection c = DriverManager.getConnection("jdbc:sqlite:kino.db");
                 Statement st = c.createStatement()) {

                st.execute("CREATE TABLE IF NOT EXISTS movies ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "title TEXT NOT NULL, "
                        + "genre TEXT, "
                        + "year INTEGER)");

                st.execute("INSERT INTO movies (title, genre, year) "
                        + "VALUES ('Амели', 'комедия', 2001)");

                ResultSet rs = st.executeQuery("SELECT title, genre, year FROM movies");
                while (rs.next()) {
                    System.out.println(rs.getString("title") + ", "
                            + rs.getString("genre") + ", " + rs.getInt("year"));
                }
            }
        }
    }

