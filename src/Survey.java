import java.util.List;
import java.util.Scanner;

public class Survey {
    public static void main(String[] args) throws Exception {
        Scanner in = new Scanner(System.in);
        MovieRepository repo = new MovieRepository();

        // вопрос 1: время
        System.out.println("Сколько у тебя времени?");
        System.out.println("1 - до 1,5 часов, 2 - до 2 часов, 3 - неважно");
        int t = in.nextInt();
        int maxMinutes = 0;
        if (t == 1) {
            maxMinutes = 90;
        } else if (t == 2) {
            maxMinutes = 120;
        }

        // вопрос 2: жанр
        System.out.println("Какой жанр?");
        System.out.println("1 - комедия, 2 - драма, 3 - фантастика, 4 - ужасы, 5 - любой");
        int g = in.nextInt();
        String genre = null;
        if (g == 1) {
            genre = "комедия";
        } else if (g == 2) {
            genre = "драма";
        } else if (g == 3) {
            genre = "фантастика";
        } else if (g == 4) {
            genre = "ужасы";
        }

        // вопрос 3: лёгкое или серьёзное
        System.out.println("Какое кино хочется?");
        System.out.println("1 - лёгкое, 2 - серьёзное, 3 - всё равно");
        int l = in.nextInt();
        Boolean light = null;
        if (l == 1) {
            light = true;
        } else if (l == 2) {
            light = false;
        }

        List<Movie> found = repo.findForEvening(maxMinutes, genre, light);
        String note = "";

        // если ничего не нашли, по очереди смягчаем условия
        if (found.isEmpty() && light != null) {
            found = repo.findForEvening(maxMinutes, genre, null);
            note = "Точного совпадения нет. Показываю без учёта «лёгкое или серьёзное»:";
        }
        if (found.isEmpty() && maxMinutes > 0) {
            found = repo.findForEvening(0, genre, null);
            note = "Точного совпадения нет. Показываю без учёта времени:";
        }
        if (found.isEmpty() && genre != null) {
            found = repo.findForEvening(0, null, null);
            note = "Такого жанра нет. Показываю всё, что не просмотрено:";
        }

        if (found.isEmpty()) {
            System.out.println("Все фильмы в каталоге просмотрены");
        } else {
            if (!note.isEmpty()) {
                System.out.println(note);
            }
            System.out.println("Подходящие фильмы (" + found.size() + "):");
            for (Movie m : found) {
                System.out.println(" - " + m);
                System.out.println("   " + m.getDescription());
            }
        }
    }
}