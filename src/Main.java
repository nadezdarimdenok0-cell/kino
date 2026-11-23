import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        MovieRepository repo = new MovieRepository();

        List<Movie> all = repo.findUnwatched();
        System.out.println("Непросмотренных фильмов: " + all.size());

        System.out.println("--- Поиск: потерял жену ---");
        for (Movie m : SmartSearch.search(all, "бокс отец дочь")) {
            System.out.println(m);
        }

        System.out.println("--- Поиск: пчелиные чулки ---");
        for (Movie m : SmartSearch.search(all, "пчелиные чулки")) {
            System.out.println(m);
        }
    }
}