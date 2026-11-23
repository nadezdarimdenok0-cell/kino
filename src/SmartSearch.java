import java.util.*;

public class SmartSearch {

    // словарь синонимов: можно пополнять своими парами
    private static final Map<String, List<String>> SYNONYMS = Map.of(
            "чулки", List.of("колготки"),
            "колготки", List.of("чулки"),
            "жена", List.of("супруга"),
            "супруга", List.of("жена"),
            "отец", List.of("отца")
    );

    // нижний регистр, ё заменяем на е
    private static String normalize(String s) {
        return s.toLowerCase().replace('ё', 'е');
    }

    // разбить текст на слова
    private static List<String> tokens(String s) {
        List<String> result = new ArrayList<>();
        for (String w : normalize(s).split("[^а-яa-z0-9]+")) {
            if (!w.isEmpty()) result.add(w);
        }
        return result;
    }

    // начало слова: короткие слова режем меньше, длинные до 5 букв
    private static String stem(String word) {
        int n = Math.min(word.length(), Math.min(5, Math.max(3, word.length() - 2)));
        return word.substring(0, n);
    }

    public static List<Movie> search(List<Movie> movies, String query) {
        // слова запроса: для каждого его начало и начала синонимов
        List<List<String>> queryStems = new ArrayList<>();
        for (String word : tokens(query)) {
            List<String> variants = new ArrayList<>();
            variants.add(stem(word));
            for (String syn : SYNONYMS.getOrDefault(word, List.of())) {
                variants.add(stem(syn));
            }
            queryStems.add(variants);
        }

        // считаем очки каждого фильма
        Map<Movie, Integer> scores = new LinkedHashMap<>();
        for (Movie m : movies) {
            List<String> words = tokens(m.getTitle() + " " + m.getGenre() + " " + m.getDescription());
            int score = 0;
            for (List<String> variants : queryStems) {
                if (matches(words, variants)) score++;
            }
            if (score > 0) scores.put(m, score);
        }

        // сортируем: больше совпадений выше
        List<Movie> result = new ArrayList<>(scores.keySet());
        result.sort((a, b) -> scores.get(b) - scores.get(a));

        // оставляем только лучшие по числу совпавших слов
        if (!result.isEmpty()) {
            int best = scores.get(result.get(0));
            result.removeIf(m -> scores.get(m) < best);
        }
        return result;
    }

    // есть ли среди слов фильма слово, начинающееся с одного из вариантов
    private static boolean matches(List<String> words, List<String> variants) {
        for (String w : words) {
            for (String v : variants) {
                if (w.startsWith(v)) return true;
            }
        }
        return false;
    }
}