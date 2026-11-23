import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.List;

public class CatalogLoader {

    public static void main(String[] args) throws IOException, SQLException {
        List<String> lines = Files.readAllLines(Path.of("catalog.csv"), StandardCharsets.UTF_8);

        String updateSql = "UPDATE movies SET genre = ?, year = ?, duration = ?, "
                + "description = ?, light = ? WHERE title = ?";
        String insertSql = "INSERT INTO movies (title, genre, year, duration, description, light) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        int added = 0;
        int updated = 0;
        int broken = 0;

        try (Connection c = DriverManager.getConnection("jdbc:sqlite:kino.db");
             PreparedStatement upd = c.prepareStatement(updateSql);
             PreparedStatement ins = c.prepareStatement(insertSql)) {

            c.setAutoCommit(false);

            // с индекса 1, потому что строка 0 это заголовок
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;

                String[] p = line.split(";", 6);
                if (p.length < 6) {
                    System.out.println("Пропущена строка " + (i + 1) + ": " + line);
                    broken++;
                    continue;
                }

                try {
                    String title = p[0].trim();
                    String genre = p[1].trim();
                    int year = Integer.parseInt(p[2].trim());
                    int duration = Integer.parseInt(p[3].trim());
                    String description = p[4].trim();
                    int light = p[5].trim().equals("лёгкое") ? 1 : 0;

                    // сначала пробуем обновить существующий фильм
                    upd.setString(1, genre);
                    upd.setInt(2, year);
                    upd.setInt(3, duration);
                    upd.setString(4, description);
                    upd.setInt(5, light);
                    upd.setString(6, title);

                    if (upd.executeUpdate() > 0) {
                        updated++;
                    } else {
                        // такого фильма нет, добавляем новый
                        ins.setString(1, title);
                        ins.setString(2, genre);
                        ins.setInt(3, year);
                        ins.setInt(4, duration);
                        ins.setString(5, description);
                        ins.setInt(6, light);
                        ins.executeUpdate();
                        added++;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Ошибка в числах, строка " + (i + 1) + ": " + line);
                    broken++;
                }
            }
            c.commit();
        }

        System.out.println("Добавлено: " + added
                + ", обновлено: " + updated
                + ", с ошибками: " + broken);
    }
}