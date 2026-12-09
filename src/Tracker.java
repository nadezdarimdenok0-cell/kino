import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Tracker {
    public static void main(String[] args) throws Exception {
        Scanner in = new Scanner(System.in);
        MovieRepository repo = new MovieRepository();

        System.out.println("Введите слова из названия или описания просмотренного фильма:");
        String query = in.nextLine();

        List<Movie> found = SmartSearch.search(repo.findUnwatched(), query);
        if (found.isEmpty()) {
            System.out.println("Ничего не найдено.");
            return;
        }

        for (int i = 0; i < found.size(); i++) {
            System.out.println((i + 1) + ". " + found.get(i));
        }
        System.out.println("Номер фильма:");
        int n = in.nextInt();
        if (n < 1 || n > found.size()) {
            System.out.println("Такого номера нет.");
            return;
        }
        Movie m = found.get(n - 1);

        System.out.println("Оценка от 1 до 10:");
        int rating = in.nextInt();
        if (rating < 1 || rating > 10) {
            System.out.println("Оценка должна быть от 1 до 10.");
            return;
        }

        repo.markWatched(m.getId(), rating, LocalDate.now());
        System.out.println("Готово! «" + m.getTitle() + "» теперь в просмотренных.");

        // статистика за текущий месяц (первые 7 символов даты, например "2026-12")
        String month = LocalDate.now().toString().substring(0, 7);
        MonthStats s = repo.monthStats(month);
        System.out.println();
        System.out.println("Статистика за " + month + ":");
        System.out.println("Просмотрено фильмов: " + s.getCount());
        System.out.printf("Средняя оценка: %.1f%n", s.getAvgRating());
        System.out.println("Лучший фильм месяца: " + s.getBestTitle() + " (" + s.getBestRating() + "/10)");
    }
}