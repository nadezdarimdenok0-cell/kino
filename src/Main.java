import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Movie m = new Movie("Амели", "комедия", 2001, 122,
                "Девушка из Парижа тайно делает людей счастливее", true);
        System.out.println(m);
        m.markWatched(9, LocalDate.now());
        System.out.println("Оценка: " + m.getRating());
    }
}